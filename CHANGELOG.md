# 更新日志

## v1.4 · 诗文数据更新与勘误反馈

**从 v1.2 或 v1.3 升级，请先覆盖安装[v1.4 APK](https://github.com/nalansitan/chinese-poetry-android/releases/tag/v1.4)**，然后在「设置 → 检查数据更新」获取数据版 2026122302。无需卸载、清空数据或重新收藏。

- 新版数据包会注明最低应用版本。若版本过低，设置页会提示所需版本并提供“检查应用更新”入口，当前内容仍可阅读。
- 首次使用可直接下载数据，也可在电脑上下载[签名数据包](https://github.com/nalansitan/chinese-poetry-android/releases/tag/corpus-2026-12-23-02)，把 poetry.db.gz 传到手机后离线导入。
- “关于”新增提交勘误和来源说明入口。欢迎[反馈错字、缺句、作者归属或版本差异](https://github.com/nalansitan/chinese-poetry-android/issues/new?template=correction.yml)。我会持续校勘，陆续收录更多古文。

本期数据库整合了 v1.3 内置的《古文观止》222 篇、首批宋词修订和 2,985 篇缺文说明。已经使用 v1.3 的读者不会重复添加篇目。

支持 Android 7.0 及以上。下载 chinese-poetry-android-v1.4-release.apk 安装，可用 SHA256SUMS 核对文件。

## v1.3 · 古文观止与缺文注释

**从 v1.2 升级时，请先安装新版 APK。** 直接覆盖安装即可，保留收藏和阅读历史。已有诗词库的用户打开应用就能使用新增内容，无需重新下载数据库。

### 阅读

- 首页新增《古文观止》，按原书顺序收录 12 卷 222 篇。支持按篇名、作者或正文搜索，长文按自然段横排。
- 内置生僻字字体，离线也能显示“王𡌴”等扩展汉字。修复部分生僻字在换行和竖排时被拆开的显示问题。
- 旧版数据库中有 2,985 篇正文带方块。新版在原文下方追加缺文说明，用“〔缺〕”“〔缺2字〕”等标记代替方块。数字按占位符计，实际缺字数可能不同。《小蓬莱歌》和许浑《金谷怀古》另附版本说明。
- 修订寇准《江南春》、柳永《征部乐》、欧阳修《渔家傲》各一处文字。修复列表中词牌重复和标点连用的问题。

### 数据更新

- 修复 v1.2 合并数据包时可能把多篇作品或多名作者写成同一条内容的问题。新版按 ID 逐条核对，校验失败会撤销本次合并。
- 修复更新正文时可能连带删除阅读历史的问题。随机推荐会跳过含乱码替换符或连续五个以上方块的作品，仍可从目录、搜索和收藏访问。

### 安装

支持 Android 7.0 及以上。下载本页的 `chinese-poetry-android-v1.3-release.apk`，可使用 `SHA256SUMS` 核对文件。

首次使用需下载约 60 MiB 的基础数据包，也可从[数据库发布页](https://github.com/nalansitan/chinese-poetry-android/releases/tag/data-2026-11-07)下载 `poetry.db.gz` 后导入。古文、字体与校勘说明随 APK 提供。

[数据来源、校勘依据和字体授权](https://github.com/nalansitan/chinese-poetry-android/blob/v1.3/DATA_SOURCES.md)
