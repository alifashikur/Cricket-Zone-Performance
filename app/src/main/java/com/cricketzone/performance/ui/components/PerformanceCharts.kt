package com.cricketzone.performance.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.cricketzone.performance.data.model.Performance
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.HorizontalBarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable fun Last10BarChart(perfs: List<Performance>) {
  AndroidView(
    factory = { ctx ->
      BarChart(ctx).apply {
        val reversed = perfs.reversed()
        val entries = reversed.mapIndexed { i, p -> BarEntry(i.toFloat(), p.runs.toFloat()) }
        val colors = reversed.map { p ->
          when {
            p.runs >= 100 -> android.graphics.Color.parseColor("#1B5E20")
            p.runs >= 50  -> android.graphics.Color.parseColor("#4CAF50")
            else          -> android.graphics.Color.parseColor("#81C784")
          }
        }
        val ds = BarDataSet(entries, "Runs").apply {
          this.colors = colors; valueTextSize = 9f
        }
        data = BarData(ds)
        description.isEnabled = false; legend.isEnabled = false
        xAxis.apply {
          position = XAxis.XAxisPosition.BOTTOM
          setDrawGridLines(false)
          valueFormatter = IndexAxisValueFormatter(reversed.map { it.matchDate.takeLast(5) })
        }
        axisLeft.axisMinimum = 0f
        axisRight.isEnabled = false
        setFitBars(true); animateY(600); invalidate()
      }
    },
    modifier = Modifier.fillMaxWidth().height(220.dp)
  )
}

@Composable fun PitchTypeBarChart(chartData: Map<String, Double>) {
  if (chartData.isEmpty()) return
  AndroidView(
    factory = { ctx ->
      HorizontalBarChart(ctx).apply {
        val keys = chartData.keys.toList()
        val entries = keys.mapIndexed { i, k -> BarEntry(i.toFloat(), chartData[k]!!.toFloat()) }
        val ds = BarDataSet(entries, "Avg Runs").apply {
          colors = listOf(
              android.graphics.Color.parseColor("#4CAF50"), 
              android.graphics.Color.parseColor("#0288D1"), 
              android.graphics.Color.parseColor("#F57F17"), 
              android.graphics.Color.parseColor("#9E9E9E")
          )
          valueTextSize = 10f
        }
        data = BarData(ds)
        description.isEnabled = false; legend.isEnabled = false
        xAxis.apply {
          valueFormatter = IndexAxisValueFormatter(keys)
          setDrawGridLines(false)
        }
        axisLeft.axisMinimum = 0f; axisRight.isEnabled = false
        animateY(600); invalidate()
      }
    },
    modifier = Modifier.fillMaxWidth().height(((chartData.size * 55) + 20).dp.coerceAtLeast(160.dp))
  )
}
