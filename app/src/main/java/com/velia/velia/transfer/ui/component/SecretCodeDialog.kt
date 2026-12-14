package com.velia.velia.transfer.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.BorderVelia
import com.velia.velia.core.theme.InkSecondaryVelia
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.OrangeVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.transfer.domain.model.SecretCode

@Composable
fun SecretCodeDialog(
    summary: String,
    code: String,
    error: String?,
    sending: Boolean,
    onCodeChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val complete = SecretCode.isValid(code)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text("Valider le virement", color = InkVelia, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 20.sp))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(summary, color = InkSecondaryVelia, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = code,
                    onValueChange = onCodeChange,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    singleLine = true,
                    enabled = !sending,
                    isError = error != null,
                    label = { Text("Code secret à 6 chiffres") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (complete) onConfirm() }),
                    textStyle = TextStyle(fontFamily = Manrope, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp, textAlign = TextAlign.Center),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderVelia,
                        focusedBorderColor = PurpleVelia,
                        focusedLabelColor = PurpleVelia,
                        errorBorderColor = OrangeVelia,
                    ),
                )
                if (error != null) Text(error, color = OrangeVelia, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = complete && !sending, modifier = Modifier.heightIn(min = 44.dp)) {
                if (sending) {
                    CircularProgressIndicator(color = PurpleVelia, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text("Valider", color = if (complete) PurpleVelia else MutedVelia, style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !sending, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Annuler", color = MutedVelia, style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

@Preview
@Composable
private fun SecretCodeDialogPreview() {
    VeliaTheme {
        SecretCodeDialog(
            summary = "Saisissez votre code secret pour envoyer 150,00 € à Lucas Bernard.",
            code = "1234",
            error = null,
            sending = false,
            onCodeChange = {},
            onConfirm = {},
            onDismiss = {},
        )
    }
}
