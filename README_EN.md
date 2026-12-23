<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="80" height="80" alt="古诗词">
</p>
<h1 align="center">Classical Chinese Poetry for Android</h1>

[简体中文](README.md) · **English**

[![CI](https://github.com/nalansitan/chinese-poetry-android/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/nalansitan/chinese-poetry-android/actions/workflows/ci.yml) [![APK](https://img.shields.io/github/v/release/nalansitan/chinese-poetry-android?filter=v*&label=APK)](https://github.com/nalansitan/chinese-poetry-android/releases/latest) [![MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**[Download APK](https://github.com/nalansitan/chinese-poetry-android/releases/latest) · [Offline collection](https://github.com/nalansitan/chinese-poetry-android/releases/tag/corpus-2026-12-23-02) · [Report a correction](https://github.com/nalansitan/chinese-poetry-android/issues/new?template=correction.yml) · [Changelog](CHANGELOG.md)**

Read, search and bookmark classical Chinese poetry and prose offline on Android 7.0 or later.

<p align="center">
  <a href="docs/screenshots/home.png"><img src="docs/screenshots/home.png" width="24%" alt="Daily poem"></a>
  <a href="docs/screenshots/search.png"><img src="docs/screenshots/search.png" width="24%" alt="Search by line"></a>
  <a href="docs/screenshots/tang.png"><img src="docs/screenshots/tang.png" width="24%" alt="Tang poetry by Zhang Ji"></a>
  <a href="docs/screenshots/song.png"><img src="docs/screenshots/song.png" width="24%" alt="Song lyrics by Su Shi"></a>
  <br>
  <sub>Daily poem · Search by line · Tang poetry by Zhang Ji · Song lyrics by Su Shi</sub>
</p>

<details>
<summary>📸 <strong>Click to view 6 more screenshots</strong> · Discover, library, prose, favorites, history and settings</summary>

<p align="center">
  <a href="docs/screenshots/discover.png"><img src="docs/screenshots/discover.png" width="32%" alt="Discover"></a>
  <a href="docs/screenshots/library.png"><img src="docs/screenshots/library.png" width="32%" alt="Library"></a>
  <a href="docs/screenshots/article.png"><img src="docs/screenshots/article.png" width="32%" alt="Classical prose"></a>
  <br>
  <sub>Discover · Library · Classical prose</sub>
</p>

<p align="center">
  <a href="docs/screenshots/favorites.png"><img src="docs/screenshots/favorites.png" width="32%" alt="Favorites"></a>
  <a href="docs/screenshots/history.png"><img src="docs/screenshots/history.png" width="32%" alt="Reading history"></a>
  <a href="docs/screenshots/settings.png"><img src="docs/screenshots/settings.png" width="32%" alt="Settings"></a>
  <br>
  <sub>Favorites · Reading history · Settings</sub>
</p>

</details>

Remember a line but not the title? Search for **月落乌啼** (“the moon sets, a crow calls”) to find Zhang Ji’s *Night Mooring by Maple Bridge* (枫桥夜泊). The app interface and the texts are in Chinese.

## Start reading

1. Download the APK from the [app release](https://github.com/nalansitan/chinese-poetry-android/releases/latest) and install it on Android 7.0 or later.
2. On first launch, download the collection in the app. For an offline setup, transfer [poetry.db.gz](https://github.com/nalansitan/chinese-poetry-android/releases/download/corpus-2026-12-23-02/poetry.db.gz) (about 60 MiB) to your phone. Choose **从本地导入数据包** (import a local data package) and select the file without extracting it.
3. Tap the magnifying glass to search by title, author or line. Separate keywords with spaces. To follow a book in order, open **古文观止** (*Guwen Guanzhi*), a collection of 222 prose works in 12 volumes. The first piece is 郑伯克段于鄢, shown above.

**全部典籍** (Library) brings together the Four Books, *Songs of Chu*, poetry collections and six themed selections of prose. Try **亭台楼阁** for the *Preface to the Pavilion of Prince Teng* (滕王阁序).

## Keep your library up to date

App and collection releases are separate. Install the new APK over the existing app and keep its data to preserve favorites and reading history. Collection `2026122302` requires v1.4 or later. If you use v1.2 or v1.3, upgrade the app first. If you already have that collection, v1.5 needs no new download.

Use **设置 → 检查数据更新** (Settings → Check for data updates). The app checks the signed manifest, app compatibility and file digest before merging works by ID. View both version histories offline under **我的 → 关于 → 更新历史**.

## Texts and corrections

Most texts come from [chinese-poetry](https://github.com/chinese-poetry/chinese-poetry). Collection `2026122302` contains 341,856 records, including fragments and variant readings. Some works have no translation or commentary.

We document corrections and preserve unresolved gaps. For example, **〔缺2字〕** means the source has two placeholders. The actual length of the missing passage may differ. See an [editorial note in the app](docs/screenshots/notes-poem.png) and the [sources for local revisions](DATA_SOURCES.md).

[Report a possible error or variant](https://github.com/nalansitan/chinese-poetry-android/issues/new?template=correction.yml) with the title, author, passage and what you noticed. A scan, page number or link is welcome if you have one. For a missing glyph, a screenshot and phone model help distinguish a display problem from a gap in the source.

## Project history

I started `nalan-poetry` as a private project on April 8, 2026. I built the text converter and server first, then added database downloads and reading history on Android. On September 22, I [moved the project to this public repository](https://github.com/nalansitan/chinese-poetry-android/commit/a78b7c740295fe3925917da0f89bfd9f9ef008b2). Offline reading, search and favorites were already available.

| Release date (UTC+8) | Version | Milestone |
| --- | --- | --- |
| 2026-11-07 | [v1.2](https://github.com/nalansitan/chinese-poetry-android/releases/tag/v1.2) | Readers could download the collection from GitHub or import a local copy. |
| 2026-12-23 | [v1.3](https://github.com/nalansitan/chinese-poetry-android/releases/tag/v1.3) | *Guwen Guanzhi* introduced reading by volume, alongside notes on missing text. |
| 2026-12-23 | [v1.4](https://github.com/nalansitan/chinese-poetry-android/releases/tag/v1.4) | Collection updates gained app compatibility checks. Readers could report errors from the About screen. |
| 2026-12-23 | [v1.5](https://github.com/nalansitan/chinese-poetry-android/releases/tag/v1.5) | The library added themed reading lists and title aliases. Searching for 兰亭序 now finds 兰亭集序. |

[Full changelog](CHANGELOG.md) · [Product roadmap](TODO.md#产品路线图)

## Development and licensing

[Build guide](docs/build.md) · [Architecture diagram](docs/architecture.md#离线数据流) · [Contributing](CONTRIBUTING.md) · [Documentation](docs/README.md) (in Chinese)

The code uses the [MIT license](LICENSE). The bundled subset of [Plangothic](https://github.com/Fitzgerald-Porthmouth-Koenigsegg/Plangothic_Project) uses the [SIL Open Font License 1.1](app/src/main/assets/Plangothic-OFL.txt). See [text sources](DATA_SOURCES.md), [notices](NOTICE) and [privacy](PRIVACY.md).
