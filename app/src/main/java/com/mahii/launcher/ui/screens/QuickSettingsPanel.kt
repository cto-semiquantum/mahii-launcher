package com.mahii.launcher.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mahii.launcher.ui.components.GlassSurface
import com.mahii.launcher.ui.theme.DeepPurple
import com.mahii.launcher.ui.theme.GlassBorder
import com.mahii.launcher.ui.theme.LavenderHighlight
import com.mahii.launcher.ui.theme.MidnightBlack
import com.mahii.launcher.ui.theme.NeonViolet
import com.mahii.launcher.ui.theme.TextPrimary
import com.mahii.launcher.ui.theme.TextSecondary
import com.mahii.launcher.util.AppUpdater
import com.mahii.launcher.util.BatteryStatus
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuickSettingsPanel(
    currentTimeMillis: Long,
    batteryStatus: BatteryStatus,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val timeText = remember(currentTimeMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val dateText = remember(currentTimeMillis) {
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(currentTimeMillis))
    }

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val maxVol = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volumeLevel by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol)
    }
    var brightnessLevel by remember { mutableFloatStateOf(0.7f) }
    var torchOn by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf("Tap to check") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBlack.copy(alpha = 0.96f))
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header: Time, Date, Battery, Settings, Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = timeText, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(text = "$dateText  •  ${batteryStatus.level}%", style = MaterialTheme.typography.bodyMedium, color = LavenderHighlight)
            }
            Row {
                IconButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }) {
                    Icon(Icons.Rounded.Settings, contentDescription = "System Settings", tint = TextPrimary)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Panel", tint = TextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2x3 Quick Settings Tiles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                icon = Icons.Rounded.Wifi,
                title = "Wi-Fi",
                subtitle = "Settings",
                active = true,
                onClick = { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                modifier = Modifier.weight(1f)
            )
            QuickTile(
                icon = Icons.Rounded.Bluetooth,
                title = "Bluetooth",
                subtitle = "Settings",
                active = false,
                onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                icon = Icons.Rounded.SignalCellularAlt,
                title = "Mobile Data",
                subtitle = "5G",
                active = false,
                onClick = { context.startActivity(Intent(Settings.ACTION_DATA_ROAMING_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                modifier = Modifier.weight(1f)
            )
            QuickTile(
                icon = Icons.Rounded.FlashlightOn,
                title = "Torch",
                subtitle = if (torchOn) "On" else "Off",
                active = torchOn,
                onClick = { torchOn = !torchOn },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                icon = Icons.Rounded.ScreenRotation,
                title = "Auto Rotate",
                subtitle = "Display",
                active = false,
                onClick = { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                modifier = Modifier.weight(1f)
            )
            QuickTile(
                icon = Icons.Rounded.DoNotDisturbOn,
                title = "Do Not Disturb",
                subtitle = "Sound",
                active = false,
                onClick = { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                icon = Icons.Rounded.Home,
                title = "Switch Launcher",
                subtitle = "1-tap default",
                active = false,
                onClick = { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                modifier = Modifier.weight(1f)
            )
            QuickTile(
                icon = Icons.Rounded.SystemUpdate,
                title = "MAHII Update",
                subtitle = updateStatus,
                active = false,
                onClick = {
                    updateStatus = "Checking..."
                    scope.launch {
                        val res = AppUpdater.checkForUpdate(context)
                        if (res.hasUpdate && res.apkUrl != null) {
                            updateStatus = "v${res.latestVersion} downloading"
                            AppUpdater.downloadAndInstall(context, res.apkUrl, res.latestVersion)
                        } else {
                            updateStatus = "Up to date (v${res.latestVersion})"
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Brightness & Volume Sliders
        GlassSurface(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Brightness6, contentDescription = "Brightness", tint = LavenderHighlight, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Slider(
                        value = brightnessLevel,
                        onValueChange = { brightnessLevel = it },
                        colors = SliderDefaults.colors(thumbColor = TextPrimary, activeTrackColor = NeonViolet),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Volume", tint = LavenderHighlight, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Slider(
                        value = volumeLevel,
                        onValueChange = {
                            volumeLevel = it
                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                        },
                        colors = SliderDefaults.colors(thumbColor = TextPrimary, activeTrackColor = NeonViolet),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Notifications section
        GlassSurface(cornerRadius = 22.dp, alpha = 0.55f, modifier = Modifier.fillMaxWidth().weight(1f)) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No new notifications", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (active) NeonViolet else DeepPurple.copy(alpha = 0.8f))
            .border(1.dp, if (active) NeonViolet else GlassBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (active) MidnightBlack else LavenderHighlight,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) MidnightBlack else TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (active) MidnightBlack.copy(alpha = 0.75f) else TextSecondary
            )
        }
    }
}
