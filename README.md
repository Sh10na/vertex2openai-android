# Vertex2OpenAI Android APK

把 [vertex2openai](https://github.com/bad-woman/vertex2openai) 这个 Python 服务端
打包成 Android APK，装到手机上直接跑，不依赖电脑。

## 它是怎么工作的

- 用 **Chaquopy 16** 把 Python 3.13 运行时嵌进 APK
- APK 启动时拉起一个**前台服务**，在 `127.0.0.1:7860` 跑 uvicorn
- 主界面是一个 WebView，直接加载 `http://127.0.0.1:7860/`（就是控制台）
- Python 代码在构建时从上游仓库拉取，不放进本仓库（保持仓库干净、自动跟进上游）

## 怎么构建

1. 在 GitHub 上新建一个空仓库
2. 把本目录推上去：

```bash
git init
git add .
git commit -m "init android wrapper"
git branch -M main
git remote add origin https://github.com/<你的用户名>/<仓库名>.git
git push -u origin main
```

3. 打开仓库的 **Actions** 页，等 `Build APK` 跑完（约 15~25 分钟）
4. 点进那次运行，底部 **Artifacts** 下载 `vertex2openai-apk`
5. 解压得到 `app-debug.apk`，传到手机安装

## 关键依赖处理

`pydantic-core` 是 Rust 写的原生扩展，PyPI 上没有 Android 官方轮子。这里的做法是：

- **pydantic 锁到 2.13.4**（上游要求 `>=2.9.0`，满足）
- 对应 `pydantic-core==2.46.4`
- 从 **Flet 的索引** `https://pypi.flet.dev/` 拿
  `pydantic_core-2.46.4-1-cp313-cp313-android_24_arm64_v8a.whl`
  （Flet 的 Android 支持本身就基于 Chaquopy，轮子通用）

如果上游以后把 pydantic 提到更高版本，需要同步调整这里的两行：

```kotlin
install("pydantic==2.13.4")   // app/build.gradle.kts
options("--extra-index-url", "https://pypi.flet.dev/")
```

## 已知限制

- **只支持 arm64-v8a**（现代手机都是；模拟器 x86_64 跑不了）
- **API 24+**（Android 7.0 以上）
- 首次启动要等 Python 初始化，WebView 会重试几次才加载出来
- 后台保活依赖前台服务；国产 ROM（MIUI/EMUI/ColorOS）需要手动给「自启动」和「后台运行」权限
- 数据存在 App 私有目录 `filesDir`，卸载即清空

## 改密码

`app/src/main/java/com/vertex2openai/ServerService.kt` 里：

```kotlin
private const val API_KEY = "123456"
private const val PORT = 7860
```

改完重新构建。
