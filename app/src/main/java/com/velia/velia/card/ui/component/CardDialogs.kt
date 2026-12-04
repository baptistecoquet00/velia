package com.velia.velia.card.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme

@Composable
fun ConfirmBlockDialog(blocked: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(if (blocked) "Débloquer la carte ?" else "Bloquer la carte ?", color = InkVelia, fontWeight = FontWeight.ExtraBold) },
        text = {
            Text(
                text = if (blocked) {
                    "Votre carte pourra de nouveau être utilisée pour vos paiements et retraits."
                } else {
                    "Tous les paiements et retraits seront refusés jusqu'à ce que vous débloquiez la carte."
                },
                color = MutedVelia,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = 44.dp)) {
                Text(if (blocked) "Débloquer" else "Bloquer", color = PurpleVelia, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Annuler", color = MutedVelia)
            }
        },
    )
}

@Composable
fun CardCodeDialog(code: String?, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Code de la carte", color = InkVelia, fontWeight = FontWeight.ExtraBold) },
        text = {
            Box(Modifier.fillMaxWidth().heightIn(min = 56.dp), contentAlignment = Alignment.Center) {
                if (code == null) {
                    CircularProgressIndicator(color = PurpleVelia)
                } else {
                    Text(
                        text = code,
                        color = InkVelia,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 8.sp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Masquer", color = PurpleVelia, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Preview
@Composable
private fun ConfirmBlockDialogPreview() {
    VeliaTheme { ConfirmBlockDialog(blocked = false, onConfirm = {}, onDismiss = {}) }
}

@Preview
@Composable
private fun CardCodeDialogPreview() {
    VeliaTheme { CardCodeDialog(code = "4821", onDismiss = {}) }
}
