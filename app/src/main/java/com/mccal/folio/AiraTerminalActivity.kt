package com.mccal.folio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val KaliBg = Color(0xFF05070B)
private val KaliBar = Color(0xFF0D1119)
private val KaliCyan = Color(0xFF00E5FF)
private val KaliPurple = Color(0xFFA855F7)
private val KaliGreen = Color(0xFF22C55E)
private val KaliText = Color(0xFFE5E7EB)

class AiraTerminalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AiraKaliTerminalScreen(onClose = { finish() })
        }
    }
}

@Composable
private fun AiraKaliTerminalScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    var input by remember { mutableStateOf("") }
    var isRoot by remember { mutableStateOf(false) }
    var cwd by remember { mutableStateOf(context.filesDir.absolutePath) }
    val lines = remember {
        mutableStateListOf(
            "┌──────────────────────────────────────────┐",
            "│  AiraOS Kali Terminal · AiraLang Built-In │",
            "└──────────────────────────────────────────┘",
            "Type 'help', 'airalang --version', or any Linux command.",
            "",
        )
    }

    LaunchedEffect(Unit) {
        isRoot = withContext(Dispatchers.IO) { checkRootAvailable() }
    }

    LaunchedEffect(lines.size) {
        scroll.animateScrollTo(scroll.maxValue)
    }

    fun runCommand(rawCmd: String) {
        val cmd = rawCmd.trim()
        if (cmd.isEmpty()) return
        val userTag = if (isRoot) "root" else "aira"
        lines.add("┌──($userTag㉿airaos)-[$cwd]")
        lines.add("└─\$ $cmd")

        if (cmd == "clear") {
            lines.clear()
            return
        }
        if (cmd == "help") {
            lines.add("Built-in: airalang, help, clear, sysinfo, su, termux")
            lines.add("Linux/Android: ls, pwd, id, uname -a, getprop, ip addr, df -h, ps, ping -c 2 <host>")
            lines.add("Mode: " + if (isRoot) "ROOT UNLOCKED (su available)" else "NON-ROOT (rootless mode; auto-unlocks when rooted)")
            return
        }
        if (cmd == "termux") {
            val launched = runCatching {
                val intent = context.packageManager.getLaunchIntentForPackage("com.termux")
                if (intent != null) {
                    context.startActivity(intent)
                    true
                } else false
            }.getOrDefault(false)
            lines.add(if (launched) "Launched full Kali/Termux environment." else "Full Termux package not installed; using built-in AiraTerminal shell.")
            return
        }
        if (cmd.startsWith("airalang")) {
            lines.addAll(runAiraLang(cmd))
            return
        }
        if (cmd.startsWith("cd ")) {
            val target = cmd.removePrefix("cd ").trim()
            val next = if (target.startsWith("/")) File(target) else File(cwd, target)
            if (next.isDirectory) {
                cwd = next.canonicalPath
            } else {
                lines.add("cd: no such directory: $target")
            }
            return
        }

        scope.launch {
            val out = withContext(Dispatchers.IO) { executeShell(cmd, cwd, isRoot) }
            lines.addAll(out)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliBg)
            .statusBarsPadding()
            .imePadding(),
    ) {
        // Kali Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliBar)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "AiraTerminal · Kali UI",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
                Text(
                    text = if (isRoot) "MODE: ROOT UNLOCKED · AiraLang Ready" else "MODE: NON-ROOT · AiraLang Ready",
                    color = if (isRoot) KaliGreen else KaliCyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kali/Termux",
                    color = KaliPurple,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A1F2E))
                        .clickable { runCommand("termux") }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
                Text(
                    text = "Exit",
                    color = Color(0xFFF87171),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF281519))
                        .clickable { onClose() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        // Terminal Output Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(12.dp),
        ) {
            lines.forEach { line ->
                val color = when {
                    line.startsWith("┌──") || line.startsWith("└─") -> KaliCyan
                    line.startsWith("│") || line.startsWith("┌─") || line.startsWith("└─") -> KaliPurple
                    line.startsWith("[AiraLang]") -> KaliGreen
                    else -> KaliText
                }
                Text(
                    text = line,
                    color = color,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Spacer(Modifier.height(6.dp))
            val userTag = if (isRoot) "root" else "aira"
            Text(
                text = "┌──($userTag㉿airaos)-[$cwd]",
                color = KaliCyan,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "└─\$ ",
                    color = KaliCyan,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                )
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    cursorBrush = SolidColor(KaliCyan),
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        val toRun = input
                        input = ""
                        runCommand(toRun)
                    }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Kali Extra Keys Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliBar)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "airalang" to { input = "airalang eval \"print(\\\"Hello AiraOS\\\")\"" },
                "uname -a" to { runCommand("uname -a") },
                "ip addr" to { runCommand("ip addr") },
                "ls -la" to { runCommand("ls -la") },
                "getprop" to { runCommand("getprop ro.product.model") },
                "clear" to { runCommand("clear") },
                "|" to { input += " | " },
                "/" to { input += "/" },
            ).forEach { (label, action) ->
                Text(
                    text = label,
                    color = KaliCyan,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF161C28))
                        .clickable { action() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

private fun checkRootAvailable(): Boolean {
    return runCatching {
        val p = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText()
        p.waitFor() == 0 && out.contains("uid=0")
    }.getOrDefault(false)
}

private fun executeShell(cmd: String, cwd: String, useRoot: Boolean): List<String> {
    return runCatching {
        val pb = if (useRoot && cmd.startsWith("su ")) {
            ProcessBuilder("su", "-c", cmd.removePrefix("su "))
        } else {
            ProcessBuilder("sh", "-c", cmd)
        }
        pb.directory(File(cwd))
        pb.redirectErrorStream(true)
        val proc = pb.start()
        val output = proc.inputStream.bufferedReader().readLines().take(120)
        proc.waitFor()
        if (output.isEmpty()) listOf("(ok)") else output
    }.getOrElse { listOf("error: ${it.message}") }
}

private fun runAiraLang(cmd: String): List<String> {
    if (cmd == "airalang" || cmd == "airalang --version") {
        return listOf(
            "[AiraLang] v1.0.0 (Pre-installed in AiraOS Terminal)",
            "Usage: airalang eval \"print(\\\"Hello\\\")\"",
        )
    }
    if (cmd.startsWith("airalang eval ")) {
        val body = cmd.removePrefix("airalang eval ").trim().trim('"')
        val printRegex = Regex("""print\((.+)\)""")
        val match = printRegex.find(body)
        if (match != null) {
            val expr = match.groupValues[1].trim().trim('"', '\'')
            return listOf("[AiraLang] $expr")
        }
        return listOf("[AiraLang] Executed: $body")
    }
    return listOf("[AiraLang] Unknown subcommand. Try: airalang --version")
}
