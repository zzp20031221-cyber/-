package com.zhizpeng.mobileaudioassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleJob
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewContainer
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewData

@Composable
fun JobsScreen(
    jobs: List<SubtitleJob>,
    onBackToImport: () -> Unit,
) {
    if (jobs.isEmpty()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("当前还没有任务记录。")
                OutlinedButton(onClick = onBackToImport) {
                    Text("回到导入页")
                }
            }
        }
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(jobs) { job ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("任务 ${job.jobId}", fontWeight = FontWeight.SemiBold)
                    Text("${job.status} · ${job.step} · ${job.progress}%")
                    Text(job.message.ifBlank { "暂无额外说明" }, style = MaterialTheme.typography.bodySmall)
                    if (!job.errorMessage.isNullOrBlank()) {
                        Text(job.errorMessage, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun JobsScreenPreview() {
    PreviewContainer {
        JobsScreen(
            jobs = PreviewData.sampleJobs,
            onBackToImport = {},
        )
    }
}
