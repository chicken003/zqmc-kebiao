# 肇医课表 · ZQMC Kebiao

<p align="center">
  <strong>为肇庆医学院定制的轻量安卓课表 App</strong><br/>
  对接学校正方教务，一次同步，本地看课；下一节课、近三日、本周、小组件，打开就看。
</p>

<p align="center">
  <a href="https://github.com/chicken003/zqmc-kebiao/releases/latest"><img src="https://img.shields.io/badge/最新版本-v1.9.6-6C5CE7" alt="最新版本" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT License" /></a>
</p>

> **非官方项目**：本应用与肇庆医学院官方无关，仅用于个人课表查询与 Android 技术学习。

---

## 项目简介

在手机浏览器里查课表，通常要反复打开教务网站、输入账号密码和验证码，页面也不一定适合手机竖屏。网络不稳定时，连已经查过的课程都可能看不了。

肇医课表把这条链路简化成：**学号 + 教务密码 + 验证码登录 → 获取校历、节次与整学期课表 → 原生界面展示并保存到本机**。成功同步一次后，查看近三日、本周和后续周次不再依赖每次打开网页；断网时也能读取已经保存的课表。

项目界面基于开源模板 [`Yurizz/school-timetable-bootstrap`](https://github.com/Yurizz/school-timetable-bootstrap) 改造，保留三页结构、Canvas 周表、课程配色和底栏交互；网络层、个人信息解析、本地缓存、日历、小组件与课程编辑按肇庆医学院正方教务 V9 重新实现。

### 项目信息

| 项目 | 内容 |
|---|---|
| 项目名称 | 肇医课表（ZQMC Kebiao） |
| 适用学校 | 肇庆医学院 |
| 教务系统 | 正方教务 V9 |
| 应用类型 | 工具类 · 课表查询 |
| 当前版本 | **v1.9.6**（versionCode 16） |
| 安装包大小 | 约 4.3 MB（Debug APK，4,504,364 字节） |
| 开发语言 | Kotlin |
| 最低系统 | Android 7.0（API 24） |
| 目标系统 | Android 14（API 34） |
| 开源协议 | [MIT](LICENSE)，保留原模板版权声明 |
| 项目状态 | 个人维护；构建与单元测试通过，未做完整真机回归 |

---

## 下载安装

[![下载最新版](https://img.shields.io/badge/下载-最新%20Release-6C5CE7?style=for-the-badge)](https://github.com/chicken003/zqmc-kebiao/releases/latest)

进入 [**Releases 页面**](https://github.com/chicken003/zqmc-kebiao/releases/latest)，在最新版本的 **Assets** 中下载：

```text
肇医课表-1.9.6-debug.apk
```

### 手机安装步骤

1. 把 APK 下载到安卓手机。
2. 点击安装包；如果系统提示「未知来源应用」，只允许本次安装即可。
3. 打开 App，输入**自己的学号、教务系统密码和图形验证码**。
4. 登录成功后等待课表同步，进入「近三日」或「本周」查看。
5. 如果暂时不能登录，但以前同步过课表，可以在登录页选择「先看本地课表（免登录）」。

> 当前发布的是 **Debug 签名安装包**。本次 APK 与此前 1.7～1.9.5 版本使用同一签名，可以直接覆盖安装；不要先卸载，否则应用私有目录里的本地课表、备注和设置也会被删除。

### 文件校验

```text
SHA-256: 5e1d5fa6d36f68f56972217a883c3625552dbe52603a64f2b207f573d4da9fe8
```

---

## 功能介绍

### 三页结构

| 页面 | 主要内容 |
|---|---|
| **近三日** | 下一节课卡片、按秒刷新的倒计时、今日进度、明天摘要，以及今天 / 明天 / 后天切换；课程显示时间、节次、教室、教师和状态 |
| **本周** | 左侧固定节次列，右侧显示周一至周日；同课同色，支持周次切换、刷新、课程详情和右上角「＋」手动加课 |
| **我的** | 姓名、学号、班级、专业、学院、年级；外观、小组件、系统日历、本地缓存与账号管理 |

### 下一节课与近三日

- 优先显示接下来真正要上的课，而不是一打开就让人自己找。
- 课程卡片包含日期、星期、起止时间、节次、教室、教师和倒计时。
- 正在上课时显示「进行中」和剩余时间，下课后自动切换下一节。
- 今天没有课时明确显示原因，并告诉用户下一节课在哪一天。
- 「没有课」「尚未加载」「网络异常」「登录失效」分开显示，不用空白伪装成空闲。
- 默认只计算当前周与下一周，避免为了找下一节课反复请求整个学期。

### 本周课表

- Canvas 自绘课程网格，同一门课在不同周次保持相同颜色。
- 周次从第 1 周周一推算，每门课按正方返回的 `zcd` 字段过滤，只显示当周课程。校历起始日若含注册周，按学期登记的已核实上课日期自动纠正；也可以点「本周」顶部的周次标题手动改第 1 周周一。
- 支持查看课程详情、添加备注、调整课程或更换教室。
- 右上角「＋」用于手动加课；可只修改本周，也可按周次应用到整学期。
- 手动修改保存在本地覆盖层，之后重新同步教务课表时不会轻易被冲掉。

### 桌面小组件

- 一个可缩放组件，按空间适应 **2×2 / 2×3 / 2×4 / 4×4**，行数随高度自动增加（3 / 5 / 7 / 10 行）。
- 上半部分固定显示最近的一节课：课程名、日期星期、节次时间、教室教师；不再显示倒计时，把空间留给课表。
- 下半部分是当天课程列表，行高按剩余高度均分，**4×4 可以放下一整天 8～10 节课**，不再出现大片空白。
- 今天没课（周末、节假日、调休）时，列表自动改为显示**明天的课程**，标题同时变成「明日课程」。
- 数据来自本地缓存，小组件本身不访问学校教务接口。
- 组件只使用桌面支持的静态控件（文本、图片、布局），不依赖列表/翻转之类的集合控件，避免部分桌面「无法加载小组件」；也不再按宽度切换另一份布局，只保留一套布局，减少加载失败的可能。
- 刷新由 App 每分钟对齐一次，跨节次、跨天时自动更新；受手机桌面与系统后台策略影响，个别机型可能延迟，仍需具体机型验证。

### 系统日历

- 可按选择的日期范围，把课程展开为具体日程导入系统日历。
- 写入时记录事件 ID 与日历 ID，之后优先按 ID 精确删除。
- 只处理本 App 写入的日程，不主动删除用户手动添加或其他应用创建的日程。
- 导入结果区分新增、跳过重复和失败数量；旧版本没有事件 ID 的日程使用备注标记兜底识别。

### 提醒、备注与主题

- 每门课行尾的铃铛可单独开启提醒，默认提前 10 分钟。
- 每门课可写一句私人备注，例如「带实训服」「交实验报告」。
- 备注按学号、学期和课程名隔离，避免换账号或换学期后串数据。
- 支持跟随系统、浅色和深色主题。
- Android 13 及以上需要通知权限；部分手机还需允许自启动、后台运行和精确闹钟。

### 「我的」保持简单

「我的」只保留 7 个常用入口：

1. 外观主题
2. 桌面小组件
3. 导入系统日历
4. 清除本地课表缓存
5. 清除保存的账号密码
6. 关于肇医课表
7. 退出登录

不把备份、分享码、显示细调和调试日志等高级入口堆在页面上。手动加课、调课和换教室只在真正需要它们的周表与课程详情里出现；校历只保留一个必要操作——点周次标题改第 1 周周一。

---

## 使用教程

### 第一次登录

1. 确认手机可以访问学校教务系统。
2. 输入学号和教务密码。
3. 按图片填写验证码；看不清可点图片更换。
4. 需要以后自动登录时再勾选「记住账号密码」。
5. 登录后等待校历、节次和课表加载完成。

### 查看其他周

进入底部「本周」，使用顶部周次切换。课程是否出现由校历周次和课程 `zcd` 共同决定；如果整周都空，先核对顶部周次和学期是否与实际一致。

### 添加桌面小组件

1. 回到手机桌面，长按空白区域。
2. 进入「小部件 / 桌面小组件」。
3. 找到「肇医课表」，拖到桌面。
4. 拖动边缘调整尺寸。
5. 若长期不刷新，在系统设置中允许 App 后台运行；具体入口因手机品牌而异。

### 导入系统日历

进入「我的 → 导入系统日历」，先检查学期、周次和日期范围，再确认导入。删除时使用 App 内提供的删除入口，不建议手动修改已导入日程的备注标记。

### 离线查看

成功同步后，整学期原始课表会保存到本机。退出登录不会主动删除本地课表；只有点击「清除本地课表缓存」或卸载 App，才会移除对应数据。

---

## 技术栈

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
| 打包 | Debug 可直接运行；Release 支持 R8 混淆与资源压缩 |

---

## 登录与数据流程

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

---

## 运行环境

- **JDK 17**
- **Android SDK Platform 34 / Build-Tools 34.0.0**
- **Android Studio** 支持 AGP 8.5 的版本，或命令行 Gradle 8.7
- 如需连接真机调试，还需安装对应设备的 ADB 驱动并开启开发者选项

---

## 编译与运行

### 1. 克隆项目

```bash
git clone https://github.com/chicken003/zqmc-kebiao.git
cd zqmc-kebiao
```

也可以直接用 Android Studio 打开项目根目录。

> 仓库不含二进制的 `gradle/wrapper/gradle-wrapper.jar`。Android Studio 会按 `gradle-wrapper.properties` 自动下载 Gradle 8.7，打开即可编译；要用命令行 `./gradlew`，先本机安装 Gradle 8.7，在项目根目录执行一次 `gradle wrapper --gradle-version 8.7` 生成该 jar。

### 2. 配置 SDK 路径

在项目根目录创建 `local.properties`：

```properties
sdk.dir=/path/to/Android/Sdk
```

Windows 示例：

```properties
sdk.dir=C:\\Users\\你的用户名\\AppData\\Local\\Android\\Sdk
```

该文件包含本机路径，已在 `.gitignore` 中，不应上传。

### 3. 编译 Debug

```bash
./gradlew assembleDebug
```

Windows 命令提示符可使用：

```bat
gradlew.bat assembleDebug
```

产物位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

连接手机后可安装：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 4. 运行单元测试

```bash
./gradlew testDebugUnitTest
```

当前测试覆盖：

- 正方个人信息 Bootstrap 表单解析
- 旧式表格个人信息解析
- 带必填星号、冒号的标签清理
- 节次格式与周一日期归一化
- 调课匹配键

### 5. 编译 Release

```bash
./gradlew assembleRelease
```

项目**不包含签名文件**。需要签名 Release 时，在根目录创建 `keystore.properties`：

```properties
storeFile=your.jks
storePassword=******
keyAlias=your_alias
keyPassword=******
```

`keystore.properties`、`*.jks` 和 `*.keystore` 均已被 `.gitignore` 排除。请自行备份签名文件和密码；丢失后无法用它继续签署兼容升级包。

---

## 项目结构

```text
.
├── .github/ISSUE_TEMPLATE       # Bug 反馈模板
├── app
│   ├── build.gradle.kts         # 版本、签名、R8 与依赖配置
│   ├── proguard-rules.pro
│   └── src
│       ├── main
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/timetable
│       │   │   ├── Api.kt                 # 登录、校历、课表、节次、资料接口
│       │   │   ├── ProfileParser.kt       # 正方个人信息页解析
│       │   │   ├── SchoolConfig.kt        # 学校名称、域名与认证方式
│       │   │   ├── Models.kt              # 课程、学期、个人资料等模型
│       │   │   ├── Store.kt               # Cookie、缓存与 Keystore 密码
│       │   │   ├── MainActivity.kt        # 近三日 / 本周 / 我的
│       │   │   ├── LoginActivity.kt       # 登录与免登录本地课表入口
│       │   │   ├── NextClass.kt           # 下一节课与今日课程计算
│       │   │   ├── WeekGridView.kt        # Canvas 周课表
│       │   │   ├── PeriodColumnView.kt    # 左侧节次列
│       │   │   ├── CourseEditActivity.kt  # 手动加课、调课、换教室
│       │   │   ├── Edits.kt               # 本地课程覆盖层
│       │   │   ├── NextClassWidgetProvider.kt
│       │   │   ├── CalendarSync.kt        # 系统日历写入与删除
│       │   │   ├── CalendarRecords.kt     # 已写入事件 ID
│       │   │   ├── ImportActivity.kt      # 日历导入界面
│       │   │   ├── Reminders.kt           # 课前提醒与通知
│       │   │   ├── Notes.kt               # 私人备注
│       │   │   ├── ThemeUtil.kt           # 主题
│       │   │   └── CourseColors.kt        # 课程配色
│       │   └── res                        # 布局、图标、颜色、组件与备份规则
│       └── test                           # 本地单元测试
├── docs                         # 发布说明与仓库文档
├── gradle/wrapper
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── CHANGELOG.md
├── LICENSE
└── README.md
```

`Backup.kt`、`Profiles.kt`、`DisplayPrefs.kt` 和 `CrashLog.kt` 等文件来自早期开发版本。对应高级入口已从界面撤下，1.9.3 起连残留的旧对话框代码也一并删除；保留这些底层文件是为了兼容既有本地数据，不代表这些功能仍然开放。

---

## 开发计划

- [x] 正方教务登录、验证码与会话保持
- [x] 按 `zcd` 过滤本周课程
- [x] 下一节课、今日课表与近三日
- [x] 整学期本地缓存与离线课表
- [x] 课程备注与单课程提醒
- [x] 桌面小组件
- [x] 系统日历导入与删除
- [x] 手动加课、调课与换教室
- [x] 浅色 / 深色主题
- [x] 个人信息解析与缺失重试
- [x] Debug / Release 构建和本地单元测试
- [ ] 补充最新版本、完全脱敏的界面截图
- [ ] 更多安卓机型的通知、小组件与后台运行回归
- [ ] 长期发版时改用妥善保管的固定 Release 签名

本项目不为了「功能数量」继续堆入口；优先保证课表看得懂、数据可信、常用操作能完成。

---

## 常见问题

### Q1：需要校园 VPN 或统一身份认证吗？

当前适配的肇庆医学院正方教务入口不要求本 App 实现额外 VPN 或 CAS 流程，使用学号、教务密码和验证码登录。学校网络策略以后如有变化，需要重新适配。

### Q2：账号密码会被上传到第三方服务器吗？

不会。App 只与配置的学校教务地址通信，没有自建账号服务器。选择记住密码后，凭据使用 Android Keystore AES/GCM 加密并保存在应用私有目录；密码提交给学校系统时按正方登录要求再做 RSA 加密。

### Q3：为什么第一次打开需要验证码？

验证码由学校教务系统启用，绑定当前登录会话。App 只展示学校返回的验证码并在同一会话中提交，不绕过或自动破解验证码。

### Q4：登录失败或被锁定怎么办？

先确认同一账号能在学校官方网页登录。连续失败可能触发学校系统的临时锁定，应等待提示的锁定时间结束，不要反复尝试。若官方网页可登录而 App 持续失败，可携带脱敏截图提交 Issue。

### Q5：为什么「我的」里班级等资料是「—」？

1.9.1 起已更换个人信息解析方式，并增加备用接口。1.9.6 若仍有个别字段为空，可点击页面提示重新抓取；仍失败时，请提供**脱敏后的页面截图和版本号**，不要提交完整个人资料或账号密码。

### Q6：断网后还能看吗？

可以查看已经成功同步并保存的课表。从未同步过、主动清除缓存或卸载 App 后，没有本地数据可供离线显示。

### Q7：课程周次不对怎么办？

先检查「本周」顶部显示的学期和周次，再与学校官方课表对照。2026-2027 第一学期已按核实的上课日期（2026-09-07 第 1 周）自动纠正注册周偏差。其他学期如果整学期错位一周，点顶部「第 X 周」标题，把第 1 周周一改成实际开学上课的那个周一即可，整学期课表、日历导入和提醒会一起重排。反馈时请说明 App 显示周次、实际周次和具体课程，不要只发一句“不准”。

### Q8：提醒没有响怎么办？

检查系统通知权限、精确闹钟权限、电池优化、自启动和后台运行设置。部分国产 ROM 会限制后台 Alarm；App 无法绕过系统限制，也不能保证所有机型都准时到达。

### Q9：小组件为什么不更新？

1.9.6 起小组件去掉了「还有 X 小时 Y 分」倒计时，4×4 会把当天课表按剩余高度均分显示完（最多 10 行），今天没课时列表自动换成明天的课。

先打开 App 确认本地课表存在，再点小组件刷新或重新添加组件。如果仍长期不刷新，检查后台运行与自启动权限。跨天、重启和部分桌面的刷新行为需要具体机型实测。

### Q10：导入日历会删除我原来的日程吗？

正常流程只删除本 App 写入并能通过事件 ID 或专用标记识别的日程。旧版本导入、备注被手动改过的日程可能无法完全识别，删除前应查看确认框提示。

### Q11：支持其他学校吗？

当前只适配肇庆医学院正方教务 V9。其他学校即使也使用正方系统，域名、登录字段、页面结构和课表格式也可能不同，不能保证只改地址就能运行。

### Q12：为什么换电脑编译后不能覆盖安装？

Android 用签名判断升级关系。不同电脑自动生成的 Debug 签名通常不同，所以 APK 不能互相覆盖。长期发版应固定并妥善备份同一个签名文件，不要把私钥上传到公开仓库。

---

## 反馈与建议

| 入口 | 用途 |
|---|---|
| [提交 Bug](https://github.com/chicken003/zqmc-kebiao/issues/new?template=bug_report.yml) | 按模板填写版本、机型、复现步骤和脱敏截图 |
| [功能建议](https://github.com/chicken003/zqmc-kebiao/issues/new) | 说明遇到的实际场景，以及为什么需要该功能 |
| [下载最新版](https://github.com/chicken003/zqmc-kebiao/releases/latest) | 获取 APK、更新记录和源码压缩包 |
| [查看更新记录](CHANGELOG.md) | 查看各版本改动 |

反馈时请不要公开姓名、学号、密码、Cookie、验证码图片中的会话信息或完整个人信息页。截图应先打码；日志只保留与问题直接相关的部分。

---

## 隐私与安全

- 课表、备注、Cookie 和本地设置保存在应用私有目录。
- `AndroidManifest.xml` 设置了 `allowBackup=false`，并通过 `dataExtractionRules` 排除云备份与设备迁移。
- 退出登录与清除课表缓存是两个独立操作，避免误删还能离线使用的课表。
- 「清除保存的账号密码」用于移除本机保存的凭据。
- 不接入广告、统计或第三方账号平台。
- 不上传签名私钥、`local.properties`、抓包文件或真实账号数据。
- 使用者应只访问自己的账号，遵守学校网络与信息系统管理规定。

---

## 免责声明

1. 本项目为个人学习与技术实践作品，与肇庆医学院官方无关，不代表学校立场。
2. App 仅作为客户端访问学校已向学生开放的系统，不提供任何数据源，也不向第三方服务器存储或上传用户课表。
3. 学校教务系统可能随时调整；因此产生的登录失败、字段缺失或周次差异，需要按实际页面重新适配。
4. 用户应核对自己的官方课表。因数据解析、系统后台限制或网络异常造成的误差，不应作为请假、考试安排或其他重要决定的唯一依据。
5. 不得利用本项目批量抓取、频繁请求、绕过学校访问控制、修改学校数据或开展商业活动。
6. 使用者自行保管账号、设备与签名文件，并对使用本软件作出的操作负责。

---

## 致谢与 License

- 原始安卓模板：[Yurizz/school-timetable-bootstrap](https://github.com/Yurizz/school-timetable-bootstrap)
- 网络请求：[OkHttp](https://square.github.io/okhttp/)
- Android 基础组件：AndroidX / Kotlin Coroutines

本项目使用 [MIT License](LICENSE)。原始模板版权归 **Yurizz（2026）** 所有，相关版权声明已在 LICENSE 中保留。
