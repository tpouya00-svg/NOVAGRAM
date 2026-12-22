package com.novagram.app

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
            MaterialTheme {
                NovaHomeScreen()
            }
        }
    }
}

@Composable
fun NovaHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val posts = remember { mutableStateListOf<NovaPost>() }

    LaunchedEffect(Unit) {
        posts.addAll(loadSavedPosts(context))
    }

    val titles = listOf("خانه", "جست‌وجو", "افزودن پست", "فعالیت‌ها", "پروفایل")
    val icons = listOf(
        Icons.Default.Home,
        Icons.Default.Search,
        Icons.Default.AddCircle,
        Icons.Default.FavoriteBorder,
        Icons.Default.Person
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
                IconButton(onClick = {}) {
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
                        icon = { Icon(icon, contentDescription = titles[index]) },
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
                4 -> ProfilePage()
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
    Column(
        Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(post.username, fontWeight = FontWeight.Bold)
        }

        AsyncImage(
            model = java.io.File(post.imagePath),
            contentDescription = "Post image",
            modifier = Modifier.fillMaxWidth().height(300.dp),
            contentScale = ContentScale.Crop
        )

        if (post.caption.isNotBlank()) {
            Text(
                post.caption,
                Modifier.fillMaxWidth().padding(14.dp)
            )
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
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("جست‌وجو", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("نام کاربری یا موضوع را جست‌وجو کن") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )
        Spacer(Modifier.height(20.dp))
        Text(if (query.isBlank()) "پیشنهادها برای تو" else "نتایج جست‌وجو برای «$query»")
        Spacer(Modifier.height(12.dp))
        if (query.isNotBlank()) {
            Text("فعلاً نتیجه‌ای پیدا نشد.", color = Color.Gray)
        } else {
            listOf("عکاسی", "سفر", "هنر", "ورزش").forEach {
                ListItem(
                    headlineContent = { Text(it) },
                    leadingContent = { Icon(Icons.Default.Tag, null, tint = NovaBlue) }
                )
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
            label = { Text("کپشن پست") },
            placeholder = { Text("درباره عکست بنویس...") },
            minLines = 3
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                selectedImage?.let { onPublish(it, caption) }
                publishMessage = "Post saved on this device."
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
@Composable
fun ActivityPage() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("فعالیت‌ها", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        listOf(
            "sara پست تو را پسندید.",
            "armin تو را دنبال کرد.",
            "niloofar برایت نظر گذاشت."
        ).forEach {
            ListItem(
                headlineContent = { Text(it) },
                leadingContent = {
                    Icon(Icons.Default.Favorite, null, tint = NovaPurple)
                }
            )
            HorizontalDivider(color = Color(0xFFEDEEF3))
        }
    }
}

@Composable
fun ProfilePage() {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.size(100.dp).background(
                Brush.linearGradient(listOf(NovaBlue, NovaPurple)), CircleShape
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(54.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("Pouya", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("@pouya_creator", color = Color.Gray)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ProfileStat("0", "پست")
            ProfileStat("120", "دنبال‌کننده")
            ProfileStat("85", "دنبال‌شونده")
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
            Text("ویرایش پروفایل")
        }
        Spacer(Modifier.height(16.dp))
        Text("هنوز پستی منتشر نکرده‌ای.", color = Color.Gray)
    }
}

@Composable
fun ProfileStat(number: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(number, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.Gray, fontSize = 12.sp)
    }
}

