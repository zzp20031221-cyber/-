# 手机端音频助手

面向 `HarmonyOS 4 兼容 Android APK` 场景的日语视频中文字幕项目。

V1 当前范围：
- 仅支持 `Android App` 内播放本地 `mp4`
- 服务端生成 `ja -> zh-Hans` 字幕
- 客户端缓存字幕 JSON，并在播放页实时叠加
- 支持任务轮询与字幕偏移微调

## 当前仓库结构

```text
docs/      需求、设计、接口、计划文档
android/   Android 客户端初始工程
server/    FastAPI 服务端初始工程
```

## 已生成的初始代码

### Android

- Compose 单 `app` 模块工程骨架
- 文件选择、元数据读取、视频指纹计算
- 本地字幕 JSON 缓存
- 服务端缓存查询、上传建任务、轮询、下载字幕
- Media3 播放器页面和自绘中文字幕层
- Room 表结构草案、WorkManager 预留位

### Server

- FastAPI 入口与 `/v1` 路由
- 指纹查询、任务创建、任务状态查询、字幕获取接口
- 本地文件存储与任务状态机
- 进程内任务执行器，便于本地联调
- Celery 预留入口，后续可接 Redis / PostgreSQL / FFmpeg / Whisper / 翻译模型

## 启动说明

### Android

建议使用 Android Studio 打开 [android](/D:/占志鹏/desk/手机端音频助手/android)。

环境要求：
- JDK 17
- Android SDK 34+

开发调试建议：
- 看界面布局：直接使用 Compose Preview。当前首页、导入页、任务页、设置页、播放器页都已添加预览。
- 调交互逻辑：优先跑模拟器或真机 `debug` 包，与本地 `server` 联调。
- 调页面状态：App 顶部已增加“调试”入口，可进入开发调试页，一键切到首页/导入/任务/播放器/设置等内置场景。
- 最终安装到手机：等交互、接口、样式都确认后，再导出可安装 APK。

当前预览入口位于：
- [HomeScreen.kt](/D:/占志鹏/desk/手机端音频助手/android/app/src/main/java/com/zhizpeng/mobileaudioassistant/ui/screens/HomeScreen.kt)
- [ImportScreen.kt](/D:/占志鹏/desk/手机端音频助手/android/app/src/main/java/com/zhizpeng/mobileaudioassistant/ui/screens/ImportScreen.kt)
- [JobsScreen.kt](/D:/占志鹏/desk/手机端音频助手/android/app/src/main/java/com/zhizpeng/mobileaudioassistant/ui/screens/JobsScreen.kt)
- [SettingsScreen.kt](/D:/占志鹏/desk/手机端音频助手/android/app/src/main/java/com/zhizpeng/mobileaudioassistant/ui/screens/SettingsScreen.kt)
- [PlayerScreen.kt](/D:/占志鹏/desk/手机端音频助手/android/app/src/main/java/com/zhizpeng/mobileaudioassistant/ui/screens/PlayerScreen.kt)

预览假数据位于：
- [PreviewData.kt](/D:/占志鹏/desk/手机端音频助手/android/app/src/main/java/com/zhizpeng/mobileaudioassistant/ui/preview/PreviewData.kt)

开发调试页位于：
- [DebugScreen.kt](/D:/占志鹏/desk/手机端音频助手/android/app/src/main/java/com/zhizpeng/mobileaudioassistant/ui/screens/DebugScreen.kt)

### Server

在 [server](/D:/占志鹏/desk/手机端音频助手/server) 目录安装依赖后启动：

```bash
pip install -e .[dev]
uvicorn app.main:app --reload
```

## 文档索引

- [项目总览](/D:/占志鹏/desk/手机端音频助手/docs/00-项目总览.md)
- [V1 开发方案](/D:/占志鹏/desk/手机端音频助手/docs/01-V1开发方案.md)
- [开发前置与环境准备](/D:/占志鹏/desk/手机端音频助手/docs/02-开发前置与环境准备.md)
- [Android 客户端详细设计](/D:/占志鹏/desk/手机端音频助手/docs/03-Android客户端详细设计.md)
- [后端服务详细设计](/D:/占志鹏/desk/手机端音频助手/docs/04-后端服务详细设计.md)
- [接口与数据结构](/D:/占志鹏/desk/手机端音频助手/docs/05-接口与数据结构.md)
- [开发计划与里程碑](/D:/占志鹏/desk/手机端音频助手/docs/06-开发计划与里程碑.md)
- [测试验收与风险](/D:/占志鹏/desk/手机端音频助手/docs/07-测试验收与风险.md)
