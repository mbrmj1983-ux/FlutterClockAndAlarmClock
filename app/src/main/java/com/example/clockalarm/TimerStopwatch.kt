package com.example.clockalarm

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private enum class TimerStopwatchMode { TIMER, STOPWATCH }

@Composable
fun TimerStopwatchScreen() {
    var mode by rememberSaveable { mutableStateOf(TimerStopwatchMode.TIMER.name) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == TimerStopwatchMode.TIMER.name,
                onClick = { mode = TimerStopwatchMode.TIMER.name },
                label = { Text("المؤقت") },
            )
            FilterChip(
                selected = mode == TimerStopwatchMode.STOPWATCH.name,
                onClick = { mode = TimerStopwatchMode.STOPWATCH.name },
                label = { Text("ساعة الإيقاف") },
            )
        }
        if (mode == TimerStopwatchMode.TIMER.name) {
            TimerView()
        } else {
            StopwatchView()
        }
    }
}

@Composable
private fun TimerView() {
    var durationMillis by rememberSaveable { mutableStateOf(300_000L) }
    var remainingMillis by rememberSaveable { mutableStateOf(300_000L) }
    var running by rememberSaveable { mutableStateOf(false) }
    var targetRealtime by rememberSaveable { mutableStateOf(0L) }

    LaunchedEffect(running) {
        if (running) {
            targetRealtime = SystemClock.elapsedRealtime() + remainingMillis
            while (running) {
                remainingMillis = (targetRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                if (remainingMillis == 0L) {
                    running = false
                } else {
                    delay(100)
                }
            }
        }
    }

    Text(formatDuration(remainingMillis), fontSize = 48.sp, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = {
            if (!running) {
                durationMillis = (durationMillis - 60_000L).coerceAtLeast(60_000L)
                remainingMillis = durationMillis
            }
        }) { Text("- دقيقة") }
        OutlinedButton(onClick = {
            if (!running) {
                durationMillis = (durationMillis + 60_000L).coerceAtMost(24 * 60 * 60 * 1000L)
                remainingMillis = durationMillis
            }
        }) { Text("+ دقيقة") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            if (running) {
                running = false
            } else if (remainingMillis > 0L) {
                running = true
            }
        }) { Text(if (running) "إيقاف مؤقت" else "ابدأ") }
        OutlinedButton(onClick = {
            running = false
            remainingMillis = durationMillis
        }) { Text("إعادة") }
    }
}

@Composable
private fun StopwatchView() {
    var elapsedMillis by rememberSaveable { mutableStateOf(0L) }
    var running by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(running) {
        if (running) {
            val startRealtime = SystemClock.elapsedRealtime() - elapsedMillis
            while (running) {
                elapsedMillis = SystemClock.elapsedRealtime() - startRealtime
                delay(50)
            }
        }
    }

    Text(formatStopwatch(elapsedMillis), fontSize = 48.sp, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { running = !running }) { Text(if (running) "إيقاف" else "ابدأ") }
        OutlinedButton(onClick = {
            running = false
            elapsedMillis = 0L
        }) { Text("إعادة") }
    }
}

internal fun formatDuration(milliseconds: Long): String {
    val totalSeconds = (milliseconds + 999) / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

internal fun formatStopwatch(milliseconds: Long): String {
    val tenths = (milliseconds / 100).coerceAtLeast(0)
    val seconds = tenths / 10
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    val remainingTenths = tenths % 10
    return "%02d:%02d.%d".format(minutes, remainingSeconds, remainingTenths)
}
