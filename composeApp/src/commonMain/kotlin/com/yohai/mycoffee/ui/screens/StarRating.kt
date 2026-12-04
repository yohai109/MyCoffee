package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource

@Composable
fun StarRating(rating: Int?) {
    if (rating != null) {
        Row {
            for (i in 1..5) {
                Icon(
                    imageVector = if (i <= rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = stringResource(Res.string.star_number, i),
                    tint = if (i <= rating) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(
                            alpha = 0.5f,
                        )
                    },
                    modifier = Modifier.height(16.dp),
                )
            }
        }
    }
}
