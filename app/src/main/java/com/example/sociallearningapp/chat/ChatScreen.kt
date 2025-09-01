package com.example.sociallearningapp.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx. compose. material. icons. filled. Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.sociallearningapp.R
import com.example.sociallearningapp.data.model.Message
import com.example.sociallearningapp.ui.viewmodel.ChatViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatScreen(navController: NavHostController, userId: String) {
    val safeUserId = userId.ifBlank { "anonymous" }
    val chatViewModel: ChatViewModel = viewModel(factory = ChatViewModelFactory(safeUserId))

    val sans = FontFamily(Font(R.font.sourcesans3_regular))
    val LattoItalic = FontFamily(Font(R.font.lato_blackitalic))
    val roboto = FontFamily(Font(R.font.roboto_bold))

    LaunchedEffect(Unit) { chatViewModel.setOnline(true) }
    DisposableEffect(Unit) { onDispose { chatViewModel.setOnline(false) } }

    val messages by chatViewModel.messages.collectAsState()
    val onlineUsers by chatViewModel.onlineUsers.collectAsState()

    var input by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }

    val displayedMessages = if (isSearching && searchQuery.isNotBlank()) {
        messages.filter { it.text.contains(searchQuery, ignoreCase = true) }
    } else {
        messages
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = Color(0xFF122118),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 0.dp)
                    .fillMaxWidth()
            )
            {
                // --- Group Avatar ---
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "Group Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                if (isSearching) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search messages...") },
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        isSearching = false
                                    },
                                    modifier = Modifier.size(20.dp) // smaller size
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = Color.Gray
                                    )
                                }
                            }
                        },
                        singleLine = true
                    )
                } else {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Group Chat",
                            fontSize = 28.sp,
                            fontFamily = LattoItalic,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "Online: ${onlineUsers.count { it.value }}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }


                // --- Menu Button ---
                Box(
                    modifier = Modifier
                        .align(Alignment.Top) // force top alignment
                ) {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Search") },
                            onClick = {
                                isSearching = !isSearching
                                if (!isSearching) searchQuery = ""
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Chat") },
                            onClick = {
                                showClearDialog = true
                                menuExpanded = false
                            }
                        )

                    }
                }
            }
        }

        // --- Messages ---
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            reverseLayout = true
        ) {
            items(displayedMessages.reversed()) { msg ->
                MessageBubble(msg, safeUserId, searchQuery) // 🔹 Pass searchQuery
            }
        }

        // --- Input ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Type a message...") },
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                if (input.isNotBlank()) {
                    chatViewModel.sendMessage(input)
                    input = ""
                }
            }) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
            }
        }
        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = { Text("Clear Chat") },
                text = { Text("Are you sure you want to clear the chat?") },
                confirmButton = {
                    TextButton(onClick = {
                        chatViewModel.clearChat()
                        showClearDialog = false
                    }) {
                        Text("Yes")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

    }
}

@Composable
fun MessageBubble(
    message: Message,
    currentUserId: String,
    searchQuery: String = "" // 🔹 For highlighting
) {
    val isUser = message.senderId == currentUserId

    val bubbleColor = if (isUser) Color(0xFFDCF8C6) else Color.White
    val timestampColor = Color.Gray
    val shape = if (isUser)
        RoundedCornerShape(16.dp, 0.dp, 16.dp, 16.dp)
    else
        RoundedCornerShape(0.dp, 16.dp, 16.dp, 16.dp)

    val senderName = message.senderName.takeIf { it.isNotBlank() } ?: "User"
    val senderInitial = senderName.firstOrNull()?.uppercase() ?: "U"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0xFFEEEEEE), shape = RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = senderInitial,
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Surface(
            shape = shape,
            shadowElevation = 2.dp,
            color = bubbleColor,
            modifier = Modifier
                .wrapContentWidth(unbounded = true) // sirf text jitna width
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .wrapContentWidth()
            ) {
                if (!isUser) {
                    Text(
                        senderName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black.copy(alpha = 0.7f)
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                // Highlighted text
                val annotatedText: AnnotatedString = remember(message.text, searchQuery) {
                    if (searchQuery.isNotBlank()) {
                        buildAnnotatedString {
                            val lowerMsg = message.text.lowercase()
                            val lowerQuery = searchQuery.lowercase()
                            var startIndex = 0
                            var matchIndex = lowerMsg.indexOf(lowerQuery, startIndex)

                            while (matchIndex >= 0) {
                                append(message.text.substring(startIndex, matchIndex))
                                withStyle(
                                    style = SpanStyle(
                                        background = Color.Yellow,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(
                                        message.text.substring(
                                            matchIndex,
                                            matchIndex + searchQuery.length
                                        )
                                    )
                                }
                                startIndex = matchIndex + searchQuery.length
                                matchIndex = lowerMsg.indexOf(lowerQuery, startIndex)
                            }
                            append(message.text.substring(startIndex))
                        }
                    } else {
                        buildAnnotatedString { append(message.text) }
                    }
                }

                // Bubble ke andar
                Text(
                    text = annotatedText,
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.widthIn(max = 250.dp),
                    softWrap = true
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                    ).format(Date(message.timestamp)),
                    style = MaterialTheme.typography.labelSmall.copy(color = timestampColor),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
