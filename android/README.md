# Android 原型

在 Android Studio 中打开本目录。项目原有的 Android Gradle Plugin 为 3.4.1，Gradle 为 5.1.1，`compileSdkVersion` 为 29。命令行构建应使用 JDK 8，并在 Android Studio 配置对应 SDK。项目内包含 Gradle Wrapper。

Firebase 集成需要开发者自行提供 `app/google-services.json`，并配置自己的 Firebase 项目。Android Studio 会在本机生成 `local.properties`。签名材料及已打包的 APK 和 AAB 由各发布者在本机维护。

当前目录归档原型的 Java、布局和资源。登录和分析流程使用 Android 原有的演示逻辑。受 JCenter 等旧依赖源和系统权限变化影响，实际构建和真机行为需要单独验证。
