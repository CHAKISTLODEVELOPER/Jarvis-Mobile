package com.jarvis.mobile

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.net.Uri
import android.speech.tts.TextToSpeech
import java.util.Locale
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

private val Night = Color(0xFF071326)
private val Panel = Color(0xFF101F37)
private val Panel2 = Color(0xFF152947)
private val Cyan = Color(0xFF43D9FF)
private val Blue = Color(0xFF527CFF)
private val Soft = Color(0xFF9CB2CE)
private val White = Color(0xFFEAF4FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisDashboard(SecureKeyStore(applicationContext)) }
    }
}

@Composable
private fun JarvisDashboard(store: SecureKeyStore) {
    var prompt by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("TODOS OS SISTEMAS OPERACIONAIS") }
    var output by remember { mutableStateOf("Olá. Sou o JARVIS. Estou pronto para ajudar. Configure sua chave Gemini para ativar a inteligência online.") }
    var key by remember { mutableStateOf(store.readGeminiKey().orEmpty()) }
    var settings by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var wakeEnabled by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val kokoroInstalled = remember(context) {
        runCatching {
            context.packageManager.getApplicationInfo("com.labsii.voices", 0)
            true
        }.getOrDefault(false)
    }
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context, kokoroInstalled) {
        TextToSpeech(context, { result ->
            ttsReady = result == TextToSpeech.SUCCESS
        }, if (kokoroInstalled) "com.labsii.voices" else null)
    }
    LaunchedEffect(ttsReady) {
        if (ttsReady) {
            val languageResult = tts.setLanguage(Locale("pt", "BR"))
            tts.setSpeechRate(0.96f)
            tts.setPitch(0.92f)
            status = when {
                kokoroInstalled && languageResult >= TextToSpeech.LANG_AVAILABLE -> "KOKORO • VOZ BRASILEIRA PRONTA"
                kokoroInstalled -> "KOKORO INSTALADO • VERIFIQUE VOZ PT-BR"
                else -> "VOZ ANDROID ATIVA • KOKORO AINDA NÃO INSTALADO"
            }
        }
    }
    DisposableEffect(tts) {
        onDispose { tts.stop(); tts.shutdown() }
    }
    val wakePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val serviceIntent = Intent(context, WakeWordService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(serviceIntent) else context.startService(serviceIntent)
            wakeEnabled = true
            status = "ATIVAÇÃO JARVIS • ESCUTA LOCAL ATIVA"
        } else status = "PERMISSÃO DE MICROFONE NEGADA"
    }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == WakeWordService.ACTION_WAKE) {
                    val heard = intent.getStringExtra(WakeWordService.EXTRA_PHRASE).orEmpty()
                    wakeEnabled = false
                    status = "JARVIS DETECTADO • OUVINDO COMANDO"
                    if (heard.isNotBlank()) {
                        prompt = heard
                        status = "COMANDO RECONHECIDO • TOQUE ENVIAR"
                        val resume = Intent(context, WakeWordService::class.java)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(resume) else context.startService(resume)
                        wakeEnabled = true
                    } else {
                        SpeechInput.listen(context, { phrase ->
                            prompt = phrase
                            status = "COMANDO RECONHECIDO • TOQUE ENVIAR"
                            val resume = Intent(context, WakeWordService::class.java)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(resume) else context.startService(resume)
                            wakeEnabled = true
                        }, { error -> status = error })
                    }
                } else if (intent?.action == WakeWordService.ACTION_STATUS) {
                    status = intent.getStringExtra(WakeWordService.EXTRA_STATUS).orEmpty()
                    wakeEnabled = false
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(WakeWordService.ACTION_WAKE)
            addAction(WakeWordService.ACTION_STATUS)
        }
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else context.registerReceiver(receiver, filter)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            status = "OUVINDO • FALE AGORA"
            SpeechInput.listen(context, { phrase ->
                prompt = phrase
                status = "FALA RECONHECIDA • PRONTA PARA ENVIAR"
            }, { error -> status = error })
        } else status = "PERMISSÃO DE MICROFONE NEGADA"
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Cyan,
        onSurface = White, onBackground = White
    )) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF152B4A), Night, Color(0xFF050B14))))) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp)) {
                // Header
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("J.A.R.V.I.S", color = Cyan, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("PERSONAL AI • MOBILE", color = Soft, fontSize = 9.sp, letterSpacing = 1.8.sp)
                    }
                    Surface(color = Color(0xFF173B45), shape = CircleShape) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(7.dp).background(Color(0xFF48E0A0), CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text("ONLINE", color = Color(0xFF8EF0C0), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(onClick = { settings = true }) { Icon(Icons.Default.Settings, "Configurações", tint = Cyan) }
                }

                Spacer(Modifier.height(14.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    // Hero panel
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(100.dp).border(1.dp, Cyan.copy(alpha = .65f), CircleShape).padding(7.dp)
                                .border(1.dp, Blue.copy(alpha = .75f), CircleShape).background(Color(0xFF102B49), CircleShape),
                                contentAlignment = Alignment.Center) {
                                Text("J", color = Cyan, fontSize = 54.sp, fontWeight = FontWeight.ExtraLight)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text("BOM DIA. COMO POSSO AJUDAR?", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
                                Spacer(Modifier.height(7.dp))
                                Text(status, color = Cyan, fontSize = 9.sp, letterSpacing = 1.sp)
                                Spacer(Modifier.height(9.dp))
                                Text("Seu assistente pessoal está pronto.", color = Soft, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(17.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("PAINEL DE CONTROLE", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                        Spacer(Modifier.weight(1f))
                        Text("VISÃO GERAL", color = Soft, fontSize = 9.sp)
                    }
                    Spacer(Modifier.height(9.dp))

                    // Dashboard tiles, arranged as two columns on phones
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        DashboardTile(Modifier.weight(1f), Icons.Default.Mic, "COMANDO DE VOZ", "Toque para falar", Cyan) { micPermission.launch(Manifest.permission.RECORD_AUDIO) }
                        DashboardTile(Modifier.weight(1f), Icons.Default.AutoAwesome, "INTELIGÊNCIA", if (key.isBlank()) "Configurar Gemini" else "Gemini conectado", Blue) { settings = true }
                    }
                    Spacer(Modifier.height(9.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        DashboardTile(Modifier.weight(1f), Icons.Default.History, "ATIVIDADE", "Conversa atual", Color(0xFFB49AFF)) { status = "ATIVIDADE DA SESSÃO ATUAL" }
                        DashboardTile(Modifier.weight(1f), Icons.Default.Tune, "PREFERÊNCIAS", "Ajustes do sistema", Color(0xFFFFC66D)) { settings = true }
                    }

                    Spacer(Modifier.height(9.dp))
                    DashboardTile(Modifier.fillMaxWidth(), Icons.Default.RecordVoiceOver,
                        "PALAVRA DE ATIVAÇÃO", if (wakeEnabled) "Escutando JARVIS • toque para desligar" else "Ativar detecção local da palavra JARVIS",
                        if (wakeEnabled) Color(0xFF48E0A0) else Cyan) {
                        if (wakeEnabled) {
                            context.stopService(Intent(context, WakeWordService::class.java))
                            wakeEnabled = false
                            status = "ATIVAÇÃO POR VOZ DESLIGADA"
                        } else wakePermission.launch(Manifest.permission.RECORD_AUDIO)
                    }

                    Spacer(Modifier.height(17.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("CONSOLE DO JARVIS", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.Terminal, null, tint = Cyan, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.height(9.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xE6101B2E)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp)) {
                            Text("ÚLTIMA INTERAÇÃO", color = Cyan, fontSize = 9.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(9.dp))
                            Text(output, color = White, fontSize = 13.sp, lineHeight = 20.sp)
                            if (busy) {
                                Spacer(Modifier.height(12.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(Modifier.size(16.dp), color = Cyan, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(9.dp))
                                    Text("Processando sua solicitação...", color = Soft, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.StickyNote2, null, tint = Cyan, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("NOTA RÁPIDA", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Seu painel está pronto para receber novos módulos.", color = Soft, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // Fixed message composer
                Row(Modifier.fillMaxWidth().background(Panel2, RoundedCornerShape(16.dp)).padding(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = prompt, onValueChange = { prompt = it },
                        modifier = Modifier.weight(1f).padding(horizontal = 11.dp, vertical = 12.dp),
                        singleLine = true, enabled = !busy,
                        textStyle = TextStyle(color = White, fontSize = 14.sp),
                        decorationBox = { inner -> if (prompt.isEmpty()) Text("Escreva para o JARVIS...", color = Soft, fontSize = 13.sp); inner() }
                    )
                    IconButton(enabled = !busy && prompt.isNotBlank(), onClick = {
                        val q = prompt.trim(); prompt = ""
                        if (key.isBlank()) {
                            output = "Abra as configurações e cadastre sua chave Gemini para ativar a IA online."
                            status = "CONFIGURAÇÃO NECESSÁRIA"
                        } else {
                            output = "VOCÊ: $q\n\nJARVIS está pensando..."
                            status = "PROCESSANDO SOLICITAÇÃO"; busy = true
                            scope.launch {
                                try {
                                    val answer = GeminiClient.ask(key, q)
                                    output = "VOCÊ: $q\n\nJARVIS: " + answer
                                    status = "RESPOSTA RECEBIDA"
                                    if (ttsReady) tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "jarvis-answer")
                                } catch (e: Exception) {
                                    output = "VOCÊ: $q\n\nJARVIS: " + (e.message ?: "Falha de conexão. Verifique sua internet.")
                                    status = "FALHA NA CONEXÃO"
                                } finally { busy = false }
                            }
                        }
                    }) { Icon(Icons.Default.Send, "Enviar", tint = Cyan) }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { micPermission.launch(Manifest.permission.RECORD_AUDIO) },
                    Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) {
                    Icon(Icons.Default.GraphicEq, null); Spacer(Modifier.width(8.dp))
                    Text("ATIVAR VOZ", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }
        }

        if (settings) {
            var edit by remember { mutableStateOf(key) }
            AlertDialog(
                onDismissRequest = { settings = false },
                title = { Text("Configurações do JARVIS", color = Cyan) },
                text = {
                    Column {
                        Text("Voz neural Kokoro", color = Cyan, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            if (kokoroInstalled) "SC Kokoro detectado. Selecione a voz masculina pm_santa nas configurações do SC Kokoro; o JARVIS usará o mecanismo instalado."
                            else "Para ativar a voz neural masculina pm_santa, instale o mecanismo SC Kokoro. Ele baixa os modelos no próprio aparelho e funciona offline.",
                            color = Soft, fontSize = 11.sp, lineHeight = 16.sp
                        )
                        if (!kokoroInstalled) {
                            Spacer(Modifier.height(7.dp))
                            TextButton(onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.labsii.voices"))) }
                            }) { Text("INSTALAR SC KOKORO", color = Cyan) }
                        } else {
                            TextButton(onClick = {
                                runCatching { context.startActivity(Intent("android.settings.TTS_SETTINGS")) }
                            }) { Text("CONFIGURAÇÕES DE VOZ DO ANDROID", color = Cyan) }
                        }
                        Spacer(Modifier.height(12.dp))
                        Divider(color = Soft.copy(alpha = .25f))
                        Spacer(Modifier.height(10.dp))
                        Text("Chave da API Gemini", color = White)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(edit, { edit = it }, placeholder = { Text("Cole sua chave aqui") }, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Cyan, unfocusedBorderColor = Soft))
                        Spacer(Modifier.height(8.dp))
                        Text("A chave fica armazenada localmente com proteção do Android. Não a compartilhe.", color = Soft, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { store.saveGeminiKey(edit); key = edit.trim(); settings = false; status = if (key.isBlank()) "CHAVE REMOVIDA" else "CHAVE SALVA" }) { Text("SALVAR", color = Cyan) } },
                dismissButton = { TextButton(onClick = { settings = false }) { Text("FECHAR", color = Soft) } },
                containerColor = Panel
            )
        }
    }
}

@Composable
private fun DashboardTile(modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, accent: Color, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(91.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxSize().padding(11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            Column {
                Text(title, color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
                Text(subtitle, color = Soft, fontSize = 9.sp, maxLines = 1)
            }
        }
    }
}
