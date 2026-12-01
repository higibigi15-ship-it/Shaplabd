package com.shapla.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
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
    var currentScreen by remember { mutableStateOf("home") }

    if (!isLoggedIn) {
        ShaplaLoginScreen(onLoginSuccess = { isLoggedIn = true })
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("হোম") },
                        selected = currentScreen == "home",
                        onClick = { currentScreen = "home" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Vault") },
                        label = { Text("ভল্ট") },
                        selected = currentScreen == "vault",
                        onClick = { currentScreen = "vault" }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("প্রোফাইল") },
                        selected = currentScreen == "profile",
                        onClick = { currentScreen = "profile" }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentScreen) {
                    "home" -> ShaplaHomeScreen()
                    "vault" -> ShaplaVaultScreen()
                    "profile" -> ShaplaProfileScreen(onLogout = { isLoggedIn = false })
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

@Composable
fun ShaplaHomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(16.dp)
    ) {
        Text(
            text = "স্বাগতম, মোঃ ইস্রাফিল হোসাইন",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ShaplaGreen
        )
        Text(
            text = "আপনার ডিজিটাল সিকিউর ভল্ট ড্যাশবোর্ড",
            fontSize = 13.sp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(20.dp))

        val folders = listOf(
            "Identity (পরিচয়পত্র)",
            "Passport & Visa",
            "Driving License",
            "Land & Property (জমি-জমা)",
            "Banking",
            "My Devices"
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(folders) { folder ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, tint = ShaplaGreen)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = folder,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = Dark
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShaplaVaultScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "ফাইল ও মাল্টিমিডিয়া ভল্ট সেকশন",
            fontSize = 18.sp,
            color = ShaplaGreen,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ShaplaProfileScreen(onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "মোঃ ইস্রাফিল হোসাইন",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )
        Text(text = "+8801XXXXXXXXX", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(30.dp))
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "লগ আউট করুন")
        }
    }
}
