package com.velia.velia.user.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaPrimaryButton
import com.velia.velia.core.component.VeliaSecondaryButton
import com.velia.velia.core.component.VeliaTextField
import com.velia.velia.core.theme.InkSecondaryVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.OnHeaderMutedVelia
import com.velia.velia.core.theme.OrangeSoftVelia
import com.velia.velia.core.theme.OrangeVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.theme.White
import com.velia.velia.user.domain.model.LoginForm

@Composable
fun LoginContent(
    form: LoginForm,
    submitting: Boolean,
    error: String?,
    onClientIdChange: (String) -> Unit,
    onSecretCodeChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onForgotCode: () -> Unit,
    onSubmit: () -> Unit,
    onFaceId: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize().background(White)) {
        val minHeight = maxHeight
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding(),
        ) {
            Column(Modifier.fillMaxWidth().heightIn(min = minHeight)) {
                LoginHeader()
                Column(
                    modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    VeliaTextField(
                        label = "Identifiant client",
                        value = form.clientId,
                        onValueChange = onClientIdChange,
                        placeholder = "0000 0000 00",
                        visualTransformation = ClientIdVisualTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
                    )
                    VeliaTextField(
                        label = "Code secret",
                        value = form.secretCode,
                        onValueChange = onSecretCodeChange,
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 4.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (form.canSubmit) onSubmit() }),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        RememberMe(checked = form.rememberMe, onCheckedChange = onRememberMeChange)
                        LinkText(text = "Code oublié ?", onClick = onForgotCode, fontWeight = FontWeight.SemiBold)
                    }
                    if (error != null) {
                        LoginError(error)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(top = 8.dp)) {
                        VeliaPrimaryButton(
                            text = "Se connecter",
                            onClick = onSubmit,
                            enabled = form.canSubmit,
                            loading = submitting,
                        )
                        VeliaSecondaryButton(
                            text = "Connexion avec Face ID",
                            onClick = onFaceId,
                            leadingIcon = {
                                Icon(UserIcons.FaceId, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(22.dp))
                            },
                        )
                    }
                }
                Spacer(Modifier.weight(1f).heightIn(min = 24.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 28.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Pas encore client ? ", color = MutedVelia, style = MaterialTheme.typography.bodyMedium)
                    LinkText(text = "Ouvrir un compte", onClick = onOpenAccount, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LoginHeader() {
    VeliaHeader(
        contentPadding = PaddingValues(start = 28.dp, end = 28.dp, top = 40.dp, bottom = 56.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(44.dp).background(White, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(UserIcons.VeliaLogo, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(24.dp))
            }
            Text(
                text = "Velia",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Bon retour parmi nous",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 32.sp,
                    lineHeight = 37.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.6).sp,
                ),
            )
            Text(
                text = "Connectez-vous pour accéder à vos comptes.",
                color = OnHeaderMutedVelia,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
            )
        }
    }
}

@Composable
private fun RememberMe(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            modifier = Modifier.size(18.dp),
            colors = CheckboxDefaults.colors(checkedColor = PurpleVelia, uncheckedColor = MutedVelia),
        )
        Text("Se souvenir de moi", color = InkSecondaryVelia, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun LinkText(text: String, onClick: () -> Unit, fontWeight: FontWeight) {
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = PurpleVelia, style = TextStyle(fontFamily = MaterialTheme.typography.bodyMedium.fontFamily, fontSize = 14.sp, fontWeight = fontWeight))
    }
}

@Composable
private fun LoginError(message: String) {
    Text(
        text = message,
        color = OrangeVelia,
        textAlign = TextAlign.Start,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier
            .fillMaxWidth()
            .background(OrangeSoftVelia, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun LoginContentPreview() {
    VeliaTheme {
        LoginContent(
            form = LoginForm(clientId = "0482193755", secretCode = "123456"),
            submitting = false,
            error = null,
            onClientIdChange = {},
            onSecretCodeChange = {},
            onRememberMeChange = {},
            onForgotCode = {},
            onSubmit = {},
            onFaceId = {},
            onOpenAccount = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun LoginContentErrorPreview() {
    VeliaTheme {
        LoginContent(
            form = LoginForm(clientId = "0482193755"),
            submitting = false,
            error = "Identifiant client ou code secret incorrect.",
            onClientIdChange = {},
            onSecretCodeChange = {},
            onRememberMeChange = {},
            onForgotCode = {},
            onSubmit = {},
            onFaceId = {},
            onOpenAccount = {},
        )
    }
}
