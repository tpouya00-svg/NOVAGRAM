package com.novagram.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NovaBlue = Color(0xFF1769E0)
private val NovaPurple = Color(0xFF713BEA)
private val Background = Color(0xFFF7F8FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                NovaHomeScreen()
            }
        }
    }
}

@Composable
fun NovaHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "NOVAGRAM",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NovaBlue
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {}) {
                    Icon(Icons.Default.FavoriteBorder, "Notifications")
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Send, "Messages")
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.Search,
                    Icons.Default.AddCircle,
                    Icons.Default.FavoriteBorder,
                    Icons.Default.Person
                )
                val labels = listOf("????", "?????", "??????", "??????", "???????")

                icons.forEachIndexed { index, icon ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = labels[index]) },
                        label = { Text(labels[index]) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                StoriesSection()
            }

            item {
                HorizontalDivider(color = Color(0xFFEDEEF3))
            }

            items(listOf("novagram_official", "pouya_creator", "daily_world")) { username ->
                PostCard(username)
            }
        }
    }
}

@Composable
fun StoriesSection() {
    val stories = listOf(
        "?????? ??", "sara", "armin", "niloofar", "reza", "maryam"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 14.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(stories) { name ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(NovaBlue, NovaPurple)
                                ),
                                shape = CircleShape
                            )
                            .padding(3.dp)
                            .background(Color.White, CircleShape)
                            .padding(3.dp)
                            .background(Color(0xFFE9EDFA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (name == "?????? ??") {
                            Icon(Icons.Default.Add, null, tint = NovaBlue)
                        } else {
                            Text(
                                name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = NovaBlue
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(name, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun PostCard(username: String) {
    var liked by remember { mutableStateOf(false) }
    var likes by remember { mutableIntStateOf(128) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NovaPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    username.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(10.dp))

            Text(username, fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.weight(1f))

            Icon(Icons.Default.MoreVert, contentDescription = "More")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(
                            Color(0xFFDFE8FF),
                            Color(0xFFECE4FF),
                            Color(0xFFF7E9F2)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Image,
                    contentDescription = null,
                    tint = NovaPurple,
                    modifier = Modifier.size(52.dp)
                )
                Text("NOVAGRAM", color = NovaPurple, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                liked = !liked
                likes += if (liked) 1 else -1
            }) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (liked) Color.Red else Color.DarkGray
                )
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.ChatBubbleOutline, "Comment")
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.Send, "Share")
            }

            Spacer(Modifier.weight(1f))

            IconButton(onClick = {}) {
                Icon(Icons.Default.BookmarkBorder, "Save")
            }
        }

        Text(
            "$likes ????",
            modifier = Modifier.padding(horizontal = 16.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Text(
            "?? ???? ???? ?? ????? ??????? ?",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontSize = 13.sp
        )
    }
}
