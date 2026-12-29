package com.novagram.app
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material3.OutlinedTextField

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides
            androidx.compose.ui.unit.LayoutDirection.Rtl
    ) {
        MaterialTheme {
            NovaHomeScreen()
        }
    }
}
    }
}

@Composable
fun NovaHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val posts = remember { mutableStateListOf<NovaPost>() }
    var unreadActivityCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        posts.addAll(loadSavedPosts(context))
    }
    LaunchedEffect(selectedTab) {
        val activityPrefs = context.getSharedPreferences("novagram_activity", 0)
        val events = activityPrefs.getStringSet("events", emptySet<String>()) ?: emptySet()
        val readIds = activityPrefs.getStringSet("read_events", emptySet<String>()) ?: emptySet()
        unreadActivityCount = events.count { it.substringBefore("|") !in readIds }
    }

    val titles = listOf("Ø®Ø§Ù†Ù‡", "Ø¬Ø³ØªØ¬Ùˆ", "Ø§ÙØ²ÙˆØ¯Ù† Ù¾Ø³Øª", "ÙØ¹Ø§Ù„ÛŒØªâ€ŒÙ‡Ø§", "Ù¾Ø±ÙˆÙØ§ÛŒÙ„", "Ù¾ÛŒØ§Ù…â€ŒÙ‡Ø§")
    val icons = listOf(
        Icons.Default.Home,
        Icons.Default.Search,
        Icons.Default.AddCircle,
        Icons.Default.FavoriteBorder,
        Icons.Default.Person,
        Icons.Default.Send
    )

    Scaffold(
        containerColor = Background,
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(Color.White)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("NOVAGRAM", fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold, color = NovaBlue)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { selectedTab = 3 }) {
                    Icon(Icons.Default.FavoriteBorder, "ÙØ¹Ø§Ù„ÛŒØªâ€ŒÙ‡Ø§")
                }
                IconButton(onClick = { selectedTab = 5 }) {
                    Icon(Icons.Default.Send, "Ù¾ÛŒØ§Ù…â€ŒÙ‡Ø§")
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                icons.forEachIndexed { index, icon ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            if (index == 3) {
                                Box {
                                    Icon(icon, contentDescription = titles[index])
                                    if (unreadActivityCount > 0) {
                                        Text(
                                            text = if (unreadActivityCount > 99) "99+" else unreadActivityCount.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            modifier = Modifier
                                                .align(androidx.compose.ui.Alignment.TopEnd)
                                                .background(Color.Red, androidx.compose.foundation.shape.CircleShape)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            } else {
                                Icon(icon, contentDescription = titles[index])
                            }
                        },
                        label = { Text(titles[index], fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (selectedTab) {
                0 -> HomePage(posts)
                1 -> SearchPage()
                2 -> CreatePage(onPublish = { uri, caption ->
                    val saved = savePost(context, uri, caption)
                    if (saved != null) {
                        posts.add(0, saved)
                    }
                })
                3 -> ActivityPage()
                4 -> ProfilePage(posts)
                5 -> DirectMessagesPage()
            }
        }
    }
}


data class NovaPost(
    val username: String,
    val imagePath: String,
    val caption: String
)

private fun loadSavedPosts(context: android.content.Context): List<NovaPost> {
    val result = mutableListOf<NovaPost>()
    val raw = context.getSharedPreferences("novagram_posts", 0)
        .getString("posts", "[]") ?: "[]"

    try {
        val array = org.json.JSONArray(raw)
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val path = item.getString("imagePath")
            if (java.io.File(path).exists()) {
                result.add(
                    NovaPost(
                        item.getString("username"),
                        path,
                        item.optString("caption", "")
                    )
                )
            }
        }
    } catch (_: Exception) {
    }
    return result
}

private fun savePost(
    context: android.content.Context,
    uri: android.net.Uri,
    caption: String
): NovaPost? {
    return try {
        val directory = java.io.File(context.filesDir, "novagram_posts")
        if (!directory.exists()) directory.mkdirs()

        val file = java.io.File(
            directory,
            "post_${System.currentTimeMillis()}.img"
        )

        context.contentResolver.openInputStream(uri)?.use { input ->
            java.io.FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        val post = NovaPost("pouya_creator", file.absolutePath, caption)
        val allPosts = loadSavedPosts(context).toMutableList()
        allPosts.add(0, post)

        val array = org.json.JSONArray()
        allPosts.forEach {
            array.put(
                org.json.JSONObject()
                    .put("username", it.username)
                    .put("imagePath", it.imagePath)
                    .put("caption", it.caption)
            )
        }

        context.getSharedPreferences("novagram_posts", 0)
            .edit()
            .putString("posts", array.toString())
            .apply()

        post
    } catch (_: Exception) {
        null
    }
}
@Composable
fun HomePage(posts: List<NovaPost>) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item { StoriesSection() }
        item { HorizontalDivider(color = Color(0xFFEDEEF3)) }
        items(posts, key = { it.imagePath }) {
            UserPostCard(it)
        }
        items(listOf("novagram_official", "pouya_creator", "daily_world")) {
            PostCard(it)
        }
    }
}

@Composable
fun UserPostCard(post: NovaPost) {
    val context = LocalContext.current
    val prefs = remember(post.imagePath) {
        context.getSharedPreferences("novagram_likes", 0)
    }
    val postKey = post.imagePath.hashCode().toString()
    val likeKey = "${postKey}_liked"
    val countKey = "${postKey}_count"
    val commentsKey = "${postKey}_comments"

    var liked by remember(post.imagePath) {
        mutableStateOf(prefs.getBoolean(likeKey, false))
    }
    var likes by remember(post.imagePath) {
        mutableIntStateOf(prefs.getInt(countKey, 0))
    }
    var commentDraft by remember(post.imagePath) {
        mutableStateOf("")
    }
    val comments = remember(post.imagePath) {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet(commentsKey, emptySet())?.toList() ?: emptyList())
        }
    }

    Column(
        Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(post.username, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.MoreVert, contentDescription = "Ø¨ÛŒØ´ØªØ±")
        }

        AsyncImage(
            model = java.io.File(post.imagePath),
            contentDescription = "ØªØµÙˆÛŒØ± Ù¾Ø³Øª",
            modifier = Modifier.fillMaxWidth().height(300.dp),
            contentScale = ContentScale.Crop
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                liked = !liked
                if (liked) recordActivity(context, "Ù¾Ø³Øª @${post.username} Ø±Ø§ Ù¾Ø³Ù†Ø¯ÛŒØ¯ÛŒ")
                likes = (likes + if (liked) 1 else -1).coerceAtLeast(0)
                prefs.edit()
                    .putBoolean(likeKey, liked)
                    .putInt(countKey, likes)
                    .apply()
            }) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Ù¾Ø³Ù†Ø¯ÛŒØ¯Ù†",
                    tint = if (liked) Color.Red else Color.DarkGray
                )
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Ø¯ÛŒØ¯Ú¯Ø§Ù‡â€ŒÙ‡Ø§")
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.Send, contentDescription = "Ø§Ø´ØªØ±Ø§Ú©â€ŒÚ¯Ø°Ø§Ø±ÛŒ")
            }
        }

        Text(
            "$likes Ù¾Ø³Ù†Ø¯",
            Modifier.padding(horizontal = 14.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        if (post.caption.isNotBlank()) {
            Text(
                post.caption,
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        if (comments.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text("Ù†Ø¸Ø±Ø§Øª", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                comments.forEach { comment ->
                    Text(
                        comment,
                        Modifier.fillMaxWidth().padding(top = 6.dp),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = commentDraft,
                onValueChange = { commentDraft = it },
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ù†Ø¸Ø±Øª Ø±Ùˆ Ø¨Ù†ÙˆÛŒØ³...") },
                singleLine = true
            )

            IconButton(
                enabled = commentDraft.isNotBlank(),
                onClick = {
                    val newComment = commentDraft.trim()
                    if (newComment.isNotEmpty()) {
                        comments.add(newComment)
                        recordActivity(context, "Ø¨Ø±Ø§ÛŒ Ù¾Ø³Øª @${post.username} Ø¯ÛŒØ¯Ú¯Ø§Ù‡ Ú¯Ø°Ø§Ø´ØªÛŒ")
                        prefs.edit()
                            .putStringSet(commentsKey, comments.toSet())
                            .apply()
                        commentDraft = ""
                    }
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = "Ø§Ø±Ø³Ø§Ù„ Ø¯ÛŒØ¯Ú¯Ø§Ù‡", tint = NovaBlue)
            }
        }
    }
}
@Composable
fun StoriesSection() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("novagram_stories", 0)
    }

    var ownStoryPath by remember {
        mutableStateOf(
            prefs.getString("own_story_path", null)?.let { savedPath ->
                val savedAt = prefs.getLong("own_story_time", 0L)
                if (savedAt <= 0L || System.currentTimeMillis() - savedAt >= 86_400_000L) {
                    java.io.File(savedPath).delete()
                    prefs.edit()
                        .remove("own_story_path")
                        .remove("own_story_time")
                        .apply()
                    null
                } else {
                    savedPath
                }
            }
        )
    }

    var ownStoryTimestamp by remember {
        mutableLongStateOf(prefs.getLong("own_story_time", 0L))
    }

    LaunchedEffect(ownStoryPath, ownStoryTimestamp) {
        val pathToExpire = ownStoryPath
        if (pathToExpire != null && ownStoryTimestamp > 0L) {
            val remaining = 86_400_000L -
                (System.currentTimeMillis() - ownStoryTimestamp)

            if (remaining > 0L) {
                kotlinx.coroutines.delay(remaining)
            }

            if (ownStoryPath == pathToExpire) {
                java.io.File(pathToExpire).delete()
                prefs.edit()
                    .remove("own_story_path")
                    .remove("own_story_time")
                    .apply()
                ownStoryPath = null
                ownStoryTimestamp = 0L
            }
        }
    }
    val stories = listOf("داستان من", "sara", "armin", "niloofar", "reza", "maryam")
    fun sendStoryReply() {
        val targetUser = stories.getOrNull(selectedStory) ?: return
        if (targetUser == "داستان من" || replyDraft.isBlank()) return

        try {
            val messagePrefs = context.getSharedPreferences("novagram_messages", 0)
            val array = org.json.JSONArray(
                messagePrefs.getString("messages", "[]") ?: "[]"
            )

            array.put(
                org.json.JSONObject()
                    .put("user", targetUser)
                    .put("text", "پاسخ به استوری: ${replyDraft.trim()}")
                    .put("timestamp", System.currentTimeMillis())
            )

            messagePrefs.edit().putString("messages", array.toString()).apply()
            replyDraft = ""

            android.widget.Toast.makeText(
                context, "پاسخ استوری ارسال شد.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                context, "ارسال پاسخ انجام نشد.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }
    var selectedStory by remember { mutableIntStateOf(-1) }
    var replyDraft by remember { mutableStateOf("") }
    val storyProgress = remember { androidx.compose.animation.core.Animatable(0f) }
    var isStoryPaused by remember { mutableStateOf(false) }

    LaunchedEffect(selectedStory, isStoryPaused) {
        if (selectedStory >= 0 && !isStoryPaused) {
            val remainingDuration =
                ((1f - storyProgress.value) * 5000).toInt().coerceAtLeast(1)

            storyProgress.animateTo(
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.tween(
                    durationMillis = remainingDuration
                )
            )

            if (selectedStory < stories.lastIndex) {
                selectedStory++
            } else {
                selectedStory = -1
            }
        }
    }

    val stories = listOf("داستان من", "sara", "armin", "niloofar", "reza", "maryam")
    fun sendStoryReply() {
        val targetUser = stories.getOrNull(selectedStory) ?: return
        if (targetUser == "داستان من" || replyDraft.isBlank()) return

        try {
            val messagePrefs = context.getSharedPreferences("novagram_messages", 0)
            val array = org.json.JSONArray(
                messagePrefs.getString("messages", "[]") ?: "[]"
            )

            array.put(
                org.json.JSONObject()
                    .put("user", targetUser)
                    .put("text", "پاسخ به استوری: ${replyDraft.trim()}")
                    .put("timestamp", System.currentTimeMillis())
            )

            messagePrefs.edit().putString("messages", array.toString()).apply()
            replyDraft = ""

            android.widget.Toast.makeText(
                context, "پاسخ استوری ارسال شد.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                context, "ارسال پاسخ انجام نشد.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val directory = java.io.File(context.filesDir, "novagram_stories")
                directory.mkdirs()

                val file = java.io.File(
                    directory,
                    "story_${System.currentTimeMillis()}.img"
                )

                context.contentResolver.openInputStream(uri)?.use { input ->
                    java.io.FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }

                if (file.exists() && file.length() > 0) {
                    ownStoryPath = file.absolutePath
                    ownStoryTimestamp = System.currentTimeMillis()
                    prefs.edit()
                        .putString("own_story_path", ownStoryPath)
                        .putLong("own_story_time", ownStoryTimestamp)
                        .apply()
                }
            } catch (e: Exception) {
                android.widget.Toast.makeText(
                    context,
                    "ذخیره استوری انجام نشد.",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Column(
        Modifier.fillMaxWidth().background(Color.White).padding(vertical = 14.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(stories) { name ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        if (name == "داستان من") {
                            if (ownStoryPath != null) {
                                selectedStory = 0
                            } else {
                                photoPicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                        } else {
                            selectedStory = stories.indexOf(name)
                        }
                    }
                ) {
                    Box(
                        Modifier.size(66.dp)
                            .background(
                                Brush.linearGradient(listOf(NovaBlue, NovaPurple)),
                                CircleShape
                            )
                            .padding(3.dp)
                            .background(Color.White, CircleShape)
                            .padding(3.dp)
                            .background(Color(0xFFE9EDFA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (name == "داستان من" && ownStoryPath != null) {
                            AsyncImage(
                                model = java.io.File(ownStoryPath!!),
                                contentDescription = "استوری من",
                                modifier = Modifier.fillMaxSize()
                                    .background(Color.White, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                if (name == "داستان من") "+" else name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = NovaBlue
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        name,
                        fontSize = 11.sp,

                    )

                    if (name == "داستان من") {
                        Text(
                            "＋ افزودن",
                            color = NovaBlue,
                            fontSize = 10.sp,
                            modifier = Modifier.clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (selectedStory >= 0) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { selectedStory = -1 },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            Box(
                Modifier.fillMaxSize().background(Color(0xFF090914))
            ) {
                if (selectedStory == 0 && ownStoryPath != null) {
                    AsyncImage(
                        model = java.io.File(ownStoryPath!!),
                        contentDescription = "استوری من",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(
                        "استوری آزمایشی ${stories[selectedStory]}",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.White,
                        fontSize = 22.sp
                    )
                }

                Row(
                    Modifier.fillMaxWidth().align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { index, _ ->
                        Box(
                            Modifier.weight(1f).height(3.dp)
                                .background(Color.DarkGray, RoundedCornerShape(8.dp))
                        ) {
                            val fraction = when {
                                index < selectedStory -> 1f
                                index == selectedStory -> storyProgress.value
                                else -> 0f
                            }

                            Box(
                                Modifier.fillMaxWidth(fraction)
                                    .fillMaxHeight()
                                    .background(Color.White, RoundedCornerShape(8.dp))
                            )
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().align(Alignment.TopCenter)
                        .padding(top = 22.dp, start = 16.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stories[selectedStory],
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { selectedStory = -1 }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "بستن",
                            tint = Color.White
                        )
                    }
                }

                Box(
                    Modifier.fillMaxSize()
                        .padding(top = 65.dp, bottom = 90.dp)
                        .pointerInput(selectedStory) {
                            detectTapGestures(
                                onPress = {
                                    isStoryPaused = true
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        isStoryPaused = false
                                    }
                                },
                                onTap = { offset ->
                                    if (offset.x < size.width / 2f) {
                                        if (selectedStory > 0) {
                                            selectedStory--
                                        }
                                    } else {
                                        if (selectedStory < stories.lastIndex) {
                                            selectedStory++
                                        } else {
                                            selectedStory = -1
                                        }
                                    }
                                }
                            )
                        }
                )

                if (selectedStory > 0) {
                    Row(
                        Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xFF090914))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = replyDraft,
                            onValueChange = { replyDraft = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = {
                                Text("پاسخ به استوری...", color = Color.LightGray)
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Start
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { sendStoryReply() },
                            enabled = replyDraft.isNotBlank(),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text("ارسال")
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun PostCard(username: String) {
    var liked by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var likes by remember { mutableIntStateOf(128) }

    Column(
        Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).background(NovaPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(username.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Text(username, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.MoreVert, contentDescription = "Ø¨ÛŒØ´ØªØ±")
        }

        Box(
            Modifier.fillMaxWidth().height(270.dp).background(
                Brush.linearGradient(
                    listOf(Color(0xFFDFE8FF), Color(0xFFECE4FF), Color(0xFFF7E9F2))
                )
            ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Image, null, tint = NovaPurple, modifier = Modifier.size(52.dp))
                Text("NOVAGRAM", color = NovaPurple, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                liked = !liked
                likes += if (liked) 1 else -1
            }) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    "Ù¾Ø³Ù†Ø¯ÛŒØ¯Ù†", tint = if (liked) Color.Red else Color.DarkGray
                )
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.ChatBubbleOutline, "Ù†Ø¸Ø±")
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.Send, "Ø§Ø´ØªØ±Ø§Ú©â€ŒÚ¯Ø°Ø§Ø±ÛŒ")
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { saved = !saved }) {
                Icon(
                    if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    "Ø°Ø®ÛŒØ±Ù‡", tint = if (saved) NovaBlue else Color.DarkGray
                )
            }
        }
        Text("$likes Ù¾Ø³Ù†Ø¯", Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("ÛŒÚ© Ø±ÙˆØ² Ø²ÛŒØ¨Ø§ Ø¨Ø§ Ù†ÙˆØ§Ú¯Ø±Ø§Ù…!", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 13.sp)
    }
}

@Composable
fun SearchPage() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("novagram_follows", 0)
    }
    val following = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("following_usernames", emptySet<String>()) ?: emptySet<String>())
        }
    }
    var query by remember { mutableStateOf("") }

    val allUsers = listOf(
        "pouya_creator" to "Ù¾ÙˆÛŒØ§",
        "novagram_official" to "NOVAGRAM",
        "sara" to "Ø³Ø§Ø±Ø§",
        "armin" to "Ø¢Ø±Ù…ÛŒÙ†",
        "niloofar" to "Ù†ÛŒÙ„ÙˆÙØ±",
        "reza" to "Ø±Ø¶Ø§",
        "maryam" to "Ù…Ø±ÛŒÙ…",
        "daily_world" to "Ø¯Ù†ÛŒØ§ÛŒ Ø±ÙˆØ²Ø§Ù†Ù‡",
        "travel_life" to "Ø²Ù†Ø¯Ú¯ÛŒ Ùˆ Ø³ÙØ±",
        "art_zone" to "Ø¯Ù†ÛŒØ§ÛŒ Ù‡Ù†Ø±"
    )

    val visibleUsers = if (query.isBlank()) {
        allUsers
    } else {
        allUsers.filter {
            it.first.contains(query.trim(), ignoreCase = true) ||
            it.second.contains(query.trim(), ignoreCase = true)
        }
    }

    Column(
        Modifier.fillMaxSize().padding(18.dp)
    ) {
        Text(
            "Ø¬Ø³Øªâ€ŒÙˆØ¬Ùˆ",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ù†Ø§Ù… ÛŒØ§ Ù†Ø§Ù… Ú©Ø§Ø±Ø¨Ø±ÛŒ Ø±Ø§ Ø¬Ø³Øªâ€ŒÙˆØ¬Ùˆ Ú©Ù†...") },
            singleLine = true
        )

        Spacer(Modifier.height(14.dp))

        Text(
            "Ø¯Ù†Ø¨Ø§Ù„â€ŒØ´Ø¯Ù‡â€ŒÙ‡Ø§: ${following.size}",
            color = NovaBlue,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        if (visibleUsers.isEmpty()) {
            Text("Ú©Ø§Ø±Ø¨Ø±ÛŒ Ø¨Ø§ Ø§ÛŒÙ† Ù…Ø´Ø®ØµØ§Øª Ù¾ÛŒØ¯Ø§ Ù†Ø´Ø¯.", color = Color.Gray)
        } else {
            visibleUsers.forEach { user ->
                val isFollowing = user.first in following

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                Brush.linearGradient(listOf(NovaBlue, NovaPurple)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            user.second.take(1),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(user.second, fontWeight = FontWeight.Bold)
                        Text("@${user.first}", color = Color.Gray, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (!isFollowing) {
                                recordActivity(context, "@${user.first} Ø±Ø§ Ø¯Ù†Ø¨Ø§Ù„ Ú©Ø±Ø¯ÛŒ")
                            }
                            if (isFollowing) {
                                following.remove(user.first)
                            } else {
                                following.add(user.first)
                            }
                            prefs.edit()
                                .putStringSet("following_usernames", following.toSet())
                                .apply()
                        }
                    ) {
                        Text(if (isFollowing) "Ø¯Ù†Ø¨Ø§Ù„ Ù…ÛŒâ€ŒÚ©Ù†ÛŒ" else "Ø¯Ù†Ø¨Ø§Ù„ Ú©Ø±Ø¯Ù†")
                    }
                }
            }
        }
    }
}
@Composable
fun CreatePage(onPublish: (android.net.Uri, String) -> Unit) {
    var selectedImage by remember { mutableStateOf<android.net.Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var publishMessage by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImage = uri
        publishMessage = ""
    }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Ø³Ø§Ø®Øª Ù¾Ø³Øª Ø¬Ø¯ÛŒØ¯",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        if (selectedImage != null) {
            AsyncImage(
                model = selectedImage,
                contentDescription = "Ø¹Ú©Ø³ Ø§Ù†ØªØ®Ø§Ø¨ Ø´Ø¯Ù‡",
                modifier = Modifier.fillMaxWidth().height(260.dp),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                Modifier.fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Color(0xFFECE4FF),
                        androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        if (name == "داستان من") {
                            if (ownStoryPath != null) {
                                selectedStory = 0
                            } else {
                                photoPicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                        } else {
                            selectedStory = stories.indexOf(name)
                        }
                    }
                ) {
                    Icon(
                        Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = NovaPurple,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Ù‡Ù†ÙˆØ² Ø¹Ú©Ø³ÛŒ Ø§Ù†ØªØ®Ø§Ø¨ Ù†Ú©Ø±Ø¯ÛŒ")
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                photoPicker.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (selectedImage == null) "Ø§Ù†ØªØ®Ø§Ø¨ Ø¹Ú©Ø³ Ø§Ø² Ú¯Ø§Ù„Ø±ÛŒ" else "ØªØºÛŒÛŒØ± Ø¹Ú©Ø³")
        }

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = caption,
            onValueChange = {
                caption = it
                publishMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
            label = { Text("Ú©Ù¾Ø´Ù† Ù¾Ø³Øª") },
            placeholder = { Text("Ø¯Ø±Ø¨Ø§Ø±Ù‡ Ø¹Ú©Ø³Øª Ø¨Ù†ÙˆÛŒØ³...") },
            minLines = 3
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                selectedImage?.let { onPublish(it, caption) }
                publishMessage = "Ù¾Ø³Øª Ø¨Ø§ Ù…ÙˆÙÙ‚ÛŒØª Ø°Ø®ÛŒØ±Ù‡ Ø´Ø¯."
            },
            enabled = selectedImage != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ø¢Ù…Ø§Ø¯Ù‡â€ŒØ³Ø§Ø²ÛŒ Ù¾Ø³Øª")
        }

        if (publishMessage.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                publishMessage,
                color = NovaPurple
            )
        }
    }
}
fun recordActivity(context: android.content.Context, message: String) {
    val prefs = context.getSharedPreferences("novagram_activity", 0)
    val events = LinkedHashSet<String>(
        prefs.getStringSet("events", emptySet<String>()) ?: emptySet()
    )
    events.add("${System.currentTimeMillis()}|$message")
    prefs.edit().putStringSet("events", events).apply()
}
@Composable
fun ActivityPage() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("novagram_activity", 0)
    }

    val events = remember {
        mutableStateListOf<String>().apply {
            addAll(
                (prefs.getStringSet("events", emptySet<String>()) ?: emptySet())
                    .sortedByDescending {
                        it.substringBefore("|").toLongOrNull() ?: 0L
                    }
            )
        }
    }

    val readIds = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("read_events", emptySet<String>()) ?: emptySet())
        }
    }

    data class DemoNotification(
        val id: String,
        val name: String,
        val initials: String,
        val message: String,
        val time: String,
        val type: String,
        val canFollow: Boolean = false
    )

    val notifications = remember {
        listOf(
            DemoNotification("n1", "sara", "Ø³", "Ù¾Ø³ØªØª Ø±Ø§ Ù¾Ø³Ù†Ø¯ÛŒØ¯.", "Û² Ø¯Ù‚ÛŒÙ‚Ù‡ Ù¾ÛŒØ´", "Ù„Ø§ÛŒÚ©"),
            DemoNotification("n2", "reza", "Ø±", "Ø¨Ø±Ø§ÛŒ Ù¾Ø³ØªØª Ø¯ÛŒØ¯Ú¯Ø§Ù‡ Ú¯Ø°Ø§Ø´Øª.", "Û±Ûµ Ø¯Ù‚ÛŒÙ‚Ù‡ Ù¾ÛŒØ´", "Ø¯ÛŒØ¯Ú¯Ø§Ù‡"),
            DemoNotification("n3", "niloofar", "Ù†", "Ø´Ø±ÙˆØ¹ Ø¨Ù‡ Ø¯Ù†Ø¨Ø§Ù„â€ŒÚ©Ø±Ø¯Ù†Øª Ú©Ø±Ø¯.", "Û± Ø³Ø§Ø¹Øª Ù¾ÛŒØ´", "Ø¯Ù†Ø¨Ø§Ù„â€ŒÚ©Ø±Ø¯Ù†", true),
            DemoNotification("n4", "armin", "Ø¢", "ØªÙˆ Ø±Ø§ Ø¯Ø± ÛŒÚ© Ù¾Ø³Øª Ù†Ø§Ù… Ø¨Ø±Ø¯.", "Û³ Ø³Ø§Ø¹Øª Ù¾ÛŒØ´", "Ù…Ù†Ø´Ù†"),
            DemoNotification("n5", "maryam", "Ù…", "Ø´Ø±ÙˆØ¹ Ø¨Ù‡ Ø¯Ù†Ø¨Ø§Ù„â€ŒÚ©Ø±Ø¯Ù†Øª Ú©Ø±Ø¯.", "Ø¯ÛŒØ±ÙˆØ²", "Ø¯Ù†Ø¨Ø§Ù„â€ŒÚ©Ø±Ø¯Ù†", true)
        )
    }

    var selectedFilter by remember { mutableStateOf("Ù‡Ù…Ù‡") }
    var readDemoIds by remember { mutableStateOf(setOf<String>()) }
    var followedUsers by remember { mutableStateOf(setOf<String>()) }

    val filters = listOf("Ù‡Ù…Ù‡", "Ù„Ø§ÛŒÚ©", "Ø¯ÛŒØ¯Ú¯Ø§Ù‡", "Ø¯Ù†Ø¨Ø§Ù„â€ŒÚ©Ø±Ø¯Ù†", "Ù…Ù†Ø´Ù†")
    val visibleNotifications = notifications.filter {
        selectedFilter == "Ù‡Ù…Ù‡" || it.type == selectedFilter
    }

    val unreadCount = notifications.count { it.id !in readDemoIds } +
        events.count { it.substringBefore("|") !in readIds }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ÙØ¹Ø§Ù„ÛŒØªâ€ŒÙ‡Ø§", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                "$unreadCount Ø¬Ø¯ÛŒØ¯",
                color = NovaBlue,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) }
                        )
                    }
                }
            }

            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ø¬Ø¯ÛŒØ¯ØªØ±ÛŒÙ† Ø§Ø¹Ù„Ø§Ù†â€ŒÙ‡Ø§", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                    TextButton(onClick = {
                        readDemoIds = notifications.map { it.id }.toSet()
                        val ids = events.map { it.substringBefore("|") }.toSet()
                        readIds.clear()
                        readIds.addAll(ids)
                        prefs.edit().putStringSet("read_events", ids).apply()
                    }) {
                        Text("Ø®ÙˆØ§Ù†Ø¯Ù† Ù‡Ù…Ù‡")
                    }
                }
            }

            if (visibleNotifications.isEmpty()) {
                item {
                    Text(
                        "Ø§Ø¹Ù„Ø§Ù†ÛŒ Ø¯Ø± Ø§ÛŒÙ† Ø¯Ø³ØªÙ‡ ÙˆØ¬ÙˆØ¯ Ù†Ø¯Ø§Ø±Ø¯.",
                        color = Color.Gray,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            items(visibleNotifications, key = { it.id }) { notification ->
                val isRead = notification.id in readDemoIds
                val isFollowing = notification.name in followedUsers

                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            if (isRead) Color.White else Color(0xFFEAF1FF)
                        )
                        .clickable {
                            readDemoIds = readDemoIds + notification.id
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(NovaBlue, NovaPurple)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            notification.initials,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            notification.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(notification.message, fontSize = 13.sp)
                        Text(
                            notification.time,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )

                        if (notification.canFollow) {
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    followedUsers =
                                        if (isFollowing) {
                                            followedUsers - notification.name
                                        } else {
                                            followedUsers + notification.name
                                        }
                                },
                                contentPadding = PaddingValues(
                                    horizontal = 14.dp,
                                    vertical = 4.dp
                                )
                            ) {
                                Text(
                                    if (isFollowing) "Ø¯Ù†Ø¨Ø§Ù„ Ù…ÛŒâ€ŒÚ©Ù†ÛŒ" else "Ø¯Ù†Ø¨Ø§Ù„ Ú©Ø±Ø¯Ù†",
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    if (!isRead) {
                        Box(
                            Modifier
                                .size(9.dp)
                                .background(NovaBlue, CircleShape)
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFF0F0F0))
            }

            if (events.isNotEmpty()) {
                item {
                    Text(
                        "ÙØ¹Ø§Ù„ÛŒØªâ€ŒÙ‡Ø§ÛŒ Ø­Ø³Ø§Ø¨ ØªÙˆ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                items(events, key = { it.substringBefore("|") }) { event ->
                    val eventId = event.substringBefore("|")
                    val isRead = eventId in readIds

                    ListItem(
                        modifier = Modifier.background(
                            if (isRead) Color.White else Color(0xFFEAF1FF)
                        ),
                        headlineContent = {
                            Text(event.substringAfter("|", event))
                        },
                        supportingContent = {
                            Text(if (isRead) "Ø®ÙˆØ§Ù†Ø¯Ù‡â€ŒØ´Ø¯Ù‡" else "Ø¬Ø¯ÛŒØ¯")
                        },
                        leadingContent = {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = NovaPurple
                            )
                        }
                    )
                }
            }

            item {
                Text(
                    "Ø§Ø¹Ù„Ø§Ù†â€ŒÙ‡Ø§ÛŒ Ú©Ø§Ø±Ø¨Ø±Ø§Ù† Ø¨Ø§Ù„Ø§ Ù†Ù…ÙˆÙ†Ù‡ Ø¢Ø²Ù…Ø§ÛŒØ´ÛŒ Ù‡Ø³ØªÙ†Ø¯.",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(16.dp)
                )

                if (selectedStory > 0) {
                    Row(
                        Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xFF090914))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = replyDraft,
                            onValueChange = { replyDraft = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = {
                                Text("پاسخ به استوری...", color = Color.LightGray)
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Start
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { sendStoryReply() },
                            enabled = replyDraft.isNotBlank(),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text("ارسال")
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun ProfilePage(posts: List<NovaPost>) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("novagram_profile", 0)
    }

    var displayName by remember {
        mutableStateOf(prefs.getString("display_name", "Ù¾ÙˆÛŒØ§") ?: "Ù¾ÙˆÛŒØ§")
    }
    var bio by remember {
        mutableStateOf(prefs.getString("bio", "") ?: "")
    }
    var avatarPath by remember {
        mutableStateOf(prefs.getString("avatar_path", null))
    }
    var editing by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val directory = java.io.File(context.filesDir, "novagram_profile")
                directory.mkdirs()
                val avatarFile = java.io.File(directory, "avatar_${System.currentTimeMillis()}.img")

                context.contentResolver.openInputStream(uri)?.use { input ->
                    java.io.FileOutputStream(avatarFile).use { output ->
                        input.copyTo(output)
                    }
                }

                if (avatarFile.exists() && avatarFile.length() > 0) {
                    avatarPath = avatarFile.absolutePath
                    prefs.edit().putString("avatar_path", avatarPath).apply()
                }
            } catch (e: Exception) {
                android.util.Log.e("NOVAGRAM", "Profile image save failed", e)
            }
        }
    }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            Modifier
                .size(100.dp)
                .background(
                    Brush.linearGradient(listOf(NovaBlue, NovaPurple)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (avatarPath != null && java.io.File(avatarPath!!).exists()) {
                AsyncImage(
                    model = java.io.File(avatarPath!!),
                    contentDescription = "Ø¹Ú©Ø³ Ù¾Ø±ÙˆÙØ§ÛŒÙ„",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(54.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(displayName, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("@pouya_creator", color = Color.Gray)

        if (bio.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(bio, color = Color.DarkGray)
        }

        Spacer(Modifier.height(24.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProfileStat(posts.size.toString(), "Ù¾Ø³Øª")
            ProfileStat("120", "Ø¯Ù†Ø¨Ø§Ù„â€ŒÚ©Ù†Ù†Ø¯Ù‡")
            ProfileStat("85", "Ø¯Ù†Ø¨Ø§Ù„â€ŒØ´ÙˆÙ†Ø¯Ù‡")
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { editing = !editing },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editing) "Ø¨Ø³ØªÙ† ÙˆÛŒØ±Ø§ÛŒØ´" else "ÙˆÛŒØ±Ø§ÛŒØ´ Ù¾Ø±ÙˆÙØ§ÛŒÙ„")
        }

        if (editing) {
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
                label = { Text("Ù†Ø§Ù… Ù†Ù…Ø§ÛŒØ´ÛŒ") },
                singleLine = true
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
                label = { Text("Ø¨ÛŒÙˆÚ¯Ø±Ø§ÙÛŒ") },
                maxLines = 3
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ø§Ù†ØªØ®Ø§Ø¨ Ø¹Ú©Ø³ Ù¾Ø±ÙˆÙØ§ÛŒÙ„")
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    prefs.edit()
                        .putString("display_name", displayName.trim())
                        .putString("bio", bio.trim())
                        .apply()
                    editing = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ø°Ø®ÛŒØ±Ù‡ ØªØºÛŒÛŒØ±Ø§Øª")
            }
        }

        Spacer(Modifier.height(20.dp))

        if (posts.isEmpty()) {
            Text("Ù‡Ù†ÙˆØ² Ù¾Ø³ØªÛŒ Ù…Ù†ØªØ´Ø± Ù†Ú©Ø±Ø¯Ù‡â€ŒØ§ÛŒ.", color = Color.Gray)
        } else {
            Text(
                "Ù¾Ø³Øªâ€ŒÙ‡Ø§ÛŒ Ù…Ù†",
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().height(360.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                gridItems(posts) { post ->
                    AsyncImage(
                        model = java.io.File(post.imagePath),
                        contentDescription = "ØªØµÙˆÛŒØ± Ù¾Ø³Øª",
                        modifier = Modifier.fillMaxWidth().height(110.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}
@Composable
fun ProfileStat(number: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(number, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.Gray, fontSize = 12.sp)
    }
}



data class NovaDirectMessage(
    val user: String,
    val text: String,
    val timestamp: Long
)

@Composable
fun DirectMessagesPage() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("novagram_messages", 0)
    }

    var selectedUser by remember { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf("") }
    var messageToDelete by remember { mutableStateOf<NovaDirectMessage?>(null) }

    val messages = remember {
        mutableStateListOf<NovaDirectMessage>().apply {
            try {
                val array = org.json.JSONArray(
                    prefs.getString("messages", "[]") ?: "[]"
                )
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        NovaDirectMessage(
                            user = item.getString("user"),
                            text = item.getString("text"),
                            timestamp = item.optLong("timestamp", 0L)
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    val users = listOf(
        "sara", "armin", "niloofar",
        "reza", "maryam", "novagram_official"
    )

    fun saveMessages() {
        val array = org.json.JSONArray()
        messages.forEach { message ->
            array.put(
                org.json.JSONObject()
                    .put("user", message.user)
                    .put("text", message.text)
                    .put("timestamp", message.timestamp)
            )
        }
        prefs.edit().putString("messages", array.toString()).apply()
    }

    val activeUser = selectedUser

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Background)
            .padding(16.dp)
    ) {
        if (activeUser == null) {
            Text(
                "Ù¾ÛŒØ§Ù…â€ŒÙ‡Ø§ÛŒ Ø®ØµÙˆØµÛŒ",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = NovaBlue
            )

            Spacer(Modifier.height(18.dp))

            val sortedUsers = users.sortedByDescending { user ->
                messages.lastOrNull { it.user == user }?.timestamp ?: 0L
            }

            sortedUsers.forEach { user ->
                val lastMessage = messages.lastOrNull { it.user == user }

                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { selectedUser = user }
                        .background(Color.White)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ðŸ‘¤", fontSize = 25.sp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(user, fontWeight = FontWeight.Bold)
                        Text(
                            lastMessage?.text ?: "Ø´Ø±ÙˆØ¹ Ú¯ÙØªâ€ŒÙˆÚ¯Ùˆ",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        if (lastMessage != null) {
                            Text(
                                java.text.SimpleDateFormat(
                                    "HH:mm",
                                    java.util.Locale.getDefault()
                                ).format(java.util.Date(lastMessage.timestamp)),
                                color = NovaBlue,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("â€º", color = NovaBlue, fontSize = 24.sp)
                }
                Spacer(Modifier.height(8.dp))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "â€¹",
                    modifier = Modifier.clickable {
                        selectedUser = null
                    }.padding(end = 16.dp),
                    fontSize = 30.sp,
                    color = NovaBlue
                )
                Text(
                    activeUser,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                messages.filter { it.user == activeUser }.forEach { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = {}, onLongClick = { messageToDelete = message }),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Column(
                            modifier = Modifier.background(
                                NovaBlue,
                                RoundedCornerShape(14.dp)
                            ).padding(12.dp)
                        ) {
                            Text(message.text, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                            Text(
                                if (message.timestamp > 0L)
                                    java.text.SimpleDateFormat(
                                        "HH:mm",
                                        java.util.Locale.getDefault()
                                    ).format(java.util.Date(message.timestamp))
                                else "",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 10.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        textAlign = androidx.compose.ui.text.style.TextAlign.Start
                    ),
                    placeholder = { Text("Ù¾ÛŒØ§Ù…Øª Ø±Ùˆ Ø¨Ù†ÙˆÛŒØ³â€¦") },
                    maxLines = 3
                )

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            messages.add(
                                NovaDirectMessage(
                                    user = activeUser,
                                    text = draft.trim(),
                                    timestamp = System.currentTimeMillis()
                                )
                            )
                            saveMessages()
                            draft = ""
                        }
                    }
                ) {
                    Text("Ø§Ø±Ø³Ø§Ù„")
                }
            }
        }
    }
    messageToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = { Text("Ø­Ø°Ù Ù¾ÛŒØ§Ù…") },
            text = { Text("Ø¢ÛŒØ§ Ù…Ø·Ù…Ø¦Ù†ÛŒ Ù…ÛŒâ€ŒØ®ÙˆØ§Ù‡ÛŒ Ø§ÛŒÙ† Ù¾ÛŒØ§Ù… Ø±Ø§ Ø­Ø°Ù Ú©Ù†ÛŒØŸ") },
            confirmButton = {
                TextButton(onClick = {
                    messages.remove(target)
                    saveMessages()
                    messageToDelete = null
                }) {
                    Text("Ø­Ø°Ù", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToDelete = null }) {
                    Text("Ù„ØºÙˆ")
                }
            }
        )
    }
}























