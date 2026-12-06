package com.example.timetable

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigInteger
import java.security.KeyFactory
import java.security.spec.RSAPublicKeySpec
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher

/**
 * 正方教务 V9（肇庆医学院）接口。
 *
 * 登录链路：
 *   GET  /xtgl/login_slogin.html            拿 csrftoken + JSESSIONID
 *   GET  /xtgl/login_getPublicKey.html      拿 RSA 公钥（modulus / exponent，base64）
 *   POST /xtgl/login_slogin.html            csrftoken + yhm + RSA 加密后的 mm
 *
 * 数据接口：
 *   GET  /xtgl/index_cxAreaFive.html        校历（学年学期 + 起止日期）
 *   POST /kbcx/xskbcx_cxXsgrkb.html         个人课表（xnm / xqm / kzlx=ck）
 *   POST /kbcx/xskbcx_cxRjc.html            节次作息（jcmc / qssj / jssj）
 *   GET  /xsxxxggl/xsgrxxwh_cxXsgrxx.html   学生个人信息
 */
object Endpoints {
    val EDU: String get() = School.eduHost

    const val LOGIN_PAGE = "/xtgl/login_slogin.html"
    const val PUBLIC_KEY = "/xtgl/login_getPublicKey.html"
    const val CALENDAR = "/xtgl/index_cxAreaFive.html?localeKey=zh_CN&gnmkdm=index"
    const val TIMETABLE = "/kbcx/xskbcx_cxXsgrkb.html?gnmkdm=N2151"
    const val PERIODS = "/kbcx/xskbcx_cxRjc.html?gnmkdm=N2151"
    const val PROFILE_QUERY = "/xsxxxggl/xsgrxxwh_cxXsgrxx.html?doType=query&gnmkdm=N100801"
    const val PROFILE = "/xsxxxggl/xsgrxxwh_cxXsgrxx.html?gnmkdm=N100801&layout=default"
    const val PROFILE_PLAIN = "/xsxxxggl/xsgrxxwh_cxXsgrxx.html?gnmkdm=N100801"
}

class TimetableApi(private val ctx: Context) {

    private val prefs = ctx.getSharedPreferences("cookies", Context.MODE_PRIVATE)
    private val jar = PersistCookieJar(prefs)

    private val UA =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/122.0.0.0 Mobile Safari/537.36"

    private val client = OkHttpClient.Builder()
        .cookieJar(jar)
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", UA)
                    .header("Accept-Language", "zh-CN,zh;q=0.9")
                    .build()
            )
        }
        .build()

    var token: String
        get() = prefs.getString("token", "") ?: ""
        private set(v) { prefs.edit().putString("token", v).apply() }

    private var periodsLoaded = false
    private var cachedCsrf = ""

    fun hasSession(): Boolean = token.isNotEmpty()

    fun reset() {
        jar.clear()
        token = ""
        periodsLoaded = false
        cachedCsrf = ""
    }

    // ---------------- 基础请求 ----------------

    private fun exec(req: Request): String =
        client.newCall(req).execute().use { resp -> resp.body?.string() ?: "" }

    private fun get(url: String, headers: Map<String, String> = emptyMap()): String {
        val b = Request.Builder().url(url).get()
        headers.forEach { (k, v) -> b.header(k, v) }
        return exec(b.build())
    }

    private fun post(url: String, body: RequestBody, headers: Map<String, String> = emptyMap()): String {
        val b = Request.Builder().url(url).post(body)
        headers.forEach { (k, v) -> b.header(k, v) }
        return exec(b.build())
    }

    private fun postForm(url: String, params: List<Pair<String, String>>, headers: Map<String, String> = emptyMap()): String {
        val form = FormBody.Builder()
        params.forEach { (k, v) -> form.add(k, v) }
        return post(url, form.build(), headers)
    }

    /** 被踢回登录页（会话过期或压根没登录） */
    private fun isLoginPage(body: String): Boolean =
        body.contains("id=\"csrftoken\"") &&
            (body.contains("name=\"mm\"") || body.contains("name=\"yhm\""))

    // ---------------- 登录 ----------------

    /**
     * 登录。
     * 保留模板的四参数签名顺序，方便复用登录页与静默重登；vpnUser / vpnPass 在肇医没有意义。
     *
     * @param yzm 图形验证码（肇医登录页默认要求，必须先调 captchaBitmap 取图）
     * @param clearSession true 表示丢弃旧 Cookie 重新开始；带验证码重试时要传 false，
     *                     否则会把验证码所在的会话一起清掉，验证码立刻失效。
     */
    suspend fun login(
        vpnUser: String,
        vpnPass: String,
        user: String,
        pass: String,
        yzm: String = "",
        clearSession: Boolean = true,
        onStep: (String) -> Unit = {}
    ) = withContext(Dispatchers.IO) {
        if (clearSession) reset() else token = ""
        if (user.isBlank() || pass.isBlank()) throw LoginFailedException("请填写学号和密码")

        onStep("正在打开教务系统…")
        var needCaptcha = false
        val csrf: String
        if (!clearSession && cachedCsrf.isNotBlank()) {
            // 验证码是先取好的，复用同一个 csrftoken，避免再拉一次登录页把会话扰动
            csrf = cachedCsrf
        } else {
            val page = get(Endpoints.EDU + Endpoints.LOGIN_PAGE)
            if (page.isBlank()) throw LoginFailedException("教务系统无响应，稍后再试")
            csrf = findCsrf(page)
                ?: throw LoginFailedException("登录页结构变了（没找到 csrftoken），需要更新 App")
            cachedCsrf = csrf
            needCaptcha = page.contains("id=\"yzm\"") &&
                    !page.contains("id=\"yzmDiv\" style=\"display:none")
        }

        if (yzm.isBlank() && needCaptcha) throw CaptchaRequiredException()

        onStep("正在获取加密公钥…")
        val keyRaw = get(Endpoints.EDU + Endpoints.PUBLIC_KEY)
        val key = runCatching { JSONObject(keyRaw) }.getOrNull()
            ?: throw LoginFailedException("没拿到登录公钥，请稍后再试")
        val modulus = key.optString("modulus")
        val exponent = key.optString("exponent")
        if (modulus.isBlank() || exponent.isBlank()) throw LoginFailedException("公钥格式异常")

        onStep("正在加密密码…")
        val encPwd = runCatching { rsaEncryptBase64(pass, modulus, exponent) }.getOrElse {
            throw LoginFailedException("密码加密失败：${it.message}")
        }

        onStep("正在登录…")
        val resp = postForm(
            Endpoints.EDU + Endpoints.LOGIN_PAGE,
            listOf(
                "csrftoken" to csrf,
                "language" to "zh_CN",
                "yhm" to user,
                "mm" to encPwd,
                "yzm" to yzm
            ),
            mapOf(
                "Referer" to (Endpoints.EDU + Endpoints.LOGIN_PAGE),
                "Origin" to Endpoints.EDU,
                "Content-Type" to "application/x-www-form-urlencoded"
            )
        )

        val tip = extractTip(resp)
        when {
            // 学校返回的是「验证码输入错误！」这种文案，统一按验证码问题处理
            tip.contains("验证码") ||
                    resp.contains("验证码输入错误") || resp.contains("验证码错误") ||
                    resp.contains("验证码不正确") || resp.contains("请输入验证码") ||
                    resp.contains("验证码不能为空") ->
                throw CaptchaInvalidException(tip.ifBlank { "验证码不正确" })

            resp.contains("超过最大登录失败次数") || resp.contains("秒后再登") ->
                throw LoginFailedException(tip.ifBlank { "登录失败次数过多，请稍后再试" })

            resp.contains("用户名或密码不正确") || resp.contains("用户名或密码错误") ||
                    resp.contains("账号或密码错误") || resp.contains("密码错误") ||
                    resp.contains("用户不存在") || resp.contains("用户名不存在") ->
                throw LoginFailedException(tip.ifBlank { "学号或密码不正确" })

            isLoginPage(resp) ->
                throw LoginFailedException(tip.ifBlank { "登录没通过，可能账号被限制；请先用浏览器登录确认" })
        }

        // 用校历接口验证会话真的通了（成功页不一定带明显标记）
        val probe = get(Endpoints.EDU + Endpoints.CALENDAR)
        if (probe.isBlank() || isLoginPage(probe)) throw LoginFailedException("登录后会话未建立，请重试")

        prefs.edit().putString("yhm", user).apply()
        token = "ok"
        onStep("登录成功")
    }

    /** 取验证码图片。必须和随后的登录 POST 用同一个会话，所以这里不清 Cookie。 */
    suspend fun captchaBitmap(): Bitmap? = withContext(Dispatchers.IO) {
        try {
            // 先摸一次登录页，拿到 csrftoken，同时确保会话 Cookie 已建立
            val page = get(Endpoints.EDU + Endpoints.LOGIN_PAGE)
            findCsrf(page)?.let { cachedCsrf = it }
            val req = Request.Builder()
                .url(Endpoints.EDU + "/kaptcha?time=" + System.currentTimeMillis())
                .header("Referer", Endpoints.EDU + Endpoints.LOGIN_PAGE)
                .header("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                .build()
            val bytes = client.newCall(req).execute().use { r ->
                if (r.isSuccessful) r.body?.bytes() else null
            } ?: return@withContext null
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    /** 从失败页里抠出学校的原始提示，避免把「密码错」笼统显示成「登录失败」 */
    private fun extractTip(html: String): String {
        val patterns = listOf(
            Regex("id=\"tips\"[^>]*>([\\s\\S]*?)</p>", RegexOption.IGNORE_CASE),
            Regex("id=\"dlktsxx\"[^>]*>([\\s\\S]*?)</div>", RegexOption.IGNORE_CASE)
        )
        for (p in patterns) {
            val raw = p.find(html)?.groupValues?.get(1) ?: continue
            val text = raw.replace(Regex("<[^>]+>"), " ")
                .replace("&nbsp;", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (text.isNotEmpty()) return text
        }
        return ""
    }

    private fun findCsrf(html: String): String? {
        val patterns = listOf(
            Regex("id=\"csrftoken\"[^>]*value=\"([^\"]+)\""),
            Regex("name=\"csrftoken\"[^>]*value=\"([^\"]+)\""),
            Regex("value=\"([^\"]+)\"[^>]*id=\"csrftoken\"")
        )
        for (p in patterns) {
            val v = p.find(html)?.groupValues?.get(1)
            if (!v.isNullOrBlank()) return v
        }
        return null
    }

    private fun rsaEncryptBase64(plain: String, modulusB64: String, exponentB64: String): String {
        val mod = BigInteger(1, Base64.decode(modulusB64, Base64.DEFAULT))
        val exp = BigInteger(1, Base64.decode(exponentB64, Base64.DEFAULT))
        val key = KeyFactory.getInstance("RSA")
            .generatePublic(RSAPublicKeySpec(mod, exp))
        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return Base64.encodeToString(
            cipher.doFinal(plain.toByteArray(Charsets.UTF_8)),
            Base64.NO_WRAP
        )
    }

    // ---------------- 元信息（校历） ----------------

    suspend fun fetchMeta(): Meta = withContext(Dispatchers.IO) {
        val html = get(Endpoints.EDU + Endpoints.CALENDAR)
        if (isLoginPage(html)) throw SessionExpiredException()

        val text = html.replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("\u00a0", " ")
            .replace(Regex("\\s+"), " ")

        val m = CALENDAR_RE.find(text)
            ?: throw LoginFailedException("没读到校历（学校可能改版了），请截图反馈")

        val y1 = m.groupValues[1].toInt()
        val y2 = m.groupValues[2].toInt()
        val term = termNumber(m.groupValues[3])
        val start = m.groupValues[4]
        val end = m.groupValues[5]

        val xqm = when (term) {
            1 -> "3"
            2 -> "12"
            else -> "16"
        }

        val startMonday = mondayOf(start)
        val maxWeek = (daysBetween(startMonday, mondayOf(end)) / 7 + 1).coerceIn(1, 30)
        val nowWeek = (daysBetween(startMonday, today()) / 7 + 1).coerceIn(1, maxWeek)

        val name = "${y1}-${y2}学年${cnTerm(term)}"

        // 顺手把节次作息拉下来，供课表映射时间
        ensurePeriods("$y1", xqm)

        val meta = CalendarPrefs.applyVerifiedStart(
            Meta(
                semesterId = "$y1-$y2-$term",
                semesterName = name,
                nowWeek = nowWeek,
                maxWeek = maxWeek,
                jcmsId = "",
                startMonday = startMonday
            )
        )

        Cache.putMeta(
            ctx,
            JSONObject()
                .put("semesterId", meta.semesterId)
                .put("semesterName", meta.semesterName)
                .put("nowWeek", meta.nowWeek)
                .put("maxWeek", meta.maxWeek)
                .put("jcmsId", meta.jcmsId)
                .put("startMonday", meta.startMonday)
                .toString()
        )
        CalendarPrefs.apply(ctx, meta)
    }

    fun cachedMeta(): Meta? {
        restorePeriods()
        val raw = Cache.getMeta(ctx) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val meta = Meta(
                semesterId = o.optString("semesterId"),
                semesterName = o.optString("semesterName"),
                nowWeek = o.optInt("nowWeek", 1),
                maxWeek = o.optInt("maxWeek", 20),
                jcmsId = o.optString("jcmsId"),
                startMonday = o.optString("startMonday")
            )
            CalendarPrefs.apply(ctx, CalendarPrefs.applyVerifiedStart(meta))
        }.getOrNull()
    }

    // ---------------- 节次作息 ----------------

    /** 校历/节次设置改过后，强制重新读取一次覆盖层。 */
    fun reloadPeriods() {
        periodsLoaded = false
        restorePeriods()
    }

    /** 冷启动时先用上次缓存的作息，避免界面上先按 8 节算一遍高度 */
    private fun restorePeriods() {
        if (periodsLoaded) return
        CalendarPrefs.periods(ctx)?.let {
            TimetableSpec.setPeriods(it)
            periodsLoaded = true
            return
        }
        val raw = Cache.getPeriods(ctx) ?: return
        runCatching {
            val arr = JSONArray(raw)
            val list = ArrayList<Period>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val start = o.optString("qssj").trim().take(5)
                val end = o.optString("jssj").trim().take(5)
                val num = o.optString("jcmc").toIntOrNull() ?: (i + 1)
                if (start.isNotEmpty() && end.isNotEmpty()) list.add(Period(num, start, end))
            }
            if (list.size >= 4) {
                TimetableSpec.setPeriods(list.sortedBy { it.index })
                periodsLoaded = true
            }
        }
    }

    private fun ensurePeriods(xnm: String, xqm: String) {
        if (periodsLoaded && TimetableSpec.periods.isNotEmpty()) return
        CalendarPrefs.periods(ctx)?.let {
            TimetableSpec.setPeriods(it)
            periodsLoaded = true
            return
        }
        try {
            val raw = postForm(
                Endpoints.EDU + Endpoints.PERIODS,
                listOf(
                    "xnm" to xnm,
                    "xqm" to xqm,
                    "kzlx" to "ck",
                    "xsdm" to "",
                    "kclbdm" to "",
                    "kclxdm" to ""
                )
            )
            val arr = when {
                raw.trimStart().startsWith("[") -> JSONArray(raw)
                raw.trimStart().startsWith("{") ->
                    JSONObject(raw).optJSONArray("jcList")
                        ?: JSONObject(raw).optJSONArray("data")
                else -> null
            }
            if (arr == null || arr.length() < 4) return

            val list = ArrayList<Period>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val start = o.optString("qssj").trim().take(5)
                val end = o.optString("jssj").trim().take(5)
                if (start.isEmpty() || end.isEmpty()) continue
                val num = o.optString("jcdm").ifBlank { o.optString("jcmc") }
                    .let { Regex("\\d+").find(it)?.value?.toIntOrNull() ?: (i + 1) }
                list.add(Period(num, start, end))
            }
            if (list.size >= 4) {
                val sorted = list.sortedBy { it.index }
                TimetableSpec.setPeriods(sorted)
                periodsLoaded = true
                val save = JSONArray()
                sorted.forEach {
                    save.put(
                        JSONObject()
                            .put("jcmc", it.index.toString())
                            .put("qssj", it.start)
                            .put("jssj", it.end)
                    )
                }
                Cache.putPeriods(ctx, save.toString())
            }
        } catch (_: Exception) {
            // 拿不到就用内置默认作息，不阻塞课表
        }
    }

    // ---------------- 某一周的课表 ----------------

    suspend fun fetchWeek(meta: Meta, week: Int): TimetableData = withContext(Dispatchers.IO) {
        val raw = fetchRaw(meta)
        Cache.putWeek(ctx, meta.semesterId, week, raw)
        Cache.putSemesterRaw(ctx, meta.semesterId, raw)
        parseWeek(raw, meta, week)
    }

    /** 只发一次请求拿整学期原始课表，供导入日历时按周拆开用 */
    private fun fetchRaw(meta: Meta): String {
        val parts = meta.semesterId.split("-")
        val xnm = parts.getOrNull(0).orEmpty()
        val term = parts.getOrNull(2)?.toIntOrNull() ?: 1
        val xqm = when (term) {
            1 -> "3"
            2 -> "12"
            else -> "16"
        }

        ensurePeriods(xnm, xqm)

        val raw = postForm(
            Endpoints.EDU + Endpoints.TIMETABLE,
            listOf(
                "xnm" to xnm,
                "xqm" to xqm,
                "kzlx" to "ck",
                "xsdm" to "",
                "kclbdm" to "",
                "kclxdm" to ""
            )
        )

        if (isLoginPage(raw)) throw SessionExpiredException()
        if (!raw.trimStart().startsWith("{")) {
            throw LoginFailedException("课表接口返回异常（可能会话过期或学校改版）")
        }
        return raw
    }

    /**
     * 取某段日期内的所有具体上课日程。
     * 只请求一次整学期课表，然后按周把 zcd 过滤后的课程展开成一条条带日期的事件。
     */
    suspend fun fetchOccurrences(meta: Meta, fromDate: String, toDate: String): List<Occurrence> =
        withContext(Dispatchers.IO) {
            if (meta.startMonday.isBlank()) throw LoginFailedException("缺少学期起始日期，请先刷新课表")

            val startMonday = meta.startMonday
            val fromWeek = ((daysBetween(startMonday, fromDate) / 7) + 1).coerceIn(1, meta.maxWeek)
            val toWeek = ((daysBetween(startMonday, toDate) / 7) + 1).coerceIn(1, meta.maxWeek)

            val raw = fetchRaw(meta)
            val out = ArrayList<Occurrence>()

            for (w in fromWeek..toWeek) {
                val data = parseWeek(raw, meta, w)
                for (c in data.items) {
                    val date = shift(startMonday, (w - 1) * 7 + (c.day - 1))
                    if (date < fromDate || date > toDate) continue
                    val s = dateTimeMillis(date, c.startTime) ?: continue
                    val e = dateTimeMillis(date, c.endTime) ?: continue
                    out.add(
                        Occurrence(
                            date = date,
                            week = w,
                            course = c,
                            startMillis = s,
                            endMillis = if (e > s) e else s + 45 * 60 * 1000L
                        )
                    )
                }
            }
            out.sortedWith(compareBy({ it.startMillis }, { it.course.name }))
        }

    private fun dateTimeMillis(date: String, time: String): Long? = runCatching {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).parse("$date $time")?.time
    }.getOrNull()

    fun cachedWeek(meta: Meta, week: Int): TimetableData? {
        val raw = Cache.getWeek(ctx, meta.semesterId, week)
        if (raw != null) {
            runCatching { parseWeek(raw, meta, week) }.getOrNull()?.let { return it }
        }
        // 没缓存过教务原始数据时，本地手动课仍然要能离线显示
        val local = LocalEdits.apply(ctx, emptyList(), meta.semesterId, week)
        if (local.isEmpty()) return null
        val monday = shift(meta.startMonday, (week - 1) * 7)
        return TimetableData(week, meta.semesterName, (0 until 7).map { shift(monday, it) }, local)
    }

    private fun parseWeek(raw: String, meta: Meta, week: Int): TimetableData {
        val root = JSONObject(raw)
        if (root.optString("code") == "401") throw SessionExpiredException()
        val arr = root.optJSONArray("kbList") ?: throw LoginFailedException("课表数据格式异常")

        val items = ArrayList<CourseItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("kcmc").trim()
            if (name.isEmpty()) continue

            val day = o.optString("xqj").toIntOrNull() ?: 0
            if (day !in 1..7) continue

            // 有的部署只给 jcs（如 "1,2"），有的给 jc（如 "1-2节"），两个都兼容
            val jcText = o.optString("jc").ifBlank { o.optString("jcs") }
            val (from, to) = spanOf(jcText)
            val weeks = parseWeeks(o.optString("zcd"))

            // 正方返回的是整学期课表，每门课靠 zcd 标注上课周次，
            // 必须按当前周过滤，否则会把一学期的课全画在同一周里。
            // zcd 缺失（如实践课）时无法判断，按每周都有处理。
            if (weeks.isNotEmpty() && !weeks.contains(week)) continue

            items.add(
                CourseItem(
                    name = name,
                    teacher = o.optString("xm").trim().ifEmpty { "—" },
                    location = o.optString("cdmc").trim().ifEmpty { "—" },
                    day = day,
                    block = TimetableSpec.labelFor(from, to),
                    startTime = TimetableSpec.periods[from - 1].start,
                    endTime = TimetableSpec.periods[to - 1].end,
                    weeks = weeks
                )
            )
        }

        val monday = shift(meta.startMonday, (week - 1) * 7)
        val dates = (0 until 7).map { shift(monday, it) }
        val merged = LocalEdits.apply(ctx, items, meta.semesterId, week)

        return TimetableData(week, meta.semesterName, dates, merged)
    }

    private fun spanOf(jc: String): Pair<Int, Int> {
        val nums = Regex("\\d+").findAll(jc).mapNotNull { it.value.toIntOrNull() }.toList()
        val count = TimetableSpec.periods.size
        if (nums.isEmpty()) return 1 to 1
        val from = nums.first().coerceIn(1, count)
        val to = (nums.getOrNull(1) ?: nums.last()).coerceIn(from, count)
        return from to to
    }

    /** "1-16周" / "1-16周(单)" / "1,3,5-9周" / "1-8周,10-16周" / "1~16周" */
    private fun parseWeeks(zcd: String): Set<Int> {
        val out = HashSet<Int>()
        val single = zcd.contains("单")
        val double = zcd.contains("双")
        Regex("(\\d+)\\s*(?:[-~～—－至]\\s*(\\d+))?").findAll(zcd).forEach { m ->
            val a = m.groupValues[1].toIntOrNull() ?: return@forEach
            val b = m.groupValues[2].toIntOrNull() ?: a
            for (w in a..b) {
                if (single && w % 2 == 0) continue
                if (double && w % 2 == 1) continue
                out.add(w)
            }
        }
        return out
    }

    // ---------------- 个人信息 ----------------

    suspend fun fetchProfile(): Profile = withContext(Dispatchers.IO) {
        val fallbackId = prefs.getString("yhm", "") ?: ""
        val urls = listOf(
            Endpoints.PROFILE_QUERY,
            Endpoints.PROFILE,
            Endpoints.PROFILE_PLAIN
        )
        var best: Profile? = null
        for (url in urls) {
            try {
                val raw = get(
                    Endpoints.EDU + url,
                    mapOf("Referer" to Endpoints.EDU + "/xtgl/index_initMenu.html")
                )
                if (raw.isBlank() || isLoginPage(raw)) continue
                val p = ProfileParser.parse(raw, fallbackId)
                if (best == null || profileScore(p) > profileScore(best!!)) best = p
                // 两个关键字段都拿到就不必再试备用地址
                if (p.name != "同学" && p.className != "—") break
            } catch (_: Exception) {
                // 换下一个地址继续试
            }
        }
        best ?: Profile("同学", fallbackId, "—", "—", "—", "—")
    }

    private fun profileScore(p: Profile): Int {
        var n = 0
        if (p.name != "同学" && p.name.isNotBlank()) n++
        if (p.className != "—") n++
        if (p.major != "—") n++
        if (p.academy != "—") n++
        if (p.grade != "—") n++
        return n
    }

    private fun parseProfile(raw: String, fallbackId: String): Profile {
        if (raw.trimStart().startsWith("{")) {
            val o = JSONObject(raw).optJSONObject("xsxx") ?: JSONObject(raw)
            return Profile(
                name = pick(o, "XM", "xm", "Xm").ifEmpty { "同学" },
                studentId = pick(o, "XH", "xh", "Xh").ifEmpty { fallbackId },
                className = pick(o, "BJMC", "bjmc", "bjMc", "bj", "BJMC_EX").ifEmpty { "—" },
                major = pick(o, "ZYMC", "zymc", "zyMc", "zy").ifEmpty { "—" },
                academy = pick(o, "YXMC", "yxmc", "yxMc", "yx").ifEmpty { "—" },
                grade = normalizeGrade(pick(o, "NJ", "nj", "Nj"))
            )
        }

        val fields = htmlProfileFields(raw)

        fun field(vararg labels: String): String {
            for (label in labels) {
                val direct = fields[label]
                if (!direct.isNullOrBlank()) return direct
                val hit = fields.entries.firstOrNull { it.key == label }?.value
                if (!hit.isNullOrBlank()) return hit
            }
            return ""
        }

        return Profile(
            name = field("姓名", "学生姓名").ifEmpty {
                htmlField(raw, listOf("xm", "XM")).ifEmpty { "同学" }
            },
            studentId = field("学号", "考生号").ifEmpty {
                htmlField(raw, listOf("xh", "XH")).ifEmpty { fallbackId }
            },
            className = field("班级", "班级名称", "行政班", "行政班级", "所在班级").ifEmpty {
                htmlField(raw, listOf("bjmc", "BJMC")).ifEmpty { "—" }
            },
            major = field("专业", "专业名称", "所学专业").ifEmpty {
                htmlField(raw, listOf("zymc", "ZYMC")).ifEmpty { "—" }
            },
            academy = field("学院", "院系", "学院名称", "所在学院", "系部", "系（部）").ifEmpty {
                htmlField(raw, listOf("yxmc", "YXMC")).ifEmpty { "—" }
            },
            grade = normalizeGrade(
                field("年级", "所在年级").ifEmpty {
                    htmlField(raw, listOf("nj", "NJ"))
                }
            )
        )
    }

    /** 2025 / 2025级 / 2025 级 → 都统一成 2025 */
    private fun normalizeGrade(v: String): String {
        var s = v.trim()
        s = s.removeSuffix("级").trim()
        s = s.removeSuffix("年级").trim()
        return s.ifEmpty { "—" }
    }

    private val labelRe = Regex("<label[^>]*>(.*?)</label>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val staticRe = Regex(
        "<(?:p|span|div)[^>]*class=\"[^\"]*form-control-static[^\"]*\"[^>]*>(.*?)</(?:p|span|div)>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val inputRe = Regex("<input[^>]*>", RegexOption.IGNORE_CASE)
    private val rowRe = Regex("<tr[^>]*>(.*?)</tr>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val cellRe = Regex("<t[hd][^>]*>(.*?)</t[hd]>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

    /**
     * 正方 V9 的个人信息页是 Bootstrap 表单：
     * <label>班级</label> ... <p class="form-control-static">2025护理1班</p>
     * 也兼容老式的两列表格。
     */
    private fun htmlProfileFields(html: String): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        val labels = labelRe.findAll(html).toList()
        val statics = staticRe.findAll(html).toList()

        for ((i, label) in labels.withIndex()) {
            val key = cleanHtml(label.groupValues[1])
            if (key.isEmpty()) continue
            val start = label.range.last + 1
            val end = labels.getOrNull(i + 1)?.range?.first ?: html.length
            if (start >= end) continue
            val segment = html.substring(start, end)

            val static = statics.firstOrNull { it.range.first in start until end }
            val value = when {
                static != null -> cleanHtml(static.groupValues[1])
                else -> {
                    val inputs = inputRe.findAll(segment).toList()
                    val v = inputs.firstOrNull {
                        Regex("value\\s*=\\s*([\"'])(.*?)\\1", RegexOption.IGNORE_CASE)
                            .find(it.value)?.groupValues?.get(2)?.trim().orEmpty().isNotEmpty()
                    }?.let {
                        Regex("value\\s*=\\s*([\"'])(.*?)\\1", RegexOption.IGNORE_CASE)
                            .find(it.value)?.groupValues?.get(2)
                    } ?: ""
                    cleanHtml(v)
                }
            }
            if (value.isNotEmpty()) out[key] = value
        }

        // 老式表格：<tr><td>班级</td><td>2025护理1班</td></tr>
        for (row in rowRe.findAll(html)) {
            val cells = cellRe.findAll(row.groupValues[1]).toList()
            var i = 0
            while (i + 1 < cells.size) {
                val key = cleanHtml(cells[i].groupValues[1])
                val value = cleanHtml(cells[i + 1].groupValues[1])
                if (key.isNotEmpty() && value.isNotEmpty()) out.putIfAbsent(key, value)
                i += 2
            }
        }

        return out
    }

    private fun cleanHtml(s: String): String {
        var t = s.replace(Regex("<[^>]+>"), " ")
        t = t.replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
        t = t.replace("\u00A0", " ")
        t = t.replace(Regex("\\s+"), " ").trim()
        t = t.trimEnd('：', ':', '*').trim()
        return t
    }

    private fun pick(o: JSONObject, vararg keys: String): String {
        keys.forEach { k ->
            val v = o.optString(k).trim()
            if (v.isNotEmpty()) return v
        }
        return ""
    }

    private fun htmlField(html: String, ids: List<String>): String {
        for (id in ids) {
            val tag = Regex("<input[^>]*id=\"$id\"[^>]*>", RegexOption.IGNORE_CASE).find(html)?.value
            if (tag != null) {
                val v = Regex("value=\"([^\"]*)\"", RegexOption.IGNORE_CASE)
                    .find(tag)?.groupValues?.get(1)
                if (!v.isNullOrBlank()) return v
            }
            val span = Regex("<span[^>]*id=\"$id\"[^>]*>([^<]*)</span>", RegexOption.IGNORE_CASE)
                .find(html)?.groupValues?.get(1)
            if (!span.isNullOrBlank()) return span.trim()
        }
        return ""
    }

    // ---------------- 工具 ----------------

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(java.util.Date())

    private fun mondayOf(date: String): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val d = fmt.parse(date) ?: return date
        val c = Calendar.getInstance()
        c.time = d
        while (c.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            c.add(Calendar.DAY_OF_MONTH, -1)
        }
        return fmt.format(c.time)
    }

    private fun daysBetween(a: String, b: String): Int {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val t1 = fmt.parse(a)?.time ?: return 0
        val t2 = fmt.parse(b)?.time ?: return 0
        return Math.floorDiv(t2 - t1, 86400000L).toInt()
    }
}

/** 日期工具 */
object Dates {
    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

    fun shift(date: String, days: Int): String = runCatching {
        val d = fmt.parse(date)!!
        val c = Calendar.getInstance()
        c.time = d
        c.add(Calendar.DAY_OF_MONTH, days)
        fmt.format(c.time)
    }.getOrDefault(date)

    /** 2026-11-30 -> 11/30 */
    fun short(date: String): String = runCatching {
        val parts = date.split("-")
        "${parts[1].toInt()}/${parts[2].toInt()}"
    }.getOrDefault(date)
}

private val CALENDAR_RE = Regex(
    "(\\d{4})\\s*-\\s*(\\d{4})\\s*学年\\s*第?\\s*([123一二三])\\s*学期\\s*[\\(（]\\s*" +
            "(\\d{4}-\\d{2}-\\d{2})\\s*(?:至|~|～|—|－|-{1,2})\\s*(\\d{4}-\\d{2}-\\d{2})"
)

private fun termNumber(s: String): Int = when (s) {
    "1", "一" -> 1
    "2", "二" -> 2
    else -> 3
}

private fun cnTerm(term: Int): String = when (term) {
    1 -> "第一学期"
    2 -> "第二学期"
    else -> "第三学期"
}

private fun shift(date: String, days: Int): String = Dates.shift(date, days)
