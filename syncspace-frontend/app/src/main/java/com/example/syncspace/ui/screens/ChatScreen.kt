package com.example.syncspace.ui.screens

import android.net.Uri
import com.example.syncspace.ui.components.PhotoMessageBubble
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.audio.RecordedAudio
import com.example.syncspace.audio.VoicePlayer
import com.example.syncspace.ui.components.ChatInputBar
import com.example.syncspace.ui.components.TransactionConfirmationCard
import com.example.syncspace.ui.components.TransactionDraft
import com.example.syncspace.ui.components.TxItem
import com.example.syncspace.ui.components.VoiceMessageBubble
import com.example.syncspace.ui.theme.Black100
import com.example.syncspace.ui.theme.PrimaryNavy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Heading = Color(0xFF1F2B3A)
private val BodyGray = Color(0xFF4B5563)
private val NoteAmber = Color(0xFFB45309)

private data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
    val audio: RecordedAudio? = null,
    val draft: TransactionDraft? = null,
    val saved: Boolean = false,
    val isWelcome: Boolean = false,
    val imageUri: Uri? = null
)

@Composable
fun ChatScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                id = 0L,
                text = "Hello, I’m Sync 👋 How can I help you today?",
                fromUser = false,
                isWelcome = true
            )
        )
    }
    var isBusy by remember { mutableStateOf(false) }
    var nextId by remember { mutableLongStateOf(1L) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val voicePlayer = remember { VoicePlayer() }
    DisposableEffect(Unit) { onDispose { voicePlayer.stop() } }

    fun addMessage(
        text: String,
        fromUser: Boolean,
        audio: RecordedAudio? = null,
        draft: TransactionDraft? = null,
        imageUri: Uri? = null
    ) {
        messages.add(
            ChatMessage(
                id = nextId++,
                text = text,
                fromUser = fromUser,
                audio = audio,
                draft = draft,
                imageUri = imageUri
            )
        )
    }

    // Balasan PALSU. Nanti diganti respons dari backend/ML.
    fun fakeReply(reply: String, draft: TransactionDraft? = null) {
        scope.launch {
            isBusy = true
            delay(900)
            addMessage(reply, fromUser = false, draft = draft)
            isBusy = false
        }
    }

    fun handleText(text: String) {
        addMessage(text, fromUser = true)
        val draft = fakeParseTransaction(text)
        if (draft != null) {
            fakeReply("Aku menemukan ${draft.items.size} transaksi.", draft)
        } else {
            fakeReply(
                "Maaf, aku belum paham. Coba tulis seperti: \"Beli kopi 35rb dan cheesecake 50rb\". " +
                        "(Ini hanya contoh, belum ada backend.)"
            )
        }
    }

    fun markSaved(id: Long) {
        val i = messages.indexOfFirst { it.id == id }
        if (i >= 0) messages[i] = messages[i].copy(saved = true)
    }

    fun updateDraft(id: Long, draft: TransactionDraft) {
        val i = messages.indexOfFirst { it.id == id }
        if (i >= 0) messages[i] = messages[i].copy(draft = draft)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(R.drawable.ic_arrow_back), "Back",
                Modifier.size(24.dp).clickable(onClick = onBackClick),
                tint = Black100
            )
            Spacer(Modifier.width(12.dp))
            SyncAvatar(48.dp)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Chat with Sync", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Heading)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF3BA935)))
                    Spacer(Modifier.width(6.dp))
                    Text("Sync siap membantu", fontSize = 12.sp, color = BodyGray)
                }
            }
        }
        // Garis tipis di bawah header
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEAECF0)))

        // Daftar pesan (mengisi ruang yang tersisa)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    if (message.fromUser) {
                        UserBubble(message, voicePlayer)
                    } else {
                        SyncMessage(
                            message = message,
                            onSave = { markSaved(message.id) },
                            onDraftChange = { updateDraft(message.id, it) }
                        )
                    }
                }
            }
        }

        ChatInputBar(
            isBusy = isBusy,
            onSendText = { handleText(it) },
            onSendVoice = { audio ->
                addMessage("🎤 Pesan suara", fromUser = true, audio = audio)
                fakeReply("Pesan suara diterima: ${audio.file.length() / 1024} KB")
            },
            onPhotoPicked = { uri ->
                addMessage("📷 Foto", fromUser = true, imageUri = uri)
                fakeReply("(Contoh) Aku menemukan 2 transaksi dari struk ini.", sampleReceiptDraft())
            },
            onRecordingStart = { voicePlayer.stop() }
        )
    }
}

@Composable
private fun UserBubble(message: ChatMessage, player: VoicePlayer) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        val audio = message.audio
        val image = message.imageUri
        if (audio != null) {
            VoiceMessageBubble(message.id, audio, fromUser = true, player = player)
        } else if (image != null) {
            PhotoMessageBubble(image)
        } else {
            Text(
                message.text,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF5963FF))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun SyncMessage(
    message: ChatMessage,
    onSave: () -> Unit,
    onDraftChange: (TransactionDraft) -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SyncAvatar()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Sync", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Heading)
                if (message.isWelcome) {
                    Text(
                        message.text,
                        fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4B4B4B),
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 0.dp, topEnd = 20.dp,
                                    bottomEnd = 20.dp, bottomStart = 20.dp
                                )
                            )
                            .background(Color.White)
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    )
                } else {
                    Text(message.text, fontSize = 14.sp, lineHeight = 21.sp, color = BodyGray)
                }
            }
        }
        val draft = message.draft
        if (draft != null) {
            TransactionConfirmationCard(
                draft = draft,
                saved = message.saved,
                onSave = onSave,
                onDraftChange = onDraftChange
            )
            Text(
                if (message.saved) "Transaksi tercatat." else "Belum disimpan. Konfirmasi dulu agar tercatat.",
                fontSize = 11.sp, color = BodyGray, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Ini hanya contoh, belum ada backend.",
                fontSize = 11.sp, fontWeight = FontWeight.Medium, color = NoteAmber,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SyncAvatar(size: Dp = 32.dp) {
    Image(
        painter = painterResource(R.drawable.sync_avatar),
        contentDescription = "Sync",
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(size).clip(CircleShape)
    )
}

// ---------------------------------------------------------------------------------------
// PENGURAI PALSU: hanya untuk contoh tampilan. Nanti diganti respons dari ML/backend.
// ---------------------------------------------------------------------------------------
private val splitRegex = Regex("""\s+dan\s+|,\s+|\s*\+\s*""", RegexOption.IGNORE_CASE)
private val segmentRegex = Regex("""^(.+?)\s+(\d[\d.,]*)\s*(rb|ribu|k|jt|juta)?$""", RegexOption.IGNORE_CASE)
private val verbRegex = Regex("""^(beli|bayar|jajan|makan|buat)\s+""", RegexOption.IGNORE_CASE)

private fun parseAmount(num: String, unit: String): Long {
    val u = unit.lowercase()
    if (u.isEmpty()) {
        // "35.000" atau "35000" -> 35000
        return num.replace(".", "").replace(",", "").toLongOrNull() ?: 0L
    }
    val value = num.replace(',', '.').toDoubleOrNull() ?: return 0L
    val multiplier = if (u == "jt" || u == "juta") 1_000_000 else 1_000
    return (value * multiplier).toLong()
}

private fun guessCategory(names: List<String>): String {
    val text = names.joinToString(" ").lowercase()
    return when {
        listOf("kopi", "teh", "makan", "nasi", "cake", "roti", "minum", "jajan", "bakso").any { it in text } ->
            "Food & Drinks"
        listOf("buku", "pulpen", "kuliah", "kursus", "fotokopi").any { it in text } -> "Education"
        listOf("bensin", "ojek", "gojek", "grab", "parkir", "tiket").any { it in text } -> "Transport"
        else -> "Other"
    }
}

private fun fakeParseTransaction(text: String): TransactionDraft? {
    val items = text.trim().split(splitRegex).mapNotNull { part ->
        val match = segmentRegex.find(part.trim()) ?: return@mapNotNull null
        val name = match.groupValues[1].replace(verbRegex, "").trim()
        val amount = parseAmount(match.groupValues[2], match.groupValues[3])
        if (name.isEmpty() || amount <= 0L) null
        else TxItem(name.replaceFirstChar { it.uppercase() }, amount)
    }
    if (items.isEmpty()) return null
    return TransactionDraft(guessCategory(items.map { it.name }), items)
}

private fun sampleReceiptDraft() = TransactionDraft(
    "Food & Drinks",
    listOf(TxItem("Nasi ayam", 25_000), TxItem("Es teh", 8_000))
)