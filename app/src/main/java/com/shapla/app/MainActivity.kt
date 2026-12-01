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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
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
    val timeLabel: String,
    val attachmentType: String? = null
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
    val isFriend: Boolean = true,
    val messages: MutableList<ChatMessage>
)

data class VaultEntry(
    val id: Int,
    val folder: String,
    val title: String,
    val details: String
)

data class JobPost(
    val id: Int,
    val title: String,
    val company: String,
    val location: String,
    val pay: String,
    val description: String,
    val applied: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ShaplaMessengerVaultApp()
            }
        }
    }
}

@Composable
fun ShaplaMessengerVaultApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf("chats") }
    var activeChatFriendId by remember { mutableStateOf<Int?>(null) }
    var activeFolder by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var bannerMessage by remember { mutableStateOf("") }

    // Story states
    var showStoryDialog by remember { mutableStateOf(false) }
    var viewingStory by remember { mutableStateOf<StoryItem?>(null) }

    // Call states (Audio & Video)
    var activeCallFriend by remember { mutableStateOf<MessengerFriend?>(null) }
    var activeCallType by remember { mutableStateOf("Audio Call") }

    // Vault & Job dialogs
    var showVaultDialog by remember { mutableStateOf(false) }
    var editingVault by remember { mutableStateOf<VaultEntry?>(null) }
    var selectedFolderForNew by remember { mutableStateOf("Identity (পরিচয়পত্র)") }

    var showJobDialog by remember { mutableStateOf(false) }
    var editingJob by remember { mutableStateOf<JobPost?>(null) }

    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val stories = remember {
        mutableStateListOf(
            StoryItem(1, "দীপু আহমেদ", "নতুন ভিডিও ও কাজের আপডেট লাইভ আছে।", "১০ মি. আগে", Color(0xFF087F4F)),
            StoryItem(2, "রফিকুল ইসলাম", "সিংগাইর ও ঢাকা রুটে গাড়ি ও ডেলিভারি রেডি।", "৪৫ মি. আগে", Color(0xFF0F766E)),
            StoryItem(3, "শাহাদাৎ হোসেন", "সকাল থেকে রাত পর্যন্ত টেকনিক্যাল সাপোর্ট চালু।", "২ ঘ. আগে", Color(0xFF1D4ED8))
        )
    }

    val friends = remember {
        mutableStateListOf(
            MessengerFriend(
                id = 1,
                name = "রফিকুল ইসলাম",
                initials = "রই",
                role = "ড্রাইভার ও লজিস্টিকস",
                area = "সিংগাইর",
                isOnline = true,
                lastDate = "০১ ডিসে ২০২৬",
                avatarColor = Color(0xFF087F4F),
                messages = mutableStateListOf(
                    ChatMessage(1, "আসসালামু আলাইকুম ভাই, কেমন আছেন?", false, "১০:১৫ AM"),
                    ChatMessage(2, "ওয়ালাইকুম আসসালাম, আলহামদুলিল্লাহ ভালো।", true, "১০:১৬ AM")
                )
            ),
            MessengerFriend(
                id = 2,
                name = "দীপু আহমেদ",
                initials = "দীআ",
                role = "কন্টেন্ট ও মিডিয়া",
                area = "মানিকগঞ্জ",
                isOnline = true,
                lastDate = "৩০ নভে ২০২৬",
                avatarColor = Color(0xFF0F766E),
                messages = mutableStateListOf(
                    ChatMessage(1, "নতুন স্ক্রিপ্ট ও ভিডিও ফাইল রেডি করেছি।", false, "গতকাল")
                )
            ),
            MessengerFriend(
                id = 3,
                name = "শাহাদাৎ হোসেন",
                initials = "শাহো",
                role = "শপ ও সার্ভিস",
                area = "রিয়াদ / ঢাকা",
                isOnline = true,
                lastDate = "২৮ নভে ২০২৬",
                avatarColor = Color(0xFF1E40AF),
                messages = mutableStateListOf(
                    ChatMessage(1, "কাজের হিসাবগুলো পাঠিয়ে দিয়েছি।", false, "২৮ নভে")
                )
            ),
            MessengerFriend(
                id = 4,
                name = "নুর ইসলাম",
                initials = "নুই",
                role = "স্টোর ম্যানেজার",
                area = "ঢাকা",
                isOnline = false,
                lastDate = "২৫ নভে ২০২৬",
                avatarColor = Color(0xFF6D28D9),
                messages = mutableStateListOf(
                    ChatMessage(1, "পরের সপ্তাহে কথা হবে ইনশাআল্লাহ।", false, "২৫ নভে")
                )
            )
        )
    }

    val folders = remember {
        listOf(
            "Identity (পরিচয়পত্র)",
            "Passport & Visa",
            "Driving License",
            "Land & Property (জমি-জমা)",
            "Banking",
            "My Devices"
        )
    }

    val vaultEntries = remember {
        mutableStateListOf(
            VaultEntry(1, "Passport & Visa", "পাসপোর্ট ও ভিসা নোট", "মেয়াদ ও রিনিউয়াল তথ্য সংরক্ষিত।"),
            VaultEntry(2, "Land & Property (জমি-জমা)", "জমি ও দলিল রেকর্ড", "খতিয়ান ও দাগ নম্বর সংরক্ষিত।")
        )
    }

    val jobs = remember {
        mutableStateListOf(
            JobPost(1, "Master Tailor Needed", "IP Tailors", "Dhaka / Singair", "৳28,000 / মাস", "অভিজ্ঞ দর্জি প্রয়োজন।"),
            JobPost(2, "ডেলিভারি ও অফিস সহকারী", "Shapla Work", "Manikganj", "৳900 / দিন", "দৈনিক কাজের সুযোগ।")
        )
    }

    if (!isLoggedIn) {
        ShaplaLoginScreen(
            onLoginSuccess = {
                isLoggedIn = true
                currentTab = "chats"
                activeChatFriendId = null
            }
        )
        return
    }

    // If user tapped a friend's name/profile in Messenger list, open full Messenger Chat Room
    val activeChatFriend = friends.find { it.id == activeChatFriendId }
    if (activeChatFriend != null) {
        MessengerChatRoomScreen(
            friend = activeChatFriend,
            onBack = { activeChatFriendId = null },
            onStartCall = { callType ->
                activeCallFriend = activeChatFriend
                activeCallType = callType
            },
            onSendMessage = { text, attachmentLabel ->
                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                val dateNow = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                val nextId = (activeChatFriend.messages.maxOfOrNull { it.id } ?: 0) + 1
                activeChatFriend.messages.add(
                    ChatMessage(
                        id = nextId,
                        text = text,
                        isFromMe = true,
                        timeLabel = timeNow,
                        attachmentType = attachmentLabel
                    )
                )
                val idx = friends.indexOfFirst { it.id == activeChatFriend.id }
                if (idx >= 0) {
                    friends[idx] = friends[idx].copy(lastDate = dateNow)
                }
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
                        if (activeFolder != null) {
                            IconButton(onClick = { activeFolder = null }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                            }
                        }
                        Text(
                            text = activeFolder ?: when (currentTab) {
                                "chats" -> "শাপলা মেসেঞ্জার (Chats)"
                                "vault" -> "শাপলা ভল্ট (Vault)"
                                "job" -> "জব ও কাজ (Jobs)"
                                else -> "সেটিংস ও প্রোফাইল"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (currentTab == "chats") {
                            TextButton(onClick = { showStoryDialog = true }) {
                                Text("+ স্টোরি", color = Color(0xFFA7F3D0), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                when {
                    activeFolder != null -> {
                        FloatingActionButton(
                            onClick = {
                                editingVault = null
                                selectedFolderForNew = activeFolder!!
                                showVaultDialog = true
                            },
                            containerColor = ShaplaGreen,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Item")
                        }
                    }
                    currentTab == "vault" -> {
                        FloatingActionButton(
                            onClick = {
                                editingVault = null
                                selectedFolderForNew = folders.first()
                                showVaultDialog = true
                            },
                            containerColor = ShaplaGreen,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Vault")
                        }
                    }
                    currentTab == "job" -> {
                        FloatingActionButton(
                            onClick = {
                                editingJob = null
                                showJobDialog = true
                            },
                            containerColor = ShaplaGreen,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Post Job")
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = CardBg) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Email, contentDescription = "Chats") },
                        label = { Text("মেসেঞ্জার") },
                        selected = currentTab == "chats" && activeFolder == null,
                        onClick = {
                            currentTab = "chats"
                            activeFolder = null
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Vault") },
                        label = { Text("ভল্ট") },
                        selected = currentTab == "vault" && activeFolder == null,
                        onClick = {
                            currentTab = "vault"
                            activeFolder = null
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Star, contentDescription = "Jobs") },
                        label = { Text("জব") },
                        selected = currentTab == "job" && activeFolder == null,
                        onClick = {
                            currentTab = "job"
                            activeFolder = null
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Settings") },
                        label = { Text("সেটিংস") },
                        selected = currentTab == "settings" && activeFolder == null,
                        onClick = {
                            currentTab = "settings"
                            activeFolder = null
                        }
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
                    placeholder = { Text("বন্ধু, মেসেজ, ফোল্ডার বা জব খুঁজুন...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBg,
                        unfocusedContainerColor = CardBg
                    )
                )

                when {
                    activeFolder != null -> {
                        val folderItems = vaultEntries.filter { it.folder == activeFolder }
                        VaultFolderItemsView(
                            items = folderItems,
                            onEdit = {
                                editingVault = it
                                showVaultDialog = true
                            },
                            onDelete = { id ->
                                vaultEntries.removeAll { it.id == id }
                                bannerMessage = "আইটেম ডিলিট করা হয়েছে।"
                            }
                        )
                    }

                    currentTab == "chats" -> {
                        MessengerInboxScreen(
                            stories = stories,
                            friends = friends,
                            searchQuery = searchQuery,
                            onAddStoryClick = { showStoryDialog = true },
                            onViewStory = { viewingStory = it },
                            onOpenFriendChat = { friend -> activeChatFriendId = friend.id }
                        )
                    }

                    currentTab == "vault" -> {
                        VaultFoldersListView(
                            folders = folders,
                            entries = vaultEntries,
                            searchQuery = searchQuery,
                            onOpenFolder = { activeFolder = it }
                        )
                    }

                    currentTab == "job" -> {
                        JobsListView(
                            jobs = jobs,
                            searchQuery = searchQuery,
                            onEdit = {
                                editingJob = it
                                showJobDialog = true
                            },
                            onDelete = { id ->
                                jobs.removeAll { it.id == id }
                                bannerMessage = "জব পোস্ট ডিলিট করা হয়েছে।"
                            },
                            onToggleApply = { id ->
                                val idx = jobs.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val cur = jobs[idx]
                                    jobs[idx] = cur.copy(applied = !cur.applied)
                                    bannerMessage = if (!cur.applied) "আবেদন পাঠানো হয়েছে।" else "আবেদন বাতিল করা হয়েছে।"
                                }
                            }
                        )
                    }

                    else -> {
                        SettingsAndAccountView(
                            onOpenFeedback = { showFeedbackDialog = true },
                            onOpenDeleteAccount = { showDeleteAccountDialog = true },
                            onLogout = {
                                isLoggedIn = false
                                activeChatFriendId = null
                                activeFolder = null
                            }
                        )
                    }
                }
            }
        }
    }

    // Active Audio / Video Call Overlay Dialog
    if (activeCallFriend != null) {
        val target = activeCallFriend!!
        var muted by remember { mutableStateOf(false) }
        var speaker by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { activeCallFriend = null },
            title = {
                Text(
                    text = "$activeCallType • ${target.name}",
                    fontWeight = FontWeight.Bold,
                    color = ShaplaGreen
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(target.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(target.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    }
                    Text(
                        text = if (target.isOnline) "অনলাইনে আছেন • রিং হচ্ছে..." else "সংযোগ করা হচ্ছে...",
                        color = Dark,
                        fontWeight = FontWeight.Medium
                    )
                    if (activeCallType == "Video Call") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("ভিডিও কল প্রিভিউ চালু আছে", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { muted = !muted }) {
                            Text(if (muted) "Unmute" else "Mute")
                        }
                        OutlinedButton(onClick = { speaker = !speaker }) {
                            Text(if (speaker) "Speaker" else "Phone")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        activeCallFriend = null
                        bannerMessage = "${target.name}-এর সাথে $activeCallType শেষ হয়েছে।"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("কল কাটুন")
                }
            }
        )
    }

    // Upload Story Dialog
    if (showStoryDialog) {
        var caption by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showStoryDialog = false },
            title = { Text("নতুন স্টোরি আপলোড করুন", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("স্টোরির লেখা লিখুন") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextId = (stories.maxOfOrNull { it.id } ?: 0) + 1
                        stories.add(
                            0,
                            StoryItem(
                                id = nextId,
                                authorName = "আপনি (ইস্রাফিল)",
                                caption = caption.ifBlank { "নতুন স্টোরি শেয়ার করা হয়েছে।" },
                                timeLabel = "এইমাত্র",
                                color = ShaplaDarkGreen
                            )
                        )
                        showStoryDialog = false
                        bannerMessage = "স্টোরি আপলোড হয়েছে!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) {
                    Text("আপলোড")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStoryDialog = false }) {
                    Text("বাতিল", color = Dark)
                }
            }
        )
    }

    // View Story Dialog
    if (viewingStory != null) {
        val story = viewingStory!!
        AlertDialog(
            onDismissRequest = { viewingStory = null },
            title = { Text(story.authorName, fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = story.color)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(story.caption, color = Color.White, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(story.timeLabel, color = Color(0xFFD1FAE5), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewingStory = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }

    if (showVaultDialog) {
        VaultDialog(
            folders = folders,
            existing = editingVault,
            initialFolder = editingVault?.folder ?: selectedFolderForNew,
            onDismiss = { showVaultDialog = false },
            onSave = { folder, title, details ->
                if (editingVault != null) {
                    val idx = vaultEntries.indexOfFirst { it.id == editingVault!!.id }
                    if (idx >= 0) {
                        vaultEntries[idx] = editingVault!!.copy(folder = folder, title = title, details = details)
                        bannerMessage = "এন্ট্রি এডিট করা হয়েছে।"
                    }
                } else {
                    val nextId = (vaultEntries.maxOfOrNull { it.id } ?: 0) + 1
                    vaultEntries.add(0, VaultEntry(nextId, folder, title.ifBlank { folder }, details))
                    bannerMessage = "নতুন এন্ট্রি যোগ হয়েছে।"
                }
                showVaultDialog = false
            }
        )
    }

    if (showJobDialog) {
        JobDialog(
            existing = editingJob,
            onDismiss = { showJobDialog = false },
            onSave = { title, company, location, pay, desc ->
                if (editingJob != null) {
                    val idx = jobs.indexOfFirst { it.id == editingJob!!.id }
                    if (idx >= 0) {
                        jobs[idx] = editingJob!!.copy(title = title, company = company, location = location, pay = pay, description = desc)
                        bannerMessage = "জব পোস্ট এডিট করা হয়েছে।"
                    }
                } else {
                    val nextId = (jobs.maxOfOrNull { it.id } ?: 0) + 1
                    jobs.add(0, JobPost(nextId, title.ifBlank { "নতুন জব" }, company, location, pay, desc))
                    bannerMessage = "নতুন জব পোস্ট প্রকাশ হয়েছে।"
                }
                showJobDialog = false
            }
        )
    }

    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("ফিডব্যাক পাঠান", color = ShaplaGreen, fontWeight = FontWeight.Bold) },
            text = {
                var fb by remember { mutableStateOf("") }
                OutlinedTextField(
                    value = fb,
                    onValueChange = { fb = it },
                    label = { Text("আপনার মতামত লিখুন") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFeedbackDialog = false
                        bannerMessage = "আপনার ফিডব্যাক গ্রহণ করা হয়েছে।"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) {
                    Text("পাঠান")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFeedbackDialog = false }) {
                    Text("বাতিল", color = Dark)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("অ্যাকাউন্ট ডিলিট", color = DangerRed, fontWeight = FontWeight.Bold) },
            text = { Text("আপনি কি নিশ্চিতভাবে অ্যাকাউন্ট ও স্থানীয় ডেটা ডিলিট করতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        friends.clear()
                        vaultEntries.clear()
                        jobs.clear()
                        isLoggedIn = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("ডিলিট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("বাতিল", color = Dark)
                }
            }
        )
    }
}

@Composable
fun MessengerInboxScreen(
    stories: List<StoryItem>,
    friends: List<MessengerFriend>,
    searchQuery: String,
    onAddStoryClick: () -> Unit,
    onViewStory: (StoryItem) -> Unit,
    onOpenFriendChat: (MessengerFriend) -> Unit
) {
    val filteredFriends = friends.filter {
        searchQuery.isBlank() ||
            it.name.contains(searchQuery, true) ||
            it.messages.any { m -> m.text.contains(searchQuery, true) }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Horizontal Circular Profile & Stories Row (like Messenger top bar)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clickable { onAddStoryClick() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(CardBg)
                                .border(2.dp, ShaplaGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Story", tint = ShaplaGreen)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("আপনার স্টোরি", fontSize = 11.sp, color = Dark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                items(friends, key = { "active_${it.id}" }) { friend ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clickable { onOpenFriendChat(friend) }
                    ) {
                        Box(modifier = Modifier.size(56.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(friend.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(friend.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            if (friend.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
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

        // Story Highlights Row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                items(stories, key = { "story_${it.id}" }) { story ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = story.color,
                        modifier = Modifier.clickable { onViewStory(story) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("স্টোরি: ${story.authorName}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Messenger Conversation List: Left circular avatar, Middle name & last message, Right date
        items(filteredFriends, key = { it.id }) { friend ->
            val lastMsg = friend.messages.lastOrNull()?.text ?: "কথোপকথন শুরু করুন"
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenFriendChat(friend) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left circular profile picture + online dot
                    Box(modifier = Modifier.size(52.dp)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(friend.avatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(friend.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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

                    Spacer(modifier = Modifier.width(12.dp))

                    // Middle Name & Last Message
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = friend.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Dark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = lastMsg,
                            fontSize = 13.sp,
                            color = Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Right Date & Online Label
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = friend.lastDate,
                            fontSize = 11.sp,
                            color = Muted,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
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
    onSendMessage: (String, String?) -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var showCallMenu by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileLabel = uri.lastPathSegment ?: "ফাইল সংযুক্ত"
            onSendMessage("ফাইল/ছবি পাঠানো হয়েছে: $fileLabel", "Attachment")
        }
    }

    LaunchedEffect(friend.messages.size) {
        if (friend.messages.isNotEmpty()) {
            listState.scrollToItem(friend.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = CardBg,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ShaplaGreen)
                    }

                    // Friend circular avatar + online indicator
                    Box(modifier = Modifier.size(42.dp)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(friend.avatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(friend.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        if (friend.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(OnlineGreen)
                                    .border(2.dp, CardBg, CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(friend.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Dark)
                        Text(
                            text = if (friend.isOnline) "এখন অনলাইনে আছেন" else "সর্বশেষ সক্রিয়: ${friend.lastDate}",
                            fontSize = 12.sp,
                            color = if (friend.isOnline) OnlineGreen else Muted
                        )
                    }

                    // Top-Right Call Icon opening Video Call & Audio Call tab/menu
                    Box {
                        IconButton(onClick = { showCallMenu = true }) {
                            Icon(Icons.Default.Call, contentDescription = "Call Options", tint = ShaplaGreen)
                        }
                        DropdownMenu(
                            expanded = showCallMenu,
                            onDismissRequest = { showCallMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("ভিডিও কল (Video Call)", fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showCallMenu = false
                                    onStartCall("Video Call")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("অডিও কল (Audio Call)", fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showCallMenu = false
                                    onStartCall("Audio Call")
                                }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = CardBg,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                    if (isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFECFDF5))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ভয়েস মেসেজ রেকর্ড হচ্ছে...", color = ShaplaDarkGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row {
                                TextButton(onClick = { isRecordingVoice = false }) {
                                    Text("বাতিল", color = DangerRed)
                                }
                                Button(
                                    onClick = {
                                        isRecordingVoice = false
                                        onSendMessage("ভয়েস মেসেজ (০:০৮)", "Voice")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                                ) {
                                    Text("পাঠান")
                                }
                            }
                        }
                    }

                    // Bottom bar: Left (+) button, Unlimited Message Box, Voice Message & Send buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showAttachmentSheet = true },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE7EFEA))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Attachments", tint = ShaplaGreen)
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("মেসেজ লিখুন...") },
                            shape = RoundedCornerShape(22.dp),
                            maxLines = 4
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        if (messageInput.isBlank()) {
                            IconButton(
                                onClick = { isRecordingVoice = !isRecordingVoice },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(ShaplaGreen)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Voice Message", tint = Color.White)
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val clean = messageInput.trim()
                                    if (clean.isNotEmpty()) {
                                        onSendMessage(clean, null)
                                        messageInput = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(ShaplaGreen)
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
                            Text(
                                text = msg.text,
                                color = if (msg.isFromMe) Color.White else Dark,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = msg.timeLabel,
                                color = if (msg.isFromMe) Color(0xFFD1FAE5) else Muted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom-Left (+) Plus Button Options: Photo, Gallery, Camera, File, Location
    if (showAttachmentSheet) {
        AlertDialog(
            onDismissRequest = { showAttachmentSheet = false },
            title = { Text("সংযুক্ত করুন", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ListItem(
                        headlineContent = { Text("ফটো ও গ্যালারি (Photo & Gallery)") },
                        leadingContent = { Icon(Icons.Default.Star, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable {
                            showAttachmentSheet = false
                            mediaPicker.launch("image/*")
                        }
                    )
                    ListItem(
                        headlineContent = { Text("ক্যামেরা (Camera)") },
                        leadingContent = { Icon(Icons.Default.AccountCircle, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable {
                            showAttachmentSheet = false
                            onSendMessage("ক্যামেরা ফটো পাঠানো হয়েছে", "Camera")
                        }
                    )
                    ListItem(
                        headlineContent = { Text("ফাইল ও ডকুমেন্ট (File)") },
                        leadingContent = { Icon(Icons.Default.List, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable {
                            showAttachmentSheet = false
                            mediaPicker.launch("*/*")
                        }
                    )
                    ListItem(
                        headlineContent = { Text("লোকেশন (Current Location)") },
                        leadingContent = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = ShaplaGreen) },
                        modifier = Modifier.clickable {
                            showAttachmentSheet = false
                            onSendMessage("লাইভ লোকেশন শেয়ার করা হয়েছে", "Location")
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAttachmentSheet = false }) {
                    Text("বন্ধ করুন", color = Dark)
                }
            }
        )
    }
}

@Composable
fun VaultFoldersListView(
    folders: List<String>,
    entries: List<VaultEntry>,
    searchQuery: String,
    onOpenFolder: (String) -> Unit
) {
    val visible = folders.filter { searchQuery.isBlank() || it.contains(searchQuery, true) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(visible) { folder ->
            val count = entries.count { it.folder == folder }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenFolder(folder) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(folder, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Dark)
                    Text("$count আইটেম →", color = ShaplaGreen, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun VaultFolderItemsView(
    items: List<VaultEntry>,
    onEdit: (VaultEntry) -> Unit,
    onDelete: (Int) -> Unit
) {
    if (items.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Text("এই ফোল্ডারে কোনো তথ্য নেই। নিচের + বাটনে চাপ দিন।", modifier = Modifier.padding(18.dp), color = Muted)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.id }) { item ->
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
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Dark, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onEdit(item) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ShaplaGreen)
                            }
                            IconButton(onClick = { onDelete(item.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                            }
                        }
                        Text(item.details, fontSize = 14.sp, color = Muted)
                    }
                }
            }
        }
    }
}

@Composable
fun JobsListView(
    jobs: List<JobPost>,
    searchQuery: String,
    onEdit: (JobPost) -> Unit,
    onDelete: (Int) -> Unit,
    onToggleApply: (Int) -> Unit
) {
    val visible = jobs.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, true) || it.location.contains(searchQuery, true)
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(visible, key = { it.id }) { job ->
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
                            Text(job.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Dark)
                            Text("${job.company} • ${job.location}", fontSize = 12.sp, color = Muted)
                        }
                        IconButton(onClick = { onEdit(job) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ShaplaGreen)
                        }
                        IconButton(onClick = { onDelete(job.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                        }
                    }
                    Text(job.pay, fontWeight = FontWeight.Bold, color = ShaplaGreen, fontSize = 14.sp)
                    Text(job.description, fontSize = 13.sp, color = Dark)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onToggleApply(job.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = if (job.applied) Dark else ShaplaGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (job.applied) "আবেদন করা হয়েছে" else "আবেদন করুন")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsAndAccountView(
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
                    Text("শাপলা মেসেঞ্জার ও সিকিউর ভল্ট", fontSize = 13.sp, color = Muted)
                }
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenFeedback() },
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
            ) {
                Text("লগ আউট")
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDeleteAccount() },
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
fun VaultDialog(
    folders: List<String>,
    existing: VaultEntry?,
    initialFolder: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var folder by remember { mutableStateOf(initialFolder) }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var details by remember { mutableStateOf(existing?.details ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing != null) "এন্ট্রি এডিট" else "নতুন ভল্ট এন্ট্রি", color = ShaplaGreen, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                folders.take(4).forEach { f ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { folder = f }
                    ) {
                        RadioButton(selected = folder == f, onClick = { folder = f })
                        Text(f, fontSize = 13.sp)
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("শিরোনাম") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("বিস্তারিত") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(folder, title, details) }, colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)) {
                Text("সেভ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = Dark) }
        }
    )
}

@Composable
fun JobDialog(
    existing: JobPost?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var company by remember { mutableStateOf(existing?.company ?: "") }
    var location by remember { mutableStateOf(existing?.location ?: "") }
    var pay by remember { mutableStateOf(existing?.pay ?: "") }
    var desc by remember { mutableStateOf(existing?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing != null) "জব এডিট" else "নতুন জব পোস্ট", color = ShaplaGreen, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("কাজের নাম") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("প্রতিষ্ঠান") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("লোকেশন") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pay, onValueChange = { pay = it }, label = { Text("বেতন") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("বিবরণ") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, company, location, pay, desc) }, colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)) {
                Text("পোস্ট")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = Dark) }
        }
    )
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
                    onValueChange = {
                        phone = it.filter { ch -> ch.isDigit() }.take(10)
                        message = ""
                    },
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) {
                    Text("OTP-এর জন্য এগিয়ে যান", fontSize = 16.sp)
                }
            } else {
                Text(text = "+880 $phone", color = ShaplaGreen, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = otp,
                    onValueChange = {
                        otp = it.filter { ch -> ch.isDigit() }.take(6)
                        message = ""
                    },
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
                        if (otp == "123456" || otp.length == 6) {
                            onLoginSuccess()
                        } else {
                            message = "সঠিক ওটিপি দিন (123456)"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
                ) {
                    Text("OTP যাচাই করুন", fontSize = 17.sp)
                }
                TextButton(
                    onClick = {
                        otpMode = false
                        otp = ""
                        message = ""
                    }
                ) {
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
