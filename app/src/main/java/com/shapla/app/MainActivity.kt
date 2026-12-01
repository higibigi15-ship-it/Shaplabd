package com.shapla.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
private val ScreenBg = Color(0xFFF0F2F5)
private val CardWhite = Color(0xFFFFFFFF)
private val UnreadTint = Color(0xFFE7F3FF)
private val TextDark = Color(0xFF050505)
private val TextMuted = Color(0xFF65676B)
private val DangerRed = Color(0xFFE41E3F)

data class FeedPost(
    val id: Int,
    val author: String,
    val initials: String,
    val avatarColor: Color,
    val timeAgo: String,
    val isFollowing: Boolean = false,
    val isOnline: Boolean = true,
    val caption: String,
    val mediaBannerTitle: String? = null,
    val mediaBannerBg: Color = Color(0xFF2E5A44),
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val comments: MutableList<String> = mutableListOf(),
    val sharesCount: Int = 0
)

data class ReelCardItem(
    val id: Int,
    val title: String,
    val creator: String,
    val views: String,
    val bgColor: Color
)

data class StoryCardItem(
    val id: Int,
    val name: String,
    val caption: String,
    val timeAgo: String,
    val bgColor: Color
)

data class NotificationEntry(
    val id: Int,
    val section: String, // "New" or "Earlier"
    val actorNames: String,
    val actionText: String,
    val quotedText: String,
    val timeAgo: String,
    val badgeType: String, // "like", "reel", "page"
    val avatarColor: Color,
    val initials: String,
    val isUnread: Boolean = true
)

data class ChatMessage(
    val id: Int,
    val text: String,
    val isFromMe: Boolean,
    val timeLabel: String
)

data class MessengerThread(
    val id: Int,
    val name: String,
    val initials: String,
    val noteBubble: String?,
    val lastPreview: String,
    val dateOrTime: String,
    val isOnline: Boolean,
    val unreadCount: Int,
    val avatarColor: Color,
    val messages: MutableList<ChatMessage>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ShaplaSocialAndMessengerApp()
            }
        }
    }
}

@Composable
fun ShaplaSocialAndMessengerApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    // Main screens: "home", "reels", "notifications", "menu", "messenger"
    var activeScreen by remember { mutableStateOf("home") }
    var homeSubTab by remember { mutableStateOf("Stories") } // "Stories" or "Reels"
    var messengerSubTab by remember { mutableStateOf("Chats") } // "Chats", "People", "Notifications", "Menu"
    var activeChatThreadId by remember { mutableStateOf<Int?>(null) }
    var searchText by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }

    // Dialog states
    var showPostComposer by remember { mutableStateOf(false) }
    var showStoryComposer by remember { mutableStateOf(false) }
    var viewingStory by remember { mutableStateOf<StoryCardItem?>(null) }
    var activeCommentPostId by remember { mutableStateOf<Int?>(null) }
    var activeCallThread by remember { mutableStateOf<MessengerThread?>(null) }
    var activeCallMode by remember { mutableStateOf("Audio Call") }
    var snackbarText by remember { mutableStateOf("") }

    val stories = remember {
        mutableStateListOf(
            StoryCardItem(1, "Your story", "নতুন ভিডিও ও গ্রামের গল্প শেয়ার করুন", "1h", Color(0xFF1F4E3D)),
            StoryCardItem(2, "দীপু আহমেদ", "আজকের শুটিং ও নতুন স্ক্রিপ্ট রেডি", "2h", Color(0xFF0F766E)),
            StoryCardItem(3, "রফিকুল ইসলাম", "সিংগাইর ও ধল্লা ব্রিজের সকাল", "4h", Color(0xFF1D4ED8))
        )
    }

    val reelsList = remember {
        mutableStateListOf(
            ReelCardItem(1, "একমাত্র গ্রামে থাকলেই বিশুদ্ধ বাতাস পাওয়া যায়", "Ip Vai", "12.4K", Color(0xFF7C2D12)),
            ReelCardItem(2, "বাংলাদেশে নতুন প্রজেক্টের কাজ চলছে", "Shapla Media", "8.9K", Color(0xFF1E3A8A)),
            ReelCardItem(3, "মাটির দেহ একদিন মাটিতেই মিশে যাবে", "Israfil Saoun", "21K", Color(0xFF065F46))
        )
    }

    val feedPosts = remember {
        mutableStateListOf(
            FeedPost(
                id = 1,
                author = "Rahul's Creation",
                initials = "RC",
                avatarColor = Color(0xFFCA8A04),
                timeAgo = "10h",
                isFollowing = false,
                isOnline = true,
                caption = "শুভ সকাল",
                mediaBannerTitle = "সবুজ ফসলের মাঠ ও গ্রামীণ সকালের দৃশ্য",
                mediaBannerBg = Color(0xFF3F6212),
                likesCount = 28,
                comments = mutableStateListOf("শুভ সকাল ভাই!", "খুব সুন্দর ছবি।"),
                sharesCount = 4
            ),
            FeedPost(
                id = 2,
                author = "Ali vai 02 is in Dhaka.",
                initials = "AV",
                avatarColor = Color(0xFF475569),
                timeAgo = "1d",
                isFollowing = false,
                isOnline = false,
                caption = "ঢাকায় নতুন কাজের আপডেট ও বন্ধুদের সাথে আড্ডা।",
                mediaBannerTitle = "Dhaka City Update • Public Post",
                mediaBannerBg = Color(0xFF1E293B),
                likesCount = 45,
                comments = mutableStateListOf("শুভকামনা রইল।"),
                sharesCount = 7
            )
        )
    }

    val notifications = remember {
        mutableStateListOf(
            NotificationEntry(
                id = 1,
                section = "New",
                actorNames = "israfel and Anik Maity",
                actionText = "like your reel:",
                quotedText = "\"একমাত্র গ্রামে থাকলেই বিশুদ্ধ বাতাস...\"",
                timeAgo = "2h",
                badgeType = "like",
                avatarColor = Color(0xFF334155),
                initials = "IA",
                isUnread = true
            ),
            NotificationEntry(
                id = 2,
                section = "New",
                actorNames = "Tarek Ahmed, Mayabit Ami and 7 other people",
                actionText = "like your reel:",
                quotedText = "\"বাচ্চাদের স্কুলে নিয়ে যাবেন এবং সাথে...\"",
                timeAgo = "17m",
                badgeType = "like",
                avatarColor = Color(0xFF7E22CE),
                initials = "TA",
                isUnread = true
            ),
            NotificationEntry(
                id = 3,
                section = "New",
                actorNames = "israfel, সালমান সরদার and Hasan Hasan",
                actionText = "like your reel:",
                quotedText = "\"মাটির দেহ একদিন মাটিতেই মিশে যাবে...\"",
                timeAgo = "2h",
                badgeType = "like",
                avatarColor = Color(0xFF0F766E),
                initials = "সস",
                isUnread = true
            ),
            NotificationEntry(
                id = 4,
                section = "New",
                actorNames = "Shahin Ahmed Hadi, israfel and Sohag Bepary",
                actionText = "like your reel:",
                quotedText = "\"শুধু বয়স হলেই তো আর বুদ্ধি বাড়ে না\".",
                timeAgo = "44m",
                badgeType = "like",
                avatarColor = Color(0xFFB91C1C),
                initials = "SH",
                isUnread = true
            ),
            NotificationEntry(
                id = 5,
                section = "New",
                actorNames = "Your reel is ready to view.",
                actionText = "Share with your followers.",
                quotedText = "",
                timeAgo = "1h",
                badgeType = "reel",
                avatarColor = ShaplaGreen,
                initials = "IV",
                isUnread = true
            ),
            NotificationEntry(
                id = 6,
                section = "New",
                actorNames = "Israfil Hossain Saoun",
                actionText = "published your scheduled posts for Ip Vai.",
                quotedText = "",
                timeAgo = "1h",
                badgeType = "page",
                avatarColor = Color(0xFFEA580C),
                initials = "IH",
                isUnread = true
            ),
            NotificationEntry(
                id = 7,
                section = "Earlier",
                actorNames = "Your reel is ready to view.",
                actionText = "Reach new viewers on public feed.",
                quotedText = "",
                timeAgo = "1d",
                badgeType = "reel",
                avatarColor = BrandBlue,
                initials = "IV",
                isUnread = false
            )
        )
    }

    val messengerThreads = remember {
        mutableStateListOf(
            MessengerThread(
                id = 1,
                name = "দক্ষিণ ধল্লা যুব সংঘ",
                initials = "দধ",
                noteBubble = null,
                lastPreview = "6 new messages",
                dateOrTime = "4:08 PM",
                isOnline = true,
                unreadCount = 6,
                avatarColor = Color(0xFF087F4F),
                messages = mutableStateListOf(
                    ChatMessage(1, "আসসালামু আলাইকুম, সবার কী খবর?", false, "4:05 PM"),
                    ChatMessage(2, "আগামী শুক্রবার মিটিং আছে।", false, "4:08 PM")
                )
            ),
            MessengerThread(
                id = 2,
                name = "Meghla Sordar",
                initials = "MS",
                noteBubble = "latest obsession...",
                lastPreview = "Reacted ❤️ to your message",
                dateOrTime = "9:40 AM",
                isOnline = true,
                unreadCount = 1,
                avatarColor = Color(0xFF0284C7),
                messages = mutableStateListOf(
                    ChatMessage(1, "আপনার নতুন রিলসটা খুব ভালো লেগেছে!", false, "9:40 AM")
                )
            ),
            MessengerThread(
                id = 3,
                name = "Aroj Sordar",
                initials = "AS",
                noteBubble = "Popular Hospital...",
                lastPreview = "You: কি করোস",
                dateOrTime = "9:13 AM",
                isOnline = false,
                unreadCount = 0,
                avatarColor = Color(0xFF15803D),
                messages = mutableStateListOf(
                    ChatMessage(1, "কি করোস", true, "9:13 AM")
                )
            ),
            MessengerThread(
                id = 4,
                name = "Salim Ahamed",
                initials = "SA",
                noteBubble = "😊😊",
                lastPreview = "তাই সোনা কিনবো না তোর হালা...",
                dateOrTime = "Mon",
                isOnline = false,
                unreadCount = 0,
                avatarColor = Color(0xFFB91C1C),
                messages = mutableStateListOf(
                    ChatMessage(1, "তাই সোনা কিনবো না তোর হালা...", false, "Mon")
                )
            ),
            MessengerThread(
                id = 5,
                name = "HA Hridoy Ahmed",
                initials = "HA",
                noteBubble = null,
                lastPreview = "You: বন্ধু তুমি এটা খাও রেগুলার উপকার...",
                dateOrTime = "Mon",
                isOnline = true,
                unreadCount = 0,
                avatarColor = Color(0xFF6D28D9),
                messages = mutableStateListOf(
                    ChatMessage(1, "বন্ধু তুমি এটা খাও রেগুলার উপকার পাবে", true, "Mon")
                )
            ),
            MessengerThread(
                id = 6,
                name = "Hasna Aktar",
                initials = "HK",
                noteBubble = null,
                lastPreview = "Hasna sent a post.",
                dateOrTime = "Sun",
                isOnline = false,
                unreadCount = 0,
                avatarColor = Color(0xFF0F766E),
                messages = mutableStateListOf(
                    ChatMessage(1, "একটি পোস্ট শেয়ার করেছেন।", false, "Sun")
                )
            ),
            MessengerThread(
                id = 7,
                name = "সালমান সরদার",
                initials = "সস",
                noteBubble = null,
                lastPreview = "The audio call ended",
                dateOrTime = "Sat",
                isOnline = false,
                unreadCount = 0,
                avatarColor = Color(0xFF334155),
                messages = mutableStateListOf(
                    ChatMessage(1, "অডিও কল শেষ হয়েছে", false, "Sat")
                )
            )
        )
    }

    if (!isLoggedIn) {
        ShaplaLoginScreen(onLoginSuccess = { isLoggedIn = true })
        return
    }

    // 1. Inside a specific Messenger Friend Chat Room
    val activeThread = messengerThreads.find { it.id == activeChatThreadId }
    if (activeThread != null) {
        MessengerChatRoomScreen(
            thread = activeThread,
            onBack = { activeChatThreadId = null },
            onStartCall = { mode ->
                activeCallThread = activeThread
                activeCallMode = mode
            },
            onSendMessage = { msgText ->
                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                val nextId = (activeThread.messages.maxOfOrNull { it.id } ?: 0) + 1
                activeThread.messages.add(ChatMessage(nextId, msgText, true, timeNow))
                val idx = messengerThreads.indexOfFirst { it.id == activeThread.id }
                if (idx >= 0) {
                    messengerThreads[idx] = messengerThreads[idx].copy(
                        lastPreview = "You: $msgText",
                        dateOrTime = timeNow,
                        unreadCount = 0
                    )
                }
            }
        )
        return
    }

    // 2. Full Messenger Screen (Screenshot 5 layout)
    if (activeScreen == "messenger") {
        Scaffold(
            topBar = {
                Surface(color = CardWhite, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { activeScreen = "home" }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to Feed", tint = TextDark)
                        }
                        Text(
                            text = "messenger",
                            color = BrandBlue,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showPostComposer = true }) {
                            Icon(Icons.Default.Add, contentDescription = "New", tint = TextDark)
                        }
                        // Return to Facebook-style Home Feed button with badge
                        Box {
                            IconButton(onClick = { activeScreen = "home" }) {
                                Icon(Icons.Default.Home, contentDescription = "Feed", tint = TextDark)
                            }
                            Surface(
                                shape = CircleShape,
                                color = DangerRed,
                                modifier = Modifier.align(Alignment.TopEnd).size(16.dp)
                            ) {
                                Text(
                                    text = "${notifications.count { it.isUnread }}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = CardWhite) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Email, contentDescription = "Chats") },
                        label = { Text("Chats") },
                        selected = messengerSubTab == "Chats",
                        onClick = { messengerSubTab = "Chats" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "People") },
                        label = { Text("People") },
                        selected = messengerSubTab == "People",
                        onClick = { messengerSubTab = "People" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Notifications") },
                        label = { Text("Notifications") },
                        selected = false,
                        onClick = { activeScreen = "notifications" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Menu, contentDescription = "Menu") },
                        label = { Text("Menu") },
                        selected = false,
                        onClick = { activeScreen = "menu" }
                    )
                }
            }
        ) { innerPadding ->
            MessengerFullInboxScreen(
                modifier = Modifier.padding(innerPadding),
                threads = messengerThreads,
                searchQuery = searchText,
                onSearchChange = { searchText = it },
                onAddStory = { showStoryComposer = true },
                onOpenThread = { thread ->
                    val idx = messengerThreads.indexOfFirst { it.id == thread.id }
                    if (idx >= 0) {
                        messengerThreads[idx] = messengerThreads[idx].copy(unreadCount = 0)
                    }
                    activeChatThreadId = thread.id
                }
            )
        }
    } else {
        // 3. Main Social App Shell (Home Feed, Reels, Notifications, Menu)
        Scaffold(
            topBar = {
                Surface(color = CardWhite, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (activeScreen == "home") {
                                IconButton(onClick = { activeScreen = "menu" }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = TextDark)
                                }
                                Text(
                                    text = "shapla",
                                    color = BrandBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 25.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { showPostComposer = true }) {
                                    Icon(Icons.Default.Add, contentDescription = "Create Post", tint = TextDark)
                                }
                                IconButton(onClick = { showSearchBar = !showSearchBar }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TextDark)
                                }
                                Box {
                                    IconButton(onClick = { activeScreen = "messenger" }) {
                                        Icon(Icons.Default.Email, contentDescription = "Messenger", tint = TextDark)
                                    }
                                    val unreadChats = messengerThreads.sumOf { it.unreadCount }
                                    if (unreadChats > 0) {
                                        Surface(
                                            shape = CircleShape,
                                            color = DangerRed,
                                            modifier = Modifier.align(Alignment.TopEnd).size(16.dp)
                                        ) {
                                            Text("$unreadChats", color = Color.White, fontSize = 10.sp, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            } else {
                                IconButton(onClick = { activeScreen = "home" }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = TextDark)
                                }
                                Text(
                                    text = when (activeScreen) {
                                        "notifications" -> "Notifications"
                                        "reels" -> "Reels"
                                        else -> "Menu & Profile"
                                    },
                                    color = TextDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { showSearchBar = !showSearchBar }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TextDark)
                                }
                            }
                        }

                        if (showSearchBar) {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                placeholder = { Text("Search posts, reels, people...") },
                                singleLine = true,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = CardWhite) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp) },
                        selected = activeScreen == "home",
                        onClick = { activeScreen = "home" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Reels") },
                        label = { Text("Reels", fontSize = 11.sp) },
                        selected = activeScreen == "reels",
                        onClick = { activeScreen = "reels" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Email, contentDescription = "Chats") },
                        label = { Text("Chats", fontSize = 11.sp) },
                        selected = false,
                        onClick = { activeScreen = "messenger" }
                    )
                    NavigationBarItem(
                        icon = {
                            BadgedBox(
                                badge = {
                                    val unread = notifications.count { it.isUnread }
                                    if (unread > 0) Badge { Text("$unread") }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                            }
                        },
                        label = { Text("Alerts", fontSize = 11.sp) },
                        selected = activeScreen == "notifications",
                        onClick = { activeScreen = "notifications" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                        label = { Text("Profile", fontSize = 11.sp) },
                        selected = activeScreen == "menu",
                        onClick = { activeScreen = "menu" }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ScreenBg)
                    .padding(innerPadding)
            ) {
                if (snackbarText.isNotEmpty()) {
                    Surface(color = UnreadTint, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(snackbarText, color = BrandBlue, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { snackbarText = "" }) { Text("OK", color = BrandBlue) }
                        }
                    }
                }

                when (activeScreen) {
                    "home" -> {
                        FacebookStyleHomeScreen(
                            subTab = homeSubTab,
                            onSubTabChange = { homeSubTab = it },
                            stories = stories,
                            reels = reelsList,
                            posts = feedPosts,
                            searchText = searchText,
                            onOpenCreatePost = { showPostComposer = true },
                            onOpenCreateStory = { showStoryComposer = true },
                            onViewStory = { viewingStory = it },
                            onToggleFollow = { postId ->
                                val idx = feedPosts.indexOfFirst { it.id == postId }
                                if (idx >= 0) {
                                    val cur = feedPosts[idx]
                                    feedPosts[idx] = cur.copy(isFollowing = !cur.isFollowing)
                                }
                            },
                            onHidePost = { postId ->
                                feedPosts.removeAll { it.id == postId }
                                snackbarText = "Post hidden from feed."
                            },
                            onToggleLike = { postId ->
                                val idx = feedPosts.indexOfFirst { it.id == postId }
                                if (idx >= 0) {
                                    val cur = feedPosts[idx]
                                    val nextLiked = !cur.isLiked
                                    feedPosts[idx] = cur.copy(
                                        isLiked = nextLiked,
                                        likesCount = if (nextLiked) cur.likesCount + 1 else (cur.likesCount - 1).coerceAtLeast(0)
                                    )
                                }
                            },
                            onOpenComment = { activeCommentPostId = it },
                            onSharePost = { postId ->
                                val idx = feedPosts.indexOfFirst { it.id == postId }
                                if (idx >= 0) {
                                    val cur = feedPosts[idx]
                                    feedPosts[idx] = cur.copy(sharesCount = cur.sharesCount + 1)
                                    snackbarText = "Shared to friends & public feed!"
                                }
                            }
                        )
                    }

                    "reels" -> {
                        ReelsVerticalFeedScreen(
                            reels = reelsList,
                            onLikeReel = {
                                snackbarText = "Liked reel!"
                            }
                        )
                    }

                    "notifications" -> {
                        FacebookStyleNotificationsScreen(
                            notifications = notifications,
                            onMarkAllRead = {
                                for (i in notifications.indices) {
                                    notifications[i] = notifications[i].copy(isUnread = false)
                                }
                                snackbarText = "All notifications marked as read."
                            },
                            onTapNotification = { notif ->
                                val idx = notifications.indexOfFirst { it.id == notif.id }
                                if (idx >= 0) {
                                    notifications[idx] = notifications[idx].copy(isUnread = false)
                                }
                                activeScreen = "reels"
                            }
                        )
                    }

                    else -> {
                        ProfileAndMenuScreen(
                            onOpenMessenger = { activeScreen = "messenger" },
                            onOpenNotifications = { activeScreen = "notifications" },
                            onLogout = { isLoggedIn = false }
                        )
                    }
                }
            }
        }
    }

    // Create Post Dialog ("What's on your mind?")
    if (showPostComposer) {
        var caption by remember { mutableStateOf("") }
        var audience by remember { mutableStateOf("Public") }
        AlertDialog(
            onDismissRequest = { showPostComposer = false },
            title = { Text("Create Post", fontWeight = FontWeight.Bold, color = TextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(ShaplaGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("IH", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Israfil Hossain Saoun", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = audience == "Public",
                                    onClick = { audience = "Public" },
                                    label = { Text("Public", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = audience == "Friends",
                                    onClick = { audience = "Friends" },
                                    label = { Text("Friends", fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        placeholder = { Text("What's on your mind?") },
                        modifier = Modifier.fillMaxWidth().height(110.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextId = (feedPosts.maxOfOrNull { it.id } ?: 0) + 1
                        feedPosts.add(
                            0,
                            FeedPost(
                                id = nextId,
                                author = "Israfil Hossain Saoun",
                                initials = "IH",
                                avatarColor = ShaplaGreen,
                                timeAgo = "Just now",
                                isFollowing = true,
                                isOnline = true,
                                caption = caption.ifBlank { "নতুন আপডেট শেয়ার করলাম!" },
                                mediaBannerTitle = if (audience == "Public") "Public Post • সবার ফিডে যাবে" else "Friends Timeline Post",
                                mediaBannerBg = BrandBlue
                            )
                        )
                        showPostComposer = false
                        snackbarText = "পোস্ট পাবলিশ হয়েছে ($audience)!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Post")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostComposer = false }) { Text("Cancel") }
            }
        )
    }

    // Create Story Dialog
    if (showStoryComposer) {
        var storyText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showStoryComposer = false },
            title = { Text("Create story", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = storyText,
                    onValueChange = { storyText = it },
                    placeholder = { Text("স্টোরির লেখা লিখুন...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextId = (stories.maxOfOrNull { it.id } ?: 0) + 1
                        stories.add(0, StoryCardItem(nextId, "Your story", storyText.ifBlank { "নতুন স্টোরি!" }, "Just now", BrandBlue))
                        showStoryComposer = false
                        snackbarText = "Story added!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("Share to story") }
            },
            dismissButton = {
                TextButton(onClick = { showStoryComposer = false }) { Text("Cancel") }
            }
        )
    }

    // View Story Dialog
    if (viewingStory != null) {
        val st = viewingStory!!
        AlertDialog(
            onDismissRequest = { viewingStory = null },
            title = { Text("${st.name} • ${st.timeAgo}", fontWeight = FontWeight.Bold) },
            text = {
                Card(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = st.bgColor)
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text(st.caption, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewingStory = null }, colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)) {
                    Text("Close")
                }
            }
        )
    }

    // Comment Dialog
    if (activeCommentPostId != null) {
        val post = feedPosts.find { it.id == activeCommentPostId }
        if (post != null) {
            var commentInput by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { activeCommentPostId = null },
                title = { Text("Comments (${post.comments.size})", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        post.comments.forEach { c ->
                            Surface(color = ScreenBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(c, modifier = Modifier.padding(8.dp), fontSize = 13.sp)
                            }
                        }
                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            placeholder = { Text("Write a comment...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (commentInput.isNotBlank()) {
                                post.comments.add(commentInput.trim())
                            }
                            activeCommentPostId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) { Text("Send") }
                },
                dismissButton = {
                    TextButton(onClick = { activeCommentPostId = null }) { Text("Close") }
                }
            )
        }
    }

    // Audio / Video Call Overlay
    if (activeCallThread != null) {
        val target = activeCallThread!!
        AlertDialog(
            onDismissRequest = { activeCallThread = null },
            title = { Text("$activeCallMode • ${target.name}", fontWeight = FontWeight.Bold, color = BrandBlue) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(target.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(target.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(if (target.isOnline) "Ringing..." else "Calling...", color = TextDark)
                }
            },
            confirmButton = {
                Button(
                    onClick = { activeCallThread = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("End Call") }
            }
        )
    }
}

@Composable
fun FacebookStyleHomeScreen(
    subTab: String,
    onSubTabChange: (String) -> Unit,
    stories: List<StoryCardItem>,
    reels: List<ReelCardItem>,
    posts: List<FeedPost>,
    searchText: String,
    onOpenCreatePost: () -> Unit,
    onOpenCreateStory: () -> Unit,
    onViewStory: (StoryCardItem) -> Unit,
    onToggleFollow: (Int) -> Unit,
    onHidePost: (Int) -> Unit,
    onToggleLike: (Int) -> Unit,
    onOpenComment: (Int) -> Unit,
    onSharePost: (Int) -> Unit
) {
    val visiblePosts = posts.filter {
        searchText.isBlank() || it.caption.contains(searchText, true) || it.author.contains(searchText, true)
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // "What's on your mind?" bar (Screenshot 2)
        item {
            Surface(color = CardWhite, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCreatePost() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(ShaplaGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("IH", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0xFFCCD0D5), RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("What's on your mind?", color = TextDark, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(Icons.Default.Star, contentDescription = "Photo", tint = OnlineGreen)
                }
            }
        }

        // Stories | Reels Tab Row + Cards (Screenshot 2)
        item {
            Surface(color = CardWhite, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.weight(1f).clickable { onSubTabChange("Stories") }.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Stories",
                                color = if (subTab == "Stories") BrandBlue else TextMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (subTab == "Stories") BrandBlue else Color.Transparent)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f).clickable { onSubTabChange("Reels") }.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Reels",
                                color = if (subTab == "Reels") BrandBlue else TextMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (subTab == "Reels") BrandBlue else Color.Transparent)
                            )
                        }
                    }

                    if (subTab == "Stories") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Create story card
                            item {
                                Card(
                                    modifier = Modifier.width(110.dp).height(175.dp).clickable { onOpenCreateStory() },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = ScreenBg)
                                ) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().height(110.dp).background(ShaplaGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("IH", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                                        }
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                    modifier = Modifier.size(30.dp).clip(CircleShape).background(BrandBlue),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                                }
                                                Text("Create story", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                            }
                                        }
                                    }
                                }
                            }

                            items(stories, key = { it.id }) { st ->
                                Card(
                                    modifier = Modifier.width(110.dp).height(175.dp).clickable { onViewStory(st) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = st.bgColor)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(10.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(BrandBlue)
                                                .border(2.dp, Color.White, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(st.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        Text(st.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(reels, key = { it.id }) { r ->
                                Card(
                                    modifier = Modifier.width(130.dp).height(175.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = r.bgColor)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(10.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("▶ ${r.views}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(r.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 3)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Feed Posts + Inline Reels Strip (Screenshots 2 & 3)
        items(visiblePosts, key = { it.id }) { post ->
            Surface(color = CardWhite, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(42.dp)) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(post.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(post.initials, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            if (post.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(OnlineGreen)
                                        .border(2.dp, CardWhite, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(post.author, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                                Text(" · ", color = TextMuted)
                                Text(
                                    text = if (post.isFollowing) "Following" else "Follow",
                                    color = BrandBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable { onToggleFollow(post.id) }
                                )
                            }
                            Text("${post.timeAgo} · 🌐", fontSize = 12.sp, color = TextMuted)
                        }
                        IconButton(onClick = { onHidePost(post.id) }) {
                            Icon(Icons.Default.Close, contentDescription = "Hide", tint = TextMuted)
                        }
                    }

                    Text(
                        text = post.caption,
                        fontSize = 15.sp,
                        color = TextDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )

                    if (post.mediaBannerTitle != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(post.mediaBannerBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = post.mediaBannerTitle,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("👍❤️ ${post.likesCount}", fontSize = 13.sp, color = TextMuted)
                        Text("${post.comments.size} comments · ${post.sharesCount} shares", fontSize = 13.sp, color = TextMuted)
                    }

                    HorizontalDivider(color = ScreenBg)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        TextButton(onClick = { onToggleLike(post.id) }) {
                            Icon(
                                Icons.Default.ThumbUp,
                                contentDescription = "Like",
                                tint = if (post.isLiked) BrandBlue else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Like", color = if (post.isLiked) BrandBlue else TextMuted)
                        }
                        TextButton(onClick = { onOpenComment(post.id) }) {
                            Text("💬 Comment", color = TextMuted)
                        }
                        TextButton(onClick = { onSharePost(post.id) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = TextMuted, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", color = TextMuted)
                        }
                    }
                }
            }
        }

        // Inline Reels Carousel Section (Screenshot 3)
        item {
            Surface(color = CardWhite, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TextDark)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reels", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(reels, key = { "inline_${it.id}" }) { reel ->
                            Card(
                                modifier = Modifier.width(175.dp).height(250.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = reel.bgColor)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(reel.creator, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(reel.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FacebookStyleNotificationsScreen(
    notifications: List<NotificationEntry>,
    onMarkAllRead: () -> Unit,
    onTapNotification: (NotificationEntry) -> Unit
) {
    val newList = notifications.filter { it.section == "New" }
    val earlierList = notifications.filter { it.section == "Earlier" }

    LazyColumn(modifier = Modifier.fillMaxSize().background(CardWhite)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark)
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark all read", color = BrandBlue, fontSize = 13.sp)
                }
            }
        }

        items(newList, key = { it.id }) { item ->
            NotificationRowItem(item = item, onClick = { onTapNotification(item) })
        }

        item {
            Text(
                text = "Earlier",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = TextDark,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        items(earlierList, key = { it.id }) { item ->
            NotificationRowItem(item = item, onClick = { onTapNotification(item) })
        }
    }
}

@Composable
fun NotificationRowItem(item: NotificationEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (item.isUnread) UnreadTint else CardWhite)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(56.dp)) {
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape).background(item.avatarColor),
                contentAlignment = Alignment.Center
            ) {
                Text(item.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(
                        when (item.badgeType) {
                            "reel" -> DangerRed
                            "page" -> Color(0xFFEA580C)
                            else -> BrandBlue
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (item.badgeType) {
                        "reel" -> "▶"
                        "page" -> "⚑"
                        else -> "👍"
                    },
                    color = Color.White,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextDark)) {
                        append(item.actorNames)
                    }
                    append(" ")
                    withStyle(SpanStyle(color = TextDark)) {
                        append(item.actionText)
                    }
                    if (item.quotedText.isNotEmpty()) {
                        append(" ")
                        withStyle(SpanStyle(color = TextDark)) {
                            append(item.quotedText)
                        }
                    }
                },
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(item.timeAgo, fontSize = 12.sp, color = TextMuted)
        }

        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextMuted)
    }
}

@Composable
fun MessengerFullInboxScreen(
    modifier: Modifier = Modifier,
    threads: List<MessengerThread>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddStory: () -> Unit,
    onOpenThread: (MessengerThread) -> Unit
) {
    val visibleThreads = threads.filter {
        searchQuery.isBlank() ||
            it.name.contains(searchQuery, true) ||
            it.lastPreview.contains(searchQuery, true)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(CardWhite)
    ) {
        // Search Bar ("Ask Meta AI or search" style from Screenshot 5)
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search friends or messages...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ScreenBg,
                    unfocusedContainerColor = ScreenBg,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )
        }

        // Top Horizontal Active Friends & Note Bubbles Row (Screenshot 5)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(68.dp).clickable { onAddStory() }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ScreenBg,
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Text("Your note", fontSize = 10.sp, color = TextMuted, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                        Box(modifier = Modifier.size(56.dp)) {
                            Box(
                                modifier = Modifier.size(56.dp).clip(CircleShape).background(ShaplaGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("IH", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(CardWhite)
                                    .border(1.dp, Color.LightGray, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Add story", fontSize = 12.sp, color = TextMuted, maxLines = 1)
                    }
                }

                items(threads, key = { "ring_${it.id}" }) { friend ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(68.dp).clickable { onOpenThread(friend) }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ScreenBg,
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Text(
                                text = friend.noteBubble ?: if (friend.isOnline) "Active" else "Note",
                                fontSize = 10.sp,
                                color = TextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Box(modifier = Modifier.size(56.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, BrandBlue, CircleShape)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(friend.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(friend.initials, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            if (friend.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(OnlineGreen)
                                        .border(2.dp, CardWhite, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(friend.name, fontSize = 12.sp, color = TextDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Chat List Rows: Left circle photo, Middle Name & Preview, Right Date/Time & Unread Blue Dot
        items(visibleThreads, key = { it.id }) { thread ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenThread(thread) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(56.dp)) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(thread.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(thread.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    if (thread.isOnline) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(OnlineGreen)
                                .border(2.dp, CardWhite, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.name,
                        fontWeight = if (thread.unreadCount > 0) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = thread.lastPreview,
                        fontWeight = if (thread.unreadCount > 0) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp,
                        color = if (thread.unreadCount > 0) TextDark else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = thread.dateOrTime,
                        fontSize = 12.sp,
                        color = if (thread.unreadCount > 0) BrandBlue else TextMuted,
                        fontWeight = if (thread.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (thread.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(BrandBlue)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessengerChatRoomScreen(
    thread: MessengerThread,
    onBack: () -> Unit,
    onStartCall: (String) -> Unit,
    onSendMessage: (String) -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var showCallMenu by remember { mutableStateOf(false) }
    var showPlusMenu by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            onSendMessage("সংযুক্ত ফাইল/ছবি: ${uri.lastPathSegment ?: "media"}")
        }
    }

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.scrollToItem(thread.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            Surface(color = CardWhite, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = BrandBlue)
                    }
                    Box(modifier = Modifier.size(40.dp)) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(thread.avatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(thread.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        if (thread.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(OnlineGreen)
                                    .border(2.dp, CardWhite, CircleShape)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(thread.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        Text(
                            text = if (thread.isOnline) "Active now" else thread.dateOrTime,
                            fontSize = 12.sp,
                            color = if (thread.isOnline) OnlineGreen else TextMuted
                        )
                    }
                    // Top-Right Call Icon opening Video Call & Audio Call tab/menu
                    Box {
                        IconButton(onClick = { showCallMenu = true }) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = BrandBlue)
                        }
                        DropdownMenu(expanded = showCallMenu, onDismissRequest = { showCallMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("ভিডিও কল (Video Call)", fontWeight = FontWeight.SemiBold) },
                                onClick = { showCallMenu = false; onStartCall("Video Call") }
                            )
                            DropdownMenuItem(
                                text = { Text("অডিও কল (Audio Call)", fontWeight = FontWeight.SemiBold) },
                                onClick = { showCallMenu = false; onStartCall("Audio Call") }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = CardWhite, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                    if (isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(UnreadTint)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ভয়েস মেসেজ রেকর্ড হচ্ছে...", color = BrandBlue, fontSize = 13.sp)
                            Button(
                                onClick = {
                                    isRecordingVoice = false
                                    onSendMessage("ভয়েস মেসেজ (০:০৭)")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) { Text("পাঠান") }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showPlusMenu = true },
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(ScreenBg)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Attachments", tint = BrandBlue)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Message...") },
                            shape = RoundedCornerShape(22.dp),
                            maxLines = 4
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (messageInput.isBlank()) {
                            IconButton(
                                onClick = { isRecordingVoice = !isRecordingVoice },
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(BrandBlue)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Voice Message", tint = Color.White)
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val clean = messageInput.trim()
                                    if (clean.isNotEmpty()) {
                                        onSendMessage(clean)
                                        messageInput = ""
                                    }
                                },
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(BrandBlue)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                            }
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
                .background(CardWhite)
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(thread.messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.isFromMe) BrandBlue else ScreenBg,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(msg.text, color = if (msg.isFromMe) Color.White else TextDark, fontSize = 14.sp)
                            Text(msg.timeLabel, color = if (msg.isFromMe) Color(0xFFDBEAFE) else TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }

    if (showPlusMenu) {
        AlertDialog(
            onDismissRequest = { showPlusMenu = false },
            title = { Text("সংযুক্ত করুন", fontWeight = FontWeight.Bold, color = BrandBlue) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ListItem(
                        headlineContent = { Text("ফটো ও গ্যালারি (Photo & Gallery)") },
                        leadingContent = { Icon(Icons.Default.Star, contentDescription = null, tint = BrandBlue) },
                        modifier = Modifier.clickable { showPlusMenu = false; mediaPicker.launch("image/*") }
                    )
                    ListItem(
                        headlineContent = { Text("ক্যামেরা (Camera)") },
                        leadingContent = { Icon(Icons.Default.AccountCircle, contentDescription = null, tint = BrandBlue) },
                        modifier = Modifier.clickable { showPlusMenu = false; onSendMessage("ক্যামেরা ফটো পাঠানো হয়েছে") }
                    )
                    ListItem(
                        headlineContent = { Text("ফাইল ও ডকুমেন্ট (File)") },
                        leadingContent = { Icon(Icons.Default.List, contentDescription = null, tint = BrandBlue) },
                        modifier = Modifier.clickable { showPlusMenu = false; mediaPicker.launch("*/*") }
                    )
                    ListItem(
                        headlineContent = { Text("লোকেশন (Location)") },
                        leadingContent = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandBlue) },
                        modifier = Modifier.clickable { showPlusMenu = false; onSendMessage("লাইভ লোকেশন পাঠানো হয়েছে") }
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showPlusMenu = false }) { Text("বন্ধ") } }
        )
    }
}

@Composable
fun ReelsVerticalFeedScreen(
    reels: List<ReelCardItem>,
    onLikeReel: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(reels, key = { it.id }) { reel ->
            Card(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = reel.bgColor)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(reel.creator, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("▶ ${reel.views}", color = Color.White, fontSize = 13.sp)
                    }
                    Column {
                        Text(reel.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onLikeReel,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Like Reel")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAndMenuScreen(
    onOpenMessenger: () -> Unit,
    onOpenNotifications: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(ShaplaGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("IH", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("মোঃ ইস্রাফিল হোসাইন (Ip Vai)", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark)
                        Text("ধল্লা, সিংগাইর • শাপলা সোশ্যাল ও মেসেঞ্জার", fontSize = 13.sp, color = TextMuted)
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenMessenger() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = BrandBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Messenger Inbox খুলুন", fontWeight = FontWeight.SemiBold, color = TextDark)
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenNotifications() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Notifications দেখুন", fontWeight = FontWeight.SemiBold, color = TextDark)
                }
            }
        }
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Log Out")
            }
        }
    }
}

@Composable
fun ShaplaLoginScreen(onLoginSuccess: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpMode by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = ScreenBg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "❀", fontSize = 64.sp, color = ShaplaGreen)
            Text(text = "শাপলা", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = ShaplaGreen)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (otpMode) "আপনার OTP কোড লিখুন (যেমন: 123456)" else "কাজ, সেবা, সব একসাথে।",
                fontSize = 16.sp,
                color = TextDark,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            if (!otpMode) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10); message = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("মোবাইল নম্বর") },
                    placeholder = { Text("1XXXXXXXXX") },
                    prefix = { Text("+880 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        if (phone.length == 10 && phone.startsWith("1")) {
                            otpMode = true
                            message = "ডেমো ওটিপি: 123456 ব্যবহার করুন"
                        } else {
                            message = "সঠিক ১০ সংখ্যার বাংলাদেশি মোবাইল নম্বর দিন।"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) { Text("OTP-এর জন্য এগিয়ে যান", fontSize = 16.sp) }
            } else {
                Text(text = "+880 $phone", color = ShaplaGreen, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = otp,
                    onValueChange = { otp = it.filter { ch -> ch.isDigit() }.take(6); message = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("৬ সংখ্যার OTP") },
                    placeholder = { Text("••••••") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        if (otp == "123456" || otp.length == 6) onLoginSuccess()
                        else message = "সঠিক ওটিপি দিন (123456)"
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) { Text("OTP যাচাই করুন", fontSize = 17.sp) }
                TextButton(onClick = { otpMode = false; otp = ""; message = "" }) {
                    Text("নম্বর পরিবর্তন করুন", color = ShaplaGreen)
                }
            }
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(message, color = ShaplaGreen, textAlign = TextAlign.Center, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Text("Designed & Owned by", color = TextMuted, fontSize = 12.sp)
            Text("মোঃ ইস্রাফিল হোসাইন", color = TextMuted, fontSize = 13.sp)
        }
    }
}
