# 界面截图补充说明

当前没有将内测版截图或含真实学号的「我的」截图放入公开 README，避免误导和泄露个人信息。

建议安装 3.0.0 正式版后补充以下真实截图：

| 建议文件名 | 内容 | 拍摄要求 |
|---|---|---|
| `today.png` | 近三日：下一节课与今日课程 | 使用无隐私课程数据，保留完整页面 |
| `week.png` | 本周课表 | 选择课程分布清楚的一周 |
| `profile.png` | 我的：资料与常用功能 | 姓名、学号、班级等全部替换为演示数据或可靠打码 |
| `detail.png` | 课程详情与备注 | 不显示私人备注或敏感内容 |
| `widget.png` | 桌面小组件 | 遮挡桌面上的其他私人信息 |

图片建议统一为 PNG，保持相同分辨率。可将其放入本目录后，在根 README 顶部添加：

```html
<p align="center">
  <img src="docs/screenshots/today.png" width="240" alt="近三日" />
  <img src="docs/screenshots/week.png" width="240" alt="本周课表" />
  <img src="docs/screenshots/profile.png" width="240" alt="我的" />
</p>
```

打码不能只加半透明模糊；应使用不透明色块完全覆盖，并检查图片缩略图和原图。更推荐在测试账号或演示数据下重新截图。
