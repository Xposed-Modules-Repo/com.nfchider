# 更新日志

## 2.0
- 重构为 libxposed API 102 原生模块，不再依赖旧版 XposedBridge。
- 拦截 `ContextImpl.getSystemService("nfc")`、`NfcAdapter` 静态工厂与 `NfcManager.getDefaultAdapter()`，统一返回 `null`。
- 过滤 `PackageManager.hasSystemFeature` 与 `PackageManager.getSystemAvailableFeatures` 中的 NFC 特性。
- 按应用作用域生效：在 LSPosed 中勾选目标应用并重启该应用即可。
- 最低支持 Android 10（minSdk 29）。
