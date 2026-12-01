package com.example.syncspace.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val CardHeading = Color(0xFF1F2B3A)
private val CardBody = Color(0xFF4B5563)
private val CardLine = Color(0xFFEAECF0)
private val CardBrand = Color(0xFF211C84)
private val CardChip = Color(0xFFF3F4F8)
private val CardGreen = Color(0xFF3BA935)

data class TxItem(val name: String, val amount: Long)

data class TransactionDraft(val category: String, val items: List<TxItem>) {
    val total: Long get() = items.sumOf { it.amount }
}

fun formatRupiah(value: Long): String =
    "Rp" + String.format(Locale.forLanguageTag("id-ID"), "%,d", value)

/** Kartu "Periksa sebelum disimpan" sesuai desain Figma (Konfirmasi • Belum disimpan). */
@Composable
fun TransactionConfirmationCard(
    draft: TransactionDraft,
    saved: Boolean,
    onSave: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, CardLine, shape)
            .padding(horizontal = 17.dp, vertical = 16.dp)
    ) {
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
                Text(
                    formatRupiah(item.amount),
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CardHeading
                )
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
                Box(
                    Modifier
                        .size(94.dp, 44.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color.White)
                        .border(1.dp, CardLine, RoundedCornerShape(11.dp))
                        .clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Ubah", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = CardBody)
                }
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
}