# 数据质量检测与离线校勘实现

## 复现本次审计

在 server 下使用已执行 poetry install 的环境。报告目录必须不存在。省略 --issue 可仅查字符质量，省略 --upgrade 则不生成数据库副本。输入库只读。

```bash
cd server
mkdir -p ../dist
curl -fsSL https://api.github.com/repos/chinese-poetry/chinese-poetry/issues/261 -o ../dist/issue261.json
poetry run python quality.py poetry.db ../dist/review-01 --issue ../dist/issue261.json --upgrade
poetry run python -m pytest -q
```

quality.jsonl 按作品记录题名、作者、正文的异常。squares 是方块数，longest 是最长连续数，only_gaps 表示有方块且没有文字或数字。replacement 为 U+FFFD，private_use 为私用码，font_check 提示需要核查的扩展区字符。summary.json 中各字段按作品计数，square_chars 单独统计字符总数。分类可重叠。upgraded.jsonl 为副本复检报告。

song-ci.jsonl 保留原分卷文件名、疑句和命中 ID。按原文片段在全部宋词中精确查找，保留重复线索。唯一命中只表示定位到一篇作品。未命中可能源于异文、简繁、标点或底本已修复。不要发布含 Issue 原文的工作报告。

对 data-2026-11-07 的实测结果如下。

| 项目 | 结果 |
| --- | --- |
| 校勘前后作品量 | 341,634 → 341,856 |
| Issue 线索 | 4,278 条，唯一定位 3,308 条，多篇 9 条，未命中 961 条 |
| 宋词改文 | 3 篇，详见[来源与证据](../DATA_SOURCES.md) |
| 旧 ID 缺失、收藏标志或创建时间变化 | 0 条 |
| 正文含方块、含替换字符 | 分别为 2,985 篇、13 篇，均保留待核 |
| 新增古文 | 222 篇，21 篇有扩展字，无方块、替换字符或私用码 |

## 两条构建路径

1. **旧版升级**使用 quality.py --upgrade 生成独立副本，或由客户端 OfflineEdition 在 Room onOpen 运行同一组数据。旧库按原 ID 更新 content，不改主键和活动表。新增古文仅插入不存在的 ID。客户端以 offline_editions 记录本地内容修订号，与 Room schema 1 和远端下载版本分开管理。写入和完成标志同事务，失败回滚重试。已匹配不到或多重命中的词跳过，记录日志。网络增量更新已有行走 UPDATE，删除时保护带收藏或活动的作品。合并公开包或在线增量后在同一事务内重放校勘，仍拒绝运行中整库替换。
2. **从头转换**使用 data_converter.py，自动加载 server/editions。完全相同的重复输入跳过，冲突 ID 报错。诗词散列 ID 在校改之前计算。本次从固定上游重建得到 345,253 篇，其中宋词 21,049 篇。重建库的 ID 与历史发布库不同，不能用于覆盖或合并到老用户数据库，否则会出现重复作品。副本可能含个人活动，仅使用干净的发布底库制作分发包。

## 维护与验证

- 在 server 目录运行 `poetry run python edition.py /path/to/chinese-poetry/蒙学/guwenguanzhi.json` 可重现内置古文。脚本校验底本摘要。ID 按首次引入时的卷次、篇次固定，如 guwen_01_001。新底本调整篇序时保留既有 ID，已存在篇目的内容变更另做修订。
- 宋词清单记录 baselineId、作者、标题、整篇原文、唯一待改片段、替换片段和证据链接。按类别、作者、题名、整篇原文联合匹配，可兼容不同 ID。每个修订号使用不可变文件。下一版须保留历史修订并按序执行，更新 Python 加载逻辑和 Android REVISION，覆盖跨版升级与重放测试。
- Android 通过 Gradle 将 server/editions 整个目录作为 assets 打包，仅放可分发文件。同步维护根目录 NOTICE、包内 NOTICE 及 DATA_SOURCES.md。
- 运行 `./gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest`。设备或模拟器就绪后运行 `./gradlew connectedDebugAndroidTest` 验证 Room 外键、收藏、历史及重放。完整的搜索和合并测试须使用独立测试包及下述测试数据，普通调试包会跳过这两项。

## 数据包版本与验收

首版按旧库 ID 生成的候选包为 `data-2026-12-23`，`data_version = 2026122301`，`schema_version = 1`。首版内置修订号为 1。最新缺文注释版为 2026122302，内置修订号为 2。安装 APK 只应用内容补丁，不把旧包登记为已下载新版，否则会跳过后续签名包。当前保底资源仍为 `2026110701`。

在仓库根目录使用干净副本打包。输出目录应为新目录，以免重打包清除已签名文件。

```bash
python3 scripts/package_database.py dist/edition-v2/poetry.db dist/corpus-2026-12-23-02 \
  --data-version 2026122302 --min-app-version-code 10400 \
  --download-url https://github.com/nalansitan/chinese-poetry-android/releases/download/corpus-2026-12-23-02/poetry.db.gz
cp NOTICE DATA_SOURCES.md dist/corpus-2026-12-23-02/
```

通过真机验收后，按[发布指南](github-release.md)检查版本递增并签名发布。确认线上附件可用后再同步保底 URL、数据库 SHA-256 和版本号。不要单独调高版本号。

## 2026-12-23 真机验收

M2012K11G，Android 16。使用 applicationId 后缀 `.editiontest` 的独立调试包和配套测试 APK。测试库为旧发布库的副本，预置欧阳修《渔家傲》收藏与三条历史，未读取正式版用户记录。

1. 启动后由 Room 应用内置修订。检查 222 篇古文、三条宋词修订和预置记录，再收藏《郑伯克段于鄢》。用“初，郑武公娶于申”搜索并打开卷一原文。
2. 将干净候选库的副本放入测试包私有 cache/candidate.db。运行以下命令会修改该测试库。合并测试会检查前后用户活动、收藏字段、版本、篇数及外键。
   ```bash
   adb shell am instrument -w -e candidateVersion 2026122301 com.nalansitan.chinesepoetry.editiontest.test/androidx.test.runner.AndroidJUnitRunner
   ```
3. 初次试跑发现旧合并语句的内外表同名，子查询把每行关联到第一条记录。已改用 incoming 源别名和 main 目标限定名。提交版本号之前，在同一事务内按 ID 对比所有传入作品和作者的内容字段，有差异即回滚。用户字段不在覆盖范围内。
4. 修复后重复合并通过。三项仪器测试全部通过。版本 2026122301，341,856 篇作品、13,504 条作者，2 条收藏和 4 条历史均保留，SQLite quick_check 返回 ok。加入字体和缺文显示后，40 项本地 Android 单元测试通过。真机复跑中文搜索、离线校勘重放及字体测试均通过。

**发布风险**：已核对 v1.2 标签（4ceddef）包含旧合并 SQL。仍使用该逻辑的客户端可能在合并新版数据时损坏内容。修复版 APK 可先通过内置补丁更新内容。避免向 v1.2 可发现的原数据通道直接投放新签名包，发布前验证旧客户端隔离。本次直接测试解包后的本地候选库，未测试线上签名下载。该机原先缺少“王𡌴”的末字，内置扩展字测试见下文。

## 扩展字字体与缺文标记

从[固定版本](../DATA_SOURCES.md)取得 PlangothicP1-Regular.ttf 和 PlangothicP2-Regular.ttf。使用 fonttools 4.68.0，在仓库根目录运行以下命令重建字体与仪器测试字符表。

```bash
python3 scripts/build_rare_font.py dist/edition-v1/poetry.db PlangothicP1-Regular.ttf PlangothicP2-Regular.ttf app/src/main/res/font/rare_han.ttf
```

本版扫描到 1,786 个不同的扩展区字符，子集包含 1,248 个，余下 538 个由系统回退字体提供。Android 16 测试机上，Paint.hasGlyph 检测从缺 1,063 字降至缺 0 字。测试只反映当前设备和语料。APK 内字体压缩后为 275,319 字节。横排断行和竖排拆字均避开 UTF-16 代理对中间位置。

列表和详情对连续占位符按数量显示“〔缺2字〕”等提示。数字仅表示原始方块数量，不能证明底本实际缺失字数。原始正文、检索、复制均不因字体与缺文展示发生变化。

## 缺文说明修订 2

候选包 corpus-2026-12-23-02 使用旧版 ID，数据版本 2026122302，结构仍为 1。Android 和 Python 共用仓库内置的 gap-notes-v2.sql，不执行远程提供的脚本。仅处理正文含 U+25A1 的记录，末尾已含“【缺文说明】”的记录不重复追加。以后补全正文时须同步清理该段，保留其前的既有注释。

测试库中 2,985 篇获得说明，无重复、正文变化、旧注丢失或无方块误标。真机通过覆盖安装验证从修订 1 升至 2，并在《小蓬莱歌》详情页确认显示。上文签名包合并路径的实测版本为 2026122301，v1.4 另已用实际签名清单和压缩包在独立测试应用上验证 2026122302 的解压、合并及用户记录保留。

## v1.5 目录核查

对数据版 2026122302 只读复检 341,856 条记录。四书 36 条、《古文观止》222 条、《楚辞》65 条、《幽梦影》219 条均未检测出空正文、方块、替换符或私用码。扩展汉字仍需字体支持。该结果仅为字符和目录检查，未逐篇对校底本。

李煜《谢新恩·樱花落尽春将困》（五代_nan_tang_2219469）正文仍有占位符，沿用缺文说明。纳兰词《菩萨蛮·回文》（清_nalan_ci_9687670）和《菩萨蛮·雾窗寒对遥天暮》（清_nalan_ci_5758864）正文相同，题名不同。保留两条记录及关联，待查证来源后再决定展示方式。
