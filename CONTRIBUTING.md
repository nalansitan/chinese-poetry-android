# 贡献指南

发现诗文错误，欢迎直接[提交勘误](https://github.com/nalansitan/chinese-poetry-android/issues/new?template=correction.yml)。请写明篇名、作者、原句和疑点。参考版本、卷页和截图有助于核验。

提交代码变更前请遵循以下约定。

1. 从 `main` 创建主题分支；
2. 不提交数据库、APK、私钥和签名凭据、本地配置或真实服务凭据；
3. 为行为变更补充测试，并运行 `./gradlew test lint`；
4. 服务端变更运行 `cd server && poetry install && poetry run pytest`；
5. API、数据格式或架构变化同步更新 `docs/`；
6. Pull Request 说明动机、验证方式以及兼容性影响。

正式修订应注明可靠出处。新增第三方数据必须说明来源和许可证。
