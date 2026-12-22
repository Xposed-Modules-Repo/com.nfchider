# 更新日志

## 1.2
- 新增小程序 JSAPI 层拦截，补齐此前 Android 层 hook 的漏网点：
  - `enableNFC`（`com.alibaba.ariver.commonability.nfc.jsapi.NFCBridgeExtension`）回调 `{success:false, errorCode:"NFC_NOT_SUPPORTED"}`。支付宝「碰一下」NPassPorter 容器据此计算 `clientSupport.nfcSupported`，此前未拦导致其仍上报 `SUPPORT`。
  - `getNFCState` 回调 `{support:{NFC:false}, available:{NFC:false}}`。希望智签插件据此生成 `phoneContext`，此前未拦导致 `support.NFC=true`。
- 两个 JSAPI 均以反射定位回调与 JSON 类型，不引入支付宝/fastjson 编译依赖；仅对支付宝进程生效。

## 2.1
- 新增小程序 JSAPI 层拦截，补齐此前 Android 层 hook 的漏网点：
  - `enableNFC`（`com.alibaba.ariver.commonability.nfc.jsapi.NFCBridgeExtension`）回调 `{success:false, errorCode:"NFC_NOT_SUPPORTED"}`。支付宝「碰一下」NPassPorter 容器据此计算 `clientSupport.nfcSupported`，此前未拦导致其仍上报 `SUPPORT`。
  - `getNFCState` 回调 `{support:{NFC:false}, available:{NFC:false}}`。希望智签插件据此生成 `phoneContext`，此前未拦导致 `support.NFC=true`。
- 两个 JSAPI 均以反射定位回调与 JSON 类型，不引入支付宝/fastjson 编译依赖；仅对支付宝进程生效。

## 2.0
- 重构为 libxposed API 102 原生模块，不再依赖旧版 XposedBridge。
- 拦截 `ContextImpl.getSystemService("nfc")`、`NfcAdapter` 静态工厂与 `NfcManager.getDefaultAdapter()`，统一返回 `null`。
- 过滤 `PackageManager.hasSystemFeature` 与 `PackageManager.getSystemAvailableFeatures` 中的 NFC 特性。
- 按应用作用域生效：在 LSPosed 中勾选目标应用并重启该应用即可。
- 最低支持 Android 10（minSdk 29）。
