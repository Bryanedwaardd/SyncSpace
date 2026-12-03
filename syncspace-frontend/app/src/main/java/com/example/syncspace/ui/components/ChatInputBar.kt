package com.example.syncspace.ui.components

import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.core.content.FileProvider
import java.io.File
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.syncspace.R
import com.example.syncspace.audio.RecordedAudio
import com.example.syncspace.audio.VoiceRecorder
import com.example.syncspace.ui.theme.Black10
import com.example.syncspace.ui.theme.Black100
import kotlinx.coroutines.delay

private val ButtonViolet = Color(0xFF5963FF)
private val FieldBg = Color(0xFFF7F8FA)
private val TextGray = Color(0xFF4B5563)
private val RecordRed = Color(0xFFE3524F)

private const val MAX_RECORD_MS = 60_000L
private const val BAR_COUNT = 24

private fun toast(context: Context, message: String) =
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

/**
 * Input chat multimodal: teks bebas + rekaman suara (+ tombol foto sesuai desain).
 * isBusy = true menampilkan "Sync sedang memproses…" dan menonaktifkan input.
 */
@Composable
fun ChatInputBar(
    onSendText: (String) -> Unit,
    onSendVoice: (RecordedAudio) -> Unit,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false,
    onPhotoPicked: (Uri) -> Unit = {},
    onRecordingStart: () -> Unit = {}
) {
    val context = LocalContext.current
    val recorder = remember { VoiceRecorder(context.applicationContext) }
    var text by rememberSaveable { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    val levels = remember { mutableStateListOf<Float>().apply { repeat(BAR_COUNT) { add(0f) } } }
    val samples = remember { mutableListOf<Float>() }

    DisposableEffect(Unit) { onDispose { recorder.cancel() } }

        fun startRecording() {
        if (recorder.start()) {
            elapsedMs = 0L
            samples.clear()
            for (i in levels.indices) levels[i] = 0f
            isRecording = true
            onRecordingStart()
        } else {
            toast(context, "Tidak bisa memulai rekaman")
        }
    }

    fun stopAndSend() {
        isRecording = false
        val result = recorder.stop()
        if (result != null) {
            onSendVoice(result.copy(waveform = downsample(samples)))
        } else {
            toast(context, "Rekaman terlalu pendek")
        }
    }

    fun cancelRecording() {
        recorder.cancel()
        isRecording = false
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecording()
        else toast(context, "Izin mikrofon dibutuhkan untuk merekam pesan suara")
    }

    fun onMicClick() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) startRecording() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    // --- Foto: galeri dan kamera ---
    var photoMenuOpen by remember { mutableStateOf(false) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPhotoPicked(uri) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) onPhotoPicked(uri)
        pendingCameraUri = null
    }

    fun openCamera() {
        try {
            val dir = File(context.cacheDir, "photos").apply { mkdirs() }
            val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            toast(context, "Tidak bisa membuka kamera")
        }
    }

    // Timer + gelombang suara; otomatis berhenti dan terkirim di 60 detik
    LaunchedEffect(isRecording) {
        if (!isRecording) return@LaunchedEffect
        val startedAt = SystemClock.elapsedRealtime()
        while (true) {
            elapsedMs = SystemClock.elapsedRealtime() - startedAt
            val level = recorder.amplitude()
            levels.removeAt(0)
            levels.add(level)
            samples.add(level)
            if (elapsedMs >= MAX_RECORD_MS) {
                stopAndSend()
                break
            }
            delay(100)
        }
    }

    Column(modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = Black10)
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 13.dp, bottom = 12.dp)) {
            if (isRecording) {
                RecordingBar(
                    elapsedMs = elapsedMs,
                    levels = levels,
                    onCancel = { cancelRecording() },
                    onSend = { stopAndSend() }
                )
            } else {
                MessageField(
                    text = text,
                    onTextChange = { text = it },
                    canSend = text.isNotBlank() && !isBusy,
                    onSend = {
                        val trimmed = text.trim()
                        if (trimmed.isNotEmpty()) {
                            onSendText(trimmed)
                            text = ""
                        }
                    }
                )
                Row(
                    Modifier.fillMaxWidth().padding(top = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        ActionChip(R.drawable.ic_image, "Foto", enabled = !isBusy, onClick = { photoMenuOpen = true })
                        DropdownMenu(
                            expanded = photoMenuOpen,
                            onDismissRequest = { photoMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Ambil foto") },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_camera), null, Modifier.size(20.dp)) },
                                onClick = {
                                    photoMenuOpen = false
                                    openCamera()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Pilih dari galeri") },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_image), null, Modifier.size(20.dp)) },
                                onClick = {
                                    photoMenuOpen = false
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        }
                    }
                    ActionChip(R.drawable.ic_mic, "Pesan", enabled = !isBusy, onClick = { onMicClick() })
                    if (isBusy) {
                        Spacer(Modifier.weight(1f))
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = ButtonViolet
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Sync sedang memproses…", fontSize = 12.sp, color = TextGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageField(
    text: String,
    onTextChange: (String) -> Unit,
    canSend: Boolean,
    onSend: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(FieldBg)
            .border(1.dp, Black10, RoundedCornerShape(15.dp))
            .padding(start = 13.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f).padding(vertical = 6.dp),
            textStyle = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, color = Black100),
            cursorBrush = SolidColor(ButtonViolet),
            maxLines = 4,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            decorationBox = { inner ->
                Box {
                    if (text.isEmpty()) {
                        Text("Tulis pesan ke Sync…", fontSize = 14.sp, lineHeight = 22.sp, color = TextGray)
                    }
                    inner()
                }
            }
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .size(68.dp, 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ButtonViolet.copy(alpha = if (canSend) 1f else 0.4f))
                .clickable(enabled = canSend, onClick = onSend),
            contentAlignment = Alignment.Center
        ) {
            Text("Kirim", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}

@Composable
private fun ActionChip(iconRes: Int, label: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(iconRes), null, Modifier.size(24.dp), tint = TextGray)
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextGray)
    }
}

@Composable
private fun RecordingBar(
    elapsedMs: Long,
    levels: List<Float>,
    onCancel: () -> Unit,
    onSend: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "rec")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "dot"
    )
    val seconds = (elapsedMs / 1000).toInt()

    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(FieldBg)
            .border(1.dp, Black10, RoundedCornerShape(15.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onCancel),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_delete), "Batalkan rekaman", Modifier.size(22.dp), tint = RecordRed)
        }
        Spacer(Modifier.width(4.dp))
        Box(Modifier.size(10.dp).alpha(dotAlpha).clip(CircleShape).background(RecordRed))
        Spacer(Modifier.width(8.dp))
        Text(
            "%d:%02d".format(seconds / 60, seconds % 60),
            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Black100
        )
        Spacer(Modifier.width(12.dp))
        Row(
            Modifier.weight(1f).height(32.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            levels.forEach { level ->
                Box(
                    Modifier
                        .width(3.dp)
                        .height((4 + level * 26).dp)
                        .clip(CircleShape)
                        .background(ButtonViolet)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(ButtonViolet).clickable(onClick = onSend),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_send), "Kirim rekaman", Modifier.size(20.dp), tint = Color.White)
        }
    }
    Text(
        "Merekam… ketuk kirim untuk selesai",
        fontSize = 12.sp, color = TextGray,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp)
    )

}

/** Meringkas rekaman menjadi 32 batang, dinormalkan supaya suara pelan tetap terlihat. */
private fun downsample(samples: List<Float>, bars: Int = 32): List<Float> {
    if (samples.isEmpty()) return List(bars) { 0.15f }
    val raw = List(bars) { i ->
        val from = i * samples.size / bars
        val to = maxOf(from + 1, (i + 1) * samples.size / bars).coerceAtMost(samples.size)
        samples.subList(from, to).max()
    }
    val peak = maxOf(raw.max(), 0.2f)
    return raw.map { (it / peak).coerceIn(0.1f, 1f) }
}