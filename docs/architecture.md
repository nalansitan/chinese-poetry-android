# 架构说明

## 总览

Android 客户端使用 Kotlin 和 Jetpack Compose，整体采用 MVVM，并按表现层、领域层和数据层组织代码。Hilt 负责依赖注入，协程和 Flow 负责异步任务及状态流转。

```text
Compose UI
    ↓ 事件 / ↑ UiState
ViewModel
    ↓
Repository 接口（domain）
    ↓
Repository 实现（data）
    ├── Room / DataStore
    └── Retrofit / OkHttp
```

依赖应从外层指向抽象：表现层调用领域仓库接口，数据层实现接口并处理本地与远程数据。UI 不直接操作 DAO 或 Retrofit。

## 离线数据流

应用和数据包分别发布。下图展示官方数据包从制作到阅读的路径，可选的自建 API 见[数据与 API](data-and-api.md)。

```mermaid
flowchart TD
    subgraph build["构建与发布"]
        source["上游 JSON"] --> convert["data_converter.py 转换"]
        convert --> fresh["新建 SQLite 库"]
        base["历史发布底库"] --> revise["quality.py 在副本上应用校勘"]
        revise --> pack["检查完整性、压缩并计算摘要"]
        pack --> sign["签署版本清单"]
        sign --> release["GitHub 数据 Release"]
    end
    subgraph client["Android 客户端"]
        manifest["验证清单签名及最低应用版本"] --> download["下载兼容的数据包"]
        localFile["首次安装时选择本地包"] --> known["筛选应用已知的兼容版本"]
        download --> check["解压并核对 SHA-256、长度和 SQLite 完整性"]
        known --> check
        check --> mode{"已有数据库？"}
        mode -->|否| install["首次安装并适配 Room"]
        mode -->|是| merge["按作品 ID 在事务中合并"]
        install --> edition["应用内置校勘"]
        merge --> edition
        edition --> room["Room / SQLite"]
        room --> ui["离线搜索、阅读与收藏"]
    end
    release --> manifest
    release -->|手动传到手机| localFile
```

**旧库升级需要稳定的作品 ID。** 从上游重新转换得到的库与历史发布库使用不同的 ID，不能直接合并到老用户的库中。官方升级包沿用历史底库，合并时保留本地收藏和阅读活动。详见[两条构建路径](edition.md#两条构建路径)。

首次下载也可回退到 APK 配置的固定数据包。离线导入时，客户端从内置、已选择或已缓存的版本中匹配摘要，无须临时联网获取清单。

## 目录职责

```text
app/src/main/java/com/nalansitan/chinesepoetry/
├── data/
│   ├── local/          # Room 实体、DAO、数据库和 DataStore
│   ├── manager/        # 数据库下载、数据更新和应用更新
│   ├── remote/         # Retrofit 服务创建与 API 模型
│   └── repository/     # 领域仓库实现
├── di/                 # Hilt 模块
├── domain/
│   ├── model/          # 领域模型
│   └── repository/     # 仓库接口
└── presentation/
    ├── navigation/     # Compose 路由
    ├── ui/             # 页面、组件和主题
    ├── util/           # 展示层工具
    └── viewmodel/      # 页面状态与业务编排
```

## 本地数据

Room 数据库名为 `poetry.db`，包含：

- `PoemEntity`：诗词正文、分类、扩展内容和收藏状态；
- `AuthorEntity`：作者资料与作品数量；
- `UserActivityEntity`：用户阅读活动。

`OfflineEdition` 在非空数据库打开时应用内置内容包，以辅助表 `offline_editions` 记录修订。公开数据包通过 `DatabaseContentUpdater` 按 ID 合并，在线增量由 `DataUpdateRepository` 写入。两条路径均在事务内重新检查校勘，防止旧文覆盖修订。详见[校勘实现](edition.md)。

数据库兼容逻辑集中在 `DatabaseCompatibility` 和 `PoetryDatabase`。修改表结构时，应提供明确迁移并验证服务端生成的数据库能被当前客户端打开，避免继续依赖破坏性迁移。

DataStore 保存显示设置、数据版本、更新状态、搜索历史和服务器 URL。客户端不再保存服务器账号密码，应用数据备份默认关闭。

## 网络和依赖注入

`ApiServiceProvider` 根据默认构建配置或用户设置创建 Retrofit 服务。数据 API 和公开数据包下载均不附带认证头。首次初始化可独立使用固定的公开数据包 URL，或通过系统文件选择器导入。

Hilt 模块职责：

- `DatabaseModule`：数据库与 DAO；
- `NetworkModule`：API 服务提供者；
- `RepositoryModule`：领域接口和数据层实现的绑定。

## 导航

底部导航包含首页、发现、收藏和“我的”。诗词详情、诗词列表、搜索、设置及历史记录使用独立路由。新增页面时，应在 `Screen` 中定义路由，并由 `MainActivity` 统一组装导航图。

应用版本检查由 `GitHubReleaseSource` 直接读取公开 GitHub Releases，独立于可选的诗词更新 API。成功响应与 ETag 本地缓存，限流按服务端响应头退避；APK 使用公开附件 URL 下载。

应用更新提示由 `DataStoreManager.hasPendingAppUpdate` 同时检查待更新标记和缓存版本号，覆盖安装后会忽略已安装或更旧的版本。“我的”菜单将红点和标题放入同一行。设置页将更新说明放在独立滚动的弹窗内，说明长度不影响操作按钮的位置。

## v1.5 目录和搜索

`LibraryScreen` 从首页独立路由进入，复用 `PoemList`、分页和详情。常规分类沿用 `PoemType`。专题在 `Library.kt` 中维护名称和有序作品 ID 列表，构成随 APK 分发的多对多关联。古文名篇合并各专题并按首次出现顺序去重。卷次仍由作品的 chapter 提供。新专题只添加引用，校勘继续沿用原 ID，Room 表结构和数据库版本均不变。

`LibraryQueries.kt` 对专题绑定 ID，对《论语》和《孟子》绑定篇名顺序，用 CASE 排序。《孟子》《大学》《中庸》以 si_shu 和 chapter 分组。《楚辞》以 section 和 title 共同排序，区分同名篇。《幽梦影》只对官方五位顺序编号生成序号标题，其他 ID 沿用底库标题。别称只扩展古文篇名，查询参数全部绑定，每个关键词须匹配。按精确题名、别称、部分题名、作者、正文计分，同分用 ID 排序。`Poem.proseSource` 决定自然段横排和列表摘要。

`VersionsViewModel` 离线读取 releases.json，用 DatabaseDownloadManager.installedDataVersion() 获取已安装版本。数据库合并标记优先于安装偏好。签名清单可选 release_notes。只有在数据校验并安装成功后才按版本保存，未附说明的新版本显示占位提示。APK 与数据库分别演进，目录不触发数据下载。

独立包 .editiontest 使用官方底库运行 LibraryTest，校验目录条数、篇序、ID、常见乱码和别称排名。跨专题读写验证在 Room 事务中执行并回滚。EditionSearchTest 覆盖首页入口、四书、名篇、离线历史及长日志下的更新按钮。
