package com.jarvis.mobile
import android.os.Bundle
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
private val Midnight=Color(0xFF050B16)
private val Cyan=Color(0xFF25D9FF)
private val Blue=Color(0xFF176BFF)
private val Muted=Color(0xFF8CA8C5)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{JarvisScreen(SecureKeyStore(applicationContext))}}}
@Composable private fun JarvisScreen(store:SecureKeyStore){
 var prompt by remember{mutableStateOf("")};var status by remember{mutableStateOf("SISTEMA INICIALIZADO")}
 var output by remember{mutableStateOf("Olá. Sou o JARVIS. Configure sua chave Gemini para ativar minha inteligência online.")}
 var key by remember{mutableStateOf(store.readGeminiKey().orEmpty())};var settings by remember{mutableStateOf(false)};var busy by remember{mutableStateOf(false)}
 val scope= rememberCoroutineScope()
 val context=LocalContext.current
 val micPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->if(granted){status="OUVINDO...";SpeechInput.listen(context,{phrase->prompt=phrase;status="FALA RECONHECIDA • TOQUE ENVIAR"},{error->status=error})}else{status="PERMISSÃO DE MICROFONE NEGADA"}}
 MaterialTheme(colorScheme=darkColorScheme(background=Midnight,surface=Color(0xFF0B1728),primary=Cyan,onSurface=Color.White)){
  Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0B1D35),Midnight,Color(0xFF02060D)))).padding(horizontal=22.dp,vertical=24.dp),horizontalAlignment=Alignment.CenterHorizontally){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("J.A.R.V.I.S",color=Cyan,fontSize=17.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp);Row(verticalAlignment=Alignment.CenterVertically){Text("MOBILE • v0.3",color=Muted,fontSize=11.sp);IconButton(onClick={settings=true}){Icon(Icons.Default.Settings,"Configurações",tint=Cyan)}}}
   Spacer(Modifier.height(24.dp))
   Box(Modifier.size(174.dp).border(1.dp,Cyan.copy(alpha=.55f),CircleShape).padding(10.dp).border(1.dp,Blue.copy(alpha=.65f),CircleShape).padding(10.dp).background(Color(0xFF0B2740),CircleShape),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("J",color=Cyan,fontSize=68.sp,fontWeight=FontWeight.ExtraLight);Text(if(busy)"PROCESSANDO" else "JARVIS ONLINE",color=Muted,fontSize=9.sp,letterSpacing=1.5.sp)}}
   Spacer(Modifier.height(18.dp));Text("À SUA DISPOSIÇÃO",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.SemiBold,letterSpacing=2.sp);Spacer(Modifier.height(7.dp));Text(status,color=Cyan,fontSize=10.sp,letterSpacing=1.2.sp);Spacer(Modifier.height(18.dp))
   Card(Modifier.fillMaxWidth().weight(1f),colors=CardDefaults.cardColors(containerColor=Color(0xCC0B1728)),shape=RoundedCornerShape(18.dp)){Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)){Text("CONSOLE",color=Cyan,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(10.dp));Text(output,color=Color(0xFFD7E8F7),fontSize=14.sp,lineHeight=21.sp);if(busy){Spacer(Modifier.height(14.dp));CircularProgressIndicator(color=Cyan,modifier=Modifier.size(22.dp),strokeWidth=2.dp)}}}
   Spacer(Modifier.height(14.dp))
   Row(Modifier.fillMaxWidth().background(Color(0xFF10243A),RoundedCornerShape(16.dp)).padding(6.dp),verticalAlignment=Alignment.CenterVertically){
    BasicTextField(prompt,{prompt=it},Modifier.weight(1f).padding(horizontal=12.dp,vertical=12.dp),singleLine=true,enabled=!busy,textStyle=androidx.compose.ui.text.TextStyle(color=Color.White,fontSize=14.sp),decorationBox={inner->if(prompt.isEmpty())Text("Converse com o JARVIS...",color=Muted,fontSize=14.sp);inner()})
    IconButton(enabled=!busy&&prompt.isNotBlank(),onClick={val q=prompt.trim();prompt="";if(key.isBlank()){output="Toque na engrenagem e configure sua chave gratuita do Gemini.";status="CONFIGURAÇÃO NECESSÁRIA"}else{output="Você: "+q+"\n\nJARVIS está pensando...";status="CONECTANDO À IA";busy=true;scope.launch{try{output="Você: "+q+"\n\nJARVIS: "+GeminiClient.ask(key,q);status="RESPOSTA RECEBIDA"}catch(e:Exception){output="Você: "+q+"\n\nJARVIS: "+(e.message?:"Falha de conexão. Verifique sua internet.");status="FALHA NA CONEXÃO"}finally{busy=false}}}}){Icon(Icons.Default.Send,"Enviar",tint=Cyan)}
   }
   Spacer(Modifier.height(12.dp));OutlinedButton(onClick={micPermission.launch(Manifest.permission.RECORD_AUDIO)},Modifier.fillMaxWidth().height(50.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.outlinedButtonColors(contentColor=Cyan)){Icon(Icons.Default.GraphicEq,null);Spacer(Modifier.width(10.dp));Text("ATIVAR VOZ",letterSpacing=2.sp,fontWeight=FontWeight.Bold)}
   Spacer(Modifier.height(8.dp));Text("VOZ • RECONHECIMENTO PT-BR • IA ONLINE",color=Muted,fontSize=9.sp,letterSpacing=1.sp)
  }
  if(settings){var edit by remember{mutableStateOf(key)};AlertDialog(onDismissRequest={settings=false},title={Text("Configurar inteligência",color=Cyan)},text={Column{Text("Chave da API Gemini",color=Color.White);Spacer(Modifier.height(8.dp));OutlinedTextField(edit,{edit=it},placeholder={Text("Cole sua chave aqui")},singleLine=true,colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedBorderColor=Cyan,unfocusedBorderColor=Muted));Spacer(Modifier.height(8.dp));Text("A chave é criptografada no armazenamento protegido do Android. Não a envie para ninguém nem a publique no GitHub.",color=Muted,fontSize=11.sp,lineHeight=16.sp)}},confirmButton={TextButton(onClick={store.saveGeminiKey(edit);key=edit.trim();settings=false;status=if(key.isBlank())"CHAVE REMOVIDA" else "CHAVE SALVA COM SEGURANÇA"}){Text("SALVAR",color=Cyan)}},dismissButton={TextButton(onClick={settings=false}){Text("CANCELAR",color=Muted)}},containerColor=Color(0xFF0B1728))}
 }
}