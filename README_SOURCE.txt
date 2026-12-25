V2修改版 — 源码与构建说明

项目基础：2dust/v2rayNG 2.3.15（上游提交 57907cf354d9769200ed4717b4430d605abe0952）。此源码包包含定制的驾驶舱主页、动态线条效果、直连/全局/规则快捷切换、节点延迟及最快五节点筛选、底部启动控制条、应用名称“V2修改版”和黑白圆环图标。

构建环境：JDK 21、Android SDK Platform 37.0、Build Tools 36.0.0。请在项目根目录执行：

  export ANDROID_HOME=/你的/android-sdk路径
  export ANDROID_SDK_ROOT="$ANDROID_HOME"
  ./gradlew :app:testPlaystoreDebugUnitTest
  ./gradlew :app:assemblePlaystoreRelease -PABI_FILTERS=arm64-v8a

输出目录：app/build/outputs/apk/playstore/release/。源码包保留了构建所需的 libv2ray.aar 和 arm64-v8a 原生库；不会包含本次 APK 的签名私钥。

来源与许可：本项目基于 2dust/v2rayNG 上游项目。上游源码及相关组件仍适用各自原有许可条款；分发或修改时请查阅上游项目及其依赖的许可说明。libv2ray.aar 来自 AndroidLibXrayLite v26.10.31 对应官方发布版本。
