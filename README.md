# NFC Hider

LSPosed 模块：对作用域内选中的应用隐藏 NFC 硬件。基于 libxposed API 102，支持 Android 10+（minSdk 29）。

- Telegram：https://t.me/mccrlab
- [@mccrlab](https://t.me/+IGwB88cAByY2NGNk)
- Issue：https://github.com/furina707/com.nfchider/issues

## 工作原理

对 LSPosed 作用域内的目标应用 Hook 以下入口：

1. `ContextImpl.getSystemService("nfc")` → `null`
2. `NfcAdapter` 的静态工厂方法 → `null`
3. `NfcManager.getDefaultAdapter()` → `null`
4. `PackageManager.hasSystemFeature("*nfc*")` → `false`
5. `PackageManager.getSystemAvailableFeatures()` → 移除所有 NFC 特性

在 LSPosed 中启用模块，勾选目标应用，重启目标应用即可生效。

## 仓库结构

| 路径 | 作用 |
| --- | --- |
| `src/NfcHook.java` | 模块入口（`XposedModule` 子类） |
| `src/AndroidManifest.xml` | 唯一 manifest 源，声明 `XposedProvider` |
| `src/res/values/strings.xml` | 模块名称与描述（LSPosed 显示用） |
| `src/META-INF/xposed/java_init.list` | 模块入口类列表（打进 APK） |
| `src/META-INF/xposed/module.prop` | libxposed 模块配置（`minApiVersion` / `targetApiVersion`） |
| `module.prop` | 模块发布元数据（名称、版本、versionCode），构建时读取版本号 |
| `SUMMARY` | Xposed-Modules-Repo 首页摘要（单行） |
| `CHANGELOG.md` | 更新日志，Release 说明取自对应版本小节 |
| `scripts/build.sh` | 纯命令行构建脚本（无 Gradle） |
| `scripts/release.sh` | 按 Xposed-Modules-Repo 规范发布 Release |

## 发布格式（Xposed-Modules-Repo）

参考 [Xposed-Modules-Repo/submission](https://github.com/Xposed-Modules-Repo/submission)：

- Release Tag：`<versionCode>-<versionName>`，由 `module.prop` 自动推导（例如 `2-2.0`）
- Release Title：`<versionName>`
- Release 说明：`CHANGELOG.md` 中 `## <versionName>` 小节
- Release 资产：`NfcHider-v<versionName>-<versionCode>-release.apk`
- 仓库文件：`README.md` + `SUMMARY` + `module.prop`

工作流 `.github/workflows/build.yml` 行为：

- push 到 `main` / `master`、PR：只构建并上传 artifact
- push 任意 tag：构建后校验 tag 是否等于 `<versionCode>-<versionName>`，通过才创建/更新 Release
- 手动 `workflow_dispatch` 且勾选 `publish`：用当前 `module.prop` 的版本号创建/更新 Release
- 配置了 `XPOSED_REPO_TOKEN` secret 时，Release 与 `README.md`、`SUMMARY`、`module.prop`、`CHANGELOG.md` 会发布/同步到 `Xposed-Modules-Repo/com.nfchider`（tag 在目标仓库从 `main` 创建），并把同一个 Release（同资产）镜像到当前仓库 `furina707/com.nfchider`；未配置时只发布到当前仓库。

`XPOSED_REPO_TOKEN` 需要是对 `Xposed-Modules-Repo/com.nfchider` 有 `contents: write` 权限的 token（当前仓库已配置）。

## 签名配置

在仓库 Settings → Secrets and variables → Actions 中配置以下 secrets（缺省时会生成临时 debug 签名，仅适合测试，无法覆盖安装之后不同构建的版本）：

| Secret | 说明 |
| --- | --- |
| `KEYSTORE_BASE64` | 签名 keystore 的 Base64 文本（`base64 -w0 keystore.jks`） |
| `KEYSTORE_PASSWORD` | keystore 密码 |
| `KEY_ALIAS` | key 别名 |
| `KEY_PASSWORD` | key 密码（可选，默认同 keystore 密码） |

## 本地命令行构建

依赖：JDK 17+（`javac`、`jar`、`keytool`）、Android SDK `platforms;android-36` 与 `build-tools;36.0.0`、`curl`、`unzip`。

```bash
export ANDROID_HOME=/path/to/android-sdk
bash scripts/build.sh
# 产物：build/dist/NfcHider-v2.0-2-release.apk
```

本地发布（需 `gh` 已登录，先把 APK 放到 `dist/`）：

```bash
mkdir -p dist && cp build/dist/*.apk dist/
bash scripts/release.sh
# 发布到模块仓库：
RELEASE_REPO=Xposed-Modules-Repo/com.nfchider GH_TOKEN=<token> bash scripts/release.sh
```

## 发布新版本

1. 修改 `module.prop` 的 `version` 与 `versionCode`，在 `CHANGELOG.md` 增加对应 `## <version>` 小节。
2. 提交并推送。
3. 打 tag：`git tag 2-2.0 && git push origin 2-2.0`（格式固定为 `<versionCode>-<versionName>`）。
   工作流会构建 APK、校验 tag 并创建 Release。
