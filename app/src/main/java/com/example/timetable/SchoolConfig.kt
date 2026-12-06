package com.example.timetable

/**
 * 学校专属配置：肇庆医学院（正方教务 V9）
 *
 * 与模板原来的学校不同，肇医这套系统：
 *  - 没有 VPN 网关，公网可直接访问
 *  - 没有统一身份认证（CAS），用学号 + 密码直接登录教务
 *  - 因此 gatewayType = "none"，gatewayHost / ssoHost 留空
 */
object School {

    // ---------- 基本信息 ----------

    /** 学校全名，显示在登录页副标题 */
    const val displayName = "肇庆医学院"

    /** 应用名，同时改 strings.xml 的 app_name 保持一致 */
    const val appName = "肇医课表"

    // ---------- 域名 ----------

    /** 无网关，留空 */
    const val gatewayHost = ""

    /** 无统一身份认证，留空 */
    const val ssoHost = ""

    /** 教务系统（正方） */
    const val eduHost = "https://jwxt2.zqmc.edu.cn"

    // ---------- 入口与认证 ----------

    /** "none"：无需网关，直接访问教务系统 */
    const val gatewayType = "none"

    /** 无 CAS，留空 */
    const val casService = ""

    /** 登录页，用于探活 */
    const val directProbePath = "/xtgl/login_slogin.html"

    /** 正方接口没有统一前缀 */
    const val apiBase = ""

    // ---------- 校历 ----------

    /**
     * 已核实的「教学第 1 周周一」。
     *
     * 教务校历页给出的学期起始日可能包含注册/报到周，
     * 直接拿它当第 1 周会让整学期课表错位一周。
     * 这里按学期 ID 登记人工核实过的上课起始周一；
     * 未登记的学期仍走校历自动解析，用户也可以点周标题手动改。
     */
    val verifiedStartMonday = mapOf(
        "2026-2027-1" to "2026-09-07"
    )
}
