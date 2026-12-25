# V2修改版

加入动态效果，三种连接方式快速切换，自动筛选前五最快节点。

## 说明

- 基于 [2dust/v2rayNG](https://github.com/2dust/v2rayNG) 2.3.15（上游提交 `57907cf354d9769200ed4717b4430d605abe0952`）的定制版本。
- 定制内容：驾驶舱主页、动态线条效果、直连/全局/规则快捷切换、节点延迟及最快五节点筛选、底部启动控制条、应用名称“V2修改版”和黑白圆环图标。
- 源码位于仓库根目录（`app/`、`gradle/` 等），APK 位于仓库根目录 `V2修改版_arm64-v8a.apk`，也可在 [Releases](https://github.com/hajimiha177-boop/V2-Modified/releases) 下载。

## 构建

构建环境：JDK 21、Android SDK Platform 37.0、Build Tools 36.0.0。在仓库根目录执行：

```bash
export ANDROID_HOME=/你的/android-sdk路径
export ANDROID_SDK_ROOT="$ANDROID_HOME"
./gradlew :app:testPlaystoreDebugUnitTest
./gradlew :app:assemblePlaystoreRelease -PABI_FILTERS=arm64-v8a
```

输出目录：`app/build/outputs/apk/playstore/release/`。源码包保留了构建所需的 `libv2ray.aar` 和 arm64-v8a 原生库；不包含本次 APK 的签名私钥。

## 来源与许可

本项目基于 2dust/v2rayNG 上游项目。上游源码及相关组件仍适用各自原有许可条款；分发或修改时请查阅上游项目及其依赖的许可说明。`libv2ray.aar` 来自 AndroidLibXrayLite v26.10.31 对应官方发布版本。
