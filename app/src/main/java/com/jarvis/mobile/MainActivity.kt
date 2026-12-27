package com.jarvis.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Midnight = Color(0xFF050B16)
private val Cyan = Color(0xFF25D9FF)
private val Blue = Color(0xFF176BFF)
private val Muted = Color(0xFF8CA8C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisScreen() }
    }
}

@Composable
private fun JarvisScreen() {
    var prompt by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("SISTEMA INICIALIZADO") }
    var lastMessage by remember { mutableStateOf("Olá. Sou o JARVIS. Minha interface está pronta; minhas funções de voz e IA ainda estão em desenvolvimento.") }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Midnight,
        surface = Color(0xFF0B1728),
        primary = Cyan,
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF0B1D35), Midnight, Color(0xFF02060D))))
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("J.A.R.V.I.S", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("MOBILE  •  v0.1", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(42.dp))
            Box(
                modifier = Modifier.size(218.dp).border(1.dp, Cyan.copy(alpha = .55f), CircleShape)
                    .padding(12.dp).border(1.dp, Blue.copy(alpha = .65f), CircleShape)
                    .padding(12.dp).background(Color(0xFF0B2740), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("J", color = Cyan, fontSize = 76.sp, fontWeight = FontWeight.ExtraLight)
                    Text("ONLINE UI", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("À SUA DISPOSIÇÃO", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text(status, color = Cyan, fontSize = 10.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(28.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1728)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("CONSOLE", color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(lastMessage, color = Color(0xFFD7E8F7), fontSize = 14.sp, lineHeight = 21.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF10243A), RoundedCornerShape(16.dp)).padding(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    decorationBox = { inner ->
                        if (prompt.isEmpty()) Text("Digite uma mensagem...", color = Muted, fontSize = 14.sp)
                        inner()
                    }
                )
                IconButton(onClick = {
                    if (prompt.isNotBlank()) {
                        lastMessage = "Mensagem recebida: $prompt\nA conexão com a IA será adicionada em uma próxima etapa."
                        prompt = ""
                        status = "ENTRADA DE TEXTO RECEBIDA"
                    }
                }) {
                    Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Cyan)
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { status = "MÓDULO DE VOZ AINDA NÃO INTEGRADO" },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)
            ) {
                Icon(Icons.Default.GraphicEq, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("ATIVAR VOZ", letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("WAKE WORD OFFLINE • KOKORO • IA ONLINE", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}
