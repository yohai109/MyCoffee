package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.averageExtractionRatio
import com.yohai.mycoffee.database.BrewRecord
import com.yohai.mycoffee.database.Settings
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun BrewAnalyticsCard(
    brewList: List<BrewRecord>,
    settings: Settings = Settings.DEFAULT,
) {
    if (brewList.isEmpty()) return

    val totalBrews = brewList.size
    val avgDose = brewList.map { it.dose }.average().roundToInt()
    val methodCounts = brewList.groupBy { it.method }.mapValues { it.value.size }
    val topMethod = methodCounts.maxByOrNull { it.value }?.key

    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(stringResource(Res.string.brew_analytics), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BrewStat("$totalBrews", stringResource(Res.string.brews))
                BrewStat(
                    formatBrewDisplayWeight(avgDose.toDouble(), settings.useGrams),
                    stringResource(Res.string.average_dose),
                )
                topMethod?.let { BrewStat(formatBrewMethod(it), stringResource(Res.string.favorite_method)) }
            }
            averageExtractionRatio(brewList)?.let { BrewStat("%.2f".format(it), stringResource(Res.string.average_ratio)) }
        }
    }
}

@Composable
private fun BrewStat(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
