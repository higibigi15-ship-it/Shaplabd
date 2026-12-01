package com.shapla.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BrandBlue = Color(0xFF1877F2)
private val ShaplaGreen = Color(0xFF087F4F)
private val ShaplaRose = Color(0xFFF43F5E)
private val ShaplaCrimson = Color(0xFFE11D48)
private val ShaplaGold = Color(0xFFFACC15)
private val OnlineGreen = Color(0xFF31A24C)
private val PureWhite = Color(0xFFFFFFFF)
private val SoftGray = Color(0xFFF0F2F5)
private val BorderGray = Color(0xFFE4E6EB)
private val UnreadBlue = Color(0xFFE7F3FF)
private val InkBlack = Color(0xFF050505)
private val InkMuted = Color(0xFF65676B)
private val DangerRed = Color(0xFFE41E3F)

enum class MsgKind { TEXT, IMAGE, VOICE, REEL, FILE }

data class AppMessage(
    val id: Int,
    val text: String,
    val isFromMe: Boolean,
    val time: String,
    val kind: MsgKind = MsgKind.TEXT,
    val mediaPath: String? = null,
    val durationSec: Int = 0
)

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
    val imagePath: String? = null,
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
    val section: String,
    val actors: String,
    val action: String,
    val quote: String,
    val timeAgo: String,
    val type: String,
    val isUnread: Boolean = true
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

private fun makeInitials(name: String): String {
    val clean = name.trim()
    if (clean.isEmpty()) return "SU"
    val parts = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
    return if (parts.size >= 2) {
        (parts[0].take(1) + parts[1].take(1)).uppercase(Locale.getDefault())
    } else {
        clean.take(2).uppercase(Locale.getDefault())
    }
}

private fun loadBitmapFromPath(path: String?): Bitmap? {
    if (path.isNullOrBlank()) return null
    return try {
        val f = File(path)
        if (!f.exists()) null else BitmapFactory.decodeFile(f.absolutePath)
    } catch (_: Exception) {
        null
    }
}

private fun saveUriToLocalFile(context: Context, uri: Uri, prefix: String): String? {
    return try {
        val dir = File(context.filesDir, "shapla_media").apply { mkdirs() }
        val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        if (outFile.exists() && outFile.length() > 0L) outFile.absolutePath else null
    } catch (_: Exception) {
        null
    }
}

private fun saveEditedBitmap(context: Context, bitmap: Bitmap, rotateDeg: Float, cropSquare: Boolean): String? {
    return try {
        val rotated = if (rotateDeg % 360f != 0f) {
            val matrix = Matrix().apply { postRotate(rotateDeg) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } else {
            bitmap
        }
        val finalBmp = if (cropSquare) {
            val side = minOf(rotated.width, rotated.height)
            val x = ((rotated.width - side) / 2).coerceAtLeast(0)
            val y = ((rotated.height - side) / 2).coerceAtLeast(0)
            Bitmap.createBitmap(rotated, x, y, side, side)
        } else {
            rotated
        }
        val dir = File(context.filesDir, "shapla_media").apply { mkdirs() }
        val outFile = File(dir, "edited_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            finalBmp.compress(Bitmap.CompressFormat.JPEG, 90, fos)
        }
        outFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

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
fun ShaplaLotusLogo(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(PureWhite)
            .border(1.dp, BorderGray, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.14f)) {
            val w = this.size.width
            val h = this.size.height

            val leaf = Path().apply {
                moveTo(w * 0.12f, h * 0.74f)
                quadraticBezierTo(w * 0.50f, h * 0.96f, w * 0.88f, h * 0.74f)
                lineTo(w * 0.50f, h * 0.84f)
                close()
            }
            drawPath(path = leaf, color = ShaplaGreen)

            val leftPetal = Path().apply {
                moveTo(w * 0.50f, h * 0.72f)
                cubicTo(w * 0.18f, h * 0.68f, w * 0.10f, h * 0.42f, w * 0.22f, h * 0.26f)
                cubicTo(w * 0.36f, h * 0.34f, w * 0.44f, h * 0.52f, w * 0.50f, h * 0.72f)
                close()
            }
            drawPath(path = leftPetal, color = ShaplaCrimson)

            val rightPetal = Path().apply {
                moveTo(w * 0.50f, h * 0.72f)
                cubicTo(w * 0.82f, h * 0.68f, w * 0.90f, h * 0.42f, w * 0.78f, h * 0.26f)
                cubicTo(w * 0.64f, h * 0.34f, w * 0.56f, h * 0.52f, w * 0.50f, h * 0.72f)
                close()
            }
            drawPath(path = rightPetal, color = ShaplaCrimson)

            val centerPetal = Path().apply {
                moveTo(w * 0.50f, h * 0.72f)
                cubicTo(w * 0.30f, h * 0.50f, w * 0.34f, h * 0.18f, w * 0.50f, h * 0.08f)
                cubicTo(w * 0.66f, h * 0.18f, w * 0.70f, h * 0.50f, w * 0.50f, h * 0.72f)
                close()
            }
            drawPath(path = centerPetal, color = ShaplaRose)

            drawCircle(
                color = ShaplaGold,
                radius = w * 0.075f,
                center = Offset(w * 0.50f, h * 0.60f)
            )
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
fun ZoomablePhotoDialog(
    imagePath: String,
    caption: String = "",
    onDismiss: () -> Unit
) {
    val bmp = remember(imagePath) { loadBitmapFromPath(imagePath) }
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 5f)
                        scale = nextScale
                        if (nextScale > 1f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                }
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Zoomable Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "${String.format(Locale.getDefault(), "%.1f", scale)}x • Pinch / Drag",
                        color = PureWhite,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (scale > 1f) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.clickable {
                                scale = 1f
                                offsetX = 0f
                                offsetY = 0f
                            }
                        ) {
                            Text(
                                text = "Reset",
                                color = PureWhite,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = PureWhite)
                    }
                }
            }

            if (caption.isNotBlank()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .align(Alignment.BottomCenter)
                ) {
                    Text(
                        text = caption,
                        color = PureWhite,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PhotoCropEditDialogWithContext(
    context: Context,
    sourcePath: String,
    title: String = "ছবি ক্রপ ও এডিট",
    onCancel: () -> Unit,
    onConfirmPath: (String) -> Unit
) {
    val originalBmp = remember(sourcePath) { loadBitmapFromPath(sourcePath) }
    var rotateDeg by remember { mutableStateOf(0f) }
    var cropSquare by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onCancel) {
                        Text("বাতিল", color = InkMuted, fontWeight = FontWeight.Bold)
                    }
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = InkBlack)
                    Button(
                        onClick = {
                            val saved = if (originalBmp != null) {
                                saveEditedBitmap(context, originalBmp, rotateDeg, cropSquare)
                            } else {
                                null
                            }
                            onConfirmPath(saved ?: sourcePath)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) {
                        Text("ব্যবহার করুন")
                    }
                }
                HorizontalDivider(color = BorderGray)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(SoftGray)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (originalBmp != null) {
                        Image(
                            bitmap = originalBmp.asImageBitmap(),
                            contentDescription = "Preview",
                            contentScale = if (cropSquare) ContentScale.Crop else ContentScale.Fit,
                            modifier = Modifier
                                .size(if (cropSquare) 260.dp else 300.dp)
                                .clip(if (cropSquare) RoundedCornerShape(16.dp) else RoundedCornerShape(8.dp))
                                .graphicsLayer(rotationZ = rotateDeg)
                        )
                    }
                }

                HorizontalDivider(color = BorderGray)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(onClick = { rotateDeg = (rotateDeg + 90f) % 360f }) {
                        Text("↻ Rotate 90°", color = InkBlack)
                    }
                    OutlinedButton(onClick = { cropSquare = !cropSquare }) {
                        Text(if (cropSquare) "✂ Square: ON" else "✂ Crop 1:1", color = if (cropSquare) BrandBlue else InkBlack)
                    }
                }
            }
        }
    }
}

@Composable
fun ShaplaCompleteApp(context: Context) {
    val authPrefs = remember { context.getSharedPreferences("shapla_session", Context.MODE_PRIVATE) }
    var isLoggedIn by remember { mutableStateOf(authPrefs.getBoolean("logged_in", false)) }

    val profilePrefs = remember { context.getSharedPreferences("shapla_creator_profile", Context.MODE_PRIVATE) }
    var userName by remember {
        mutableStateOf(
            (profilePrefs.getString("name", "") ?: "").ifBlank {
                if ((authPrefs.getString("user_name", "") ?: "").isNotBlank()) {
                    authPrefs.getString("user_name", "")!!
                } else {
                    "Shapla User"
                }
            }
        )
    }

    val langPrefs = remember { context.getSharedPreferences("shapla_lang", Context.MODE_PRIVATE) }
    var appLang by remember { mutableStateOf(langPrefs.getString("lang", "bn") ?: "bn") }
    fun setLanguage(code: String) {
        langPrefs.edit().putString("lang", code).apply()
        appLang = code
    }

    val settingsPrefs = remember { context.getSharedPreferences("shapla_full_settings", Context.MODE_PRIVATE) }
    var privateAccount by remember { mutableStateOf(settingsPrefs.getBoolean("private_account", false)) }
    var onlineStatusVisible by remember { mutableStateOf(settingsPrefs.getBoolean("online_visible", true)) }
    var pushAlertsEnabled by remember { mutableStateOf(settingsPrefs.getBoolean("push_alerts", true)) }
    var voiceSoundEnabled by remember { mutableStateOf(settingsPrefs.getBoolean("voice_sound", true)) }
    var autoPlayMedia by remember { mutableStateOf(settingsPrefs.getBoolean("autoplay_media", true)) }
    var dataSaverMode by remember { mutableStateOf(settingsPrefs.getBoolean("data_saver", false)) }
    var defaultPostPrivacy by remember { mutableStateOf(settingsPrefs.getString("post_privacy", "Public") ?: "Public") }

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

    var draftAudio by remember { mutableStateOf("Original Audio") }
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
    var zoomedImagePath by remember { mutableStateOf<String?>(null) }
    var zoomedImageCaption by remember { mutableStateOf("") }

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
            AppReel(1, "Shapla Community", "শুধু বয়স হলেই তো আর বুদ্ধি বাড়ে না", "14.2K", "Original Audio", isAiLabeled = true),
            AppReel(2, "শেষ ঠিকানা", "একমাত্র গ্রামে থাকলেই বিশুদ্ধ বাতাস পাওয়া যায়", "9.8K", "Village Flute"),
            AppReel(3, "লোকগান ও জীবন", "মাটির দেহ একদিন মাটিতেই মিশে যাবে", "21K", "Baul Folk")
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
                comments = mutableListOf("খুব সুন্দর!"),
                sharesCount = 3
            ),
            AppPost(
                id = 2,
                author = "শাপলা কমিউনিটি",
                initials = "SC",
                avatarColor = ShaplaGreen,
                timeAgo = "1h",
                isFollowing = true,
                isOnline = true,
                isAiLabeled = true,
                caption = "শুধু বয়স হলেই তো আর বুদ্ধি বাড়ে না",
                mediaSummary = "স্থানীয় বাজার, গল্প ও প্রতিদিনের অনুপ্রেরণা",
                likesCount = 142,
                comments = mutableListOf("একদম ঠিক কথা!", "দারুণ হয়েছে।"),
                sharesCount = 15
            )
        )
    }

    val alerts = remember {
        mutableStateListOf(
            AppAlert(1, "New", "Anik Maity and 4 others", "like a reel:", "\"একমাত্র গ্রামে থাকলেই বিশুদ্ধ বাতাস...\"", "2h", "like", true),
            AppAlert(2, "New", "Tarek Ahmed, Mayabit Ami and 7 other people", "like a reel:", "\"বাচ্চাদের স্কুলে নিয়ে যাবেন এবং সাথে...\"", "17m", "like", true),
            AppAlert(3, "New", "সালমান সরদার and Hasan Hasan", "like a reel:", "\"মাটির দেহ একদিন মাটিতেই মিশে যাবে...\"", "2h", "like", true),
            AppAlert(4, "New", "Shahin Ahmed Hadi and Sohag Bepary", "like a reel:", "\"শুধু বয়স হলেই তো আর বুদ্ধি বাড়ে না\".", "44m", "like", true),
            AppAlert(5, "New", "Your reel is ready to view.", "Share with your followers.", "", "1h", "reel", true),
            AppAlert(6, "New", "Shapla", "welcomes you to your creator space.", "", "1h", "page", true),
            AppAlert(7, "Earlier", "Your reel is ready to view.", "Reach new viewers on public feed.", "", "1d", "reel", false)
        )
    }

    val threads = remember {
        mutableStateListOf(
            AppChatThread(1, "দক্ষিণ ধল্লা যুব সংঘ", "দধ", null, "6 new messages", "4:08 PM", true, 6, ShaplaGreen, mutableStateListOf(AppMessage(1, "আসসালামু আলাইকুম, সবার কী খবর?", false, "4:08 PM"))),
            AppChatThread(2, "Meghla Sordar", "MS", "latest obsession...", "Reacted ❤️ to your message", "9:40 AM", true, 1, BrandBlue, mutableStateListOf(AppMessage(1, "নতুন রিলসটা দারুণ!", false, "9:40 AM"))),
            AppChatThread(3, "Aroj Sordar", "AS", "Popular Hospital...", "কি করোস", "9:13 AM", false, 0, Color(0xFF15803D), mutableStateListOf(AppMessage(1, "কি করোস", false, "9:13 AM"))),
            AppChatThread(4, "Salim Ahamed", "SA", "😊😊", "তাই সোনা কিনবো না তোর হালা...", "Mon", false, 0, Color(0xFFB91C1C), mutableStateListOf(AppMessage(1, "তাই সোনা কিনবো না তোর হালা...", false, "Mon"))),
            AppChatThread(5, "HA Hridoy Ahmed", "HA", null, "বন্ধু তুমি এটা খাও রেগুলার উপকার...", "Mon", true, 0, Color(0xFF6D28D9), mutableStateListOf(AppMessage(1, "বন্ধু তুমি এটা খাও রেগুলার উপকার পাবে", false, "Mon"))),
            AppChatThread(6, "Hasna Aktar", "HK", null, "Hasna sent a post.", "Sun", false, 0, Color(0xFF0F766E), mutableStateListOf(AppMessage(1, "একটি পোস্ট শেয়ার করেছেন।", false, "Sun")))
        )
    }

    fun forwardVoiceToFirstOtherThread(msg: AppMessage) {
        val target = threads.firstOrNull { it.id != activeChatId } ?: return
        val nextId = (target.messages.maxOfOrNull { it.id } ?: 0) + 1
        val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        target.messages.add(
            AppMessage(
                id = nextId,
                text = "Forwarded voice",
                isFromMe = true,
                time = timeNow,
                kind = MsgKind.VOICE,
                mediaPath = msg.mediaPath,
                durationSec = msg.durationSec
            )
        )
        val idx = threads.indexOfFirst { it.id == target.id }
        if (idx >= 0) {
            threads[idx] = threads[idx].copy(lastPreview = "You: 🎤 Voice (${msg.durationSec}s)", timeOrDay = timeNow)
        }
        statusBanner = if (appLang == "bn") "${target.name}-এ ভয়েস শেয়ার হয়েছে!" else "Voice shared to ${target.name}!"
    }

    if (!isLoggedIn) {
        LoginScreen(
            appLang = appLang,
            onToggleLang = { setLanguage(if (appLang == "bn") "en" else "bn") },
            onLoginSuccess = { enteredName ->
                val cleanName = enteredName.trim().ifBlank { "Shapla User" }
                userName = cleanName
                authPrefs.edit()
                    .putBoolean("logged_in", true)
                    .putString("user_name", cleanName)
                    .apply()
                profilePrefs.edit()
                    .putString("name", cleanName)
                    .apply()
                isLoggedIn = true
            }
        )
        return
    }

    val activeThread = threads.find { it.id == activeChatId }
    if (activeThread != null) {
        ChatRoomScreen(
            context = context,
            thread = activeThread,
            appLang = appLang,
            onBack = { activeChatId = null },
            onStartCall = { type ->
                activeCallThread = activeThread
                activeCallType = type
            },
            onOpenPhotoZoom = { path, cap ->
                zoomedImagePath = path
                zoomedImageCaption = cap
            },
            onForwardVoice = { forwardVoiceToFirstOtherThread(it) },
            onSendMessage = { newMsg ->
                val nextId = (activeThread.messages.maxOfOrNull { it.id } ?: 0) + 1
                val msgWithId = newMsg.copy(id = nextId)
                activeThread.messages.add(msgWithId)
                val preview = when (msgWithId.kind) {
                    MsgKind.IMAGE -> "You: 📷 Photo"
                    MsgKind.VOICE -> "You: 🎤 Voice (${msgWithId.durationSec}s)"
                    MsgKind.REEL -> "You: 🎬 Reel"
                    MsgKind.FILE -> "You: 📎 ${msgWithId.text}"
                    else -> "You: ${msgWithId.text}"
                }
                val idx = threads.indexOfFirst { it.id == activeThread.id }
                if (idx >= 0) {
                    threads[idx] = threads[idx].copy(lastPreview = preview, timeOrDay = msgWithId.time, unreadCount = 0)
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
        if (zoomedImagePath != null) {
            ZoomablePhotoDialog(
                imagePath = zoomedImagePath!!,
                caption = zoomedImageCaption,
                onDismiss = { zoomedImagePath = null }
            )
        }
        return
    }

    if (currentScreen == "full_settings") {
        FullSettingsHubScreen(
            context = context,
            appLang = appLang,
            onChangeLang = { setLanguage(it) },
            privateAccount = privateAccount,
            onTogglePrivateAccount = {
                privateAccount = it
                settingsPrefs.edit().putBoolean("private_account", it).apply()
            },
            onlineStatusVisible = onlineStatusVisible,
            onToggleOnlineStatus = {
                onlineStatusVisible = it
                settingsPrefs.edit().putBoolean("online_visible", it).apply()
            },
            pushAlertsEnabled = pushAlertsEnabled,
            onTogglePushAlerts = {
                pushAlertsEnabled = it
                settingsPrefs.edit().putBoolean("push_alerts", it).apply()
            },
            voiceSoundEnabled = voiceSoundEnabled,
            onToggleVoiceSound = {
                voiceSoundEnabled = it
                settingsPrefs.edit().putBoolean("voice_sound", it).apply()
            },
            autoPlayMedia = autoPlayMedia,
            onToggleAutoPlay = {
                autoPlayMedia = it
                settingsPrefs.edit().putBoolean("autoplay_media", it).apply()
            },
            dataSaverMode = dataSaverMode,
            onToggleDataSaver = {
                dataSaverMode = it
                settingsPrefs.edit().putBoolean("data_saver", it).apply()
            },
            defaultPostPrivacy = defaultPostPrivacy,
            onCyclePostPrivacy = {
                defaultPostPrivacy = if (defaultPostPrivacy == "Public") "Friends" else "Public"
                settingsPrefs.edit().putString("post_privacy", defaultPostPrivacy).apply()
            },
            onBack = {
                if (backStack.isNotEmpty()) currentScreen = backStack.removeAt(backStack.lastIndex)
                else currentScreen = "profile"
            },
            onOpenProfile = { openScreen("profile") },
            onLogout = {
                authPrefs.edit().putBoolean("logged_in", false).apply()
                isLoggedIn = false
                activeChatId = null
                backStack.clear()
                currentScreen = "home"
            }
        )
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
            initialVisibility = defaultPostPrivacy,
            onBack = {
                if (backStack.isNotEmpty()) currentScreen = backStack.removeAt(backStack.lastIndex)
                else currentScreen = "reel_editor"
            },
            onSaveDraft = {
                statusBanner = if (appLang == "bn") "Reel draft সংরক্ষিত হয়েছে।" else "Reel draft saved."
                backStack.clear()
                currentScreen = "home"
            },
            onShareNow = { description, isAi, visibility, topics, shareToStory ->
                val nextId = (reels.maxOfOrNull { it.id } ?: 0) + 1
                reels.add(
                    0,
                    AppReel(
                        id = nextId,
                        creator = userName,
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
                        author = userName,
                        initials = makeInitials(userName),
                        avatarColor = ShaplaGreen,
                        timeAgo = "Just now",
                        isFollowing = true,
                        isOnline = onlineStatusVisible,
                        isAiLabeled = isAi,
                        caption = description.ifBlank { "নতুন রিল শেয়ার করা হয়েছে" },
                        mediaSummary = "Reel ($visibility) • Audio: $draftAudio • Topics: $topics"
                    )
                )
                if (shareToStory) {
                    val stId = (stories.maxOfOrNull { it.id } ?: 0) + 1
                    stories.add(0, AppStory(stId, "Your story", description.ifBlank { "নতুন রিল স্টোরি" }, "Just now"))
                }
                statusBanner = if (appLang == "bn") "রিল পাবলিশ হয়েছে ($visibility)!" else "Reel published ($visibility)!"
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
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { openScreen(if (currentScreen == "profile") "home" else "profile") }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = InkBlack)
                        }
                        ShaplaLotusLogo(size = 34.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (currentScreen) {
                                "home" -> if (appLang == "bn") "শাপলা" else "shapla"
                                "messenger" -> if (appLang == "bn") "মেসেঞ্জার" else "messenger"
                                "notifications" -> if (appLang == "bn") "নোটিফিকেশন" else "Notifications"
                                "reels" -> if (appLang == "bn") "রিলস" else "Reels"
                                else -> userName
                            },
                            color = if (currentScreen == "home" || currentScreen == "messenger") BrandBlue else InkBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = { openScreen("full_settings") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Full Settings", tint = InkBlack)
                        }

                        Box {
                            IconButton(onClick = { showTopPlusMenu = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Create", tint = InkBlack)
                            }
                            DropdownMenu(
                                expanded = showTopPlusMenu,
                                onDismissRequest = { showTopPlusMenu = false }
                            ) {
                                CleanMenuItemRow(Icons.Default.Edit, if (appLang == "bn") "পোস্ট" else "Post") { showTopPlusMenu = false; showPostDialog = true }
                                CleanMenuItemRow(Icons.Default.Add, if (appLang == "bn") "স্টোরি" else "Story") { showTopPlusMenu = false; showStoryDialog = true }
                                CleanMenuItemRow(Icons.Default.PlayArrow, if (appLang == "bn") "রিল" else "Reel") { showTopPlusMenu = false; openScreen("reel_editor") }
                                CleanMenuItemRow(Icons.Default.Call, if (appLang == "bn") "লাইভ" else "Live") { showTopPlusMenu = false; showLiveDialog = true }
                                CleanMenuItemRow(Icons.Default.Email, if (appLang == "bn") "চ্যানেল" else "Channel") { showTopPlusMenu = false; openScreen("messenger") }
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
                            placeholder = { Text(if (appLang == "bn") "খুঁজুন..." else "Search...", color = InkMuted) },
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
                    label = { Text(if (appLang == "bn") "হোম" else "Home", fontSize = 11.sp) },
                    selected = currentScreen == "home",
                    onClick = { openScreen("home") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Reels") },
                    label = { Text(if (appLang == "bn") "রিলস" else "Reels", fontSize = 11.sp) },
                    selected = currentScreen == "reels",
                    onClick = { openScreen("reels") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Email, contentDescription = "Chats") },
                    label = { Text(if (appLang == "bn") "চ্যাট" else "Chats", fontSize = 11.sp) },
                    selected = currentScreen == "messenger",
                    onClick = { openScreen("messenger") }
                )
                NavigationBarItem(
                    icon = {
                        BadgedBox(badge = {
                            val u = if (pushAlertsEnabled) alerts.count { it.isUnread } else 0
                            if (u > 0) Badge { Text("$u") }
                        }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                        }
                    },
                    label = { Text(if (appLang == "bn") "অ্যালার্ট" else "Alerts", fontSize = 11.sp) },
                    selected = currentScreen == "notifications",
                    onClick = { openScreen("notifications") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                    label = { Text(if (appLang == "bn") "প্রোফাইল" else "Profile", fontSize = 11.sp) },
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
                    appLang = appLang,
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
                    onOpenPhotoZoom = { path, cap ->
                        zoomedImagePath = path
                        zoomedImageCaption = cap
                    },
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
                        statusBanner = if (appLang == "bn") "শেয়ার করা হয়েছে!" else "Shared!"
                    }
                )

                "reels" -> ReelsListScreen(
                    reels = reels,
                    appLang = appLang,
                    onCreateReel = { openScreen("reel_editor") },
                    onLikeReel = { statusBanner = if (appLang == "bn") "রিল লাইক করা হয়েছে!" else "Reel liked!" }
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
                    appLang = appLang,
                    onMarkAllRead = {
                        for (i in alerts.indices) alerts[i] = alerts[i].copy(isUnread = false)
                        statusBanner = if (appLang == "bn") "সব নোটিফিকেশন পড়া হয়েছে।" else "All alerts marked read."
                    },
                    onClickAlert = { item ->
                        val idx = alerts.indexOfFirst { it.id == item.id }
                        if (idx >= 0) alerts[idx] = alerts[idx].copy(isUnread = false)
                        openScreen("reels")
                    }
                )

                else -> CreatorProfileToolbarScreen(
                    context = context,
                    currentUserName = userName,
                    onUserNameUpdated = { updated ->
                        userName = updated.ifBlank { "Shapla User" }
                        authPrefs.edit().putString("user_name", userName).apply()
                    },
                    posts = posts,
                    appLang = appLang,
                    onChangeLang = { setLanguage(it) },
                    onOpenFullSettings = { openScreen("full_settings") },
                    onOpenPostDialog = { showPostDialog = true },
                    onOpenStoryDialog = { showStoryDialog = true },
                    onOpenReelEditor = { openScreen("reel_editor") },
                    onOpenLive = { showLiveDialog = true },
                    onOpenChannel = { openScreen("messenger") },
                    onOpenPhotoZoom = { path, cap ->
                        zoomedImagePath = path
                        zoomedImageCaption = cap
                    },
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

    if (zoomedImagePath != null) {
        ZoomablePhotoDialog(
            imagePath = zoomedImagePath!!,
            caption = zoomedImageCaption,
            onDismiss = { zoomedImagePath = null }
        )
    }

    if (showPostDialog) {
        var text by remember { mutableStateOf("") }
        var isAi by remember { mutableStateOf(false) }
        var pickedPostPhoto by remember { mutableStateOf<String?>(null) }
        val postPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) pickedPostPhoto = saveUriToLocalFile(context, uri, "post")
        }

        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            containerColor = PureWhite,
            title = { Text(if (appLang == "bn") "নতুন পোস্ট" else "Create Post", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text(if (appLang == "bn") "মনের কথা লিখুন..." else "What's on your mind?") },
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                    )
                    OutlinedButton(onClick = { postPhotoPicker.launch("image/*") }) {
                        Text(if (pickedPostPhoto != null) "📷 ছবি যুক্ত হয়েছে (বদলান)" else "📷 ছবি যুক্ত করুন", color = BrandBlue)
                    }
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
                                author = userName,
                                initials = makeInitials(userName),
                                avatarColor = ShaplaGreen,
                                timeAgo = "Just now",
                                isFollowing = true,
                                isOnline = onlineStatusVisible,
                                isAiLabeled = isAi,
                                caption = text.ifBlank { if (pickedPostPhoto != null) "ছবি শেয়ার করা হয়েছে" else "নতুন আপডেট!" },
                                imagePath = pickedPostPhoto
                            )
                        )
                        showPostDialog = false
                        statusBanner = if (appLang == "bn") "পোস্ট পাবলিশ হয়েছে!" else "Post published!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text(if (appLang == "bn") "পোস্ট" else "Post") }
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
            title = { Text("Go Live • $userName", fontWeight = FontWeight.Bold, color = DangerRed) },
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
fun FullSettingsHubScreen(
    context: Context,
    appLang: String,
    onChangeLang: (String) -> Unit,
    privateAccount: Boolean,
    onTogglePrivateAccount: (Boolean) -> Unit,
    onlineStatusVisible: Boolean,
    onToggleOnlineStatus: (Boolean) -> Unit,
    pushAlertsEnabled: Boolean,
    onTogglePushAlerts: (Boolean) -> Unit,
    voiceSoundEnabled: Boolean,
    onToggleVoiceSound: (Boolean) -> Unit,
    autoPlayMedia: Boolean,
    onToggleAutoPlay: (Boolean) -> Unit,
    dataSaverMode: Boolean,
    onToggleDataSaver: (Boolean) -> Unit,
    defaultPostPrivacy: String,
    onCyclePostPrivacy: () -> Unit,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val isBn = appLang == "bn"
    val appPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

    Scaffold(
        containerColor = PureWhite,
        topBar = {
            Surface(color = PureWhite, modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = InkBlack)
                        }
                        Text(
                            text = if (isBn) "পূর্ণাঙ্গ সেটিংস" else "Full Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = InkBlack,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = BorderGray)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(PureWhite).padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(if (isBn) "১. ভাষা ও অ্যাকাউন্ট" else "1. Language & Account", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandBlue)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = appLang == "bn", onClick = { onChangeLang("bn") }, label = { Text("বাংলা") })
                    FilterChip(selected = appLang == "en", onClick = { onChangeLang("en") }, label = { Text("English") })
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth()) {
                    Text(if (isBn) "প্রোফাইল ছবি, কভার, লোকেশন ও শখ সেটিংস" else "Profile Photo, Cover, Location & Hobby", color = InkBlack)
                }
            }

            item {
                HorizontalDivider(color = BorderGray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (isBn) "২. প্রাইভেসি ও ভিজিবিলিটি" else "2. Privacy & Visibility", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandBlue)
                SettingsSwitchRow(
                    title = if (isBn) "প্রাইভেট অ্যাকাউন্ট মোড" else "Private Account Mode",
                    subtitle = if (isBn) "সীমিত দর্শককে প্রোফাইল ও কন্টেন্ট দেখান" else "Restrict profile & activity visibility",
                    checked = privateAccount,
                    onCheckedChange = onTogglePrivateAccount
                )
                SettingsSwitchRow(
                    title = if (isBn) "অ্যাক্টিভ/অনলাইন স্ট্যাটাস দেখান" else "Show Active Status",
                    subtitle = if (isBn) "চ্যাটে আপনার অনলাইন স্ট্যাটাস দেখান" else "Show when you are active in chat",
                    checked = onlineStatusVisible,
                    onCheckedChange = onToggleOnlineStatus
                )
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onCyclePostPrivacy() }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isBn) "ডিফল্ট পোস্ট/রিল প্রাইভেসি" else "Default Post & Reel Privacy", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(defaultPostPrivacy, fontSize = 12.sp, color = BrandBlue)
                    }
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = InkMuted)
                }
            }

            item {
                HorizontalDivider(color = BorderGray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (isBn) "৩. নোটিফিকেশন, ভয়েস ও মিডিয়া" else "3. Alerts, Voice & Media", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandBlue)
                SettingsSwitchRow(
                    title = if (isBn) "নোটিফিকেশন ব্যাজ ও অ্যালার্ট" else "Notification Alerts",
                    subtitle = if (isBn) "লাইক, কমেন্ট ও রিল আপডেট দেখান" else "Show likes, comments & reel alerts",
                    checked = pushAlertsEnabled,
                    onCheckedChange = onTogglePushAlerts
                )
                SettingsSwitchRow(
                    title = if (isBn) "ভয়েস ও সাউন্ড ফিডব্যাক" else "Voice & Sound Feedback",
                    subtitle = if (isBn) "ভয়েস রেকর্ড ও প্লেব্যাক সাউন্ড সক্রিয় রাখুন" else "Enable voice recording & playback",
                    checked = voiceSoundEnabled,
                    onCheckedChange = onToggleVoiceSound
                )
                SettingsSwitchRow(
                    title = if (isBn) "অটো-প্লে মিডিয়া" else "Auto-Play Media",
                    subtitle = if (isBn) "ফিডে মিডিয়া প্রিভিউ চালু রাখুন" else "Keep feed media previews enabled",
                    checked = autoPlayMedia,
                    onCheckedChange = onToggleAutoPlay
                )
                SettingsSwitchRow(
                    title = if (isBn) "ডাটা সেভার মোড" else "Data Saver Mode",
                    subtitle = if (isBn) "মোবাইল ডাটা সাশ্রয় করুন" else "Reduce mobile data usage",
                    checked = dataSaverMode,
                    onCheckedChange = onToggleDataSaver
                )
            }

            item {
                HorizontalDivider(color = BorderGray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (isBn) "৪. ডিভাইস পারমিশন ও সেশন" else "4. Permissions & Session", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandBlue)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        appPermLauncher.launch(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isBn) "মাইক্রোফোন ও স্টোরেজ পারমিশন সেটিংস খুলুন" else "Open Mic & Storage Permissions", color = InkBlack)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text(if (isBn) "অ্যাকাউন্ট লগ আউট করুন" else "Log Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkBlack)
            Text(subtitle, fontSize = 12.sp, color = InkMuted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ChatRoomScreen(
    context: Context,
    thread: AppChatThread,
    appLang: String,
    onBack: () -> Unit,
    onStartCall: (String) -> Unit,
    onOpenPhotoZoom: (String, String) -> Unit,
    onForwardVoice: (AppMessage) -> Unit,
    onSendMessage: (AppMessage) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var showPlusMenu by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }
    var pendingEditPhotoPath by remember { mutableStateOf<String?>(null) }

    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableStateOf(0) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var currentAudioFilePath by remember { mutableStateOf<String?>(null) }

    var playingMsgId by remember { mutableStateOf<Int?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val listState = rememberLazyListState()

    fun stopVoicePlayback() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        playingMsgId = null
    }

    fun togglePlayVoice(msg: AppMessage) {
        val path = msg.mediaPath
        if (path.isNullOrBlank() || !File(path).exists()) return
        if (playingMsgId == msg.id) {
            stopVoicePlayback()
            return
        }
        stopVoicePlayback()
        try {
            val mp = MediaPlayer().apply {
                setDataSource(path)
                setOnCompletionListener { stopVoicePlayback() }
                prepare()
                start()
            }
            mediaPlayer = mp
            playingMsgId = msg.id
        } catch (_: Exception) {
            playingMsgId = null
        }
    }

    fun startRecordingInternal() {
        stopVoicePlayback()
        try {
            val dir = File(context.filesDir, "shapla_voice").apply { mkdirs() }
            val outFile = File(dir, "voice_${System.currentTimeMillis()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            currentAudioFilePath = outFile.absolutePath
            recordSeconds = 0
            isRecordingVoice = true
        } catch (_: Exception) {
            isRecordingVoice = false
        }
    }

    fun stopAndSendRecording() {
        try {
            recorder?.stop()
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        isRecordingVoice = false
        val path = currentAudioFilePath
        val dur = recordSeconds.coerceAtLeast(1)
        currentAudioFilePath = null
        recordSeconds = 0
        if (path != null && File(path).exists()) {
            val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            onSendMessage(
                AppMessage(
                    id = 0,
                    text = "Voice message",
                    isFromMe = true,
                    time = timeNow,
                    kind = MsgKind.VOICE,
                    mediaPath = path,
                    durationSec = dur
                )
            )
        }
    }

    LaunchedEffect(isRecordingVoice) {
        while (isRecordingVoice) {
            kotlinx.coroutines.delay(1000L)
            recordSeconds += 1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopVoicePlayback()
            try {
                recorder?.release()
            } catch (_: Exception) {
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecordingInternal()
    }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val saved = saveUriToLocalFile(context, uri, "chat_img")
            if (saved != null) pendingEditPhotoPath = saved
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            onSendMessage(
                AppMessage(
                    id = 0,
                    text = uri.lastPathSegment ?: "Document",
                    isFromMe = true,
                    time = timeNow,
                    kind = MsgKind.FILE
                )
            )
        }
    }

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) listState.scrollToItem(thread.messages.size - 1)
    }

    if (pendingEditPhotoPath != null) {
        PhotoCropEditDialogWithContext(
            context = context,
            sourcePath = pendingEditPhotoPath!!,
            title = if (appLang == "bn") "ছবি ক্রপ ও এডিট করে পাঠান" else "Crop & Edit Photo",
            onCancel = { pendingEditPhotoPath = null },
            onConfirmPath = { finalPath ->
                pendingEditPhotoPath = null
                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                onSendMessage(
                    AppMessage(
                        id = 0,
                        text = input.trim(),
                        isFromMe = true,
                        time = timeNow,
                        kind = MsgKind.IMAGE,
                        mediaPath = finalPath
                    )
                )
                input = ""
            }
        )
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
                        IconButton(onClick = { stopVoicePlayback(); onBack() }) {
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
                            onClick = { galleryPicker.launch("image/*") },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = "Camera/Photo", tint = BrandBlue, modifier = Modifier.size(22.dp))
                        }

                        IconButton(
                            onClick = { galleryPicker.launch("image/*") },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Gallery", tint = BrandBlue, modifier = Modifier.size(22.dp))
                        }

                        IconButton(
                            onClick = {
                                if (isRecordingVoice) {
                                    stopAndSendRecording()
                                } else {
                                    val perm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                                    if (perm == PackageManager.PERMISSION_GRANTED) {
                                        startRecordingInternal()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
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
                                        text = if (isRecordingVoice) "Recording... ${recordSeconds}s (Tap mic to send)" else if (appLang == "bn") "মেসেজ" else "Message",
                                        color = if (isRecordingVoice) DangerRed else InkMuted,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                                val clean = input.trim()
                                if (clean.isNotEmpty()) {
                                    onSendMessage(AppMessage(0, clean, true, timeNow, MsgKind.TEXT))
                                    input = ""
                                    showEmojiBar = false
                                } else {
                                    onSendMessage(AppMessage(0, "👍", true, timeNow, MsgKind.TEXT))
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
                    when (msg.kind) {
                        MsgKind.IMAGE -> {
                            val bmp = remember(msg.mediaPath) { loadBitmapFromPath(msg.mediaPath) }
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 260.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (msg.isFromMe) BrandBlue else SoftGray)
                                    .clickable {
                                        if (msg.mediaPath != null) onOpenPhotoZoom(msg.mediaPath, msg.text)
                                    }
                                    .padding(4.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Sent image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(210.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Text(
                                    text = if (msg.text.isNotBlank()) msg.text else "🔍 জুম করে দেখতে ট্যাপ করুন",
                                    color = if (msg.isFromMe) PureWhite else InkBlack,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }

                        MsgKind.VOICE -> {
                            val isPlaying = playingMsgId == msg.id
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (msg.isFromMe) BrandBlue else SoftGray)
                                    .clickable { togglePlayVoice(msg) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                                    contentDescription = "Play voice",
                                    tint = if (msg.isFromMe) PureWhite else BrandBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlaying) "Playing... (${msg.durationSec}s)" else "🎤 Voice (${msg.durationSec}s)",
                                    color = if (msg.isFromMe) PureWhite else InkBlack,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!msg.mediaPath.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share voice",
                                        tint = if (msg.isFromMe) PureWhite else BrandBlue,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onForwardVoice(msg) }
                                    )
                                }
                            }
                        }

                        else -> {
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
                        }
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
            title = { Text(if (appLang == "bn") "আরও টুলস" else "More Tools", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showPlusMenu = false; galleryPicker.launch("image/*") }) {
                        Text(if (appLang == "bn") "ছবি ক্রপ ও এডিট করে পাঠান" else "Send Edited Photo")
                    }
                    TextButton(onClick = { showPlusMenu = false; filePicker.launch("*/*") }) {
                        Text(if (appLang == "bn") "ফাইল ও ডকুমেন্ট পাঠান" else "Send File")
                    }
                    TextButton(
                        onClick = {
                            showPlusMenu = false
                            val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                            onSendMessage(AppMessage(0, "📍 Location shared", true, timeNow, MsgKind.TEXT))
                        }
                    ) { Text(if (appLang == "bn") "লোকেশন পাঠান" else "Share Location") }
                }
            },
            confirmButton = { TextButton(onClick = { showPlusMenu = false }) { Text("Close") } }
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = PureWhite,
            title = { Text(thread.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Status: ${if (thread.isOnline) "Active now" else thread.timeOrDay}", color = InkMuted)
                    Text("• Audio & Video Call ready")
                    Text("• Tap photos to zoom with fingers")
                    Text("• Tap voice messages to play/stop & share")
                }
            },
            confirmButton = { TextButton(onClick = { showInfoDialog = false }) { Text("OK", color = BrandBlue) } }
        )
    }
}

@Composable
fun CreatorProfileToolbarScreen(
    context: Context,
    currentUserName: String,
    onUserNameUpdated: (String) -> Unit,
    posts: MutableList<AppPost>,
    appLang: String,
    onChangeLang: (String) -> Unit,
    onOpenFullSettings: () -> Unit,
    onOpenPostDialog: () -> Unit,
    onOpenStoryDialog: () -> Unit,
    onOpenReelEditor: () -> Unit,
    onOpenLive: () -> Unit,
    onOpenChannel: () -> Unit,
    onOpenPhotoZoom: (String, String) -> Unit,
    onShowStatus: (String) -> Unit,
    onLogout: () -> Unit
) {
    val prefs = remember { context.getSharedPreferences("shapla_creator_profile", Context.MODE_PRIVATE) }
    var name by remember(currentUserName) {
        mutableStateOf(
            (prefs.getString("name", "") ?: "").ifBlank { currentUserName.ifBlank { "Shapla User" } }
        )
    }
    var role by remember { mutableStateOf(prefs.getString("role", "Member") ?: "Member") }
    var note by remember { mutableStateOf(prefs.getString("note", "নতুন নোট লিখুন...") ?: "নতুন নোট লিখুন...") }
    var avatarPath by remember { mutableStateOf(prefs.getString("avatar_path", null)) }
    var coverPath by remember { mutableStateOf(prefs.getString("cover_path", null)) }

    var selectedLocation by remember { mutableStateOf(prefs.getString("location", "") ?: "") }
    var selectedHobby by remember { mutableStateOf(prefs.getString("hobby", "") ?: "") }

    var pendingPhotoTarget by remember { mutableStateOf<String?>(null) }
    var pendingRawPhotoPath by remember { mutableStateOf<String?>(null) }

    var selectedTab by remember { mutableStateOf("All") }
    var showEditDialog by remember { mutableStateOf(false) }
    var showLocationPicker by remember { mutableStateOf(false) }
    var showHobbyPicker by remember { mutableStateOf(false) }
    var showDashboardDialog by remember { mutableStateOf(false) }
    var showManageDialog by remember { mutableStateOf(false) }

    val myPostsCount = posts.count { it.author == name }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val saved = saveUriToLocalFile(context, uri, pendingPhotoTarget ?: "profile")
            if (saved != null) pendingRawPhotoPath = saved
        }
    }

    if (pendingRawPhotoPath != null) {
        PhotoCropEditDialogWithContext(
            context = context,
            sourcePath = pendingRawPhotoPath!!,
            title = if (pendingPhotoTarget == "cover") {
                if (appLang == "bn") "কভার ফটো ক্রপ ও সেট করুন" else "Crop & Set Cover Photo"
            } else {
                if (appLang == "bn") "প্রোফাইল ছবি ক্রপ ও সেট করুন" else "Crop & Set Profile Photo"
            },
            onCancel = {
                pendingRawPhotoPath = null
                pendingPhotoTarget = null
            },
            onConfirmPath = { finalPath ->
                if (pendingPhotoTarget == "cover") {
                    coverPath = finalPath
                    prefs.edit().putString("cover_path", finalPath).apply()
                } else {
                    avatarPath = finalPath
                    prefs.edit().putString("avatar_path", finalPath).apply()
                }
                pendingRawPhotoPath = null
                pendingPhotoTarget = null
            }
        )
    }

    val avatarBmp = remember(avatarPath) { loadBitmapFromPath(avatarPath) }
    val coverBmp = remember(coverPath) { loadBitmapFromPath(coverPath) }

    LazyColumn(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(146.dp)
                            .align(Alignment.TopCenter)
                            .background(SoftGray)
                            .clickable {
                                if (coverPath != null) onOpenPhotoZoom(coverPath!!, name)
                                else {
                                    pendingPhotoTarget = "cover"
                                    mediaPicker.launch("image/*")
                                }
                            }
                    ) {
                        if (coverBmp != null) {
                            Image(
                                bitmap = coverBmp.asImageBitmap(),
                                contentDescription = "Cover Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFE9EEF5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (appLang == "bn") "কভার ফটো যুক্ত করুন" else "Add Cover Photo",
                                    color = InkMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite.copy(alpha = 0.94f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .clickable {
                                    pendingPhotoTarget = "cover"
                                    mediaPicker.launch("image/*")
                                }
                        ) {
                            Text(
                                text = if (appLang == "bn") "📷 কভার বদলান" else "📷 Cover",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .align(Alignment.BottomCenter)
                    ) {
                        if (avatarBmp != null) {
                            Image(
                                bitmap = avatarBmp.asImageBitmap(),
                                contentDescription = "Profile Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, PureWhite, CircleShape)
                                    .clickable {
                                        if (avatarPath != null) onOpenPhotoZoom(avatarPath!!, name)
                                        else {
                                            pendingPhotoTarget = "avatar"
                                            mediaPicker.launch("image/*")
                                        }
                                    }
                            )
                        } else {
                            ShaplaLotusLogo(
                                size = 104.dp,
                                modifier = Modifier
                                    .border(3.dp, PureWhite, CircleShape)
                                    .clickable {
                                        pendingPhotoTarget = "avatar"
                                        mediaPicker.launch("image/*")
                                    }
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = BrandBlue,
                            modifier = Modifier
                                .size(30.dp)
                                .align(Alignment.BottomEnd)
                                .border(2.dp, PureWhite, CircleShape)
                                .clickable {
                                    pendingPhotoTarget = "avatar"
                                    mediaPicker.launch("image/*")
                                }
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Change Profile Photo",
                                tint = PureWhite,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = PureWhite, modifier = Modifier.border(1.dp, BorderGray, RoundedCornerShape(12.dp))) {
                        Text(note, fontSize = 11.sp, color = InkMuted, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = InkBlack)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                    }
                    Text(role, fontSize = 14.sp, color = InkMuted)
                    Text("0 followers · 0 following · $myPostsCount posts", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkBlack)

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = appLang == "bn",
                            onClick = { onChangeLang("bn") },
                            label = { Text("বাংলা") }
                        )
                        FilterChip(
                            selected = appLang == "en",
                            onClick = { onChangeLang("en") },
                            label = { Text("English") }
                        )
                        OutlinedButton(onClick = onOpenFullSettings) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandBlue)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (appLang == "bn") "সব সেটিংস" else "All Settings", color = BrandBlue, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showDashboardDialog = true },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) { Text(if (appLang == "bn") "ড্যাশবোর্ড" else "Creator Dashboard", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = onOpenStoryDialog,
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text(if (appLang == "bn") "+ স্টোরি" else "+ Add to story", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkBlack) }
                    }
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
                Text(
                    text = if (appLang == "bn") "এডিট প্রোফাইল" else "Edit info",
                    color = BrandBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { showEditDialog = true }
                )
            }
            HorizontalDivider(color = BorderGray)
        }

        item {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (appLang == "bn") "আমার তথ্য ও পছন্দ (আপনি সিলেক্ট করুন)" else "Your details & choices", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SoftGray)
                        .clickable { showLocationPicker = true }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedLocation.isBlank()) {
                            if (appLang == "bn") "📍 লোকেশন সেট করুন (ঢাকা, বরিশাল, সিলেট, সৌদি আরব...)" else "📍 Select your location"
                        } else {
                            if (appLang == "bn") "📍 লোকেশন: $selectedLocation (বদলান)" else "📍 Location: $selectedLocation (Change)"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkBlack,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = BrandBlue)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SoftGray)
                        .clickable { showHobbyPicker = true }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedHobby.isBlank()) {
                            if (appLang == "bn") "♥ পছন্দ/শখ সিলেক্ট করুন (ঘোরাফেরা, খাওয়া-দাওয়া...)" else "♥ Select what you enjoy"
                        } else {
                            if (appLang == "bn") "♥ পছন্দ/শখ: $selectedHobby (বদলান)" else "♥ Enjoys: $selectedHobby (Change)"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkBlack,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = BrandBlue)
                }
            }
            HorizontalDivider(thickness = 6.dp, color = SoftGray)
        }

        item {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (appLang == "bn") "সব পোস্ট" else "All posts", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Filters", color = BrandBlue, fontSize = 14.sp, modifier = Modifier.clickable { onShowStatus("Filter: All posts") })
                }
                OutlinedButton(onClick = onOpenPostDialog, modifier = Modifier.fillMaxWidth()) {
                    Text(if (appLang == "bn") "মনের কথা লিখুন..." else "What's on your mind?", color = InkBlack)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenReelEditor, modifier = Modifier.weight(1f)) { Text("▶ Reel", color = InkBlack, fontSize = 12.sp) }
                    OutlinedButton(onClick = onOpenChannel, modifier = Modifier.weight(1f)) { Text("💬 Channel", color = InkBlack, fontSize = 12.sp) }
                    OutlinedButton(onClick = onOpenLive, modifier = Modifier.weight(1f)) { Text("📹 Live", color = InkBlack, fontSize = 12.sp) }
                }
                OutlinedButton(onClick = { showManageDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (appLang == "bn") "পোস্ট ম্যানেজ করুন" else "Manage posts", color = InkBlack, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                    Text(if (appLang == "bn") "লগ আউট" else "Log Out", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showLocationPicker) {
        val choices = listOf("ঢাকা", "বরিশাল", "সিলেট", "চট্টগ্রাম", "রাজশাহী", "খুলনা", "মানিকগঞ্জ", "সৌদি আরব")
        var customLoc by remember { mutableStateOf(selectedLocation) }
        AlertDialog(
            onDismissRequest = { showLocationPicker = false },
            containerColor = PureWhite,
            title = { Text(if (appLang == "bn") "আপনার লোকেশন সিলেক্ট করুন" else "Choose Location", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    choices.forEach { place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedLocation == place) UnreadBlue else SoftGray)
                                .clickable {
                                    selectedLocation = place
                                    prefs.edit().putString("location", place).apply()
                                    showLocationPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(place, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (selectedLocation == place) Text("✓", color = BrandBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedTextField(
                        value = customLoc,
                        onValueChange = { customLoc = it },
                        label = { Text(if (appLang == "bn") "অন্য কোনো জায়গা লিখুন" else "Or type custom location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customLoc.isNotBlank()) {
                            selectedLocation = customLoc.trim()
                            prefs.edit().putString("location", selectedLocation).apply()
                        }
                        showLocationPicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showLocationPicker = false }) { Text("Cancel") } }
        )
    }

    if (showHobbyPicker) {
        val hobbyChoices = listOf("ঘোরাফেরা", "খাওয়া-দাওয়া", "ভ্রমণ", "ফটোগ্রাফি", "গান শোনা", "বই পড়া", "আড্ডা")
        var customHobby by remember { mutableStateOf(selectedHobby) }
        AlertDialog(
            onDismissRequest = { showHobbyPicker = false },
            containerColor = PureWhite,
            title = { Text(if (appLang == "bn") "আপনার পছন্দ / শখ সিলেক্ট করুন" else "Choose What You Enjoy", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    hobbyChoices.forEach { h ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedHobby == h) UnreadBlue else SoftGray)
                                .clickable {
                                    selectedHobby = h
                                    prefs.edit().putString("hobby", h).apply()
                                    showHobbyPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(h, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (selectedHobby == h) Text("✓", color = BrandBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedTextField(
                        value = customHobby,
                        onValueChange = { customHobby = it },
                        label = { Text(if (appLang == "bn") "অন্য কোনো শখ লিখুন" else "Or type custom hobby") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customHobby.isNotBlank()) {
                            selectedHobby = customHobby.trim()
                            prefs.edit().putString("hobby", selectedHobby).apply()
                        }
                        showHobbyPicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showHobbyPicker = false }) { Text("Cancel") } }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = PureWhite,
            title = { Text(if (appLang == "bn") "প্রোফাইল এডিট করুন" else "Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val finalName = name.trim().ifBlank { "Shapla User" }
                        name = finalName
                        prefs.edit()
                            .putString("name", finalName)
                            .putString("role", role.trim().ifBlank { "Member" })
                            .putString("note", note)
                            .apply()
                        onUserNameUpdated(finalName)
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
            title = { Text("Creator Dashboard • $name", fontWeight = FontWeight.Bold, color = BrandBlue) },
            text = { Text("Followers: 0 • Your Posts: $myPostsCount • Status: Active") },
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
fun HomeToolbarScreen(
    appLang: String,
    selectedTab: String,
    onTabChange: (String) -> Unit,
    stories: List<AppStory>,
    reels: List<AppReel>,
    posts: List<AppPost>,
    onOpenPostDialog: () -> Unit,
    onOpenStoryDialog: () -> Unit,
    onOpenReelEditor: () -> Unit,
    onViewStory: (AppStory) -> Unit,
    onOpenPhotoZoom: (String, String) -> Unit,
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
                ShaplaLotusLogo(size = 40.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(if (appLang == "bn") "মনের কথা লিখুন..." else "What's on your mind?", color = InkBlack, fontSize = 14.sp)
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
                                    ShaplaLotusLogo(size = 48.dp)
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
            val postBmp = remember(post.imagePath) { loadBitmapFromPath(post.imagePath) }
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

                if (postBmp != null && post.imagePath != null) {
                    Image(
                        bitmap = postBmp.asImageBitmap(),
                        contentDescription = "Post photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clickable { onOpenPhotoZoom(post.imagePath, post.caption) }
                    )
                } else if (post.mediaSummary != null) {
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
                        Text(if (appLang == "bn") "লাইক" else "Like", color = if (post.isLiked) BrandBlue else InkMuted)
                    }
                    TextButton(onClick = { onOpenComment(post.id) }) { Text(if (appLang == "bn") "কমেন্ট" else "Comment", color = InkMuted) }
                    TextButton(onClick = { onSharePost(post.id) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = InkMuted, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (appLang == "bn") "শেয়ার" else "Share", color = InkMuted)
                    }
                }
            }
            HorizontalDivider(thickness = 6.dp, color = SoftGray)
        }
    }
}

@Composable
fun ReelsListScreen(reels: List<AppReel>, appLang: String, onCreateReel: () -> Unit, onLikeReel: () -> Unit) {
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
                Text(if (appLang == "bn") "নতুন রিল তৈরি করুন" else "Create Reel (Editor & Settings)", fontWeight = FontWeight.Bold)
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
fun NotificationsScreen(alerts: List<AppAlert>, appLang: String, onMarkAllRead: () -> Unit, onClickAlert: (AppAlert) -> Unit) {
    val newAlerts = alerts.filter { it.section == "New" }
    val earlierAlerts = alerts.filter { it.section == "Earlier" }

    LazyColumn(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (appLang == "bn") "নতুন" else "New", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                TextButton(onClick = onMarkAllRead) { Text(if (appLang == "bn") "সব পড়া হয়েছে" else "Mark all read", color = BrandBlue) }
            }
        }
        items(newAlerts, key = { it.id }) { alert -> AlertRow(alert) { onClickAlert(alert) } }
        item { Text(if (appLang == "bn") "আগের" else "Earlier", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) }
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
    initialVisibility: String = "Public",
    onBack: () -> Unit,
    onSaveDraft: () -> Unit,
    onShareNow: (String, Boolean, String, String, Boolean) -> Unit
) {
    var description by remember { mutableStateOf(overlayText) }
    var addAiLabel by remember { mutableStateOf(false) }
    var boostReel by remember { mutableStateOf(false) }
    var shareToStory by remember { mutableStateOf(true) }
    var closedCaptions by remember { mutableStateOf("On · Require Review") }
    var visibility by remember { mutableStateOf(initialVisibility) }
    var scheduleOption by remember { mutableStateOf("Post now") }
    var location by remember { mutableStateOf("") }
    var playlist by remember { mutableStateOf("") }
    var topics by remember { mutableStateOf("") }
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
                            onClick = { onShareNow(description, addAiLabel, visibility, topics.ifBlank { "General" }, shareToStory) },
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

            item { ReelSettingNavigationRow("Add to playlist", playlist.ifBlank { "Select playlist" }) { activeSettingDialog = "Playlist" } }
            item { ReelSettingNavigationRow("Location", location.ifBlank { "Choose location" }) { activeSettingDialog = "Location" } }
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
            item { ReelSettingNavigationRow("Add topics", topics.ifBlank { "Add topics" }) { activeSettingDialog = "Add topics" } }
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
fun LoginScreen(
    appLang: String,
    onToggleLang: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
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
            ShaplaLotusLogo(size = 88.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(if (appLang == "bn") "শাপলা" else "Shapla", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlue)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (otpStep) "OTP (Demo: 123456)" else if (appLang == "bn") "কাজ, সেবা, সব একসাথে।" else "Connect, share, everything in one place.",
                fontSize = 15.sp,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(onClick = onToggleLang) {
                Text(if (appLang == "bn") "Switch to English" else "বাংলায় পরিবর্তন করুন", color = BrandBlue)
            }
            Spacer(modifier = Modifier.height(14.dp))

            if (!otpStep) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; helper = "" },
                    label = { Text(if (appLang == "bn") "আপনার নাম" else "Your Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10); helper = "" },
                    label = { Text(if (appLang == "bn") "মোবাইল নম্বর" else "Mobile Number") },
                    prefix = { Text("+880 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        when {
                            fullName.trim().isEmpty() -> {
                                helper = if (appLang == "bn") "অনুগ্রহ করে আপনার নাম লিখুন।" else "Please enter your name."
                            }
                            phone.length == 10 && phone.startsWith("1") -> {
                                otpStep = true
                                helper = "Demo OTP: 123456"
                            }
                            else -> {
                                helper = if (appLang == "bn") "সঠিক ১০ সংখ্যার নম্বর দিন।" else "Enter a valid 10-digit number."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text(if (appLang == "bn") "OTP-এর জন্য এগিয়ে যান" else "Continue to OTP") }
            } else {
                OutlinedTextField(
                    value = otp,
                    onValueChange = { otp = it.filter { ch -> ch.isDigit() }.take(6); helper = "" },
                    label = { Text("6-digit OTP") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (otp == "123456" || otp.length == 6) onLoginSuccess(fullName.trim())
                        else helper = "Enter valid OTP (123456)"
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text(if (appLang == "bn") "যাচাই করুন" else "Verify") }
            }
            if (helper.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(helper, fontSize = 13.sp, color = BrandBlue)
            }
        }
    }
}
