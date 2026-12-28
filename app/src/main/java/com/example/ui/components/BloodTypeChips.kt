package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BloodType
import com.example.ui.theme.BlushBorder
import com.example.ui.theme.BlushCard
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.PureWhite

@Composable
fun BloodTypeFilterStrip(
    selectedBloodType: String?,
    countsByBloodType: Map<String, Int>? = null,
    includeAllOption: Boolean = true,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (includeAllOption) {
            BloodChip(
                label = "Tümü",
                count = null,
                selected = selectedBloodType == null,
                onClick = { onSelect(null) },
                testTag = "chip_blood_all"
            )
        }
        BloodType.allLabels.forEach { blood ->
            val count = countsByBloodType?.get(blood)
            BloodChip(
                label = blood,
                count = count,
                selected = selectedBloodType == blood,
                onClick = { onSelect(blood) },
                testTag = "chip_blood_${blood.replace("+", "pos").replace("-", "neg")}"
            )
        }
    }
}

@Composable
private fun BloodChip(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) CrimsonPrimary else BlushCard,
        label = "chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) PureWhite else CrimsonPrimary,
        label = "chip_fg"
    )
    val borderColor = if (selected) CrimsonPrimary else BlushBorder

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 46.dp)
                .height(if (count != null) 46.dp else 36.dp),
            shape = RoundedCornerShape(10.dp),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = contentColor,
                    maxLines = 1
                )
                if (count != null) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp
                        ),
                        color = if (selected) PureWhite.copy(alpha = 0.9f) else CrimsonPrimary.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
