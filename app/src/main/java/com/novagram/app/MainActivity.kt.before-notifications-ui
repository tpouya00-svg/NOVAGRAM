package com.novagram.app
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

    val titles = listOf("خانه", "جستجو", "افزودن پست", "فعالیت‌ها", "پروفایل", "پیام‌ها")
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
                    Icon(Icons.Default.FavoriteBorder, "فعالیت‌ها")
                }
                IconButton(onClick = { selectedTab = 5 }) {
                    Icon(Icons.Default.Send, "پیام‌ها")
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
            Icon(Icons.Default.MoreVert, contentDescription = "بیشتر")
        }

        AsyncImage(
            model = java.io.File(post.imagePath),
            contentDescription = "تصویر پست",
            modifier = Modifier.fillMaxWidth().height(300.dp),
            contentScale = ContentScale.Crop
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                liked = !liked
                if (liked) recordActivity(context, "پست @${post.username} را پسندیدی")
                likes = (likes + if (liked) 1 else -1).coerceAtLeast(0)
                prefs.edit()
                    .putBoolean(likeKey, liked)
                    .putInt(countKey, likes)
                    .apply()
            }) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "پسندیدن",
                    tint = if (liked) Color.Red else Color.DarkGray
                )
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = "دیدگاه‌ها")
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.Send, contentDescription = "اشتراک‌گذاری")
            }
        }

        Text(
            "$likes پسند",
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
                Text("نظرات", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
                placeholder = { Text("نظرت رو بنویس...") },
                singleLine = true
            )

            IconButton(
                enabled = commentDraft.isNotBlank(),
                onClick = {
                    val newComment = commentDraft.trim()
                    if (newComment.isNotEmpty()) {
                        comments.add(newComment)
                        recordActivity(context, "برای پست @${post.username} دیدگاه گذاشتی")
                        prefs.edit()
                            .putStringSet(commentsKey, comments.toSet())
                            .apply()
                        commentDraft = ""
                    }
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = "ارسال دیدگاه", tint = NovaBlue)
            }
        }
    }
}
@Composable
fun StoriesSection() {
    val stories = listOf("داستان من", "sara", "armin", "niloofar", "reza", "maryam")
    Column(Modifier.fillMaxWidth().background(Color.White).padding(vertical = 14.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(stories) { name ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(66.dp)
                            .background(Brush.linearGradient(listOf(NovaBlue, NovaPurple)), CircleShape)
                            .padding(3.dp).background(Color.White, CircleShape)
                            .padding(3.dp).background(Color(0xFFE9EDFA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (name == "داستان من") {
                            Icon(Icons.Default.Add, null, tint = NovaBlue)
                        } else {
                            Text(name.take(1).uppercase(), fontWeight = FontWeight.Bold, color = NovaBlue)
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
            Icon(Icons.Default.MoreVert, contentDescription = "بیشتر")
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
                    "پسندیدن", tint = if (liked) Color.Red else Color.DarkGray
                )
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.ChatBubbleOutline, "نظر")
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.Send, "اشتراک‌گذاری")
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { saved = !saved }) {
                Icon(
                    if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    "ذخیره", tint = if (saved) NovaBlue else Color.DarkGray
                )
            }
        }
        Text("$likes پسند", Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("یک روز زیبا با نواگرام!", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 13.sp)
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
        "pouya_creator" to "پویا",
        "novagram_official" to "NOVAGRAM",
        "sara" to "سارا",
        "armin" to "آرمین",
        "niloofar" to "نیلوفر",
        "reza" to "رضا",
        "maryam" to "مریم",
        "daily_world" to "دنیای روزانه",
        "travel_life" to "زندگی و سفر",
        "art_zone" to "دنیای هنر"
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
            "جست‌وجو",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("نام یا نام کاربری را جست‌وجو کن...") },
            singleLine = true
        )

        Spacer(Modifier.height(14.dp))

        Text(
            "دنبال‌شده‌ها: ${following.size}",
            color = NovaBlue,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        if (visibleUsers.isEmpty()) {
            Text("کاربری با این مشخصات پیدا نشد.", color = Color.Gray)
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
                                recordActivity(context, "@${user.first} را دنبال کردی")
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
                        Text(if (isFollowing) "دنبال می‌کنی" else "دنبال کردن")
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
            "ساخت پست جدید",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        if (selectedImage != null) {
            AsyncImage(
                model = selectedImage,
                contentDescription = "عکس انتخاب شده",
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = NovaPurple,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("هنوز عکسی انتخاب نکردی")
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
            Text(if (selectedImage == null) "انتخاب عکس از گالری" else "تغییر عکس")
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
            label = { Text("کپشن پست") },
            placeholder = { Text("درباره عکست بنویس...") },
            minLines = 3
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                selectedImage?.let { onPublish(it, caption) }
                publishMessage = "پست با موفقیت ذخیره شد."
            },
            enabled = selectedImage != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("آماده‌سازی پست")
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

    val unreadCount = events.count {
        it.substringBefore("|") !in readIds
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Text("فعالیت‌ها", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(6.dp))

        Text("تازه‌ترین اتفاقات حساب تو", color = Color.Gray, fontSize = 13.sp)

        Spacer(Modifier.height(16.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "خوانده‌نشده: $unreadCount",
                color = NovaBlue,
                fontWeight = FontWeight.Bold
            )

            if (unreadCount > 0) {
                Button(onClick = {
                    val ids = events.map { it.substringBefore("|") }.toSet()
                    readIds.clear()
                    readIds.addAll(ids)
                    prefs.edit().putStringSet("read_events", ids).apply()
                }) {
                    Text("همه را خواندم")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (events.isEmpty()) {
            Text("هنوز فعالیتی ثبت نشده.", color = Color.Gray)
        } else {
            events.forEach { event ->
                val eventId = event.substringBefore("|")
                val isRead = eventId in readIds
                val timestamp = eventId.toLongOrNull() ?: 0L
                val message = event.substringAfter("|", event)

                val eventIcon = when {
                    message.contains("پسندیدی") -> Icons.Default.FavoriteBorder
                    message.contains("دیدگاه") -> Icons.Default.ChatBubbleOutline
                    message.contains("دنبال کردی") -> Icons.Default.Person
                    else -> Icons.Default.Notifications
                }

                ListItem(
                    modifier = Modifier.background(
                        if (isRead) Color.White else Color(0xFFEAF1FF),
                        RoundedCornerShape(12.dp)
                    ),
                    headlineContent = {
                        Text(
                            message,
                            fontWeight = if (isRead) FontWeight.Normal else FontWeight.Bold
                        )
                    },
                    supportingContent = {
                        Column {
                            Text(
                                java.text.SimpleDateFormat(
                                    "yyyy/MM/dd  HH:mm",
                                    java.util.Locale.getDefault()
                                ).format(java.util.Date(timestamp))
                            )
                            Text(
                                if (isRead) "خوانده‌شده" else "جدید",
                                color = if (isRead) Color.Gray else NovaBlue
                            )
                        }
                    },
                    leadingContent = {
                        Icon(
                            eventIcon,
                            contentDescription = null,
                            tint = if (isRead) Color.Gray else NovaPurple
                        )
                    },
                    trailingContent = {
                        if (!isRead) {
                            Text("●", color = Color.Red)
                        }
                    }
                )

                Spacer(Modifier.height(6.dp))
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
        mutableStateOf(prefs.getString("display_name", "پویا") ?: "پویا")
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
                    contentDescription = "عکس پروفایل",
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
            ProfileStat(posts.size.toString(), "پست")
            ProfileStat("120", "دنبال‌کننده")
            ProfileStat("85", "دنبال‌شونده")
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { editing = !editing },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editing) "بستن ویرایش" else "ویرایش پروفایل")
        }

        if (editing) {
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
                label = { Text("نام نمایشی") },
                singleLine = true
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Start),
                label = { Text("بیوگرافی") },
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
                Text("انتخاب عکس پروفایل")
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
                Text("ذخیره تغییرات")
            }
        }

        Spacer(Modifier.height(20.dp))

        if (posts.isEmpty()) {
            Text("هنوز پستی منتشر نکرده‌ای.", color = Color.Gray)
        } else {
            Text(
                "پست‌های من",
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
                        contentDescription = "تصویر پست",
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
                "پیام‌های خصوصی",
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
                    Text("👤", fontSize = 25.sp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(user, fontWeight = FontWeight.Bold)
                        Text(
                            lastMessage?.text ?: "شروع گفت‌وگو",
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
                    Text("›", color = NovaBlue, fontSize = 24.sp)
                }
                Spacer(Modifier.height(8.dp))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "‹",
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
                    placeholder = { Text("پیامت رو بنویس…") },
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
                    Text("ارسال")
                }
            }
        }
    }
    messageToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = { Text("حذف پیام") },
            text = { Text("آیا مطمئنی می‌خواهی این پیام را حذف کنی؟") },
            confirmButton = {
                TextButton(onClick = {
                    messages.remove(target)
                    saveMessages()
                    messageToDelete = null
                }) {
                    Text("حذف", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToDelete = null }) {
                    Text("لغو")
                }
            }
        )
    }
}
















