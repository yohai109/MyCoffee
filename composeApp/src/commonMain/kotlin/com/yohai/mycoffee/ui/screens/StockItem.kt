package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.database.CoffeeState
import com.yohai.mycoffee.database.CoffeeStock
import com.yohai.mycoffee.database.Settings
import com.yohai.mycoffee.freshnessFor
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

@Composable
fun StockItem(
    stock: CoffeeStock,
    settings: Settings = Settings.DEFAULT,
    onOpenClick: () -> Unit = {},
    onFinishClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (stock.state == CoffeeState.OPEN) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (stock.state == CoffeeState.OPEN) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            },
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    StatusDot(stock.state)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(text = stock.name, style = MaterialTheme.typography.titleLarge)
                        Text(text = stringResource(Res.string.roaster_value, stock.roaster), style = MaterialTheme.typography.bodySmall)
                    }
                }
                Row {
                    if (stock.state != CoffeeState.FINISHED) {
                        IconButton(onClick = onEditClick) { Icon(Icons.Default.Edit, contentDescription = stringResource(Res.string.edit)) }
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.delete))
                    }
                }
            }
            Text(stringResource(Res.string.freshness_value, freshnessFor(stock.roastDate, Clock.System.todayIn(TimeZone.currentSystemDefault())).name.replace('_', ' ')), style = MaterialTheme.typography.bodySmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = stringResource(Res.string.state_value, stock.state), style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val remaining = stock.remainingWeight ?: stock.size
                    if (remaining < 50) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = stringResource(Res.string.low_stock),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(end = 4.dp),
                        )
                    }
                    Text(
                        text = if (settings.useGrams) {
                            "${remaining.toInt()}g"
                        } else {
                            "${formatDisplayMeasurement(remaining, useGrams = false)}oz"
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (stock.origin != null || stock.process != null || stock.tastingNotes != null || stock.height != null || stock.species != null) {
                Spacer(modifier = Modifier.height(8.dp))
                stock.origin?.let {
                    Text(
                        text = stringResource(Res.string.origin_value, it),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                stock.species?.let {
                    Text(
                        text = stringResource(Res.string.species_value, it),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                stock.height?.let {
                    Text(
                        text = stringResource(Res.string.height_value, it),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                stock.process?.let {
                    Text(
                        text = stringResource(Res.string.process_value, it.name.replace("_", " ")),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                stock.tastingNotes?.let {
                    Text(
                        text = stringResource(Res.string.notes_value, it),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (stock.state == CoffeeState.FINISHED && stock.rating != null) {
                Spacer(modifier = Modifier.height(4.dp))
                StarRating(stock.rating)
            }

            if (stock.state != CoffeeState.FINISHED) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (stock.state == CoffeeState.NEW) {
                        TextButton(onClick = onOpenClick) {
                            Text(stringResource(Res.string.open))
                        }
                    } else if (stock.state == CoffeeState.OPEN) {
                        TextButton(onClick = onFinishClick) {
                            Text(stringResource(Res.string.finish))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusDot(state: CoffeeState) {
    val color = when (state) {
        CoffeeState.OPEN -> MaterialTheme.colorScheme.primary
        CoffeeState.NEW -> MaterialTheme.colorScheme.tertiary
        CoffeeState.FINISHED -> MaterialTheme.colorScheme.outline
    }
    Surface(
        shape = androidx.compose.foundation.shape.CircleShape,
        color = color,
        modifier = Modifier.width(8.dp).height(8.dp),
    ) {}
}
