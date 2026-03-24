package com.zhizpeng.mobileaudioassistant

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhizpeng.mobileaudioassistant.ui.AppScreen
import com.zhizpeng.mobileaudioassistant.ui.AppViewModel
import com.zhizpeng.mobileaudioassistant.ui.screens.DebugScreen
import com.zhizpeng.mobileaudioassistant.ui.screens.HomeScreen
import com.zhizpeng.mobileaudioassistant.ui.screens.ImportScreen
import com.zhizpeng.mobileaudioassistant.ui.screens.JobsScreen
import com.zhizpeng.mobileaudioassistant.ui.screens.PlayerScreen
import com.zhizpeng.mobileaudioassistant.ui.screens.SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioAssistantApp(viewModel: AppViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.onVideoPicked(uri)
            }
        }
    )

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissError()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(state.currentScreen.title) },
                navigationIcon = {
                    if (state.currentScreen != AppScreen.Home) {
                        IconButton(onClick = viewModel::openHome) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBack,
                                contentDescription = "返回"
                            )
                        }
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::openDebug) {
                        Text("调试")
                    }
                    IconButton(onClick = viewModel::openSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "设置"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.currentScreen == AppScreen.Home || state.currentScreen == AppScreen.Import) {
                FloatingActionButton(
                    onClick = { filePickerLauncher.launch(arrayOf("video/mp4")) }
                ) {
                    Text("选片")
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.currentScreen) {
                AppScreen.Home -> HomeScreen(
                    state = state,
                    onPickVideo = { filePickerLauncher.launch(arrayOf("video/mp4")) },
                    onOpenJobs = viewModel::openJobs,
                    onOpenSettings = viewModel::openSettings,
                    onSelectRecentVideo = viewModel::reopenRecentVideo,
                )

                AppScreen.Import -> ImportScreen(
                    state = state,
                    onPickVideo = { filePickerLauncher.launch(arrayOf("video/mp4")) },
                    onGenerateSubtitle = viewModel::generateSubtitle,
                    onOpenPlayer = viewModel::openPlayer,
                    onOpenJobs = viewModel::openJobs,
                )

                AppScreen.Jobs -> JobsScreen(
                    jobs = state.jobs,
                    onBackToImport = viewModel::openImport,
                )

                AppScreen.Player -> PlayerScreen(
                    video = state.currentVideo,
                    subtitleDocument = state.currentTrack,
                    subtitleEnabled = state.settings.subtitlesEnabled,
                    offsetMs = state.settings.defaultOffsetMs.toLong(),
                    statusMessage = state.importProgress.message,
                    onBack = viewModel::openImport,
                    onOffsetChanged = viewModel::updateDefaultOffsetMs,
                    onToggleSubtitle = viewModel::setSubtitleEnabled,
                )

                AppScreen.Settings -> SettingsScreen(
                    settings = state.settings,
                    onServerBaseUrlChanged = viewModel::updateServerBaseUrl,
                    onOffsetChanged = viewModel::updateDefaultOffsetMs,
                    onToggleSubtitle = viewModel::setSubtitleEnabled,
                )

                AppScreen.Debug -> DebugScreen(
                    state = state,
                    onApplyPreset = viewModel::applyDebugPreset,
                    onOpenHome = viewModel::openHome,
                )
            }
        }
    }
}
