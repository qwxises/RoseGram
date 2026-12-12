package com.rosegram.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101321)
private val Blue = Color(0xFF78B9FF)
private val Glass = Color(0x24FFFFFF)
private val GlassStroke = Color(0x48FFFFFF)
private val Muted = Color(0xFFB8C2D8)
private val BgBrush = Brush.linearGradient(
    listOf(Color(0xFF101321), Color(0xFF202C4A), Color(0xFF3B315D), Color(0xFF101321))
)

data class ChatItem(val name: String, val message: String, val time: String, val unread: Int = 0, val initials: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PrivategramApp() }
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(26.dp))
            .background(Glass)
            .border(1.dp, GlassStroke, RoundedCornerShape(26.dp))
            .then(modifier),
        content = content
    )
}

@Composable
fun Background(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(BgBrush)) {
        Box(Modifier.offset(x = 230.dp, y = 80.dp).size(190.dp).background(Color(0x333B9EFF), CircleShape))
        Box(Modifier.offset(x = (-55).dp, y = 430.dp).size(230.dp).background(Color(0x334F3C8C), CircleShape))
        content()
    }
}

@Composable
fun PrivategramApp() {
    var screen by remember { mutableStateOf("login") }
    var selectedChat by remember { mutableStateOf<ChatItem?>(null) }
    var phone by remember { mutableStateOf("+888 888 8") }
    var code by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Blue, background = Ink, surface = Ink)) {
        when (screen) {
            "login" -> LoginScreen(phone, { phone = it }) { screen = "code" }
            "code" -> CodeScreen(code, { code = it }, { if (code == "482916") screen = "chats" }) { screen = "login" }
            "chat" -> ChatScreen(selectedChat ?: ChatItem("Чат", "", "", initials = "?")) { screen = "chats" }
            "contacts" -> PlaceholderScreen("Контакты", Icons.Default.People) { screen = "chats" }
            "calls" -> PlaceholderScreen("Звонки", Icons.Default.Call) { screen = "chats" }
            "settings" -> SettingsScreen { screen = "chats" }
            else -> ChatsScreen(
                onOpen = { selectedChat = it; screen = "chat" },
                onTab = { screen = it }
            )
        }
    }
}

@Composable
fun LoginScreen(phone: String, onPhone: (String) -> Unit, onContinue: () -> Unit) {
    Background {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(104.dp).clip(RoundedCornerShape(34.dp)).background(
                Brush.linearGradient(listOf(Color(0xFF73C8FF), Color(0xFF5877FF)))
            ), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Send, null, tint = Color.White, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(25.dp))
            Text("RoseGram", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Your private space", color = Muted, fontSize = 15.sp)
            Spacer(Modifier.height(38.dp))
            GlassCard(Modifier.fillMaxWidth().padding(1.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("Вход в аккаунт", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Твой анонимный ID", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone, onValueChange = onPhone,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("ID / номер") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Blue, unfocusedBorderColor = GlassStroke,
                            focusedLabelColor = Blue, unfocusedLabelColor = Muted,
                            cursorColor = Blue
                        )
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6EAFFF)),
                        shape = RoundedCornerShape(18.dp)) { Text("Продолжить", color = Ink, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.height(10.dp))
                    Text("Демо-режим: SMS не отправляются", color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun CodeScreen(code: String, onCode: (String) -> Unit, onContinue: () -> Unit, onBack: () -> Unit) {
    Background {
        Column(Modifier.fillMaxSize().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Подтверждение", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("Введите демонстрационный код", color = Muted)
            Spacer(Modifier.height(25.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = code, onValueChange = onCode, label = { Text("Код") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Blue, unfocusedBorderColor = GlassStroke,
                            focusedLabelColor = Blue, unfocusedLabelColor = Muted
                        )
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("Тестовый код: 482916", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("Войти") }
                }
            }
            TextButton(onClick = onBack) { Text("Назад", color = Color.White) }
        }
    }
}

@Composable
fun ChatsScreen(onOpen: (ChatItem) -> Unit, onTab: (String) -> Unit) {
    val chats = listOf(
        ChatItem("Избранное", "Сохраняйте важные сообщения", "22:04", initials = "★"),
        ChatItem("Александр", "Отправил фотографию", "21:48", 2, "А"),
        ChatItem("Рабочая группа", "Мария: отлично!", "20:31", 5, "РГ"),
        ChatItem("Новости Privategram", "Добро пожаловать!", "Вчера", initials = "P"),
        ChatItem("Поддержка", "Чем можем помочь?", "Пн", initials = "?")
    )
    var query by remember { mutableStateOf("") }
    Background {
        Column(Modifier.fillMaxSize().padding(top = 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("RoseGram", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Твои разговоры — твои правила", color = Muted, fontSize = 12.sp)
                }
                GlassIcon(Icons.Default.CameraAlt) {}
                Spacer(Modifier.width(8.dp))
                GlassIcon(Icons.Default.Edit) { onTab("contacts") }
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск", color = Muted) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                singleLine = true, shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Blue, unfocusedBorderColor = GlassStroke,
                    cursorColor = Blue
                )
            )
            LazyColumn(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                items(chats.filter { it.name.contains(query, true) }) { chat ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(22.dp))
                            .background(Glass).border(1.dp, GlassStroke, RoundedCornerShape(22.dp))
                            .clickable { onOpen(chat) }.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(53.dp).background(Brush.linearGradient(listOf(Color(0xFF79C9FF), Color(0xFF666FEA))), CircleShape), contentAlignment = Alignment.Center) {
                            Text(chat.initials, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(chat.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(chat.time, color = Muted, fontSize = 11.sp)
                            if (chat.unread > 0) {
                                Spacer(Modifier.height(5.dp))
                                Box(Modifier.background(Blue, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp)) {
                                    Text("${chat.unread}", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(25.dp)).background(Color(0xCC252D48))
                .border(1.dp, GlassStroke, RoundedCornerShape(25.dp)).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly) {
                BottomItem(Icons.Default.Chat, "Чаты", true) {}
                BottomItem(Icons.Default.People, "Контакты", false) { onTab("contacts") }
                BottomItem(Icons.Default.Call, "Звонки", false) { onTab("calls") }
                BottomItem(Icons.Default.Settings, "Настройки", false) { onTab("settings") }
            }
        }
    }
}

@Composable
fun ChatScreen(chat: ChatItem, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf("Привет! Это Privategram 👋", "Независимый мессенджер работает!") }
    Background {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(10.dp).clip(RoundedCornerShape(22.dp)).background(Glass).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                Column(Modifier.weight(1f)) {
                    Text(chat.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("был(а) недавно", color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = {}) { Icon(Icons.Default.Call, null, tint = Color.White) }
                IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, null, tint = Color.White) }
            }
            Column(Modifier.weight(1f).fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.Bottom) {
                messages.forEachIndexed { index, msg ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (index % 2 == 0) Arrangement.Start else Arrangement.End) {
                        Box(Modifier.padding(vertical = 4.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (index % 2 == 0) Glass else Color(0xAA477FC7))
                            .border(1.dp, GlassStroke, RoundedCornerShape(18.dp)).padding(13.dp)) {
                            Text(msg, color = Color.White)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(9.dp).clip(RoundedCornerShape(25.dp)).background(Color(0xCC252D48)).border(1.dp, GlassStroke, RoundedCornerShape(25.dp)).padding(5.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {}) { Icon(Icons.Default.Add, null, tint = Muted) }
                OutlinedTextField(
                    value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f),
                    placeholder = { Text("Сообщение", color = Muted) }, maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent,
                        cursorColor = Blue
                    )
                )
                IconButton(onClick = { if (message.isNotBlank()) { messages.add(message); message = "" } }) {
                    Icon(Icons.Default.Send, null, tint = Blue)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Background {
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                Text("Настройки", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(78.dp).background(Brush.linearGradient(listOf(Color(0xFF7ACBFF), Color(0xFF626CEB))), CircleShape), contentAlignment = Alignment.Center) {
                        Text("P", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("RoseGram User", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text("+888 888 8", color = Muted)
                    Spacer(Modifier.height(6.dp))
                    Text("Демонстрационный анонимный ID", color = Muted, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            listOf("Уведомления", "Конфиденциальность", "Оформление", "Устройства", "Помощь").forEach {
                GlassCard(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.fillMaxWidth().clickable {}.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(it, color = Color.White, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, null, tint = Muted)
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onBack: () -> Unit) {
    Background {
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassCard(Modifier.padding(18.dp)) {
                    Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(icon, null, tint = Blue, modifier = Modifier.size(46.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("$title скоро появятся", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun GlassIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(Modifier.size(43.dp).clip(CircleShape).background(Glass).border(1.dp, GlassStroke, CircleShape).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White)
    }
}

@Composable
fun BottomItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.clickable { onClick() }.padding(horizontal = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = if (selected) Blue else Muted)
        Text(label, color = if (selected) Blue else Muted, fontSize = 10.sp)
    }
}
