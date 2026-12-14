package com.velia.velia.transfer.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaAvatar
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.theme.OnHeaderMutedVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.transfer.domain.model.Beneficiary

private val AvatarSize = 52.dp

@Composable
fun RecentBeneficiaries(
    beneficiaries: List<Beneficiary>,
    selected: Beneficiary?,
    onSelect: (Beneficiary) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Bénéficiaires récents", color = OnHeaderMutedVelia, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            item { AddBeneficiaryItem(onAdd) }
            items(beneficiaries, key = { it.userId }) { beneficiary ->
                BeneficiaryItem(beneficiary, beneficiary.userId == selected?.userId, { onSelect(beneficiary) })
            }
        }
    }
}

@Composable
private fun BeneficiaryItemLayout(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatar: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .widthIn(min = 56.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(AvatarSize + 6.dp), contentAlignment = Alignment.Center) { avatar() }
        Text(
            label,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
private fun AddBeneficiaryItem(onClick: () -> Unit) {
    BeneficiaryItemLayout(label = "Ajouter", onClick = onClick) {
        Box(
            modifier = Modifier
                .size(AvatarSize)
                .drawBehind {
                    val stroke = 2.dp.toPx()
                    drawCircle(
                        color = SelectedRingColor,
                        radius = (size.minDimension - stroke) / 2,
                        center = Offset(size.width / 2, size.height / 2),
                        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Ajouter un bénéficiaire", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun BeneficiaryItem(beneficiary: Beneficiary, selected: Boolean, onClick: () -> Unit) {
    BeneficiaryItemLayout(
        label = beneficiary.firstName,
        onClick = onClick,
        modifier = Modifier.semantics { this.selected = selected },
    ) {
        if (selected) {
            Box(
                Modifier.size(AvatarSize + 6.dp).border(3.dp, SelectedRingColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                VeliaAvatar(
                    firstName = beneficiary.firstName,
                    lastName = beneficiary.lastName,
                    size = AvatarSize,
                    background = Color.White,
                    contentColor = PurpleVelia,
                )
            }
        } else {
            VeliaAvatar(
                firstName = beneficiary.firstName,
                lastName = beneficiary.lastName,
                size = AvatarSize,
                background = Color.White.copy(alpha = 0.2f),
                contentColor = Color.White,
            )
        }
    }
}

@Preview
@Composable
private fun RecentBeneficiariesPreview() {
    VeliaTheme {
        VeliaHeader {
            RecentBeneficiaries(
                beneficiaries = TransferPreviewData.beneficiaries,
                selected = TransferPreviewData.beneficiaries.first(),
                onSelect = {},
                onAdd = {},
            )
        }
    }
}
