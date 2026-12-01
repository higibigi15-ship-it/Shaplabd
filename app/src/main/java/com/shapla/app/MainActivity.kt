package com.shapla.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ShaplaGreen = Color(0xFF087F4F)
private val Background = Color(0xFFF4F9F5)
private val Dark = Color(0xFF292929)
private val CardBg = Color(0xFFFFFFFF)
private val DangerRed = Color(0xFFC62828)

data class VaultPostItem(
    val id: Int,
    val folder: String,
    val title: String,
    val note: String,
    val attachmentName: String? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ShaplaMainApp()
            }
        }
    }
}

@Composable
fun ShaplaLogo(modifier: Modifier = Modifier) {
    Text(
        text = "❀",
        modifier = modifier,
        fontSize = 64.sp,
        color = ShaplaGreen
    )
}

@Composable
fun ShaplaMainApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf("home") }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf("") }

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

    val posts = remember {
        mutableStateListOf(
            VaultPostItem(
                id = 1,
                folder = "Passport & Visa",
                title = "পাসপোর্ট ও ভিসা আপডেট",
                note = "পাসপোর্ট ও কাজের ভিসার প্রয়োজনীয় নোট সংরক্ষণের জন্য প্রস্তুত।"
            ),
            VaultPostItem(
                id = 2,
                folder = "Land & Property (জমি-জমা)",
                title = "জমি-জমা ও দলিল নোট",
                note = "খতিয়ান, দাগ ও দলিল সংক্রান্ত তথ্য এখানে পোস্ট করে রাখা যাবে।"
            )
        )
    }

    if (!isLoggedIn) {
        ShaplaLoginScreen(
            onLoginSuccess = {
                isLoggedIn = true
                currentTab = "home"
                selectedFolder = null
                statusBanner = "স্বাগতম! শাপলা ভল্টে প্রবেশ করেছেন।"
            }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = selectedFolder ?: when (currentTab) {
                                "home" -> "শাপলা — ফিড ও ফোল্ডার"
                                "vault" -> "শাপলা — সিকিউর ভল্ট"
                                else -> "শাপলা — প্রোফাইল ও সেটিংস"
                            },
                            fontWeight = FontWeight.Bold,
                            color = ShaplaGreen,
                            fontSize = 18.sp
                        )
                    },
                    navigationIcon = {
                        if (selectedFolder != null) {
                            TextButton(onClick = { selectedFolder = null }) {
                                Text("← ফিরে যান", color = ShaplaGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBg)
                )
            },
            floatingActionButton = {
                if (currentTab != "profile") {
                    FloatingActionButton(
                        onClick = { showCreatePostDialog = true },
                        containerColor = ShaplaGreen,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "নতুন পোস্ট")
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = CardBg) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("হোম") },
                        selected = currentTab == "home" && selectedFolder == null,
                        onClick = {
                            currentTab = "home"
                            selectedFolder = null
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Vault") },
                        label = { Text("ভল্ট") },
                        selected = currentTab == "vault" && selectedFolder == null,
                        onClick = {
                            currentTab = "vault"
                            selectedFolder = null
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("প্রোফাইল") },
                        selected = currentTab == "profile" && selectedFolder == null,
                        onClick = {
                            currentTab = "profile"
                            selectedFolder = null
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
                    .padding(16.dp)
            ) {
                if (statusBanner.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE1F3EA))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ShaplaGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = statusBanner,
                                color = Dark,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { statusBanner = "" }) {
                                Text("ঠিক আছে", color = ShaplaGreen)
                            }
                        }
                    }
                }

                when {
                    selectedFolder != null -> {
                        FolderDetailSection(
                            folderName = selectedFolder!!,
                            itemsList = posts.filter { it.folder == selectedFolder },
                            onOpenCreatePost = { showCreatePostDialog = true },
                            onDeleteItem = { itemId ->
                                posts.removeAll { it.id == itemId }
                                statusBanner = "আইটেমটি মুছে ফেলা হয়েছে।"
                            }
                        )
                    }

                    currentTab == "home" -> {
                        HomeFeedAndFoldersSection(
                            folders = folders,
                            posts = posts,
                            onFolderClick = { folder -> selectedFolder = folder },
                            onOpenCreatePost = { showCreatePostDialog = true },
                            onDeleteItem = { itemId ->
                                posts.removeAll { it.id == itemId }
                                statusBanner = "পোস্ট মুছে ফেলা হয়েছে।"
                            }
                        )
                    }

                    currentTab == "vault" -> {
                        VaultFoldersSection(
                            folders = folders,
                            posts = posts,
                            onFolderClick = { folder -> selectedFolder = folder }
                        )
                    }

                    else -> {
                        ProfileActionsSection(
                            onOpenFeedback = { showFeedbackDialog = true },
                            onOpenDeleteAccount = { showDeleteAccountDialog = true },
                            onLogout = {
                                isLoggedIn = false
                                statusBanner = ""
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCreatePostDialog) {
        CreateVaultPostDialog(
            folders = folders,
            initialFolder = selectedFolder ?: folders.first(),
            onDismiss = { showCreatePostDialog = false },
            onSave = { chosenFolder, title, note, fileLabel ->
                val nextId = (posts.maxOfOrNull { it.id } ?: 0) + 1
                posts.add(
                    0,
                    VaultPostItem(
                        id = nextId,
                        folder = chosenFolder,
                        title = title.ifBlank { "$chosenFolder এন্ট্রি" },
                        note = note.ifBlank { "নতুন তথ্য সংরক্ষণ করা হয়েছে।" },
                        attachmentName = fileLabel
                    )
                )
                showCreatePostDialog = false
                statusBanner = "$chosenFolder ফোল্ডারে নতুন পোস্ট/তথ্য যুক্ত হয়েছে।"
            }
        )
    }

    if (showFeedbackDialog) {
        FeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSubmit = { feedbackText ->
                showFeedbackDialog = false
                statusBanner = "আপনার ফিডব্যাক গ্রহণ করা হয়েছে: \"$feedbackText\""
            }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountDialog(
            onDismiss = { showDeleteAccountDialog = false },
            onConfirmDelete = {
                showDeleteAccountDialog = false
                posts.clear()
                isLoggedIn = false
            }
        )
    }
}

@Composable
fun HomeFeedAndFoldersSection(
    folders: List<String>,
    posts: List<VaultPostItem>,
    onFolderClick: (String) -> Unit,
    onOpenCreatePost: () -> Unit,
    onDeleteItem: (Int) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "আপনার ভল্টে কী যুক্ত করতে চান?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Dark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ফোল্ডার বেছে নিন অথবা নতুন পোস্ট/ডকুমেন্ট নোট তৈরি করুন।",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenCreatePost,
                        colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন পোস্ট / তথ্য যোগ করুন")
                    }
                }
            }
        }

        item {
            Text(
                text = "ফোল্ডারসমূহ",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ShaplaGreen
            )
        }

        items(folders) { folder ->
            val count = posts.count { it.folder == folder }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFolderClick(folder) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.List, contentDescription = null, tint = ShaplaGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = folder, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Dark)
                    }
                    Text(
                        text = "$count টি",
                        color = ShaplaGreen,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "সাম্প্রতিক পোস্ট ও রেকর্ড",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ShaplaGreen
            )
        }

        items(posts, key = { it.id }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.folder,
                            color = ShaplaGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { onDeleteItem(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = DangerRed)
                        }
                    }
                    Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Dark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = item.note, fontSize = 14.sp, color = Dark)
                    if (item.attachmentName != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "সংযুক্ত ফাইল: ${item.attachmentName}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VaultFoldersSection(
    folders: List<String>,
    posts: List<VaultPostItem>,
    onFolderClick: (String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                text = "ভল্ট ফোল্ডার ইন্টারফেস",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ShaplaGreen
            )
            Text(
                text = "যেকোনো ফোল্ডারে ক্লিক করে ভেতরের তথ্য দেখুন বা নতুন এন্ট্রি যোগ করুন।",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
        items(folders) { folder ->
            val count = posts.count { it.folder == folder }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFolderClick(folder) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = folder, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Dark)
                    Text(text = "$count আইটেম", color = ShaplaGreen, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun FolderDetailSection(
    folderName: String,
    itemsList: List<VaultPostItem>,
    onOpenCreatePost: () -> Unit,
    onDeleteItem: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = folderName,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Dark,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onOpenCreatePost,
                colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("যোগ করুন")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (itemsList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Text(
                    text = "এই ফোল্ডারে এখনো কোনো তথ্য বা পোস্ট নেই। 'যোগ করুন' বাটনে চাপ দিন।",
                    modifier = Modifier.padding(20.dp),
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(itemsList, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Dark)
                                IconButton(onClick = { onDeleteItem(item.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = DangerRed)
                                }
                            }
                            Text(text = item.note, fontSize = 14.sp, color = Dark)
                            if (item.attachmentName != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "ফাইল: ${item.attachmentName}", fontSize = 12.sp, color = ShaplaGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileActionsSection(
    onOpenFeedback: () -> Unit,
    onOpenDeleteAccount: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = ShaplaGreen,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(text = "মোঃ ইস্রাফিল হোসাইন", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Dark)
                    Text(text = "শাপলা সিকিউর ভল্ট অ্যাকাউন্ট", fontSize = 13.sp, color = Color.Gray)
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenFeedback() },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Send, contentDescription = null, tint = ShaplaGreen)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "ফিডব্যাক পাঠান", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Dark)
                    Text(text = "অ্যাপের উন্নতি বা নতুন ফিচারের মতামত দিন", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("লগ আউট করুন")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenDeleteAccount() },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "অ্যাকাউন্ট ডিলিট করুন",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DangerRed
                    )
                    Text(
                        text = "অ্যাকাউন্ট ও সংরক্ষিত ডেটা মুছে ফেলার অপশন",
                        fontSize = 12.sp,
                        color = Dark
                    )
                }
            }
        }
    }
}

@Composable
fun CreateVaultPostDialog(
    folders: List<String>,
    initialFolder: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?) -> Unit
) {
    var chosenFolder by remember { mutableStateOf(initialFolder) }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedFileName by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedFileName = uri.lastPathSegment ?: "selected_file"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন পোস্ট / তথ্য যুক্ত করুন", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ফোল্ডার নির্বাচন করুন:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                folders.take(3).forEach { folder ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { chosenFolder = folder }
                    ) {
                        RadioButton(
                            selected = chosenFolder == folder,
                            onClick = { chosenFolder = folder }
                        )
                        Text(text = folder, fontSize = 13.sp)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("শিরোনাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("বিস্তারিত বা নোট") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { filePicker.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedFileName ?: "ফাইল / ছবি নির্বাচন করুন")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(chosenFolder, title, note, selectedFileName) },
                colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
            ) {
                Text("পোস্ট / সেভ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = Dark)
            }
        }
    )
}

@Composable
fun FeedbackDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var feedbackText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ফিডব্যাক পাঠান", fontWeight = FontWeight.Bold, color = ShaplaGreen) },
        text = {
            OutlinedTextField(
                value = feedbackText,
                onValueChange = { feedbackText = it },
                label = { Text("আপনার মতামত লিখুন") },
                placeholder = { Text("অ্যাপ নিয়ে আপনার পরামর্শ বা সমস্যা লিখুন...") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (feedbackText.isNotBlank()) {
                        onSubmit(feedbackText.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ShaplaGreen)
            ) {
                Text("পাঠান")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন", color = Dark)
            }
        }
    )
}

@Composable
fun DeleteAccountDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("অ্যাকাউন্ট ডিলিট নিশ্চিত করুন", fontWeight = FontWeight.Bold, color = DangerRed) },
        text = {
            Text(
                text = "আপনি কি নিশ্চিতভাবে অ্যাকাউন্ট এবং স্থানীয় সেশন ডেটা মুছে ফেলতে চান? এটি পূর্বাবস্থায় ফেরানো যাবে না।",
                fontSize = 14.sp,
                color = Dark
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
            ) {
                Text("ডিলিট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = Dark)
            }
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
            ShaplaLogo()
            Text(
                text = "শাপলা",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = ShaplaGreen
            )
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
                    Text(text = "OTP-এর জন্য এগিয়ে যান", fontSize = 16.sp)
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
                    Text(text = "OTP যাচাই করুন", fontSize = 17.sp)
                }
                TextButton(
                    onClick = {
                        otpMode = false
                        otp = ""
                        message = ""
                    }
                ) {
                    Text(text = "নম্বর পরিবর্তন করুন", color = ShaplaGreen)
                }
            }

            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    color = ShaplaGreen,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
            Text(text = "Designed & Owned by", color = Color.Gray, fontSize = 12.sp)
            Text(text = "মোঃ ইস্রাফিল হোসাইন", color = Color.Gray, fontSize = 13.sp)
        }
    }
}
