# 数据来源

本项目不在 Git 仓库中直接提交生成的诗词数据库。`server/data_converter.py` 可以将以下来源转换为 SQLite：

- [chinese-poetry/chinese-poetry](https://github.com/chinese-poetry/chinese-poetry)
- 上游许可证：MIT
- 上游版权：Copyright (c) 2016 JackeyGao

完整的上游许可证声明保留在本仓库的 `NOTICE` 中。

数据库通过独立 GitHub Release 分发，不提交进 Git。发布说明和校验清单记录
上游 commit、本项目打包脚本 commit、数据库 SHA-256 与来源核验范围；
获取日期或生成日期无法精确确认时明确标注，不以接收日期替代。

提交新的数据来源时，必须同时记录来源地址、版本或提交哈希、许可证、版权声明和转换规则。古典作品正文可能属于公版，但现代整理、注释、翻译和赏析仍可能具有独立版权；未经明确授权的数据不得加入发布数据库。

## 已接收的本地数据快照（2026-11-07）

维护者提供了 `server/poetry.db` 及对应的历史源仓库目录。所提供源仓库 HEAD 为
`909646524737b70544ee7ae17cb76868a0bc8a55`，提交时间为 2025-04-02 17:42:19 +08:00，
远端为上述 chinese-poetry 官方仓库，工作区没有未提交修改。

数据库生成时间据维护者回忆约为 2026 年 5 月，原始数据获取日期未知。
数据库 SHA-256 为 `500dfab1453d1ebfc73c8ec2dfd565560fe6ccf4e810c3dd4db133a491169262`。
来源关联依据为维护者提供的历史 checkout，尚未从该快照重新转换验证，不能声称逐字节可复现。
数据包已发布到 [data-2026-11-07](https://github.com/nalansitan/chinese-poetry-android/releases/tag/data-2026-11-07)，
随附 NOTICE、来源清单与校验报告。
2026-11-07 对比更新后上游 commit `b8594f81a89752241442f2ce267d6f66f96704ee`，
仅 `loader/data_loader.py` 存在净变化，没有数据文件变更，因此继续使用原数据库。
详细计数、校验结果及包清单见 [发布记录](docs/github-release.md)。

## 离线校勘第 1 版

随 APK 分发的[数据和声明](server/editions/)由 Android 与 Python 共用。MIT 全文及 JackeyGao 的版权声明随包放在 `assets/NOTICE`。

| 来源 | 版本和用途 |
| --- | --- |
| [chinese-poetry · 蒙学/guwenguanzhi.json](https://github.com/chinese-poetry/chinese-poetry/blob/b8594f81a89752241442f2ce267d6f66f96704ee/蒙学/guwenguanzhi.json) | MIT，commit `b8594f81a89752241442f2ce267d6f66f96704ee`。原文件 SHA-256 为 `ba10ec02849d58bebcc8da575dda3da07a1123e2a31dab3f734acd95d48c5cac`。提取 12 卷 222 篇的篇名、署名、卷名、出处、段落，不含简介。 |
| [chinese-poetry · 宋词](https://github.com/chinese-poetry/chinese-poetry/tree/909646524737b70544ee7ae17cb76868a0bc8a55/宋词) | MIT，原文取自上文所述 data-2026-11-07 发布库。保留三篇校改前全文作为精确匹配条件。 |
| [bgc2017 提交的 Issue #261](https://github.com/chinese-poetry/chinese-poetry/issues/261) | 2023-04-24 更新的正文，UTF-8 SHA-256 为 `04411ff5a0695fa3db7ec65338a4f64e04fea55b1dca416004d624d554b1a47d`。仅供离线定位和核查，未将 Issue 全文、候选清单或评论加入发布包。 |

《古文观止》使用 opencc-python-reimplemented 0.1.7 的 t2s 转简，按原序保留段落。拆分朝代和作者，去掉朝代结尾的“代”、署名末尾的“ 撰”和李密名前的“西晋·”。作者及时代沿用来源标注，未逐篇考订。卷五《滑稽列传》的“鞠”后有私用码 U+E031，按[《史记》卷一百二十六点校本](https://zh.wikisource.org/wiki/史記_(維基文庫點校本)/卷126)采用“跽”字，[三家注本](https://ctext.org/wiki.pl?chapter=85277&if=gb&remap=gb)该处另作“𦜕”。

### 宋词首批选字依据

- 寇准《江南春》“离肠远”改为“离肠断”，参见[《词综》卷四](https://zh.wikisource.org/wiki/詞綜_(四庫全書本)/卷04)。
- 柳永《征部乐》“长是初相识”改为“长似初相识”，参见[古诗文网所载词文](https://www.gushiwen.cn/mingju/juv_9e09c4bfb448.aspx)。
- 欧阳修《渔家傲》“叶里黄骊”改为“叶里黄鹂”，参见[内蒙古新闻网转载版本](https://china.nmgnews.com.cn/system/2020/06/22/012932310.shtml)。

以上链接仅作选字参考，未引入站点的现代译文、注释或赏析。未打包其他宋词项目的数据库。新增修订须记录底本、原句、改句和查证链接，具体流程见[实现文档](docs/edition.md)。

## 内置扩展汉字字体

[遍黑体 Plangothic V2.9.5795](https://github.com/Fitzgerald-Porthmouth-Koenigsegg/Plangothic_Project/releases/tag/V2.9.5795) 的静态 P1、P2 字形按 SIL Open Font License 1.1 使用。Copyright (c) 2024 by Fitzgerald P. Köeingsegg. All rights reserved. [许可全文](app/src/main/assets/Plangothic-OFL.txt)随 APK 分发。派生字体更名为 Poetry Rare Han，以同一 OFL 许可发布。生成脚本固定校验两个上游字体的 SHA-256，只提取正文、标题和作者用到的扩展区轮廓，未修改原文字形编码。

《小蓬莱歌》保留上游原字“王𡌴”。[搜韵所录《全宋诗》](https://www.sou-yun.cn/PoemIndex.aspx?author=29537&dynasty=Song)作王埴，正文亦有多处缺文。只做对照，未用该站数据覆盖原文。

## 缺文说明（内置修订 2）

[缺文注释规则](server/editions/gap-notes-v2.sql)由本项目撰写。正文中的方块只证明当前数据缺字。未逐篇核验的记录不推断失传原因。

- 王𡌴《小蓬莱歌》参考[搜韵所录《全宋诗》王埴条](https://www.sou-yun.cn/PoemIndex.aspx?author=29537&dynasty=Song)。该条篇末引清光绪《处州府志》卷二十六。尚未直接核验府志原书影像。
- 许浑《金谷怀古》参考[《御定全唐诗》许浑卷次](https://ctext.org/wiki.pl?chapter=476629&if=gb)的题下注记，并与库中杜牧名下同题诗对读，未据另一版本补入末联。
