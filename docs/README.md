# 项目文档

这里维护面向开发者和贡献者的长期文档。内容以当前源码为准，不保留工具生成的元数据和重复分析。

- [Android 构建与签名](build.md)
- [古文阅读与校勘产品设计](reading-design.md)
- [数据检测、离线校勘与旧库升级实现](edition.md)
- [项目沿革](../README.md#项目沿革) · [产品路线图与维护计划](../TODO.md#产品路线图)
- [架构说明](architecture.md)：[离线数据流](architecture.md#离线数据流)、Android 端的分层、依赖方向和主要模块
- [数据与 API](data-and-api.md)：数据库生成、首次下载、增量更新和服务端接口
- [开发指南](development.md)：环境要求、构建方式、配置约定和修改入口
- [服务端部署](../server/README.md)：数据转换、FastAPI 服务和部署说明

文档随代码一起维护。涉及接口、数据库结构或模块职责的变更，应在同一个 Pull Request 中更新对应文档。

- [GitHub Release、压缩数据库与本地导入](github-release.md)
