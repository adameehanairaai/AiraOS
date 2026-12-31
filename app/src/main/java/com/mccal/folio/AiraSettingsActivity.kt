package com.mccal.folio

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.text.format.Formatter
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

private val AiraBlack = Color(0xFF000000)
private val AiraCard = Color(0xFF16181F)
private val AiraDivider = Color(0xFF272A36)
private val AiraCyan = Color(0xFF00E5FF)
private val AiraPurple = Color(0xFFA855F7)
private val AiraMuted = Color(0xFF9CA3AF)

class AiraSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val startAbout = intent?.getBooleanExtra("open_about", false) == true
        setContent {
            AiraSettingsRoot(initialShowAbout = startAbout, onClose = { finish() })
        }
    }
}

@Composable
private fun AiraSettingsRoot(initialShowAbout: Boolean = false, onClose: () -> Unit) {
    var showAbout by remember { mutableStateOf(initialShowAbout) }
    if (showAbout) {
        AboutAiraOSScreen(onBack = { showAbout = false })
    } else {
        AiraMainSettingsScreen(
            onOpenAbout = { showAbout = true },
            onClose = onClose,
        )
    }
}

@Composable
private fun AiraMainSettingsScreen(
    onOpenAbout: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(SettingKeys.PREFS, Context.MODE_PRIVATE)
    }
    var showAppLibrary by remember {
        mutableStateOf(prefs.getBoolean(SettingKeys.SHOW_APP_LIBRARY, false))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AiraBlack)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Done",
                color = AiraCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onClose() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        // Apple-style top OS Banner -> opens About AiraOS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF131B2E), Color(0xFF1C142B)),
                    ),
                )
                .clickable { onOpenAbout() }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = R.drawable.aira_os_logo),
                contentDescription = "AiraOS",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AiraOS 1.0",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${Build.MANUFACTURER} ${Build.MODEL} · Tap for About AiraOS",
                    color = AiraMuted,
                    fontSize = 13.sp,
                )
            }
            Text(text = "›", color = AiraCyan, fontSize = 24.sp, fontWeight = FontWeight.Light)
        }

        Spacer(Modifier.height(18.dp))

        SectionLabel("AIRAOS & INTERFACE")
        SettingsCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BadgeDot(AiraPurple)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Side App Library Page", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text("Keep off to show all apps on Home pages", color = AiraMuted, fontSize = 12.sp)
                }
                Switch(
                    checked = showAppLibrary,
                    onCheckedChange = { checked ->
                        showAppLibrary = checked
                        prefs.edit().putBoolean(SettingKeys.SHOW_APP_LIBRARY, checked).apply()
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AiraCyan),
                )
            }
            CardDivider()
            SettingsRow("Launcher, Dock & Control Center", "AiraOS Layout, Dynamic Island & Tweaks", AiraCyan) {
                context.startActivity(Intent(context, FolioSettingsActivity::class.java))
            }
            CardDivider()
            SettingsRow("AiraTerminal (Kali Shell)", "Built-in Kali UI + AiraLang Pre-installed", Color(0xFF22C55E)) {
                context.startActivity(Intent(context, AiraTerminalActivity::class.java))
            }
        }

        Spacer(Modifier.height(18.dp))

        SectionLabel("PERMISSIONS & DEFAULT OS")
        SettingsCard {
            SettingsRow("Default Home App", "Set AiraOS as your primary launcher", AiraCyan) {
                launchSystemSettings(context, Settings.ACTION_HOME_SETTINGS)
            }
            CardDivider()
            SettingsRow("Notification Center Access", "Enable AiraOS Notification Panel & Island", Color(0xFFF59E0B)) {
                launchSystemSettings(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            }
            CardDivider()
            SettingsRow("Control Center Over Apps", "Enable AiraOS Accessibility Overlay", AiraPurple) {
                launchSystemSettings(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
            }
        }

        Spacer(Modifier.height(18.dp))

        SectionLabel("SYSTEM SERVICES (ANDROID KERNEL)")
        SettingsCard {
            SettingsRow("Wi-Fi", "Wireless networks & Saved connections", Color(0xFF3B82F6)) {
                launchSystemSettings(context, Settings.ACTION_WIFI_SETTINGS)
            }
            CardDivider()
            SettingsRow("Bluetooth", "Pair & manage audio devices", Color(0xFF60A5FA)) {
                launchSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)
            }
            CardDivider()
            SettingsRow("Mobile Network & SIM", "5G/4G carrier, data & roaming", Color(0xFF10B981)) {
                launchSystemSettings(context, Settings.ACTION_NETWORK_OPERATOR_SETTINGS)
            }
            CardDivider()
            SettingsRow("Display & Brightness", "Refresh rate, dark mode & font size", Color(0xFF38BDF8)) {
                launchSystemSettings(context, Settings.ACTION_DISPLAY_SETTINGS)
            }
            CardDivider()
            SettingsRow("Sound & Vibration", "Media, ringtone & haptics", Color(0xFFEC4899)) {
                launchSystemSettings(context, Settings.ACTION_SOUND_SETTINGS)
            }
            CardDivider()
            SettingsRow("Battery", "Power usage & optimization", Color(0xFF22C55E)) {
                launchSystemSettings(context, Intent.ACTION_POWER_USAGE_SUMMARY)
            }
            CardDivider()
            SettingsRow("Apps", "Installed applications & permissions", Color(0xFFF97316)) {
                launchSystemSettings(context, Settings.ACTION_APPLICATION_SETTINGS)
            }
            CardDivider()
            SettingsRow("Security & Privacy", "Biometrics, screen lock & privacy", Color(0xFF6366F1)) {
                launchSystemSettings(context, Settings.ACTION_SECURITY_SETTINGS)
            }
            CardDivider()
            SettingsRow("Developer Options", "USB debugging, ADB & animations", Color(0xFFEF4444)) {
                launchSystemSettings(context, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun AboutAiraOSScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val ramText = remember(context) {
        runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            Formatter.formatShortFileSize(context, info.totalMem)
        }.getOrDefault("Unknown")
    }
    val storageText = remember(context) {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes
            val avail = stat.availableBytes
            "${Formatter.formatShortFileSize(context, avail)} free / ${Formatter.formatShortFileSize(context, total)}"
        }.getOrDefault("Unknown")
    }
    val kernelText = remember {
        runCatching {
            File("/proc/version").readText().trim().substringBefore(" #")
        }.getOrDefault("Linux Kernel (${System.getProperty("os.version") ?: "Android"})")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AiraBlack)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "‹ Settings",
                color = AiraCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onBack() }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = R.drawable.aira_os_logo),
                contentDescription = "AiraOS Logo",
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )
            Spacer(Modifier.height(10.dp))
            Text("AiraOS", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Version 1.0 (Nova) · Open Source", color = AiraCyan, fontSize = 13.sp)
        }

        SectionLabel("OS & HARDWARE")
        SettingsCard {
            InfoRow("OS Name", "AiraOS 1.0")
            CardDivider()
            InfoRow("Architecture", "Android Kernel + AiraUI")
            CardDivider()
            InfoRow("Device Model", "${Build.MANUFACTURER} ${Build.MODEL}")
            CardDivider()
            InfoRow("Android Base", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            CardDivider()
            InfoRow("Memory (RAM)", ramText)
            CardDivider()
            InfoRow("Internal Storage", storageText)
            CardDivider()
            InfoRow("Kernel", kernelText)
            CardDivider()
            InfoRow("License", "MIT Open Source")
        }

        Spacer(Modifier.height(16.dp))

        SettingsCard {
            SettingsRow("System Info (Android About)", "Open underlying Android device info", AiraMuted) {
                launchSystemSettings(context, Settings.ACTION_DEVICE_INFO_SETTINGS)
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = AiraMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AiraCard),
        content = content,
    )
}

@Composable
private fun CardDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 46.dp),
        thickness = 0.5.dp,
        color = AiraDivider,
    )
}

@Composable
private fun BadgeDot(color: Color) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BadgeDot(accent)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = AiraMuted, fontSize = 12.sp)
        }
        Text("›", color = AiraMuted, fontSize = 20.sp)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color.White, fontSize = 14.sp)
        Spacer(Modifier.width(12.dp))
        Text(value, color = AiraMuted, fontSize = 13.sp)
    }
}

private fun launchSystemSettings(context: Context, action: String) {
    runCatching {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
