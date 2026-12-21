package io.github.jan.supabase.common.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.common.ui.icons.audio_file
import io.github.jan.supabase.common.ui.icons.check
import io.github.jan.supabase.common.ui.icons.description
import io.github.jan.supabase.common.ui.icons.image
import io.github.jan.supabase.common.ui.icons.play_arrow
import io.github.jan.supabase.common.ui.icons.upload_file
import io.github.jan.supabase.common.ui.icons.video_file
import io.github.jan.supabase.common.ui.utils.fileSize
import io.github.jan.supabase.storage.UploadStatus
import io.github.jan.supabase.storage.resumable.ResumableUploadState

fun fileIcon(extension: String): ImageVector {
    return when (extension) {
        in listOf("png", "jpg", "jpeg", "gif", "bmp", "webp", "svg") -> image
        in listOf("mp4", "webm") -> video_file
        in listOf("mp3", "wav", "ogg", "flac") -> audio_file
        in listOf("txt", "json", "xml", "yml", "docx") -> description
        else -> upload_file
    }
}

val defaultIconSize = 24.0.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadCard(
    state: ResumableUploadState,
    modifier: Modifier = Modifier,
    resume: () -> Unit = {},
    pause: () -> Unit = {},
) {
    var showFullPath by remember { mutableStateOf(false) }
    ElevatedCard({ showFullPath = !showFullPath }, modifier) {
        Column(
            modifier = Modifier.padding(8.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(fileIcon(state.fingerprint.source.substringAfterLast(".")), contentDescription = null, modifier = Modifier.size(80.dp, 80.dp).padding(8.dp))
            Text(state.path, maxLines = if(showFullPath) 6 else 1, overflow = TextOverflow.Ellipsis)
            Text(state.fingerprint.size.fileSize, fontSize = 12.sp)
            Box(modifier = Modifier.padding(8.dp)) {
                when {
                    state.status is UploadStatus.Progress && state.paused -> {
                        IconButton(onClick = { resume() }) {
                            Icon(play_arrow, contentDescription = null)
                        }
                    }
                    state.status is UploadStatus.Progress && !state.paused -> {
                        IconButton(onClick = { pause() }) {
                            CircularProgressIndicator(
                                state.progress,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(defaultIconSize)
                            )
                        }
                    }
                    else -> {
                        Icon(check, contentDescription = null)
                    }
                }
            }
        }
    }
}