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
            title = { Text("${st.name} •${st.timeAgo}", fontWeight = FontWeight.Bold) },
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
    onOpenComment: (Int) ->
