package com.mccal.folio

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.format.Formatter
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AiMessage(val isUser: Boolean, val text: String)

class AiraAiActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AiraAiScreen(onClose = { finish() })
        }
    }
}

@Composable
private fun AiraAiScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val scroll = rememberScrollState()
    var input by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            AiMessage(
                isUser = false,
                text = "Hey Boss! I'm AiraAI built right into AiraOS. Ask me to open Settings, Wi-Fi, Bluetooth, Developer Options, AiraTerminal, or check device specs!",
            ),
        )
    }

    LaunchedEffect(messages.size) {
        scroll.animateScrollTo(scroll.maxValue)
    }

    fun handlePrompt(raw: String) {
        val q = raw.trim()
        if (q.isEmpty()) return
        messages.add(AiMessage(isUser = true, text = q))
        val lower = q.lowercase()
        val reply = when {
            "terminal" in lower || "kali" in lower || "airalang" in lower -> {
                context.startActivity(Intent(context, AiraTerminalActivity::class.java))
                "Opening AiraTerminal (Kali UI + AiraLang Pre-installed)!"
            }
            "wifi" in lower || "wi-fi" in lower -> {
                openSys(context, Settings.ACTION_WIFI_SETTINGS)
                "Opening Wi-Fi settings."
            }
            "bluetooth" in lower -> {
                openSys(context, Settings.ACTION_BLUETOOTH_SETTINGS)
                "Opening Bluetooth settings."
            }
            "developer" in lower || "adb" in lower -> {
                openSys(context, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                "Opening Developer Options."
            }
            "about" in lower || "ram" in lower || "spec" in lower -> {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
                val ram = Formatter.formatShortFileSize(context, mi.totalMem)
                "AiraOS 1.0 on ${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} · RAM: $ram."
            }
            "setting" in lower -> {
                context.startActivity(Intent(context, AiraSettingsActivity::class.java))
                "Opening AiraOS Settings."
            }
            "media" in lower || "music" in lower || "song" in lower || "notification" in lower -> {
                openSys(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                "Opening Notification & Media Access — enable AiraOS so playing songs appear in Control Center!"
            }
            else -> {
                "Got it! Right now I can control AiraOS locally (Terminal, Wi-Fi, Bluetooth, Developer Options, About Specs, Media Access). Try tapping a quick chip below!"
            }
        }
        messages.add(AiMessage(isUser = false, text = reply))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .statusBarsPadding()
            .imePadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF0E1525), Color(0xFF1A1026))))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.aira_os_logo),
                    contentDescription = "AiraAI",
                    modifier = Modifier.size(38.dp).clip(CircleShape),
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("AiraAI", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("AiraOS Native Assistant", color = Color(0xFF00E5FF), fontSize = 11.sp)
                }
            }
            Text(
                text = "Done",
                color = Color(0xFF00E5FF),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onClose() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }

        // Chat List
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            messages.forEach { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (msg.isUser) Color(0xFF006680) else Color(0xFF16181F))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(msg.text, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }
        }

        // Quick Action Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "Device Specs",
                "Open Terminal",
                "Enable Media Access",
                "Wi-Fi",
                "Developer Options",
                "AiraOS Settings",
            ).forEach { chip ->
                Text(
                    text = chip,
                    color = Color(0xFF00E5FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF121824))
                        .clickable { handlePrompt(chip) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }

        // Input Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0D1017))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                cursorBrush = SolidColor(Color(0xFF00E5FF)),
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val q = input
                    input = ""
                    handlePrompt(q)
                }),
                decorationBox = { inner ->
                    if (input.isEmpty()) {
                        Text("Ask AiraAI anything...", color = Color(0xFF6B7280), fontSize = 15.sp)
                    }
                    inner()
                },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Send",
                color = Color.Black,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF00E5FF))
                    .clickable {
                        val q = input
                        input = ""
                        handlePrompt(q)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

private fun openSys(context: Context, action: String) {
    runCatching {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
