# 肇医课表 · ZQMC Kebiao

<p align="center">
  <strong>肇庆医学院 · 课表 App</strong><br/>
  登录一次，整学期课表存进手机；下节课在哪、还有多久上课，抬眼就知道。
</p>

<p align="center">
  <a href="https://github.com/chicken003/zqmc-kebiao/releases/latest"><img src="https://img.shields.io/badge/%E6%9C%80%E6%96%B0%E7%89%88%E6%9C%AC-v3.0.1-6C5CE7" alt="最新版本" /></a>
  <a href="https://github.com/chicken003/zqmc-kebiao/actions/workflows/android.yml"><img src="https://github.com/chicken003/zqmc-kebiao/actions/workflows/android.yml/badge.svg" alt="Android CI" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT License" /></a>
</p>

> **非官方项目**：自制的小工具，和肇庆医学院官方无关。只查询登录账号下、学校开放给账号的数据。

<p align="center">
  <img src="1796613304447.png" width="250" alt="近三日：下一节课与今日课程" />
  <img src="1796612971760.png" width="250" alt="本周课表" />
  <img src="Screenshot_2026-12-07-10-22-44-684_com.zqmc.kebiao-edit.png" width="250" alt="登录页" />
</p>

<p align="center"><em>近三日 &nbsp;·&nbsp; 本周 &nbsp;·&nbsp; 登录　|　真机截图（小米 / HyperOS，浅色主题）</em></p>

<br/>

<p align="center">
  <a href="https://github.com/chicken003/zqmc-kebiao/raw/main/zqmc-kebiao-3.0.1.apk">
    <img src="https://img.shields.io/badge/%E4%B8%8B%E8%BD%BD-%E8%82%87%E5%8C%BB%E8%AF%BE%E8%A1%A8%203.0.1-6C5CE7?style=for-the-badge&logo=android&logoColor=white" height="54" alt="下载肇医课表 3.0.1" />
  </a>
</p>

<h2 align="center">
  <a href="https://github.com/chicken003/zqmc-kebiao/raw/main/zqmc-kebiao-3.0.1.apk">⬇ 点这里下载 肇医课表 3.0.1（安卓 APK · 约 1 MB）</a>
</h2>

<p align="center"><sub>安卓 7.0 以上　·　不用注册，不用翻墙，不收集你的课表</sub></p>

<p align="center"><sub>GitHub 下载不动？用<a href="https://cdn.jsdelivr.net/gh/chicken003/zqmc-kebiao@main/zqmc-kebiao-3.0.1.apk">国内加速链接</a>（同一个安装包，走 CDN）</sub></p>

---

## 三步装到手机上

1. **下载**：点上面那个紫色的「下载」按钮，或者那行大字的链接，浏览器会直接开始下载 `zqmc-kebiao-3.0.1.apk`。要是点了没反应、或者提示下载失败，就换用上面那行「国内加速链接」，同一个包。
2. **安装**：在手机的文件管理里找到这个 apk，点它安装。如果系统提示「未知来源应用」，允许这一次即可。
3. **登录**：打开 App，输入**自己的学号、教务系统密码、图片验证码**，等课表同步完成。以后打开就直接是课表。

> ⚠️ **装过旧版本的同学注意**：3.0.0 换了正式签名，**必须先卸载旧版再装新的**，否则会提示「签名不一致」。这一步只要做一次，以后所有版本都能直接覆盖升级。
>
> 卸载会连手机里存的课表、备注、提醒一起清掉。有要紧备注的话，先在旧版里抄下来。

---

## 这个 App 到底能帮你干嘛

| 平时遇到的麻烦 | 它怎么解决 |
|---|---|
| 查课要开网页、输账号、输验证码，还要等半天 | 登录一次，整学期课表存进手机；以后打开就有，**断网也能看** |
| 不知道下节课在哪间教室、剩几分钟上课 | 「近三日」最上面就是下一节课卡片，带教室、老师、**按秒走的倒计时** |
| 想一眼看完这一周 | 「本周」是一张周表，周一至周日，同一门课同一个颜色，左右翻周 |
| 懒得开 App | 桌面小组件三种尺寸，抬眼看桌面就知道下节课 |
| 老是忘记带实训服、交实验报告 | 每门课能写一句私人备注，也能单独开课前提醒（默认提前 10 分钟） |
| 想把课表放进手机日历 | 「我的 → 导入系统日历」，按日期范围一键写进系统日历 |
| 临时调课、换教室、补一门课 | 课程详情里改，只影响自己手机上的显示，重新同步也不会被冲掉 |

### 三个页面分别是什么

| 页面 | 里面有什么 |
|---|---|
| **近三日** | 下一节课卡片 + 今日已完成进度 + 明天摘要 + 今天 / 明天 / 后天切换（默认停在第一个还有课的日子） |
| **本周** | 周一到周日的课表格子，可翻周、点开看详情、右上角「＋」手动加课 |
| **我的** | 姓名学号班级等资料；外观主题、桌面小组件、导入日历、清缓存、清账号密码、关于、退出登录 |

---

## 常见问题（先看这里）

### 点了下载没反应，或者提示下载失败？

大概率不是你手机的事。GitHub 的文件下载服务器（raw.githubusercontent.com）在国内有些地方连不上——网页能打开，一点下载就没动静或者报错。

换个通道就好：点上面那行「国内加速链接」，那是同一个安装包（大小和校验值都一样），走 jsDelivr 的 CDN：

`https://cdn.jsdelivr.net/gh/chicken003/zqmc-kebiao@main/zqmc-kebiao-3.0.1.apk`

还有一种最常见：在微信或 QQ 里点开链接，内置浏览器会把 apk 拦下来。点右上角「…」→「在浏览器打开」，再下载就正常了。iPhone 打不开是因为这是安卓包，苹果装不了。

### 登录失败，一直说密码不对怎么办？

先确认同一个账号能在学校官网网页登录。连续失败几次可能被学校系统临时锁住，等提示的时间过去再试，别反复点。官网能登、App 不能登，可以带脱敏截图提个 Issue。

### 为什么一打开就要输验证码？

验证码是学校教务系统自己要求的，绑定当前这次登录。App 只是把学校返回的验证码显示出来，在同一个会话里提交，不绕过、也不自动破解。

### 断网了还能看课表吗？

能，只要成功同步过一次。从没同步过、手动清了缓存、或者卸载重装过，那就要连网重新登一次。

### 课表显示的周次不对？

先看「本周」顶部写的学年学期和周次，再和学校官方课表对一下。2026–2027 第一学期已经按核实的上课日期（2026-09-07 第 1 周）自动纠正了注册周偏差。其他学期如果整学期错一周，点顶部「第 X 周」标题，把第 1 周周一改成实际开学的那个周一，整学期课表、日历和提醒会一起重排。

### 提醒没响？

按顺序检查：系统通知权限 → 精确闹钟权限 → 电池优化 / 后台运行 / 自启动。国产系统对后台闹钟限制比较严，App 绕不过去，也不敢保证每台机器都准点。

### 桌面小组件不刷新，或者只看到一个 2×2？

1.9.9 之后在 MIUI / HyperOS 的小组件列表里应该有三个条目：2×2、4×2、4×4。如果只有一条 2×2，是桌面缓存了安装前的信息——把桌面上旧组件删掉，重新装一遍 App，然后重启桌面或手机，再看列表。

### 导入系统日历会把我原来的日程删掉吗？

不会。删除只针对本 App 写过、并且能通过事件 ID 或专用标记认出来的日程。旧版本导入的、备注被手动改过的可能认不出来，删除前会弹确认框，看清楚再点。

### 「我的」里面班级、专业显示「—」？

1.9.1 起换了个人信息解析方式并加了备用接口。如果还是个別字段空着，点页面上的提示重新抓一次；一直不行就带上**脱敏截图和版本号**提 Issue，别发完整个人资料。

### 支持其他学校吗？

目前只适配肇庆医学院的正方教务 V9。别的学校哪怕也用正方，域名、登录字段、页面结构、课表格式都可能不一样，只改地址不一定能跑。

### 我的账号密码会被传到别的地方吗？

不会。App 只和你学校的教务地址通信，没有自建服务器。勾了「记住账号密码」的话，凭据用安卓 Keystore 加密存在应用私有目录；提交给学校时按正方要求再做一次 RSA 加密。

---

## 项目简介

在手机上查课表这件事，本来挺麻烦：每次都要打开教务网页、输学号密码、认一遍歪歪扭扭的验证码，页面又是给电脑做的宽表格，宿舍网一卡就白等。

肇医课表把这件麻烦砍到最少：

- **登录一次就够**：学号 + 教务密码 + 验证码，跟在学校官网登录一样
- **课表存进手机**：校历、节次、整学期课程一次性拉下来，存在本地
- **之后打开就看**：近三日、本周、任意一周，不用再联网，也不用再输密码
- **顺手就能用**：桌面小组件、课前提醒、一键导入手机日历

不会把你的课表传到任何第三方服务器，也没有广告。就是一个同学自己写、给同学用的工具，用不用得上自己判断。

界面基于开源模板 [`Yurizz/school-timetable-bootstrap`](https://github.com/Yurizz/school-timetable-bootstrap) 改造，保留三页结构和周表样式；登录、数据解析、本地缓存、小组件、日历、提醒这些，按肇庆医学院的正方教务 V9 重新实现。

### 项目信息

| 项目 | 内容 |
|---|---|
| 项目名称 | 肇医课表（ZQMC Kebiao） |
| 适用学校 | 肇庆医学院 |
| 教务系统 | 正方教务 V9 |
| 当前版本 | **v3.0.1**（versionCode 25） |
| 安装包大小 | 约 970 KB（992,689 字节） |
| 开发语言 | Kotlin |
| 最低系统 | Android 7.0（API 24） |
| 目标系统 | Android 14（API 34） |
| 签名 | 项目自有证书 `CN=ZQMC Kebiao`（有效期至 2054 年） |
| 开源协议 | [MIT](LICENSE)，保留原模板版权声明 |
| 项目状态 | 个人维护；单元测试、lint 和 CI 构建已通过 |

---

## 功能细节

### 桌面小组件（三种，独立条目）

在 MIUI / HyperOS 的小组件列表里是三条独立条目，不用长按拖拽凑尺寸，直接挑一个添加：

| 条目 | 尺寸 | 内容 |
|---|---|---|
| 下一节课与今日课程 | 2×2 | 下一节课名 + 今天 3 节，只写「第X节 课程名」 |
| 今日课程一览 | 4×2 | 左边下一节课（节次、起止时间、相对日），右边当天 4 节课 |
| 整日课表与下一节课 | 4×4 | 顶部「今日/明日 + 第几周 + 共几节」，下面 8 行：节次 / 课程名 / 教室 |

三种尺寸共用同一套视觉：同一张卡片底色、同一组文字颜色、同一套字号阶梯。今天课上完或者今天没课时，自动改成显示**下一个有课日**的课程，标题相应变成「明日课程 / 后天课程 / 日期 · 周X」。数据全部来自本地缓存，小组件不访问学校接口。

### 系统日历

按选定的日期范围，把课程展开成具体日程写进系统日历；写入时记下事件 ID，删除时优先按 ID 精确删除，只动本 App 写的那批。

### 本周课表

Canvas 自绘的课程网格，同一门课在不同周次保持同一个颜色。周次从第 1 周周一开始推算，每门课按正方返回的 `zcd` 字段过滤；也可以点顶部周次标题手动改第 1 周周一。

### 提醒、备注与主题

每门课行尾的铃铛单独开提醒，默认提前 10 分钟；每门课可写一句私人备注，按学号、学期和课程名隔离，换账号或换学期不会串。支持跟随系统、浅色、深色三种主题。

### 界面动效

2.0 起把「切换」这件事做顺了：翻页时新页顺着方向轻推入位、旧页反向淡出；列表按 26ms 间隔依次浮入；底栏高光用弹簧收尾。只动位置和透明度，不动字号、不重排布局，也不做循环动画；系统里关掉「动画时长缩放」后会退化成瞬时切换。动效集中在 `Motion.kt` 一个文件，调手感只改这一处。

### 「我的」保持简单

只保留 7 个入口：外观主题、桌面小组件、导入系统日历、清除本地课表缓存、清除保存的账号密码、关于肇医课表、退出登录。不堆备份、分享码、调试日志这类高级入口。

---

## 使用教程

### 第一次登录

1. 确认手机能访问学校教务系统。
2. 输入学号和教务密码。
3. 按图片填验证码；看不清就点图片换一张。
4. 想以后自动登录，再勾「记住账号密码」。
5. 等校历、节次和课表加载完。

### 查看其他周

在底部进「本周」，用顶部周次切换。某门课出不出来由校历周次和 `zcd` 共同决定；如果整周都空，先核对顶部学期和周次对不对。

### 添加桌面小组件

1. 回到手机桌面，长按空白处。
2. 进「小部件 / 桌面小组件」。
3. 点开「肇医课表」，里面三条：`下一节课与今日课程 2×2`、`今日课程一览 4×2`、`整日课表与下一节课 4×4`，挑一个拖到桌面。
4. 小米 / 红米如果只有一条 2×2，先删掉桌面上的旧组件，再重装、重启桌面，列表就会变成三条。

### 导入系统日历

进「我的 → 导入系统日历」，先检查学期、周次和日期范围，确认后再导入。删除也用 App 里的删除入口，不建议手动改已导入日程的备注标记。

### 离线查看

同步成功后整学期原始课表存在本机。退出登录不会删本地课表，只有点「清除本地课表缓存」或者卸载 App 才会清掉。

---

## 给开发者

### 技术栈

| 类别 | 选型 |
|---|---|
| 语言 | Kotlin 1.9.24 |
| 构建 | Gradle 8.7 + AGP 8.5.2 |
| 最低 / 目标版本 | API 24 / API 34 |
| 网络 | OkHttp 4.12，自定义 CookieJar 持久化 |
| 异步 | Kotlin Coroutines + Lifecycle |
| UI | 原生 View + Canvas 自绘，无第三方 UI 框架 |
| 数据解析 | `org.json` + 针对正方页面的解析器 |
| 本地数据 | SharedPreferences / 应用私有目录 |
| 密码存储 | Android Keystore + AES/GCM |
| 日程与提醒 | CalendarContract / AlarmManager / Notification |
| 桌面组件 | AppWidget + RemoteViews |
| 测试 | JUnit 4，解析与日期逻辑单元测试 |
| 签名与分发 | 项目自有 Release 证书 `CN=ZQMC Kebiao`；`keystore.properties` 与 `.jks` 不入库 |
| 持续集成 | GitHub Actions：单元测试 / lint / Debug 与 Release 构建，可选注入签名 Secrets |
| 打包 | Debug 可直接运行；Release 开启 R8 代码压缩、资源压缩与 `lintVitalRelease` |

### 登录与数据流程

```text
学号 / 密码 / 验证码
        │
        ▼
正方登录页：csrftoken + JSESSIONID
        │
        ▼
RSA 公钥加密密码，提交登录表单
        │
        ├── 校历：学年、学期、起止日期
        ├── 节次：每节课起止时间
        ├── 课表：整学期课程与 zcd 周次
        └── 个人信息：姓名、学号、班级、专业、学院、年级
        │
        ▼
本地缓存 → 近三日 / 本周 / 小组件 / 日历 / 提醒
```

主要接口：

```text
GET  /xtgl/login_slogin.html
GET  /xtgl/login_getPublicKey.html
GET  /kaptcha
POST /xtgl/login_slogin.html
GET  /xtgl/index_cxAreaFive.html
POST /kbcx/xskbcx_cxXsgrkb.html
POST /kbcx/xskbcx_cxRjc.html
GET  /xsxxxggl/xsgrxxwh_cxXsgrxx.html
```

> 这些接口只用于登录者本人已经获得授权访问的数据。项目不提供账号、不绕过验证码，也不提供批量抓取或修改学校数据的功能。

### 运行环境

- **JDK 17**
- **Android SDK Platform 34 / Build-Tools 34.0.0**
- **Android Studio** 支持 AGP 8.5 的版本，或命令行 Gradle 8.7
- 真机调试还需要对应设备的 ADB 驱动并开启开发者选项

### 编译与运行

```bash
git clone https://github.com/chicken003/zqmc-kebiao.git
cd zqmc-kebiao
```

也可以直接用 Android Studio 打开项目根目录。

> 仓库不含二进制的 `gradle/wrapper/gradle-wrapper.jar`（不提交二进制是仓库的约定）。Android Studio 会按 `gradle-wrapper.properties` 自动下载 Gradle 8.7，打开即可编译；命令行请先执行一次 `gradle wrapper --gradle-version 8.7` 生成该 jar，或直接用本机已安装的 `gradle` 命令构建。CI 就是用 `gradle` 命令跑通的，见 `.github/workflows/android.yml`。

在项目根目录建 `local.properties`：

```properties
sdk.dir=/path/to/Android/Sdk
```

```bash
./gradlew assembleDebug        # 打 Debug 包
./gradlew testDebugUnitTest    # 跑单元测试
./gradlew assembleRelease      # 打 Release 包（需要签名）
```

签名需要自己在根目录建 `keystore.properties`（已被 `.gitignore` 排除）：

```properties
storeFile=your.jks
storePassword=******
keyAlias=your_alias
keyPassword=******
```

请自行备份签名文件和密码；丢了就没法用它继续签兼容的升级包。

### 项目结构

```text
.
├── .github
│   ├── ISSUE_TEMPLATE           # Bug 反馈 / 功能建议模板
│   └── workflows/android.yml    # CI：单元测试、lint、Debug / Release 构建
├── app
│   ├── build.gradle.kts         # 版本、签名、R8 与依赖配置
│   ├── proguard-rules.pro
│   └── src
│       ├── main
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/timetable
│       │   │   ├── Api.kt / ProfileParser.kt / SchoolConfig.kt / Models.kt
│       │   │   ├── Motion.kt / Store.kt / NextClass.kt
│       │   │   ├── MainActivity.kt / LoginActivity.kt / CourseEditActivity.kt
│       │   │   ├── WeekGridView.kt / PeriodColumnView.kt / CourseColors.kt
│       │   │   ├── Edits.kt / Reminders.kt / Notes.kt / ThemeUtil.kt
│       │   │   ├── CalendarSync.kt / CalendarRecords.kt / ImportActivity.kt
│       │   │   └── Widget*.kt（三种桌面组件的公共刷新与快照）
│       │   └── res                # 布局、图标、颜色、组件与备份规则
│       └── test                   # 本地单元测试
├── docs                         # 发布说明与仓库文档
├── gradle/wrapper
├── build.gradle.kts / settings.gradle.kts / gradle.properties
├── gradlew / gradlew.bat
├── CHANGELOG.md / CONTRIBUTING.md / SECURITY.md / LICENSE
└── README.md
```

### 开发计划

- [x] 正方教务登录、验证码与会话保持
- [x] 按 `zcd` 过滤本周课程
- [x] 下一节课、今日课表与近三日
- [x] 整学期本地缓存与离线课表
- [x] 课程备注与单课程提醒
- [x] 桌面小组件（2×2 / 4×2 / 4×4 三个独立条目）
- [x] 系统日历导入与删除
- [x] 手动加课、调课与换教室
- [x] 浅色 / 深色主题
- [x] 界面动效统一入口（`Motion.kt`）
- [x] 正式签名与固定升级链
- [x] GitHub Actions 持续集成（单测 / lint / 构建）
- [ ] 补充「我的」页与桌面小组件截图
- [ ] 更多安卓机型的通知、小组件与后台运行回归

---

## 反馈与建议

| 入口 | 用途 |
|---|---|
| [提交 Bug](https://github.com/chicken003/zqmc-kebiao/issues/new?template=bug_report.yml) | 按模板填版本、机型、复现步骤和脱敏截图 |
| [功能建议](https://github.com/chicken003/zqmc-kebiao/issues/new?template=feature_request.yml) | 说清楚遇到什么场景、为什么需要 |
| [下载 APK](https://github.com/chicken003/zqmc-kebiao/raw/main/zqmc-kebiao-3.0.1.apk) | 直接下安装包（992 KB，安卓 7.0 以上） |
| [国内加速下载](https://cdn.jsdelivr.net/gh/chicken003/zqmc-kebiao@main/zqmc-kebiao-3.0.1.apk) | GitHub 打不开时的备用通道，同一个安装包（992 KB） |
| [查看更新记录](https://github.com/chicken003/zqmc-kebiao/releases/latest) | 各版本改了什么、附源码包 |

提问题时请不要公开姓名、学号、密码、Cookie、验证码里的会话信息或完整个人信息页。截图先打码，日志只留跟问题直接相关的部分。

---

## 隐私与安全

- 课表、备注、Cookie 和本地设置都保存在应用私有目录。
- `AndroidManifest.xml` 设了 `allowBackup=false`，并通过 `dataExtractionRules` 排除云备份和设备迁移。
- 退出登录和清除课表缓存是两个独立操作，避免误删还能离线用的课表。
- 「清除保存的账号密码」用于移除本机保存的凭据。
- 不接广告、不接统计、不接第三方账号平台。
- 不上传签名私钥、`local.properties`、抓包文件或真实账号数据。
- 使用者应只访问自己的账号，遵守学校网络与信息系统管理规定。

---

## 免责声明

1. 本项目为个人学习与技术实践作品，与肇庆医学院官方无关，不代表学校立场。
2. App 仅作为客户端访问学校已向学生开放的系统，不提供任何数据源，也不向第三方服务器存储或上传用户课表。
3. 学校教务系统可能随时调整；因此产生的登录失败、字段缺失或周次差异，需要按实际页面重新适配。
4. 请以学校官方课表为准。因数据解析、系统后台限制或网络异常造成的误差，不应作为请假、考试安排或其他重要决定的唯一依据。
5. 不得利用本项目批量抓取、频繁请求、绕过学校访问控制、修改学校数据或开展商业活动。
6. 使用者自行保管账号、设备与签名文件，并对使用本软件作出的操作负责。

---

## 致谢与 License

- 原始安卓模板：[Yurizz/school-timetable-bootstrap](https://github.com/Yurizz/school-timetable-bootstrap)
- 网络请求：[OkHttp](https://github.com/square/okhttp)
- Android 基础组件：AndroidX / Kotlin Coroutines

本项目使用 [MIT License](LICENSE)。原始模板版权归 **Yurizz（2026）** 所有，相关版权声明已在 LICENSE 中保留。
