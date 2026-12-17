package com.example.syncspace.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import java.util.Locale

private val CardHeading = Color(0xFF1F2B3A)
private val CardBody = Color(0xFF4B5563)
private val CardLine = Color(0xFFEAECF0)
private val CardBrand = Color(0xFF211C84)
private val CardChip = Color(0xFFF3F4F8)
private val CardGreen = Color(0xFF3BA935)
private val CardDanger = Color(0xFFE3524F)
private val CardFieldBg = Color(0xFFF7F8FA)

private val CardCategories = listOf("Food & Drinks", "Education", "Transport", "Shopping", "Bills", "Other")

data class TxItem(val name: String, val amount: Long)

data class TransactionDraft(val category: String, val items: List<TxItem>) {
    val total: Long get() = items.sumOf { it.amount }
}

fun formatRupiah(value: Long): String =
    "Rp" + String.format(Locale.forLanguageTag("id-ID"), "%,d", value)

/**
 * Kartu "Periksa sebelum disimpan". Tombol Ubah membuka bentuk edit di dalam kartu yang sama.
 * onDraftChange dipanggil saat pengguna menekan "Simpan perubahan".
 */
@Composable
fun TransactionConfirmationCard(
    draft: TransactionDraft,
    saved: Boolean,
    onSave: () -> Unit,
    onDraftChange: (TransactionDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    var editing by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, CardLine, shape)
            .padding(horizontal = 17.dp, vertical = 16.dp)
    ) {
        if (editing && !saved) {
            EditForm(
                draft = draft,
                onCancel = { editing = false },
                onSaveEdit = {
                    onDraftChange(it)
                    editing = false
                }
            )
        } else {
            ViewContent(draft = draft, saved = saved, onSave = onSave, onEdit = { editing = true })
        }
    }
}

@Composable
private fun ViewContent(draft: TransactionDraft, saved: Boolean, onSave: () -> Unit, onEdit: () -> Unit) {
    Text("Periksa sebelum disimpan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = CardHeading)
    Spacer(Modifier.height(10.dp))
    Text(
        draft.category,
        fontSize = 11.sp, fontWeight = FontWeight.Medium, color = CardBody,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CardChip)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    )
    Spacer(Modifier.height(16.dp))

    draft.items.forEach { item ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                item.name, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CardHeading,
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            )
            Text(formatRupiah(item.amount), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CardHeading)
        }
        Spacer(Modifier.height(13.dp))
    }

    HorizontalDivider(color = CardLine)
    Spacer(Modifier.height(14.dp))
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Total pengeluaran", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = CardBody)
        Text(formatRupiah(draft.total), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CardHeading)
    }
    Spacer(Modifier.height(14.dp))

    if (saved) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(CardGreen.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text("✓ Tersimpan ke Finance Tracker", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = CardGreen)
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedAction("Ubah", Modifier.size(94.dp, 44.dp), onEdit)
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(CardBrand)
                    .clickable(onClick = onSave),
                contentAlignment = Alignment.Center
            ) {
                Text("Simpan transaksi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}

private data class EditItem(val key: Int, val name: String, val amount: String)

@Composable
private fun EditForm(draft: TransactionDraft, onCancel: () -> Unit, onSaveEdit: (TransactionDraft) -> Unit) {
    var category by remember { mutableStateOf(draft.category) }
    val items = remember {
        mutableStateListOf<EditItem>().apply {
            draft.items.forEachIndexed { i, item -> add(EditItem(i, item.name, item.amount.toString())) }
        }
    }
    var nextKey by remember { mutableIntStateOf(draft.items.size) }

    val total = items.sumOf { it.amount.toLongOrNull() ?: 0L }
    val valid = items.isNotEmpty() &&
            items.all { it.name.isNotBlank() && (it.amount.toLongOrNull() ?: 0L) > 0L }
    val options = if (category in CardCategories) CardCategories else listOf(category) + CardCategories

    Text("Ubah transaksi", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = CardHeading)
    Spacer(Modifier.height(2.dp))
    Text("Perbaiki nama, nominal, atau kategori.", fontSize = 12.sp, color = CardBody)
    Spacer(Modifier.height(14.dp))

    Text("Kategori", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CardBody)
    Spacer(Modifier.height(6.dp))
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val selected = option == category
            Text(
                option,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) Color.White else CardBody,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) CardBrand else CardChip)
                    .clickable { category = option }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            )
        }
    }
    Spacer(Modifier.height(16.dp))

    Text("Item", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CardBody)
    Spacer(Modifier.height(6.dp))
    items.forEachIndexed { index, item ->
        key(item.key) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditField(
                    value = item.name,
                    onValueChange = { items[index] = item.copy(name = it) },
                    placeholder = "Nama item",
                    modifier = Modifier.weight(1f)
                )
                EditField(
                    value = item.amount,
                    onValueChange = { items[index] = item.copy(amount = it.filter(Char::isDigit).take(12)) },
                    placeholder = "0",
                    modifier = Modifier.width(118.dp),
                    keyboardType = KeyboardType.Number,
                    prefix = "Rp"
                )
                if (items.size > 1) {
                    Box(
                        Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).clickable { items.removeAt(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_delete), "Hapus item",
                            Modifier.size(20.dp), tint = CardDanger
                        )
                    }
                }
            }
        }
    }
    Text(
        "+ Tambah item",
        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = CardBrand,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                val k = nextKey
                nextKey = k + 1
                items.add(EditItem(k, "", ""))
            }
            .padding(vertical = 6.dp)
    )

    Spacer(Modifier.height(8.dp))
    HorizontalDivider(color = CardLine)
    Spacer(Modifier.height(14.dp))
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Total pengeluaran", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = CardBody)
        Text(formatRupiah(total), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CardHeading)
    }
    if (!valid) {
        Spacer(Modifier.height(8.dp))
        Text("Isi nama dan nominal setiap item.", fontSize = 11.sp, color = CardDanger)
    }
    Spacer(Modifier.height(14.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedAction("Batal", Modifier.size(94.dp, 44.dp), onCancel)
        Box(
            Modifier
                .weight(1f)
                .height(44.dp)
                .alpha(if (valid) 1f else 0.4f)
                .clip(RoundedCornerShape(11.dp))
                .background(CardBrand)
                .clickable(enabled = valid) {
                    onSaveEdit(
                        TransactionDraft(
                            category = category,
                            items = items.map { TxItem(it.name.trim(), it.amount.toLong()) }
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text("Simpan perubahan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}

@Composable
private fun OutlinedAction(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(11.dp))
            .background(Color.White)
            .border(1.dp, CardLine, RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = CardBody)
    }
}

@Composable
private fun EditField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null
) {
    Row(
        modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CardFieldBg)
            .border(1.dp, CardLine, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (prefix != null) {
            Text(prefix, fontSize = 13.sp, color = CardBody)
            Spacer(Modifier.width(4.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CardHeading),
            cursorBrush = SolidColor(CardBrand),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(placeholder, fontSize = 14.sp, color = Color(0xFF9B9BA1))
                    inner()
                }
            }
        )
    }
}