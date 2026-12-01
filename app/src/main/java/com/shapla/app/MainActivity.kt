package com.shapla.app

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BrandBlue = Color(0xFF1877F2)
private val ShaplaGreen = Color(0xFF087F4F)
private val OnlineGreen = Color(0xFF31A24C)
private val PureWhite = Color(0xFFFFFFFF)
private val SoftGray = Color(0xFFF0F2F5)
private val BorderGray = Color(0xFFE4E6EB)
private val UnreadBlue = Color(0xFFE7F3FF)
private val InkBlack = Color(0xFF050505)
private val InkMuted = Color(0xFF65676B)
private val DangerRed = Color(0xFFE41E3F)

data class AppPost(
    val id: Int,
    val author: String,
    val initials: String,
    val avatarColor: Color,
    val timeAgo: String,
    val isFollowing: Boolean = false,
    val isOnline: Boolean = true,
    val isAiLabeled: Boolean = false,
    val caption: String,
    val mediaSummary: String? = null,
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val comments: MutableList<String> = mutableListOf(),
    val sharesCount: Int = 0
)

data class AppReel(
    val id: Int,
    val creator: String,
    val title: String,
    val views: String,
    val audioName: String,
    val isAiLabeled: Boolean = false,
    val visibility: String = "Public",
    val topics: String = "General"
)

data class AppStory(
    val id: Int,
    val author: String,
    val text: String,
    val timeAgo: String
)

data class AppAlert(
    val id: Int,
    val section: String, // "New" or "Earlier"
    val actors: String,
    val action: String,
    val quote: String,
    val timeAgo: String,
    val type: String, // "like", "reel", "page"
    val isUnread: Boolean = true
)

data class AppMessage(
    val id: Int,
    val text: String,
    val isFromMe: Boolean,
    val time: String
)

data class AppChatThread(
    val id: Int,
    val name: String,
    val initials: String,
    val noteBubble: String?,
    val lastPreview: String,
    val timeOrDay: String,
    val isOnline: Boolean,
    val unreadCount: Int,
    val avatarColor: Color,
    val messages: MutableList<AppMessage>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = BrandBlue,
                    background = PureWhite,
                    surface = PureWhite,
                    onBackground = InkBlack,
                    onSurface = InkBlack
                )
            ) {
                ShaplaCompleteApp(context = applicationContext)
            }
        }
    }
}

@Composable
private fun CleanMenuItemRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = InkBlack, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = InkBlack)
    }
}

@Composable
fun ShaplaCompleteApp(context: Context) {
    val authPrefs = remember { context.getSharedPreferences("shapla_session", Context.MODE_PRIVATE) }
    var isLoggedIn by remember { mutableStateOf(authPrefs.getBoolean("logged_in", false)) }

    var currentScreen by remember { mutableStateOf("home") }
    val backStack = remember { mutableStateListOf<String>() }

    fun openScreen(target: String) {
        if (target != currentScreen) {
            backStack.add(currentScreen)
            currentScreen = target
        }
    }

    var homeTab by remember { mutableStateOf("Stories") }
    var activeChatId by remember { mutableStateOf<Int?>(null) }
    var showTopPlusMenu by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var draftAudio by remember { mutableStateOf("Original Audio • Ip Vai") }
    var draftEffect by remember { mutableStateOf("Natural") }
    var draftOverlayText by remember { mutableStateOf("") }
    var draftSticker by remember { mutableStateOf("") }

    var showPostDialog by remember { mutableStateOf(false) }
    var showStoryDialog by remember { mutableStateOf(false) }
    var showLiveDialog by remember { mutableStateOf(false) }
    var viewingStory by remember { mutableStateOf<AppStory?>(null) }
    var commentPostId by remember { mutableStateOf<Int?>(null) }
    var activeCallThread by remember { mutableStateOf<AppChatThread?>(null) }
    var activeCallType by remember { mutableStateOf("Audio Call") }
    var statusBanner by remember { mutableStateOf("") }

    BackHandler(enabled = isLoggedIn && (activeChatId != null || backStack.isNotEmpty() || currentScreen != "home")) {
        if (activeChatId != null) {
            activeChatId = null
        } else if (backStack.isNotEmpty()) {
            currentScreen = backStack.removeAt(backStack.lastIndex)
        } else if (currentScreen != "home") {
            currentScreen = "home"
        }
    }

    val stories = remember {
        mutableStateListOf(
            AppStory(1, "Your story", "নতুন গল্প ও আপডেট শেয়ার করুন", "1h"),
            AppStory(2, "দীপু আহমেদ", "আজকের শুটিং ও নতুন কন্টেন্ট", "2h"),
            AppStory(3, "রফিকুল ইসলাম", "সিংগাইর ও ধল্লা ব্রিজের সকাল", "4h")
        )
    }

    val reels = remember {
        mutableStateListOf(
            AppReel(1, "Ip Vai", "শুধু বয়স হলেই তো আর বুদ্ধি বাড়ে না", "14.2K", "Original Audio", isAiLabeled = true),
            AppReel(2, "শেষ ঠিকানা", "একমাত্র গ্রামে থাকলেই বিশুদ্ধ বাতাস পাওয়া যায়", "9.8K", "Village Flute"),
            AppReel(3, "Israfil Saoun", "মাটির দেহ একদিন মাটিতেই মিশে যাবে", "21K", "Baul Folk")
        )
    }

    val posts = remember {
        mutableStateListOf(
            AppPost(
                id = 1,
                author = "শেষ ঠিকানা",
                initials = "শেঠি",
                avatarColor = Color(0xFF334155),
                timeAgo = "2d",
                isFollowing = false,
                isOnline = true,
                caption = "গ্রামের পরিবেশ ও প্রতিদিনের গল্প",
                mediaSummary = "গ্রামীণ জীবন ও মানুষের ভালোবাসা",
                likesCount = 28,
                comments = mutableListOf("খুব সুন্দর ভাই!"),
                sharesCount = 3
            ),
            AppPost(
                id = 2,
                author = "Ip Vai",
                initials = "IV",
                avatarColor = ShaplaGreen,
                timeAgo = "1h",
                isFollowing = true,
                isOnline = true,
                isAiLabeled = true,
                caption = "শুধু বয়স হলেই তো আর বুদ্ধি বাড়ে না",
                mediaSummary = "AI content • স্থানীয় বাজার ও গল্প",
                likesCount = 142,
                comments = mutableListOf("একদম ঠিক কথা!", "দারুণ হয়েছে।"),
                sharesCount = 15
            )
        )
    }

    val alerts = remember {
        mutableStateListOf(
            AppAlert(1, "New", "israfel and Anik Maity", "like your reel:", "\"একমাত্র গ্রামে থাকলেই বিশুদ্ধ বাতাস...\"", "2h", "like", true),
            AppAlert(2, "New", "Tarek Ahmed, Mayabit Ami and 7 other people", "like your reel:", "\"বাচ্চাদের স্কুলে নিয়ে যাবেন এবং সাথে...\"", "17m", "like", true),
            AppAlert(3, "New", "israfel, সালমান সরদার and Hasan Hasan", "like your reel:", "\"মাটির দেহ একদিন মাটিতেই মিশে যাবে...\"", "2h", "like", true),
            AppAlert(4, "New", "Shahin Ahmed Hadi, israfel and Sohag Bepary", "like your reel:", "\"শুধু বয়স হলেই তো আর বুদ্ধি বাড়ে না\".", "44m", "like", true),
            AppAlert(5, "New", "Your reel is ready to view.", "Share with your followers.", "", "1h", "reel", true),
            AppAlert(6, "New", "Israfil Hossain Saoun", "published your scheduled posts for Ip Vai.", "", "1h", "page", true),
            AppAlert(7, "Earlier", "Your reel is ready to view.", "Reach new viewers on public feed.", "", "1d", "reel", false)
        )
    }

    val threads = remember {
        mutableStateListOf(
            AppChatThread(1, "দক্ষিণ ধল্লা যুব সংঘ", "দধ", null, "6 new messages", "4:08 PM", true, 6, ShaplaGreen, mutableStateListOf(AppMessage(1, "আসসালামু আলাইকুম, সবার কী খবর?", false, "4:08 PM"))),
            AppChatThread(2, "Meghla Sordar", "MS", "latest obsession...", "Reacted ❤️ to your message", "9:40 AM", true, 1, BrandBlue, mutableStateListOf(AppMessage(1, "আপনার নতুন রিলসটা দারুণ!", false, "9:40 AM"))),
            AppChatThread(3, "Aroj Sordar", "AS", "Popular Hospital...", "You: কি করোস", "9:13 AM", false, 0, Color(0xFF15803D), mutableStateListOf(AppMessage(1, "কি করোস", true, "9:13 AM"))),
            AppChatThread(4, "Salim Ahamed", "SA", "😊😊", "তাই সোনা কিনবো না তোর হালা...", "Mon", false, 0, Color(0xFFB91C1C), mutableStateListOf(AppMessage(1, "তাই সোনা কিনবো না তোর হালা...", false, "Mon"))),
            AppChatThread(5, "HA Hridoy Ahmed", "HA", null, "You: বন্ধু তুমি এটা খাও রেগুলার উপকার...", "Mon", true, 0, Color(0xFF6D28D9), mutableStateListOf(AppMessage(1, "বন্ধু তুমি এটা খাও রেগুলার উপকার পাবে", true, "Mon"))),
            AppChatThread(6, "Hasna Aktar", "HK", null, "Hasna sent a post.", "Sun", false, 0, Color(0xFF0F766E), mutableStateListOf(AppMessage(1, "একটি পোস্ট শেয়ার করেছেন।", false, "Sun")))
        )
    }

    if (!isLoggedIn) {
        LoginScreen(
            onLoginSuccess = {
                authPrefs.edit().putBoolean("logged_in", true).apply()
                isLoggedIn = true
            }
        )
        return
    }

    val activeThread = threads.find { it.id == activeChatId }
    if (activeThread != null) {
        ChatRoomScreen(
            thread = activeThread,
            onBack = { activeChatId = null },
            onStartCall = { type ->
                activeCallThread = activeThread
                activeCallType = type
            },
            onSendMessage = { msg ->
                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                val nextId = (activeThread.messages.maxOfOrNull { it.id } ?: 0) + 1
                activeThread.messages.add(AppMessage(nextId, msg, true, timeNow))
                val idx = threads.indexOfFirst { it.id == activeThread.id }
                if (idx >= 0) {
                    threads[idx] = threads[idx].copy(lastPreview = "You: $msg", timeOrDay = timeNow, unreadCount = 0)
                }
            }
        )
        if (activeCallThread != null) {
            val target = activeCallThread!!
            AlertDialog(
                onDismissRequest = { activeCallThread = null },
                containerColor = PureWhite,
                title = { Text("$activeCallType • ${target.name}", fontWeight = FontWeight.Bold) },
                text = { Text("${target.name}-এর সাথে $activeCallType চলছে...") },
                confirmButton = {
                    Button(onClick = { activeCallThread = null }, colors = ButtonDefaults.buttonColors(containerColor = DangerRed)) {
                        Text("End Call")
                    }
                }
            )
        }
        return
    }

    if (currentScreen == "reel_editor") {
        ReelEditorToolbarScreen(
            audioName = draftAudio,
            effectName = draftEffect,
            overlayText = draftOverlayText,
            stickerText = draftSticker,
            onAudioChange = { draftAudio = it },
            onEffectChange = { draftEffect = it },
            onOverlayTextChange = { draftOverlayText = it },
            onStickerChange = { draftSticker = it },
            onBack = {
                if (backStack.isNotEmpty()) currentScreen = backStack.removeAt(backStack.lastIndex)
                else currentScreen = "home"
            },
            onNext = { openScreen("reel_settings") }
        )
        return
    }

    if (currentScreen == "reel_settings") {
        ReelSettingsToolbarScreen(
            audioName = draftAudio,
            overlayText = draftOverlayText,
            onBack = {
                if (backStack.isNotEmpty()) currentScreen = backStack.removeAt(backStack.lastIndex)
                else currentScreen = "reel_editor"
            },
            onSaveDraft = {
                statusBanner = "Reel draft সংরক্ষিত হয়েছে।"
                backStack.clear()
                currentScreen = "home"
            },
            onShareNow = { description, isAi, visibility, topics, shareToStory ->
                val nextId = (reels.maxOfOrNull { it.id } ?: 0) + 1
                reels.add(
                    0,
                    AppReel(
                        id = nextId,
                        creator = "Ip Vai",
                        title = description.ifBlank { draftOverlayText.ifBlank { "নতুন রিল ভিডিও" } },
                        views = "1",
                        audioName = draftAudio,
                        isAiLabeled = isAi,
                        visibility = visibility,
                        topics = topics
                    )
                )
                val nextPostId = (posts.maxOfOrNull { it.id } ?: 0) + 1
                posts.add(
                    0,
                    AppPost(
                        id = nextPostId,
                        author = "Ip Vai",
                        initials = "IV",
                        avatarColor = ShaplaGreen,
                        timeAgo = "Just now",
                        isFollowing = true,
                        isOnline = true,
                        isAiLabeled = isAi,
                        caption = description.ifBlank { "নতুন রিল শেয়ার করা হয়েছে" },
                        mediaSummary = "Reel ($visibility) • Audio: $draftAudio • Topics: $topics"
                    )
                )
                if (shareToStory) {
                    val stId = (stories.maxOfOrNull { it.id } ?: 0) + 1
                    stories.add(0, AppStory(stId, "Your story", description.ifBlank { "নতুন রিল স্টোরি" }, "Just now"))
                }
                statusBanner = "রিল পাবলিশ হয়েছে ($visibility)!"
                backStack.clear()
                currentScreen = "home"
            }
        )
        return
    }

    Scaffold(
        containerColor = PureWhite,
        topBar = {
            Surface(color = PureWhite, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { openScreen(if (currentScreen == "profile") "home" else "profile") }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = InkBlack)
                        }
                        Text(
                            text = when (currentScreen) {
                                "home" -> "shapla"
                                "messenger" -> "messenger"
                                "notifications" -> "Notifications"
                                "reels" -> "Reels"
                                else -> "Ip Vai"
                            },
                            color = if (currentScreen == "home" || currentScreen == "messenger") BrandBlue else InkBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Box {
                            IconButton(onClick = { showTopPlusMenu = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Create", tint = InkBlack)
                            }
                            DropdownMenu(
                                expanded = showTopPlusMenu,
                                onDismissRequest = { showTopPlusMenu = false }
                            ) {
                                CleanMenuItemRow(Icons.Default.Edit, "Post") { showTopPlusMenu = false; showPostDialog = true }
                                CleanMenuItemRow(Icons.Default.Add, "Story") { showTopPlusMenu = false; showStoryDialog = true }
                                CleanMenuItemRow(Icons.Default.PlayArrow, "Reel") { showTopPlusMenu = false; openScreen("reel_editor") }
                                CleanMenuItemRow(Icons.Default.Call, "Live") { showTopPlusMenu = false; showLiveDialog = true }
                                CleanMenuItemRow(Icons.Default.Email, "Channel") { showTopPlusMenu = false; openScreen("messenger") }
                            }
                        }

                        IconButton(onClick = { showSearchBar = !showSearchBar }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = InkBlack)
                        }

                        Box {
                            IconButton(onClick = { openScreen("messenger") }) {
                                Icon(Icons.Default.Email, contentDescription = "Messenger", tint = InkBlack)
                            }
                            val unreadChats = threads.sumOf { it.unreadCount }
                            if (unreadChats > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = DangerRed,
                                    modifier = Modifier.align(Alignment.TopEnd).size(16.dp)
                                ) {
                                    Text("$unreadChats", color = PureWhite, fontSize = 10.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }

                    if (showSearchBar) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search...", color = InkMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    HorizontalDivider(color = BorderGray)
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = PureWhite) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp) },
                    selected = currentScreen == "home",
                    onClick = { openScreen("home") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Reels") },
                    label = { Text("Reels", fontSize = 11.sp) },
                    selected = currentScreen == "reels",
                    onClick = { openScreen("reels") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Email, contentDescription = "Chats") },
                    label = { Text("Chats", fontSize = 11.sp) },
                    selected = currentScreen == "messenger",
                    onClick = { openScreen("messenger") }
                )
                NavigationBarItem(
                    icon = {
                        BadgedBox(badge = {
                            val u = alerts.count { it.isUnread }
                            if (u > 0) Badge { Text("$u") }
                        }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                        }
                    },
                    label = { Text("Alerts", fontSize = 11.sp) },
                    selected = currentScreen == "notifications",
                    onClick = { openScreen("notifications") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 11.sp) },
                    selected = currentScreen == "profile",
                    onClick = { openScreen("profile") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(innerPadding)
        ) {
            if (statusBanner.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(UnreadBlue)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(statusBanner, color = BrandBlue, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { statusBanner = "" }) { Text("OK", color = BrandBlue) }
                }
            }

            when (currentScreen) {
                "home" -> HomeToolbarScreen(
                    selectedTab = homeTab,
                    onTabChange = { homeTab = it },
                    stories = stories,
                    reels = reels,
                    posts = posts.filter {
                        searchQuery.isBlank() || it.caption.contains(searchQuery, true) || it.author.contains(searchQuery, true)
                    },
                    onOpenPostDialog = { showPostDialog = true },
                    onOpenStoryDialog = { showStoryDialog = true },
                    onOpenReelEditor = { openScreen("reel_editor") },
                    onViewStory = { viewingStory = it },
                    onToggleFollow = { id ->
                        val idx = posts.indexOfFirst { it.id == id }
                        if (idx >= 0) posts[idx] = posts[idx].copy(isFollowing = !posts[idx].isFollowing)
                    },
                    onHidePost = { id -> posts.removeAll { it.id == id } },
                    onToggleLike = { id ->
                        val idx = posts.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            val cur = posts[idx]
                            val next = !cur.isLiked
                            posts[idx] = cur.copy(
                                isLiked = next,
                                likesCount = if (next) cur.likesCount + 1 else (cur.likesCount - 1).coerceAtLeast(0)
                            )
                        }
                    },
                    onOpenComment = { commentPostId = it },
                    onSharePost = { id ->
                        val idx = posts.indexOfFirst { it.id == id }
                        if (idx >= 0) posts[idx] = posts[idx].copy(sharesCount = posts[idx].sharesCount + 1)
                        statusBanner = "শেয়ার করা হয়েছে!"
                    }
                )

                "reels" -> ReelsListScreen(
                    reels = reels,
                    onCreateReel = { openScreen("reel_editor") },
                    onLikeReel = { statusBanner = "Reel liked!" }
                )

                "messenger" -> MessengerInboxScreen(
                    threads = threads.filter {
                        searchQuery.isBlank() || it.name.contains(searchQuery, true) || it.lastPreview.contains(searchQuery, true)
                    },
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    onAddStory = { showStoryDialog = true },
                    onOpenThread = { thread ->
                        val idx = threads.indexOfFirst { it.id == thread.id }
                        if (idx >= 0) threads[idx] = threads[idx].copy(unreadCount = 0)
                        activeChatId = thread.id
                    }
                )

                "notifications" -> NotificationsScreen(
                    alerts = alerts,
                    onMarkAllRead = {
                        for (i in alerts.indices) alerts[i] = alerts[i].copy(isUnread = false)
                        statusBanner = "সব নোটিফিকেশন পড়া হয়েছে।"
                    },
                    onClickAlert = { item ->
                        val idx = alerts.indexOfFirst { it.id == item.id }
                        if (idx >= 0) alerts[idx] = alerts[idx].copy(isUnread = false)
                        openScreen("reels")
                    }
                )

                else -> CreatorProfileToolbarScreen(
                    context = context,
                    posts = posts,
                    onOpenPostDialog = { showPostDialog = true },
                    onOpenStoryDialog = { showStoryDialog = true },
                    onOpenReelEditor = { openScreen("reel_editor") },
                    onOpenLive = { showLiveDialog = true },
                    onOpenChannel = { openScreen("messenger") },
                    onShowStatus = { statusBanner = it },
                    onLogout = {
                        authPrefs.edit().putBoolean("logged_in", false).apply()
                        isLoggedIn = false
                        activeChatId = null
                        backStack.clear()
                        currentScreen = "home"
                    }
                )
            }
        }
    }

    if (showPostDialog) {
        var text by remember { mutableStateOf("") }
        var isAi by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            containerColor = PureWhite,
            title = { Text("Create Post", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("What's on your mind?") },
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = isAi, onCheckedChange = { isAi = it })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add AI label", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextId = (posts.maxOfOrNull { it.id } ?: 0) + 1
                        posts.add(
                            0,
                            AppPost(
                                id = nextId,
                                author = "Ip Vai",
                                initials = "IV",
                                avatarColor = ShaplaGreen,
                                timeAgo = "Just now",
                                isFollowing = true,
                                isOnline = true,
                                isAiLabeled = isAi,
                                caption = text.ifBlank { "নতুন আপডেট!" }
                            )
                        )
                        showPostDialog = false
                        statusBanner = "পোস্ট পাবলিশ হয়েছে!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("Post") }
            },
            dismissButton = { TextButton(onClick = { showPostDialog = false }) { Text("Cancel") } }
        )
    }

    if (showStoryDialog) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showStoryDialog = false },
            containerColor = PureWhite,
            title = { Text("Create Story", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text("স্টোরির লেখা লিখুন...") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextId = (stories.maxOfOrNull { it.id } ?: 0) + 1
                        stories.add(0, AppStory(nextId, "Your story", text.ifBlank { "নতুন স্টোরি!" }, "Just now"))
                        showStoryDialog = false
                        statusBanner = "স্টোরি যুক্ত হয়েছে!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("Share") }
            },
            dismissButton = { TextButton(onClick = { showStoryDialog = false }) { Text("Cancel") } }
        )
    }

    if (showLiveDialog) {
        AlertDialog(
            onDismissRequest = { showLiveDialog = false },
            containerColor = PureWhite,
            title = { Text("Go Live • Ip Vai", fontWeight = FontWeight.Bold, color = DangerRed) },
            text = { Text("লাইভ ব্রডকাস্ট টুলবার প্রস্তুত। দর্শক ও ফলোয়ারদের সাথে সরাসরি যুক্ত হতে পারেন।") },
            confirmButton = {
                Button(onClick = { showLiveDialog = false; statusBanner = "লাইভ সেশন সম্পন্ন হয়েছে।" }, colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)) {
                    Text("Done")
                }
            }
        )
    }

    if (viewingStory != null) {
        val st = viewingStory!!
        AlertDialog(
            onDismissRequest = { viewingStory = null },
            containerColor = PureWhite,
            title = { Text("${st.author} • ${st.timeAgo}", fontWeight = FontWeight.Bold) },
            text = { Text(st.text, fontSize = 16.sp) },
            confirmButton = {
                TextButton(onClick = { viewingStory = null }) { Text("Close", color = BrandBlue) }
            }
        )
    }

    if (commentPostId != null) {
        val post = posts.find { it.id == commentPostId }
        if (post != null) {
            var cInput by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { commentPostId = null },
                containerColor = PureWhite,
                title = { Text("Comments (${post.comments.size})", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        post.comments.forEach { Text("• $it", fontSize = 13.sp) }
                        OutlinedTextField(value = cInput, onValueChange = { cInput = it }, placeholder = { Text("Write a comment...") }, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (cInput.isNotBlank()) post.comments.add(cInput.trim())
                            commentPostId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) { Text("Send") }
                },
                dismissButton = { TextButton(onClick = { commentPostId = null }) { Text("Close") } }
            )
        }
    }
}

@Composable
fun ReelEditorToolbarScreen(
    audioName: String,
    effectName: String,
    overlayText: String,
    stickerText: String,
    onAudioChange: (String) -> Unit,
    onEffectChange: (String) -> Unit,
    onOverlayTextChange: (String) -> Unit,
    onStickerChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var activeTool by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = PureWhite,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = InkBlack)
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SoftGray,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTool = "Audio" }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = InkBlack)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Add audio", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkBlack)
                            Text(audioName, fontSize = 11.sp, color = InkMuted)
                        }
                    }
                }
                IconButton(onClick = { activeTool = "Edit" }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = InkBlack)
                }
            }
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth().background(PureWhite).navigationBarsPadding()) {
                HorizontalDivider(color = BorderGray)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Audio", "Edit", "Effects", "Text", "Stickers").forEach { tool ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { activeTool = tool }.padding(horizontal = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tool.take(2), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = InkBlack)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(tool, fontSize = 11.sp, color = InkBlack)
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BrandBlue)
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next", tint = PureWhite)
                        }
                        Text("Next", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, BorderGray, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Reel Preview Canvas • Effect: $effectName", fontSize = 12.sp, color = InkMuted)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (overlayText.isNotBlank()) {
                        Text(overlayText, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = InkBlack, textAlign = TextAlign.Center)
                    } else {
                        Text("নিচের Audio, Edit, Effects, Text, Stickers টুলবার দিয়ে সাজান", fontSize = 14.sp, color = InkMuted, textAlign = TextAlign.Center)
                    }
                    if (stickerText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stickerText, fontSize = 18.sp)
                    }
                }
                Text("Audio: $audioName", fontSize = 12.sp, color = BrandBlue)
            }
        }
    }

    if (activeTool != null) {
        val tool = activeTool!!
        AlertDialog(
            onDismissRequest = { activeTool = null },
            containerColor = PureWhite,
            title = { Text("$tool Tool", fontWeight = FontWeight.Bold) },
            text = {
                when (tool) {
                    "Audio" -> OutlinedTextField(value = audioName, onValueChange = onAudioChange, label = { Text("Audio Track") })
                    "Effects" -> OutlinedTextField(value = effectName, onValueChange = onEffectChange, label = { Text("Effect / Filter") })
                    "Text" -> OutlinedTextField(value = overlayText, onValueChange = onOverlayTextChange, label = { Text("Text on Reel") })
                    "Stickers" -> OutlinedTextField(value = stickerText, onValueChange = onStickerChange, label = { Text("Sticker / Emoji") })
                    else -> Text("Trim, Speed এবং Clip Edit টুল সক্রিয়।")
                }
            },
            confirmButton = {
                TextButton(onClick = { activeTool = null }) { Text("Done", color = BrandBlue) }
            }
        )
    }
}

@Composable
fun ReelSettingsToolbarScreen(
    audioName: String,
    overlayText: String,
    onBack: () -> Unit,
    onSaveDraft: () -> Unit,
    onShareNow: (String, Boolean, String, String, Boolean) -> Unit
) {
    var description by remember { mutableStateOf(overlayText) }
    var addAiLabel by remember { mutableStateOf(false) }
    var boostReel by remember { mutableStateOf(false) }
    var shareToStory by remember { mutableStateOf(true) }
    var closedCaptions by remember { mutableStateOf("On · Require Review") }
    var visibility by remember { mutableStateOf("Public") }
    var scheduleOption by remember { mutableStateOf("Post now") }
    var location by remember { mutableStateOf("Singair, Manikganj") }
    var playlist by remember { mutableStateOf("Ip Vai Vlogs") }
    var topics by remember { mutableStateOf("Village Life, Comedy") }
    var affiliateLink by remember { mutableStateOf("") }
    var collaborators by remember { mutableStateOf("0 of 5 invited") }
    var activeSettingDialog by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = PureWhite,
        topBar = {
            Surface(color = PureWhite, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = InkBlack)
                        }
                        Text(
                            text = "Reel Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = InkBlack,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                    HorizontalDivider(color = BorderGray)
                }
            }
        },
        bottomBar = {
            Surface(color = PureWhite, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Column {
                    HorizontalDivider(color = BorderGray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSaveDraft,
                            modifier = Modifier.height(46.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Draft", color = InkBlack, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onShareNow(description, addAiLabel, visibility, topics, shareToStory) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Text("Share now", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(innerPadding)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(84.dp)
                            .height(116.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, BorderGray, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Reel\nPreview", fontSize = 11.sp, textAlign = TextAlign.Center, color = InkMuted)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("Describe your reel. You can also add hashtags here.", fontSize = 13.sp) },
                            modifier = Modifier.fillMaxWidth().height(92.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AssistChip(
                            onClick = { activeSettingDialog = "Tips" },
                            label = { Text("Tips", fontSize = 12.sp) }
                        )
                    }
                }
                HorizontalDivider(color = BorderGray)
            }

            item { ReelSettingNavigationRow("Share to groups", "Select groups to reach more viewers") { activeSettingDialog = "Share to groups" } }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Add AI label", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkBlack)
                        Text("This label is required for realistic content that's created or edited with AI.", fontSize = 12.sp, color = InkMuted)
                    }
                    Switch(checked = addAiLabel, onCheckedChange = { addAiLabel = it })
                }
                HorizontalDivider(color = BorderGray)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Boost reel", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkBlack, modifier = Modifier.weight(1f))
                    Switch(checked = boostReel, onCheckedChange = { boostReel = it })
                }
                HorizontalDivider(color = BorderGray)
            }

            item { ReelSettingNavigationRow("Add to playlist", playlist) { activeSettingDialog = "Playlist" } }
            item { ReelSettingNavigationRow("Location", location) { activeSettingDialog = "Location" } }
            item { ReelSettingNavigationRow("Translate your voice with Meta AI", "Reach viewers in more languages.") { activeSettingDialog = "Translate Voice" } }
            item { ReelSettingNavigationRow("Tag people", "This also includes Pages.") { activeSettingDialog = "Tag people" } }
            item {
                ReelSettingNavigationRow("Share to your story", if (shareToStory) "Story privacy is set to Public." else "Off") {
                    shareToStory = !shareToStory
                }
            }
            item {
                ReelSettingNavigationRow(
                    "Add affiliate link",
                    if (affiliateLink.isBlank()) "Include a link to an affiliate product in your reel, and you could earn commissions." else affiliateLink
                ) { activeSettingDialog = "Affiliate link" }
            }
            item { ReelSettingNavigationRow("Add a link + more features", "Try Meta One", isLocked = true) { activeSettingDialog = "Add a link" } }
            item { ReelSettingNavigationRow("A/B tests", "Test different captions or thumbnails") { activeSettingDialog = "A/B tests" } }
            item { ReelSettingNavigationRow("Brand partnerships", "Tag a brand partner and manage ad permissions.") { activeSettingDialog = "Brand partnerships" } }
            item { ReelSettingNavigationRow("Monetization", "Your profile can earn.") { activeSettingDialog = "Monetization" } }
            item { ReelSettingNavigationRow("Who can see this?", visibility) { visibility = if (visibility == "Public") "Friends" else "Public" } }
            item { ReelSettingNavigationRow("Scheduling options", scheduleOption) { scheduleOption = if (scheduleOption == "Post now") "Schedule for later" else "Post now" } }
            item { ReelSettingNavigationRow("Closed captions", closedCaptions) { closedCaptions = if (closedCaptions.startsWith("On")) "Off" else "On · Require Review" } }
            item { ReelSettingNavigationRow("Invite collaborator", "Share credit for your reel with up to 5 collaborators ($collaborators).") { activeSettingDialog = "Invite collaborator" } }
            item { ReelSettingNavigationRow("Add topics", topics) { activeSettingDialog = "Add topics" } }
        }
    }

    if (activeSettingDialog != null) {
        val key = activeSettingDialog!!
        AlertDialog(
            onDismissRequest = { activeSettingDialog = null },
            containerColor = PureWhite,
            title = { Text(key, fontWeight = FontWeight.Bold) },
            text = {
                when (key) {
                    "Location" -> OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") })
                    "Playlist" -> OutlinedTextField(value = playlist, onValueChange = { playlist = it }, label = { Text("Playlist Name") })
                    "Affiliate link" -> OutlinedTextField(value = affiliateLink, onValueChange = { affiliateLink = it }, label = { Text("Product URL") })
                    "Add topics" -> OutlinedTextField(value = topics, onValueChange = { topics = it }, label = { Text("Topics") })
                    "Invite collaborator" -> OutlinedTextField(value = collaborators, onValueChange = { collaborators = it }, label = { Text("Collaborators (up to 5)") })
                    else -> Text("$key সেটিংস সক্রিয় রয়েছে। Audio: $audioName")
                }
            },
            confirmButton = {
                TextButton(onClick = { activeSettingDialog = null }) { Text("Save", color = BrandBlue) }
            }
        )
    }
}

@Composable
fun ReelSettingNavigationRow(
    title: String,
    subtitle: String,
    isLocked: Boolean = false,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkBlack)
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(subtitle, fontSize = 12.sp, color = if (subtitle.contains("Meta One")) BrandBlue else InkMuted)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = InkMuted
            )
        }
        HorizontalDivider(color = BorderGray)
    }
}

@Composable
fun HomeToolbarScreen(
    selectedTab: String,
    onTabChange: (String) -> Unit,
    stories: List<AppStory>,
    reels: List<AppReel>,
    posts: List<AppPost>,
    onOpenPostDialog: () -> Unit,
    onOpenStoryDialog: () -> Unit,
    onOpenReelEditor: () -> Unit,
    onViewStory: (AppStory) -> Unit,
    onToggleFollow: (Int) -> Unit,
    onHidePost: (Int) -> Unit,
    onToggleLike: (Int) -> Unit,
    onOpenComment: (Int) -> Unit,
    onSharePost: (Int) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPostDialog() }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(ShaplaGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text("IV", color = PureWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("What's on your mind?", color = InkBlack, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(onClick = onOpenReelEditor) {
                    Icon(Icons.Default.Star, contentDescription = "Photo/Reel", tint = OnlineGreen)
                }
            }
            HorizontalDivider(color = BorderGray)
        }

        item {
            Column {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Stories", "Reels").forEach { tab ->
                        Column(
                            modifier = Modifier.weight(1f).clickable { onTabChange(tab) }.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(tab, color = if (selectedTab == tab) BrandBlue else InkMuted, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(if (selectedTab == tab) BrandBlue else Color.Transparent))
                        }
                    }
                }

                if (selectedTab == "Stories") {
                    LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Column(
                                modifier = Modifier
                                    .width(108.dp)
                                    .height(170.dp)
                                    .border(1.dp, BorderGray, RoundedCornerShape(14.dp))
                                    .clickable { onOpenStoryDialog() },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().height(106.dp).background(SoftGray), contentAlignment = Alignment.Center) {
                                    Text("IV", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = InkBlack)
                                }
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = PureWhite)
                                        }
                                        Text("Create story", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkBlack)
                                    }
                                }
                            }
                        }
                        items(stories, key = { it.id }) { st ->
                            Column(
                                modifier = Modifier
                                    .width(108.dp)
                                    .height(170.dp)
                                    .border(1.dp, BorderGray, RoundedCornerShape(14.dp))
                                    .clickable { onViewStory(st) }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier.size(30.dp).clip(CircleShape).border(2.dp, BrandBlue, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Text(st.author.take(1), fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                                Text(st.author, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                } else {
                    LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(reels, key = { it.id }) { r ->
                            Column(
                                modifier = Modifier
                                    .width(130.dp)
                                    .height(170.dp)
                                    .border(1.dp, BorderGray, RoundedCornerShape(14.dp))
                                    .clickable { onOpenReelEditor() }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("▶ ${r.views}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                                Text(r.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 3)
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 6.dp, color = SoftGray)
            }
        }

        items(posts, key = { it.id }) { post ->
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(42.dp)) {
                        Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(post.avatarColor), contentAlignment = Alignment.Center) {
                            Text(post.initials, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        if (post.isOnline) {
                            Box(modifier = Modifier.size(12.dp).align(Alignment.BottomEnd).clip(CircleShape).background(OnlineGreen).border(2.dp, PureWhite, CircleShape))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(post.author, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkBlack)
                            Text(" · ", color = InkMuted)
                            Text(
                                text = if (post.isFollowing) "Following" else "Follow",
                                color = BrandBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.clickable { onToggleFollow(post.id) }
                            )
                        }
                        Text(
                            text = if (post.isAiLabeled) "AI content · ${post.timeAgo} · 🌐" else "${post.timeAgo} · 🌐",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    }
                    IconButton(onClick = { onHidePost(post.id) }) { Icon(Icons.Default.Close, contentDescription = "Hide", tint = InkMuted) }
                }

                Text(post.caption, fontSize = 15.sp, color = InkBlack, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))

                if (post.mediaSummary != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .background(SoftGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(post.mediaSummary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkBlack, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("👍❤️ ${post.likesCount}", fontSize = 13.sp, color = InkMuted)
                    Text("${post.comments.size} comments · ${post.sharesCount} shares", fontSize = 13.sp, color = InkMuted)
                }

                HorizontalDivider(color = BorderGray)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    TextButton(onClick = { onToggleLike(post.id) }) {
                        Icon(Icons.Default.ThumbUp, contentDescription = "Like", tint = if (post.isLiked) BrandBlue else InkMuted, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Like", color = if (post.isLiked) BrandBlue else InkMuted)
                    }
                    TextButton(onClick = { onOpenComment(post.id) }) { Text("Comment", color = InkMuted) }
                    TextButton(onClick = { onSharePost(post.id) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = InkMuted, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", color = InkMuted)
                    }
                }
            }
            HorizontalDivider(thickness = 6.dp, color = SoftGray)
        }
    }
}

@Composable
fun ReelsListScreen(reels: List<AppReel>, onCreateReel: () -> Unit, onLikeReel: () -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(PureWhite).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Button(
                onClick = onCreateReel,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Reel (Editor & Settings)", fontWeight = FontWeight.Bold)
            }
        }
        items(reels, key = { it.id }) { r ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderGray, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(r.creator, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("▶ ${r.views} · ${r.visibility}", fontSize = 12.sp, color = InkMuted)
                }
                Text(r.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Audio: ${r.audioName} • Topics: ${r.topics}", fontSize = 12.sp, color = BrandBlue)
                OutlinedButton(onClick = onLikeReel) {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp), tint = DangerRed)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Like Reel")
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(alerts: List<AppAlert>, onMarkAllRead: () -> Unit, onClickAlert: (AppAlert) -> Unit) {
    val newAlerts = alerts.filter { it.section == "New" }
    val earlierAlerts = alerts.filter { it.section == "Earlier" }

    LazyColumn(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("New", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                TextButton(onClick = onMarkAllRead) { Text("Mark all read", color = BrandBlue) }
            }
        }
        items(newAlerts, key = { it.id }) { alert -> AlertRow(alert) { onClickAlert(alert) } }
        item { Text("Earlier", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) }
        items(earlierAlerts, key = { it.id }) { alert -> AlertRow(alert) { onClickAlert(alert) } }
    }
}

@Composable
fun AlertRow(alert: AppAlert, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (alert.isUnread) UnreadBlue else PureWhite)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(50.dp).clip(CircleShape).border(1.dp, BorderGray, CircleShape), contentAlignment = Alignment.Center) {
            Text(
                text = when (alert.type) {
                    "reel" -> "▶"
                    "page" -> "⚑"
                    else -> "👍"
                },
                fontSize = 18.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(alert.actors) }
                    append(" ${alert.action}")
                    if (alert.quote.isNotEmpty()) append(" ${alert.quote}")
                },
                fontSize = 14.sp
            )
            Text(alert.timeAgo, fontSize = 12.sp, color = InkMuted)
        }
        Icon(Icons.Default.MoreVert, contentDescription = null, tint = InkMuted)
    }
}

@Composable
fun MessengerInboxScreen(
    threads: List<AppChatThread>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddStory: () -> Unit,
    onOpenThread: (AppChatThread) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search friends or messages...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = InkMuted) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(66.dp).clickable { onAddStory() }) {
                        Text("Your note", fontSize = 10.sp, color = InkMuted)
                        Box(modifier = Modifier.size(54.dp).clip(CircleShape).border(1.dp, BorderGray, CircleShape), contentAlignment = Alignment.Center) {
                            Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Add story", fontSize = 11.sp, color = InkMuted)
                    }
                }
                items(threads, key = { "ring_${it.id}" }) { f ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(66.dp).clickable { onOpenThread(f) }) {
                        Text(f.noteBubble ?: if (f.isOnline) "Active" else "Note", fontSize = 10.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(modifier = Modifier.size(54.dp)) {
                            Box(
                                modifier = Modifier.size(54.dp).clip(CircleShape).border(2.dp, BrandBlue, CircleShape).padding(3.dp).clip(CircleShape).background(f.avatarColor),
                                contentAlignment = Alignment.Center
                            ) { Text(f.initials, color = PureWhite, fontWeight = FontWeight.Bold) }
                            if (f.isOnline) {
                                Box(modifier = Modifier.size(13.dp).align(Alignment.BottomEnd).clip(CircleShape).background(OnlineGreen).border(2.dp, PureWhite, CircleShape))
                            }
                        }
                        Text(f.name, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            HorizontalDivider(color = BorderGray)
        }
        items(threads, key = { it.id }) { thread ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpenThread(thread) }.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(52.dp)) {
                    Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(thread.avatarColor), contentAlignment = Alignment.Center) {
                        Text(thread.initials, color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    if (thread.isOnline) {
                        Box(modifier = Modifier.size(13.dp).align(Alignment.BottomEnd).clip(CircleShape).background(OnlineGreen).border(2.dp, PureWhite, CircleShape))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(thread.name, fontWeight = if (thread.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
                    Text(thread.lastPreview, fontSize = 13.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(thread.timeOrDay, fontSize = 12.sp, color = if (thread.unreadCount > 0) BrandBlue else InkMuted)
                    if (thread.unreadCount > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(BrandBlue))
                    }
                }
            }
            HorizontalDivider(color = BorderGray)
        }
    }
}

@Composable
fun ChatRoomScreen(
    thread: AppChatThread,
    onBack: () -> Unit,
    onStartCall: (String) -> Unit,
    onSendMessage: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var showPlusMenu by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) onSendMessage("📷 গ্যালারি ফটো/ভিডিও: ${uri.lastPathSegment ?: "media"}")
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) onSendMessage("📎 ফাইল: ${uri.lastPathSegment ?: "document"}")
    }

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) listState.scrollToItem(thread.messages.size - 1)
    }

    Scaffold(
        containerColor = PureWhite,
        topBar = {
            Surface(color = PureWhite, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = BrandBlue)
                        }
                        Box(modifier = Modifier.size(38.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(thread.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(thread.initials, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            if (thread.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(OnlineGreen)
                                        .border(2.dp, PureWhite, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = thread.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = InkBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (thread.isOnline) "Active now" else "Active ${thread.timeOrDay}",
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                        }
                        IconButton(onClick = { onStartCall("Audio Call") }) {
                            Icon(Icons.Default.Call, contentDescription = "Audio Call", tint = BrandBlue)
                        }
                        IconButton(onClick = { onStartCall("Video Call") }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Video Call", tint = BrandBlue)
                        }
                        IconButton(onClick = { showInfoDialog = true }) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(BrandBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("i", color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                        }
                    }
                    HorizontalDivider(color = BorderGray)
                }
            }
        },
        bottomBar = {
            Surface(color = PureWhite, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Column {
                    if (showEmojiBar) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftGray)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            listOf("😊", "😂", "❤️", "👍", "🤲", "🔥", "😢").forEach { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 22.sp,
                                    modifier = Modifier.clickable { input += emoji }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = BorderGray)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showPlusMenu = true }, modifier = Modifier.size(34.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(BrandBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "More", tint = PureWhite, modifier = Modifier.size(18.dp))
                            }
                        }

                        IconButton(
                            onClick = { onSendMessage("📸 ক্যামেরা থেকে ছবি তোলা হয়েছে") },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = "Camera", tint = BrandBlue, modifier = Modifier.size(22.dp))
                        }

                        IconButton(
                            onClick = { galleryPicker.launch("image/*") },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Gallery", tint = BrandBlue, modifier = Modifier.size(22.dp))
                        }

                        IconButton(
                            onClick = {
                                if (!isRecordingVoice) {
                                    isRecordingVoice = true
                                } else {
                                    isRecordingVoice = false
                                    onSendMessage("🎤 ভয়েস মেসেজ (0:08)")
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "Voice Mic",
                                tint = if (isRecordingVoice) DangerRed else BrandBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(SoftGray)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (input.isEmpty()) {
                                    Text(
                                        text = if (isRecordingVoice) "Recording voice..." else "Message",
                                        color = if (isRecordingVoice) DangerRed else InkMuted,
                                        fontSize = 14.sp
                                    )
                                }
                                BasicTextField(
                                    value = input,
                                    onValueChange = { input = it },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = "😊",
                                fontSize = 18.sp,
                                modifier = Modifier.clickable { showEmojiBar = !showEmojiBar }
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = {
                                val clean = input.trim()
                                if (clean.isNotEmpty()) {
                                    onSendMessage(clean)
                                    input = ""
                                    showEmojiBar = false
                                } else {
                                    onSendMessage("👍")
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (input.isNotBlank()) Icons.Default.Send else Icons.Default.ThumbUp,
                                contentDescription = if (input.isNotBlank()) "Send" else "Like",
                                tint = BrandBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(thread.messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.isFromMe) BrandBlue else SoftGray,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (msg.isFromMe) PureWhite else InkBlack,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                    if (msg.isFromMe) {
                        Text(
                            text = "Delivered ${msg.time}",
                            fontSize = 10.sp,
                            color = InkMuted,
                            modifier = Modifier.padding(top = 2.dp, end = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showPlusMenu) {
        AlertDialog(
            onDismissRequest = { showPlusMenu = false },
            containerColor = PureWhite,
            title = { Text("আরও টুলস", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showPlusMenu = false; filePicker.launch("*/*") }) { Text("ফাইল ও ডকুমেন্ট পাঠান") }
                    TextButton(onClick = { showPlusMenu = false; onSendMessage("📍 লোকেশন শেয়ার করা হয়েছে") }) { Text("লোকেশন পাঠান") }
                    TextButton(onClick = { showPlusMenu = false; onSendMessage("🎬 একটি রিল ভিডিও শেয়ার করা হয়েছে") }) { Text("রিল ভিডিও শেয়ার করুন") }
                }
            },
            confirmButton = { TextButton(onClick = { showPlusMenu = false }) { Text("বন্ধ") } }
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = PureWhite,
            title = { Text(thread.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("স্ট্যাটাস: ${if (thread.isOnline) "Active now" else thread.timeOrDay}", color = InkMuted)
                    Text("• অডিও ও ভিডিও কল সক্রিয়")
                    Text("• মিডিয়া, ফাইল ও লিংক দেখুন")
                    Text("• নোটিফিকেশন ও প্রাইভেসি সেটিংস")
                }
            },
            confirmButton = { TextButton(onClick = { showInfoDialog = false }) { Text("ঠিক আছে", color = BrandBlue) } }
        )
    }
}

@Composable
fun CreatorProfileToolbarScreen(
    context: Context,
    posts: MutableList<AppPost>,
    onOpenPostDialog: () -> Unit,
    onOpenStoryDialog: () -> Unit,
    onOpenReelEditor: () -> Unit,
    onOpenLive: () -> Unit,
    onOpenChannel: () -> Unit,
    onShowStatus: (String) -> Unit,
    onLogout: () -> Unit
) {
    val prefs = remember { context.getSharedPreferences("shapla_creator_profile", Context.MODE_PRIVATE) }
    var name by remember { mutableStateOf(prefs.getString("name", "Ip Vai") ?: "Ip Vai") }
    var role by remember { mutableStateOf(prefs.getString("role", "Digital creator") ?: "Digital creator") }
    var note by remember { mutableStateOf(prefs.getString("note", "latest obsession...") ?: "latest obsession...") }
    var livesIn by remember { mutableStateOf(prefs.getString("lives_in", "Manikganj, Dhaka, Bangladesh") ?: "Manikganj, Dhaka, Bangladesh") }
    var fromPlace by remember { mutableStateOf(prefs.getString("from_place", "Singair, Dhaka, Bangladesh") ?: "Singair, Dhaka, Bangladesh") }
    var enjoys by remember { mutableStateOf(prefs.getString("enjoys", "ঘরি") ?: "ঘরি") }

    var selectedTab by remember { mutableStateOf("All") }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDashboardDialog by remember { mutableStateOf(false) }
    var showManageDialog by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = RoundedCornerShape(12.dp), color = PureWhite, modifier = Modifier.border(1.dp, BorderGray, RoundedCornerShape(12.dp))) {
                    Text(note, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.size(104.dp)) {
                    Box(
                        modifier = Modifier.size(104.dp).clip(CircleShape).border(3.dp, BrandBlue, CircleShape).background(ShaplaGreen),
                        contentAlignment = Alignment.Center
                    ) { Text(name.take(2).uppercase(), color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp) }
                    Surface(shape = RoundedCornerShape(6.dp), color = DangerRed, modifier = Modifier.align(Alignment.BottomCenter)) {
                        Text("LIVE", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = InkMuted, modifier = Modifier.size(18.dp))
                }
                Text(role, fontSize = 14.sp, color = InkMuted)
                Text("14K followers · 0 following · ${posts.size} posts", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showDashboardDialog = true },
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) { Text("Creator Dashboard", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = onOpenStoryDialog,
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("+ Add to story", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkBlack) }
                }
            }
            HorizontalDivider(color = BorderGray)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("All", "Photos", "Reels", "More").forEach { tab ->
                    Text(
                        text = tab,
                        color = if (selectedTab == tab) BrandBlue else InkMuted,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.SemiBold,
                        modifier = Modifier.clickable { selectedTab = tab }
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("Edit info", color = BrandBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { showEditDialog = true })
            }
            HorizontalDivider(color = BorderGray)
        }

        item {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("At a glance", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("📍 Lives in $livesIn", fontSize = 14.sp)
                Text("🏠 From $fromPlace", fontSize = 14.sp)
                Text("💬 Speaks Bengali language, English language, and 2 more", fontSize = 14.sp)
                Text("♥ Enjoys $enjoys", fontSize = 14.sp)
            }
            HorizontalDivider(thickness = 6.dp, color = SoftGray)
        }

        item {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("All posts", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Filters", color = BrandBlue, fontSize = 14.sp, modifier = Modifier.clickable { onShowStatus("Filter: All posts") })
                }
                OutlinedButton(onClick = onOpenPostDialog, modifier = Modifier.fillMaxWidth()) {
                    Text("What's on your mind?", color = InkBlack)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenReelEditor, modifier = Modifier.weight(1f)) { Text("▶ Reel", color = InkBlack, fontSize = 12.sp) }
                    OutlinedButton(onClick = onOpenChannel, modifier = Modifier.weight(1f)) { Text("💬 Channel", color = InkBlack, fontSize = 12.sp) }
                    OutlinedButton(onClick = onOpenLive, modifier = Modifier.weight(1f)) { Text("📹 Live", color = InkBlack, fontSize = 12.sp) }
                }
                OutlinedButton(onClick = { showManageDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Manage posts", color = InkBlack, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                    Text("Log Out", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = PureWhite,
            title = { Text("প্রোফাইল ও ঠিকানা এডিট করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("নাম") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("ক্যাটাগরি") }, singleLine = true)
                    OutlinedTextField(value = livesIn, onValueChange = { livesIn = it }, label = { Text("Lives in") }, singleLine = true)
                    OutlinedTextField(value = fromPlace, onValueChange = { fromPlace = it }, label = { Text("From") }, singleLine = true)
                    OutlinedTextField(value = enjoys, onValueChange = { enjoys = it }, label = { Text("Enjoys") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        prefs.edit()
                            .putString("name", name)
                            .putString("role", role)
                            .putString("lives_in", livesIn)
                            .putString("from_place", fromPlace)
                            .putString("enjoys", enjoys)
                            .apply()
                        showEditDialog = false
                    }
                ) { Text("Save", color = BrandBlue) }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } }
        )
    }

    if (showDashboardDialog) {
        AlertDialog(
            onDismissRequest = { showDashboardDialog = false },
            containerColor = PureWhite,
            title = { Text("Creator Dashboard", fontWeight = FontWeight.Bold, color = BrandBlue) },
            text = { Text("Followers: 14K • Posts: ${posts.size} • Monetization: Eligible") },
            confirmButton = { TextButton(onClick = { showDashboardDialog = false }) { Text("Close", color = BrandBlue) } }
        )
    }

    if (showManageDialog) {
        AlertDialog(
            onDismissRequest = { showManageDialog = false },
            containerColor = PureWhite,
            title = { Text("Manage posts (${posts.size})", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    posts.forEach { p ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(p.caption, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), fontSize = 13.sp)
                            IconButton(onClick = { posts.removeAll { it.id == p.id } }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showManageDialog = false }) { Text("Done", color = BrandBlue) } }
        )
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpStep by remember { mutableStateOf(false) }
    var helper by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = PureWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("শাপলা", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlue)
            Spacer(modifier = Modifier.height(6.dp))
            Text(if (otpStep) "OTP লিখুন (ডেমো: 123456)" else "কাজ, সেবা, সব একসাথে।", fontSize = 15.sp, color = InkMuted)
            Spacer(modifier = Modifier.height(28.dp))

            if (!otpStep) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10); helper = "" },
                    label = { Text("মোবাইল নম্বর") },
                    prefix = { Text("+880 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (phone.length == 10 && phone.startsWith("1")) {
                            otpStep = true
                            helper = "ডেমো ওটিপি: 123456"
                        } else {
                            helper = "সঠিক ১০ সংখ্যার নম্বর দিন।"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("OTP-এর জন্য এগিয়ে যান") }
            } else {
                OutlinedTextField(
                    value = otp,
                    onValueChange = { otp = it.filter { ch -> ch.isDigit() }.take(6); helper = "" },
                    label = { Text("৬ সংখ্যার OTP") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (otp == "123456" || otp.length == 6) onLoginSuccess()
                        else helper = "সঠিক OTP দিন (123456)"
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("যাচাই করুন") }
            }
            if (helper.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(helper, fontSize = 13.sp, color = BrandBlue)
            }
        }
    }
}
