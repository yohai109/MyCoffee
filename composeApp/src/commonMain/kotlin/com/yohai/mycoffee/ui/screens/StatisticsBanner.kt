package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.database.CoffeeState
import com.yohai.mycoffee.database.CoffeeStock
import com.yohai.mycoffee.database.Settings
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun StatisticsBanner(
    stockList: List<CoffeeStock>,
    brewCount: Int = 0,
    avgDose: Int = 0,
    settings: Settings = Settings.DEFAULT,
) {
    val averageOpenTime = calculateAverageOpenTime(stockList)
    val averageRating = calculateAverageRating(stockList)

    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(Res.string.statistics),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(stringResource(Res.string.shelf_summary), style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ShelfStat("${stockList.count { it.state != CoffeeState.FINISHED }}", "active")
                ShelfStat("${stockList.count { it.state == CoffeeState.OPEN }}", stringResource(Res.string.open))
                ShelfStat("${stockList.count { it.state == CoffeeState.NEW }}", stringResource(Res.string.unopened))
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (averageOpenTime != null) {
                val roundedDays = averageOpenTime.roundToInt()
                val daysText = stringResource(if (roundedDays == 1) Res.string.day else Res.string.days)
                Text(
                    text = stringResource(Res.string.average_open_time, roundedDays, daysText),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text(
                    text = stringResource(Res.string.no_finished_bags),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (averageRating != null) {
                val roundedRating = averageRating.roundToInt()
                Text(
                    text = stringResource(Res.string.average_rating, roundedRating),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text(
                    text = stringResource(Res.string.no_rated_bags),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun ShelfStat(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
