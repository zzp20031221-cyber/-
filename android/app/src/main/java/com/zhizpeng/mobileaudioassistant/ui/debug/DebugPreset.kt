package com.zhizpeng.mobileaudioassistant.ui.debug

import com.zhizpeng.mobileaudioassistant.ui.AppScreen

enum class DebugPreset(
    val label: String,
    val description: String,
    val targetScreen: AppScreen,
) {
    HomeEmpty(
        label = "空首页",
        description = "无最近视频的初始首页。",
        targetScreen = AppScreen.Home,
    ),
    HomeRecent(
        label = "首页-有历史视频",
        description = "展示最近导入视频卡片。",
        targetScreen = AppScreen.Home,
    ),
    ImportIdle(
        label = "导入-待生成",
        description = "已选视频但尚未命中字幕。",
        targetScreen = AppScreen.Import,
    ),
    ImportProcessing(
        label = "导入-处理中",
        description = "展示上传/转写中的进度状态。",
        targetScreen = AppScreen.Import,
    ),
    ImportFailed(
        label = "导入-失败",
        description = "展示字幕生成失败态和错误提示。",
        targetScreen = AppScreen.Import,
    ),
    ImportReady(
        label = "导入-已就绪",
        description = "命中字幕缓存，可直接播放。",
        targetScreen = AppScreen.Import,
    ),
    JobsList(
        label = "任务页",
        description = "查看处理中与失败任务列表。",
        targetScreen = AppScreen.Jobs,
    ),
    PlayerReady(
        label = "播放器",
        description = "带字幕的播放器预演页面。",
        targetScreen = AppScreen.Player,
    ),
    SettingsPage(
        label = "设置页",
        description = "查看服务端地址与偏移调节。",
        targetScreen = AppScreen.Settings,
    ),
}
