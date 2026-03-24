# Android 客户端详细设计

## 1. 技术栈

- 语言：`Kotlin`
- UI：`Jetpack Compose`
- 播放器：`Media3 ExoPlayer`
- 本地数据库：`Room`
- 网络请求：`Retrofit + OkHttp`
- 后台任务：`WorkManager`
- JSON：`kotlinx.serialization` 或 `Moshi`

## 2. 模块划分

```text
app
core/common
core/network
core/database
core/player
core/files
data/video
data/subtitle
data/job
domain
feature/home
feature/import
feature/jobs
feature/player
feature/settings
worker
```

## 3. 页面设计

### 3.1 首页

展示内容：
- 最近导入视频列表
- 字幕状态
- 最近播放时间
- 进入播放页按钮

操作：
- 选择新视频
- 查看任务列表
- 进入设置页

### 3.2 导入页

展示内容：
- 文件名
- 文件大小
- 视频时长
- 指纹计算进度
- 字幕命中结果

操作：
- 生成字幕
- 取消任务
- 直接进入播放页

### 3.3 任务页

展示内容：
- 上传中
- 排队中
- 识别中
- 翻译中
- 生成字幕中
- 失败原因

操作：
- 重试
- 删除失败任务

### 3.4 播放页

展示内容：
- 视频画面
- 中文字幕层
- 当前字幕状态提示
- 字幕偏移设置
- 播放控制条

操作：
- 播放/暂停
- 拖动进度
- 改变倍速
- 调整字幕延迟
- 开关字幕

## 4. 播放器设计

使用 `ExoPlayer` 管理播放状态：
- 通过 `setMediaItem` 加载本地 `Uri`
- 通过 `prepare` 预加载
- 使用 `playWhenReady` 管理自动播放
- 监听 `onPlaybackStateChanged`
- 监听 `onIsPlayingChanged`
- 监听 `onPositionDiscontinuity` 处理 `seek`

V1 不依赖播放器内置字幕轨，原因：
- 字幕来自自定义 JSON
- 需要支持用户偏移调节
- 后续需要支持单双语切换
- 自绘字幕层更可控

## 5. 字幕同步引擎

### 5.1 输入

- 当前播放位置 `currentPosition`
- 字幕偏移 `offsetMs`
- 有序字幕列表 `cues`

### 5.2 输出

- 当前需要显示的字幕文本
- 是否应该清屏

### 5.3 查找策略

- 优先判断是否仍处于当前 cue
- 小范围移动时使用邻近扫描
- 大范围跳播时使用二分查找
- 若时间落在字幕空窗区，则不显示字幕

### 5.4 数据结构

```kotlin
data class SubtitleCue(
    val index: Int,
    val startMs: Long,
    val endMs: Long,
    val textZh: String,
    val textJa: String? = null
)
```

### 5.5 同步周期

- 普通播放中每 `150ms` 轮询一次
- 用户执行 `seek` 后立即重新计算
- 字幕为空时降低计算频率，节省资源

## 6. 本地缓存设计

Room 表：
- `video_asset`
- `subtitle_track`
- `subtitle_job`

大段字幕数据不存 Room，改存文件：

```text
files/subtitles/{trackId}.json
```

优点：
- 解析简单
- 减少数据库行数
- 便于后续导出

## 7. 指纹计算

目标：
- 快速判断是否为同一视频
- 避免整文件哈希过慢

策略：
- 读取文件大小
- 读取时长
- 读取文件头部 `4MB`
- 读取文件尾部 `4MB`
- 组合为唯一指纹字符串

## 8. 后台任务设计

使用 `WorkManager` 管理：
- `GenerateSubtitleWorker`
- `PollJobWorker`
- `DownloadSubtitleWorker`

其中长任务需要前台通知：
- 上传视频时进入前台任务
- 轮询任务时可根据时长决定是否保持前台

## 9. ViewModel 划分

- `HomeViewModel`
- `ImportViewModel`
- `JobsViewModel`
- `PlayerViewModel`
- `SettingsViewModel`

`PlayerViewModel` 负责：
- 播放器状态
- 字幕同步状态
- 偏移调节
- 字幕开关

## 10. 客户端异常处理

- 文件读取失败：提示重新选择
- 网络上传失败：支持重试
- 服务端处理失败：展示失败原因
- 字幕文件损坏：清理缓存重新下载
- 应用被系统回收：恢复任务状态

## 11. 关键 UI 状态

- `NoSubtitle`
- `CheckingCache`
- `Uploading`
- `Processing`
- `Ready`
- `Failed`

播放页需要清晰区分：
- 视频可以播放但字幕仍在生成
- 视频和字幕都已就绪
- 当前字幕加载失败
