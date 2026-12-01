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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ShaplaDarkGreen = Color(0xFF065F3B)
private val ShaplaGreen = Color(0xFF087F4F)
private val OnlineGreen = Color(0xFF16A34A)
private val Background = Color(0xFFF3F8F5)
private val CardBg = Color(0xFFFFFFFF)
private val IncomingBubble = Color(0xFFE7EFEA)
private val Dark = Color(0xFF1F2924)
private val Muted = Color(0xFF5F6E66)
private val DangerRed = Color(0xFFC62828)

data class SocialPost(
    val id: Int,
    val author: String,
    val isFriendPost: Boolean,
    val visibility: String, // "Friends" or "Public"
    val content: String,
    val mediaLabel: String? = null,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val comments: MutableList<String> = mutableListOf(),
    val shares: Int = 0
)

data class ShortClipItem(
    val id: Int,
    val creator: String,
    val title: String,
    val tag: String,
    val likes: Int,
    val isLiveRoom: Boolean = false,
    val viewers: Int = 0
)

data class StoryItem(
    val id: Int,
    val authorName: String,
    val caption: String,
    val timeLabel: String,
    val color: Color
)

data class ChatMessage(
    val id: Int,
    val text: String,
    val isFromMe: Boolean,
    val timeLabel: String
)

data class MessengerFriend(
    val id: Int,
    val name: String,
    val initials: String,
    val role: String,
    val area: String,
    val isOnline: Boolean,
    val lastDate: String,
    val avatarColor: Color,
    val messages: MutableList<ChatMessage>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ShaplaSocialPlatformApp()
            }
        }
    }
}

@Composable
fun ShaplaSocialPlatformApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf("feed") } // feed, reels, chats, settings
    var feedFilter by remember { mutableStateOf("All") } // All, Friends, Public
    var activeChatFriendId by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var bannerMessage by remember { mutableStateOf("") }

    // Dialogs & overlays
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showStoryDialog by remember { mutableStateOf(false) }
    var viewingStory by remember { mutableStateOf<StoryItem?>(null) }
    var activeCommentPostId by remember { mutableStateOf<Int?>(null) }
    var activeCallFriend by remember { mutableStateOf<MessengerFriend?>(null) }
    var activeCallType by remember { mutableStateOf("Audio Call") }
    var activeLiveClip by remember { mutableStateOf<ShortClipItem?>(null) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val stories = remember {
        mutableStateListOf(
            StoryItem(1, "দীপু আহমেদ", "আজকের স্টোরি ও নতুন কন্টেন্ট আপডেট।", "১০ মি. আগে", Color(0xFF087F4F)),
            StoryItem(2, "রফিকুল ইসলাম", "সিংগাইর ও ঢাকায় কাজ ও ভ্রমণ স্টোরি।", "৪০ মি. আগে", Color(0xFF0F766E)),
            StoryItem(3, "নতুন ক্রিয়েটর", "পাবলিক স্টোরি — সবার জন্য উন্মুক্ত।", "১ ঘ. আগে", Color(0xFF1D4ED8))
        )
    }

    val posts = remember {
        mutableStateListOf(
            SocialPost(
                id = 1,
                author = "রফিকুল ইসলাম (বন্ধু)",
                isFriendPost = true,
                visibility = "Friends",
                content = "বন্ধুদের টাইমলাইনে এই পোস্ট দেখা যাচ্ছে। আজকের কাজের আপডেট শেয়ার করলাম।",
                likes = 14,
                comments = mutableStateListOf("মাশাআল্লাহ ভাই!", "ভালো আপডেট।"),
                shares = 2
            ),
            SocialPost(
                id = 2,
                author = "নতুন ইউজার • আরিয়ান",
                isFriendPost = false,
                visibility = "Public",
                content = "পাবলিক ফিডে ভেসে ওঠা পোস্ট! বন্ধু না হলেও নতুন ইউজারদের ফিডে এমন পোস্ট দেখা যায়।",
                likes = 29,
                comments = mutableStateListOf("দারুণ পোস্ট!"),
                shares = 5
            )
        )
    }

    val shortClipsAndLive = remember {
        mutableStateListOf(
            ShortClipItem(1, "শাওন ভ্লগস", "ধল্লা ও লোকাল লাইফ শর্ট ভিডিও", "#Shorts #Local", 120, isLiveRoom = false),
            ShortClipItem(2, "লাইভ স্টুডিও • দীপু", "সরাসরি লাইভ আড্ডা ও প্রশ্নোত্তর", "#LiveRoom", 85, isLiveRoom = true, viewers = 42),
            ShortClipItem(3, "কাজ ও স্কিল টিপস", "নতুন কাজের সুযোগ ও টিপস", "#Work #Tips", 64, isLiveRoom = false)
        )
    }

    val friends = remember {
        mutableStateListOf(
            MessengerFriend(
                id = 1,
                name = "রফিকুল ইসলাম",
                initials = "রই",
                role = "বন্ধু • লজিস্টিকস",
                area = "সিংগাইর",
                isOnline = true,
                lastDate = "০১ ডিসে ২০২৬",
                avatarColor = Color(0xFF087F4F),
                messages = mutableStateListOf(
                    ChatMessage(1, "ভাই, আপনার নতুন পোস্ট ফিডে দেখলাম!", false, "১১:১০ AM")
                )
            ),
            MessengerFriend(
                id = 2,
                name = "দীপু আহমেদ",
                initials = "দীআ",
                role = "বন্ধু • মিডিয়া",
                area = "মানিকগঞ্জ",
                isOnline = true,
                lastDate = "৩০ নভে ২০২৬",
                avatarColor = Color(0xFF0F766E),
                messages = mutableStateListOf(
                    ChatMessage(1, "লাইভ ও স্টোরি আপডেট রেডি আছে।", false, "গতকাল")
                )
            ),
            MessengerFriend(
                id = 3,
                name = "নুর ইসলাম",
                initials = "নুই",
                role = "বন্ধু • স্টোর",
                area = "রিয়াদ / ঢাকা",
                isOnline = false,
                lastDate = "২৮ নভে ২০২৬",
                avatarColor = Color(0xFF1E40AF),
                messages = mutableStateListOf(
                    ChatMessage(1, "সব ঠিকঠাক চলছে তো?", false, "২৮ নভে")
                )
            )
        )
    }

    if (!isLoggedIn) {
        ShaplaLoginScreen(onLoginSuccess = { isLoggedIn = true })
        return
    }

    val activeFriend = friends.find { it.id == activeChatFriendId }
    if (activeFriend != null) {
        MessengerChatRoomScreen(
            friend = activeFriend,
            onBack = { activeChatFriendId = null },
            onStartCall = { type ->
                activeCallFriend = activeFriend
                activeCallType = type
            },
            onSendMessage = { text ->
                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                val dateNow = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                val nextId = (activeFriend.messages.maxOfOrNull { it.id } ?: 0) + 1
                activeFriend.messages.add(ChatMessage(nextId, text, true, timeNow))
                val idx = friends.indexOfFirst { it.id == activeFriend.id }
                if (idx >= 0) friends[idx] = friends[idx].copy(lastDate = dateNow)
            }
        )
    } else {
        Scaffold(
            topBar = {
                Surface(
                    color = ShaplaDarkGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (currentTab) {
                                "feed" -> "শাপলা • টাইমলাইন ও ফিড"
                                "reels" -> "শাপলা • শর্টস ও লাইভ"
                                "chats" -> "শাপলা • মেসেঞ্জার"
                                else -> "শাপলা • সেটিংস"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { showCreatePostDialog = true }) {
                            Text("+ পোস্ট", color = Color(0xFFA7F3D0), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreatePostDialog = true },
                    containerColor = ShaplaGreen,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "নতুন পোস্ট")
                }
            },
            bottomBar = {
                NavigationBar(containerColor = CardBg) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Feed") },
                        label = { Text("ফিড") },
                        selected = currentTab == "feed",
                        onClick = { currentTab = "feed" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Shorts & Live") },
                        label = { Text("শর্টস/লাইভ") },
                        selected = currentTab == "reels",
                        onClick = { currentTab = "reels" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Email, contentDescription = "Messenger") },
                        label = { Text("মেসেঞ্জার") },
                        selected = currentTab == "chats",
                        onClick = { currentTab = "chats" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Settings") },
                        label = { Text("সেটিংস") },
                        selected = currentTab == "settings",
                        onClick = { currentTab = "settings" }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Background)
                    .padding(innerPadding)
                    .padding(12.dp)
            ) {
                if (bannerMessage.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFDDF3E8))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ShaplaGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(bannerMessage, fontSize = 13.sp, color = Dark, modifier = Modifier.weight(1f))
                            TextButton(onClick = { bannerMessage = "" }) {
                                Text("ঠিক আছে", color = ShaplaGreen)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ShaplaGreen) },
                    placeholder = { Text("পোস্ট, ভিডিও, লাইভ বা বন্ধু খুঁজুন...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBg,
                        unfocusedContainerColor = CardBg
                    )
                )

                when (currentTab) {
                    "feed" -> {
                        SocialTimelineFeedView(
                            stories = stories,
                            posts = posts,
                            filter = feedFilter,
                            searchQuery = searchQuery,
                            onFilterChange = { feedFilter = it },
                            onOpenCreatePost = { showCreatePostDialog = true },
                            onOpenCreateStory = { showStoryDialog = true },
                            onViewStory = { viewingStory = it },
                            onToggleLike = { postId ->
                                val idx = posts.indexOfFirst { it.id == postId }
                                if (idx >= 0) {
                                    val p = posts[idx]
                                    val liked = !p.isLiked
                                    posts[idx] = p.copy(
                                        isLiked = liked,
                                        likes = if (liked) p.likes + 1 else (p.likes - 1).coerceAtLeast(0)
                                    )
                                }
                            },
                            onOpenComment = { activeCommentPostId = it },
                            onSharePost = { postId ->
                                val idx = posts.indexOfFirst { it.id == postId }
                                if (idx >= 0) {
                                    val p = posts[idx]
                                    posts[idx] = p.copy(shares = p.shares + 1)
                                    bannerMessage = "পোস্টটি শেয়ার করা হয়েছে।"
                                }
                            },
                            onDeletePost = { postId ->
                                posts.removeAll { it.id == postId }
                                bannerMessage = "পোস্ট ডিলিট করা হয়েছে।"
                            }
                        )
                    }

                    "reels" -> {
                        ShortsAndLiveView(
                            items = shortClipsAndLive,
                            searchQuery = searchQuery,
                            onOpenLiveOrClip = { activeLiveClip = it },
                            onLikeClip = { clipId ->
                                val idx = shortClipsAndLive.indexOfFirst { it.id == clipId }
                                if (idx >= 0) {
                                    val c = shortClipsAndLive[idx]
                                    shortClipsAndLive[idx] = c.copy(likes = c.likes + 1)
                                }
                            }
                        )
                    }

                    "chats" -> {
                        MessengerInboxView(
                            friends = friends,
                            searchQuery = searchQuery,
                            onOpenChat = { activeChatFriendId = it.id }
                        )
                    }

                    else -> {
                        SettingsView(
                            onOpenFeedback = { showFeedbackDialog = true },
                            onOpenDeleteAccount = { showDeleteAccountDialog = true },
                            onLogout = { isLoggedIn = false }
                        )
                    }
                }
            }
        }
    }

    // Create Post Dialog (with Friends vs Public reach)
    if (showCreatePostDialog) {
        CreateSocialPostDialog(
            onDismiss = { showCreatePostDialog = false },
            onPublish = { content, visibility, mediaLabel ->
                val nextId = (posts.maxOfOrNull { it.id } ?: 0) + 1
                posts.add(
                    0,
                    SocialPost(
                        id = nextId,
                        author = "আপনি • মোঃ ইস্রাফিল হোসাইন",
                        isFriendPost = true,
                        visibility = visibility,
                        content = content.ifBlank { "নতুন আপডেট পোস্ট করা হয়েছে।" },
                        mediaLabel = mediaLabel
                    )
                )
                showCreatePostDialog = false
                bannerMessage = if (visibility == "Public") {
                    "পাবলিক পোস্ট প্রকাশ হয়েছে — বন্ধু ও নতুন ইউজারদের ফিডে যাবে!"
                } else {
                    "ফ্রেন্ডস পোস্ট প্রকাশ হয়েছে — আপনার সব বন্ধুর টাইমলাইনে যাবে!"
                }
            }
        )
    }

    // Comments Dialog
    if (activeCommentPostId != null) {
        val targetPost = posts.find { it.id == activeCommentPostId }
        if (targetPost != null) {
            var newComment by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { activeCommentPostId = null },
                title = { Text("কমেন্টসমূহ", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        targetPost.comments.forEach { c ->
                            Text("• $c", fontSize = 13.sp, color = Dark)
                        }
                        OutlinedTextField(
                            value = newComment,
                            onValueChange = { newComment = it },
                            label = { Text("কমেন্ট লিখুন...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newComment.isNotBlank()) {
                                targetPost.comments.add(newComment.trim())
                                newComment = ""
                            }
                            activeCommentPostId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                    ) {
                        Text("পোস্ট কমেন্ট")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeCommentPostId = null }) {
                        Text("বন্ধ করুন", color = Dark)
                    }
                }
            )
        }
    }

    // Live Room / Short Clip Preview Dialog
    if (activeLiveClip != null) {
        val clip = activeLiveClip!!
        AlertDialog(
            onDismissRequest = { activeLiveClip = null },
            title = {
                Text(
                    text = if (clip.isLiveRoom) "LIVE • ${clip.creator}" else clip.creator,
                    fontWeight = FontWeight.Bold,
                    color = if (clip.isLiveRoom) DangerRed else ShaplaGreen
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(clip.title, fontWeight = FontWeight.SemiBold, color = Dark)
                    Text(
                        text = if (clip.isLiveRoom) "লাইভ দর্শক: ${clip.viewers} জন • লাইভ চ্যাট সক্রিয়" else "শর্ট ভিডিও প্রিভিউ • ${clip.tag}",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { activeLiveClip = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) {
                    Text("বের হন")
                }
            }
        )
    }

    // Call Dialog
    if (activeCallFriend != null) {
        val friend = activeCallFriend!!
        AlertDialog(
            onDismissRequest = { activeCallFriend = null },
            title = { Text("$activeCallType • ${friend.name}", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = { Text("${friend.name}-এর সাথে $activeCallType সংযুক্ত হচ্ছে...", color = Dark) },
            confirmButton = {
                Button(
                    onClick = { activeCallFriend = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("কল কাটুন")
                }
            }
        )
    }

    // Story Upload & View Dialogs
    if (showStoryDialog) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showStoryDialog = false },
            title = { Text("নতুন স্টোরি দিন", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("স্টোরির লেখা") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextId = (stories.maxOfOrNull { it.id } ?: 0) + 1
                        stories.add(0, StoryItem(nextId, "আপনি", text.ifBlank { "নতুন স্টোরি!" }, "এইমাত্র", ShaplaDarkGreen))
                        showStoryDialog = false
                        bannerMessage = "স্টোরি আপলোড হয়েছে!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) {
                    Text("আপলোড")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStoryDialog = false }) { Text("বাতিল", color = Dark) }
            }
        )
    }

    if (viewingStory != null) {
        val st = viewingStory!!
        AlertDialog(
            onDismissRequest = { viewingStory = null },
            title = { Text(st.authorName, fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = st.color)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(st.caption, color = Color.White, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(st.timeLabel, color = Color(0xFFD1FAE5), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewingStory = null }, colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }

    if (showFeedbackDialog) {
        var fb by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("ফিডব্যাক পাঠান", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = {
                OutlinedTextField(value = fb, onValueChange = { fb = it }, label = { Text("আপনার মতামত") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFeedbackDialog = false
                        bannerMessage = "ফিডব্যাক সেভ করা হয়েছে।"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) { Text("পাঠান") }
            },
            dismissButton = {
                TextButton(onClick = { showFeedbackDialog = false }) { Text("বাতিল", color = Dark) }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("অ্যাকাউন্ট ডিলিট", fontWeight = FontWeight.Bold, color = DangerRed) },
            text = { Text("আপনি কি নিশ্চিতভাবে অ্যাকাউন্ট ও স্থানীয় ডেটা ডিলিট করতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        posts.clear()
                        friends.clear()
                        stories.clear()
                        isLoggedIn = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("ডিলিট করুন") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text("বাতিল", color = Dark) }
            }
        )
    }
}

@Composable
fun SocialTimelineFeedView(
    stories: List<StoryItem>,
    posts: List<SocialPost>,
    filter: String,
    searchQuery: String,
    onFilterChange: (String) -> Unit,
    onOpenCreatePost: () -> Unit,
    onOpenCreateStory: () -> Unit,
    onViewStory: (StoryItem) -> Unit,
    onToggleLike: (Int) -> Unit,
    onOpenComment: (Int) -> Unit,
    onSharePost: (Int) -> Unit,
    onDeletePost: (Int) -> Unit
) {
    val visiblePosts = posts.filter { post ->
        val matchesFilter = when (filter) {
            "Friends" -> post.isFriendPost || post.visibility == "Friends"
            "Public" -> post.visibility == "Public"
            else -> true
        }
        val matchesSearch = searchQuery.isBlank() ||
            post.content.contains(searchQuery, true) ||
            post.author.contains(searchQuery, true)
        matchesFilter && matchesSearch
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Card(
                        modifier = Modifier
                            .width(104.dp)
                            .height(112.dp)
                            .clickable { onOpenCreateStory() },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = ShaplaGreen)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("স্টোরি দিন", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Dark)
                        }
                    }
                }
                items(stories, key = { it.id }) { story ->
                    Card(
                        modifier = Modifier
                            .width(126.dp)
                            .height(112.dp)
                            .clickable { onViewStory(story) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = story.color)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(story.authorName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            Text(story.caption, color = Color(0xFFF0FDF4), fontSize = 11.sp, maxLines = 2)
                            Text(story.timeLabel, color = Color(0xFFD1FAE5), fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filter == "All", onClick = { onFilterChange("All") }, label = { Text("সব ফিড") })
                FilterChip(selected = filter == "Friends", onClick = { onFilterChange("Friends") }, label = { Text("বন্ধুদের ফিড") })
                FilterChip(selected = filter == "Public", onClick = { onFilterChange("Public") }, label = { Text("নতুন / পাবলিক") })
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCreatePost() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, tint = ShaplaGreen, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "আপনার মনে কী চলছে? পোস্ট করুন (বন্ধু ও নতুন ইউজারদের ফিডে যাবে)...",
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        items(visiblePosts, key = { it.id }) { post ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(post.author, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Dark)
                            Text(
                                text = if (post.visibility == "Public") "পাবলিক • সব ইউজার ও নতুনদের ফিডে যাবে" else "ফ্রেন্ডস • বন্ধুদের টাইমলাইনে যাবে",
                                fontSize = 11.sp,
                                color = ShaplaGreen
                            )
                        }
                        IconButton(onClick = { onDeletePost(post.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(post.content, fontSize = 14.sp, color = Dark)
                    if (post.mediaLabel != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("সংযুক্তি: ${post.mediaLabel}", fontSize = 12.sp, color = ShaplaGreen, fontWeight = FontWeight.SemiBold)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        TextButton(onClick = { onToggleLike(post.id) }) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = null,
                                tint = if (post.isLiked) DangerRed else Muted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("লাইক (${post.likes})", color = Dark, fontSize = 12.sp)
                        }
                        TextButton(onClick = { onOpenComment(post.id) }) {
                            Text("কমেন্ট (${post.comments.size})", color = Dark, fontSize = 12.sp)
                        }
                        TextButton(onClick = { onSharePost(post.id) }) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = ShaplaGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শেয়ার (${post.shares})", color = Dark, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShortsAndLiveView(
    items: List<ShortClipItem>,
    searchQuery: String,
    onOpenLiveOrClip: (ShortClipItem) -> Unit,
    onLikeClip: (Int) -> Unit
) {
    val visible = items.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, true) || it.creator.contains(searchQuery, true)
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(visible, key = { it.id }) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLiveOrClip(item) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (item.isLiveRoom) Color(0xFF102A20) else CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (item.isLiveRoom) "● LIVE (${item.viewers} দেখছেন)" else item.tag,
                            color = if (item.isLiveRoom) Color(0xFFFF6B6B) else ShaplaGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = item.creator,
                            color = if (item.isLiveRoom) Color.White else Muted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.title,
                        color = if (item.isLiveRoom) Color.White else Dark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onOpenLiveOrClip(item) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (item.isLiveRoom) DangerRed else ShaplaGreen)
                        ) {
                            Text(if (item.isLiveRoom) "লাইভে যোগ দিন" else "ভিডিও দেখুন")
                        }
                        TextButton(onClick = { onLikeClip(item.id) }) {
                            Text(
                                text = "♥ ${item.likes}",
                                color = if (item.isLiveRoom) Color.White else Dark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessengerInboxView(
    friends: List<MessengerFriend>,
    searchQuery: String,
    onOpenChat: (MessengerFriend) -> Unit
) {
    val visible = friends.filter {
        searchQuery.isBlank() || it.name.contains(searchQuery, true) || it.messages.any { m -> m.text.contains(searchQuery, true) }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(friends, key = { "top_${it.id}" }) { friend ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(66.dp).clickable { onOpenChat(friend) }
                    ) {
                        Box(modifier = Modifier.size(54.dp)) {
                            Box(
                                modifier = Modifier.size(54.dp).clip(CircleShape).background(friend.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(friend.initials, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            if (friend.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(OnlineGreen)
                                        .border(2.dp, CardBg, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(friend.name, fontSize = 11.sp, color = Dark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        items(visible, key = { it.id }) { friend ->
            val lastText = friend.messages.lastOrNull()?.text ?: "মেসেজ শুরু করুন"
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenChat(friend) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(50.dp)) {
                        Box(
                            modifier = Modifier.size(50.dp).clip(CircleShape).background(friend.avatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(friend.initials, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        if (friend.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(OnlineGreen)
                                    .border(2.dp, CardBg, CircleShape)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(friend.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Dark)
                        Text(lastText, fontSize = 13.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(friend.lastDate, fontSize = 11.sp, color = Muted)
                        Text(
                            text = if (friend.isOnline) "অনলাইন" else "অফলাইন",
                            fontSize = 11.sp,
                            color = if (friend.isOnline) OnlineGreen else Muted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessengerChatRoomScreen(
    friend: MessengerFriend,
    onBack: () -> Unit,
    onStartCall: (String) -> Unit,
    onSendMessage: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var showCallMenu by remember { mutableStateOf(false) }
    var showPlusMenu by remember { mutableStateOf(false) }
    var recordingVoice by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onSendMessage("সংযুক্ত ফাইল/ছবি: ${uri.lastPathSegment ?: "file"}")
        }
    }

    LaunchedEffect(friend.messages.size) {
        if (friend.messages.isNotEmpty()) {
            listState.scrollToItem(friend.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            Surface(color = CardBg, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ShaplaGreen)
                    }
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(friend.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(friend.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(friend.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Dark)
                        Text(
                            text = if (friend.isOnline) "অনলাইনে আছেন" else friend.lastDate,
                            fontSize = 12.sp,
                            color = if (friend.isOnline) OnlineGreen else Muted
                        )
                    }
                    Box {
                        IconButton(onClick = { showCallMenu = true }) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = ShaplaGreen)
                        }
                        DropdownMenu(expanded = showCallMenu, onDismissRequest = { showCallMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("ভিডিও কল (Video Call)") },
                                onClick = { showCallMenu = false; onStartCall("Video Call") }
                            )
                            DropdownMenuItem(
                                text = { Text("অডিও কল (Audio Call)") },
                                onClick = { showCallMenu = false; onStartCall("Audio Call") }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = CardBg, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                    if (recordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFECFDF5))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ভয়েস মেসেজ রেকর্ড হচ্ছে...", color = ShaplaDarkGreen, fontSize = 13.sp)
                            Button(
                                onClick = {
                                    recordingVoice = false
                                    onSendMessage("ভয়েস মেসেজ (০:০৬)")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                            ) { Text("পাঠান") }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showPlusMenu = true },
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(IncomingBubble)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "More", tint = ShaplaGreen)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("মেসেজ লিখুন...") },
                            shape = RoundedCornerShape(22.dp),
                            maxLines = 4
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (input.isBlank()) {
                            IconButton(
                                onClick = { recordingVoice = !recordingVoice },
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(ShaplaGreen)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Voice", tint = Color.White)
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val clean = input.trim()
                                    if (clean.isNotEmpty()) {
                                        onSendMessage(clean)
                                        input = ""
                                    }
                                },
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(ShaplaGreen)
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
                .background(Background)
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(friend.messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isFromMe) ShaplaGreen else IncomingBubble,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(msg.text, color = if (msg.isFromMe) Color.White else Dark, fontSize = 14.sp)
                            Text(msg.timeLabel, color = if (msg.isFromMe) Color(0xFFD1FAE5) else Muted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }

    if (showPlusMenu) {
        AlertDialog(
            onDismissRequest = { showPlusMenu = false },
            title = { Text("সংযুক্ত করুন", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ListItem(
                        headlineContent = { Text("ফটো ও গ্যালারি") },
                        leadingContent = { Icon(Icons.Default.Star, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable { showPlusMenu = false; mediaPicker.launch("image/*") }
                    )
                    ListItem(
                        headlineContent = { Text("ক্যামেরা") },
                        leadingContent = { Icon(Icons.Default.AccountCircle, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable { showPlusMenu = false; onSendMessage("ক্যামেরা ফটো পাঠানো হয়েছে") }
                    )
                    ListItem(
                        headlineContent = { Text("ফাইল") },
                        leadingContent = { Icon(Icons.Default.List, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable { showPlusMenu = false; mediaPicker.launch("*/*") }
                    )
                    ListItem(
                        headlineContent = { Text("লোকেশন") },
                        leadingContent = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable { showPlusMenu = false; onSendMessage("লোকেশন পাঠানো হয়েছে") }
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showPlusMenu = false }) { Text("বন্ধ", color = Dark) } }
        )
    }
}

@Composable
fun CreateSocialPostDialog(
    onDismiss: () -> Unit,
    onPublish: (String, String, String?) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf("Public") }
    var mediaLabel by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) mediaLabel = uri.lastPathSegment ?: "media_file"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন পোস্ট করুন", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("পোস্টের লেখা") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = visibility == "Public",
                        onClick = { visibility = "Public" },
                        label = { Text("Public (নতুনদের ফিডেও যাবে)") }
                    )
                    FilterChip(
                        selected = visibility == "Friends",
                        onClick = { visibility = "Friends" },
                        label = { Text("Friends") }
                    )
                }
                OutlinedButton(onClick = { picker.launch("*/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(mediaLabel ?: "ছবি / ভিডিও / ফাইল যুক্ত করুন")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(content.trim(), visibility, mediaLabel) },
                colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
            ) { Text("পোস্ট করুন") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = Dark) }
        }
    )
}

@Composable
fun SettingsView(
    onOpenFeedback: () -> Unit,
    onOpenDeleteAccount: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("মোঃ ইস্রাফিল হোসাইন", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Dark)
                    Text("শাপলা সোশ্যাল ও মেসেঞ্জার", fontSize = 13.sp, color = Muted)
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenFeedback() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = ShaplaGreen)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("ফিডব্যাক পাঠান", fontWeight = FontWeight.SemiBold, color = Dark)
                }
            }
        }
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen),
                shape = RoundedCornerShape(12.dp)
            ) { Text("লগ আউট") }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenDeleteAccount() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("অ্যাকাউন্ট ডিলিট করুন", fontWeight = FontWeight.Bold, color = DangerRed)
                }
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

    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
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
                color = Dark,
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
            Text("Designed & Owned by", color = Muted, fontSize = 12.sp)
            Text("মোঃ ইস্রাফিল হোসাইন", color = Muted, fontSize = 13.sp)
        }
    }
}
