# 古诗词 · Android

**记得一句诗，想不起篇名？** 输入“月落乌啼”，就能找到张继的《枫桥夜泊》。也可以从《郑伯克段于鄢》开始，按卷读完《古文观止》。

[下载 Android 应用](https://github.com/nalansitan/chinese-poetry-android/releases/latest) · [离线数据包](https://github.com/nalansitan/chinese-poetry-android/releases/tag/corpus-2026-12-23-02) · [提交勘误](https://github.com/nalansitan/chinese-poetry-android/issues/new?template=correction.yml) · [更新日志](CHANGELOG.md)

开源中文诗文阅读器，支持 Android 7.0 及以上。首次下载或导入数据后，阅读、搜索和收藏都可以离线使用。

## v1.5 · 古文与经典阅读

从首页「全部典籍」进入四书、《楚辞》《幽梦影》与名家词集。想读《滕王阁序》可选“亭台楼阁”，想读《前赤壁赋》可选“辞赋铭序”。六个专题共精选 50 篇，沿用原有收藏和阅读历史。搜索支持“兰亭序”等别称。

在「我的 → 关于 → 更新历史」离线查看应用和数据版本。沿用官方数据版 `2026122302`，本次无须重新下载数据。

## 读什么，怎么读

- **从诗句找作品。** 按篇名、作者或正文搜索，多个关键词用空格隔开。也可以按朝代、作者或分类浏览。
- **从短诗读到长文。** 收录《诗经》《楚辞》、唐诗、宋诗、宋词、元曲等。《古文观止》按原书 12 卷排列，共 222 篇，长文按自然段横排。
- **下次接着读。** 收藏喜欢的篇目，从最近浏览回到读过的作品。首页每天推荐诗词。
- **读到缺字时有迹可查。** 应用内置生僻字字体。底本中的方块会显示为“〔缺〕”或“〔缺2字〕”等标记，篇末注释说明已知情况。数字按占位符计，实际缺字数可能不同。

数据版 `2026122302` 共收录 **341,856 篇**，其中唐诗 57,244 篇、宋诗 251,020 篇、宋词 21,019 篇。数量按数据库记录统计，包含残篇和异文。部分篇目尚无译文或赏析。

## 安装和更新

1. 在[应用发布页](https://github.com/nalansitan/chinese-poetry-android/releases/latest)下载 APK。老用户直接覆盖安装，请保留应用数据。
2. 首次使用可在应用内下载。也可以[下载约 60 MiB 的 poetry.db.gz](https://github.com/nalansitan/chinese-poetry-android/releases/download/corpus-2026-12-23-02/poetry.db.gz)，传到手机后选择“从本地导入数据包”，无需解压。
3. 已有数据库时，在「设置 → 检查数据更新」获取新版本。应用核对签名、文件摘要和最低版本要求，再按作品 ID 合并内容，保留收藏和浏览历史。

**新数据包需要 v1.4 或更高版本。** v1.2 和 v1.3 无法识别新通道，请先更新应用。v1.3 已内置《古文观止》和首批勘误，更新数据库后这些篇目不会重复添加。以后若新版数据要求更高的应用版本，设置页会提示先升级，原有内容仍可阅读。

## 一起校勘

发现错字、缺句、署名有误，或手边的版本与应用不同，欢迎[提交勘误 Issue](https://github.com/nalansitan/chinese-poetry-android/issues/new?template=correction.yml)。写下**篇名、作者、原句和疑点**就能帮我定位。有书名、卷页、影印本或链接更好。如果只是某台手机显示方框，也欢迎附上截图和机型。

我会持续核对大家提交的问题，记录改动依据，随数据更新发布。遇到有分歧的版本，会尽量说明异文和出处。暂时找不到可靠依据的缺文会保留标记。

接下来，我会优先复核《全宋词》的疑似错漏，补充残篇的版本说明，陆续收录更多古文。也欢迎[推荐想读的篇目](https://github.com/nalansitan/chinese-poetry-android/issues/new)，或反馈阅读和检索体验。

## 来源与开发

主要文本来自 [chinese-poetry](https://github.com/chinese-poetry/chinese-poetry)，扩展字形取自 [遍黑体 Plangothic](https://github.com/Fitzgerald-Porthmouth-Koenigsegg/Plangothic_Project)。项目代码采用 [MIT](LICENSE)，字体子集按 [SIL OFL 1.1](app/src/main/assets/Plangothic-OFL.txt) 分发。详见[数据与校勘依据](DATA_SOURCES.md)、[版权声明](NOTICE)和[隐私说明](PRIVACY.md)。

[构建指南](docs/build.md) · [项目文档](docs/README.md) · [维护计划](TODO.md) · [参与贡献](CONTRIBUTING.md)

An open-source Android reader for classical Chinese poetry and prose. Download the collection once, then read, search and save favorites offline.
