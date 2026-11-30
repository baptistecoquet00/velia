package com.velia.velia.user.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaAvatar
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.OnHeaderMutedVelia
import com.velia.velia.core.theme.PurpleLightVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.SurfaceVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.theme.White
import com.velia.velia.core.ui.LoadState
import com.velia.velia.user.domain.model.ProfilePreferences
import com.velia.velia.user.domain.model.User
import java.time.LocalDate

private val LogoutRed = Color(0xFFB3261E)
private val LogoutBorder = Color(0xFFF0D3D8)

@Composable
fun ProfileContent(
    user: LoadState<User>,
    preferences: ProfilePreferences,
    onRetry: () -> Unit,
    onPersonalInfo: () -> Unit,
    onStatements: () -> Unit,
    onSecurity: () -> Unit,
    onOpenNotifications: () -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onFaceIdChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState()),
    ) {
        ProfileHeader(user = (user as? LoadState.Success)?.data)
        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            when (user) {
                LoadState.Loading -> VeliaLoading()
                is LoadState.Error -> VeliaError(message = user.message, onRetry = onRetry)
                is LoadState.Success -> {
                    ProfileSection("Compte") {
                        ProfileLinkRow(Icons.Outlined.Person, "Informations personnelles", onPersonalInfo, divider = true)
                        ProfileLinkRow(Icons.Outlined.Description, "RIB et relevés", onStatements, divider = true)
                        ProfileLinkRow(Icons.Outlined.VerifiedUser, "Sécurité et code secret", onSecurity, divider = false)
                    }
                    ProfileSection("Préférences") {
                        ProfileSwitchRow(
                            icon = Icons.Outlined.Notifications,
                            title = "Notifications",
                            checked = preferences.notifications,
                            onCheckedChange = onNotificationsChange,
                            onClick = onOpenNotifications,
                            divider = true,
                        )
                        ProfileSwitchRow(
                            icon = UserIcons.FaceId,
                            title = "Connexion Face ID",
                            checked = preferences.faceId,
                            onCheckedChange = onFaceIdChange,
                            onClick = { onFaceIdChange(!preferences.faceId) },
                            divider = false,
                        )
                    }
                }
            }
            LogoutButton(onLogout)
        }
    }
}

@Composable
private fun ProfileHeader(user: User?) {
    VeliaHeader(
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Profil",
            modifier = Modifier.padding(bottom = 6.dp),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
        )
        if (user != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(92.dp)
                    .background(PurpleLightVelia, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                VeliaAvatar(
                    firstName = user.firstName,
                    lastName = user.lastName,
                    size = 84.dp,
                    background = White,
                    contentColor = PurpleVelia,
                )
            }
            Column(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${user.firstName} ${user.lastName}",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = user.email,
                    color = OnHeaderMutedVelia,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = user.status,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .background(White.copy(alpha = 0.2f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title.uppercase(),
            modifier = Modifier.padding(bottom = 4.dp),
            color = MutedVelia,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
        )
        content()
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    divider: Boolean,
    trailing: @Composable () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(PurpleSoftVelia, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(20.dp))
            }
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                color = InkVelia,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            )
            trailing()
        }
        if (divider) HorizontalDivider(thickness = 1.dp, color = SurfaceVelia)
    }
}

@Composable
private fun ProfileLinkRow(icon: ImageVector, title: String, onClick: () -> Unit, divider: Boolean) {
    ProfileRow(icon = icon, title = title, onClick = onClick, divider = divider) {
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MutedVelia, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ProfileSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    divider: Boolean,
) {
    ProfileRow(icon = icon, title = title, onClick = onClick, divider = divider) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = PurpleVelia,
                uncheckedThumbColor = MutedVelia,
                uncheckedTrackColor = PurpleSoftVelia,
            ),
        )
    }
}

@Composable
private fun LogoutButton(onLogout: () -> Unit) {
    OutlinedButton(
        onClick = onLogout,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, LogoutBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = White, contentColor = LogoutRed),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            Text("Se déconnecter", style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold))
        }
    }
}

private val previewUser = User(
    id = 1,
    lastName = "Martin",
    firstName = "Camille",
    clientId = "0482193755",
    email = "camille.martin@exemple.fr",
    phone = "0612345678",
    birthDate = LocalDate.of(1992, 4, 12),
    status = "Client Premium",
)

@Composable
private fun ProfilePreview(user: LoadState<User>) {
    VeliaTheme {
        ProfileContent(
            user = user,
            preferences = ProfilePreferences(),
            onRetry = {},
            onPersonalInfo = {},
            onStatements = {},
            onSecurity = {},
            onOpenNotifications = {},
            onNotificationsChange = {},
            onFaceIdChange = {},
            onLogout = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun ProfileContentPreview() = ProfilePreview(LoadState.Success(previewUser))

@Preview(showBackground = true, heightDp = 600, widthDp = 390)
@Composable
private fun ProfileContentLoadingPreview() = ProfilePreview(LoadState.Loading)

@Preview(showBackground = true, heightDp = 600, widthDp = 390)
@Composable
private fun ProfileContentErrorPreview() = ProfilePreview(LoadState.Error("Serveur injoignable. Vérifiez votre connexion."))
