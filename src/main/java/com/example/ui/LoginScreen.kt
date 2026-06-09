package com.example.ui

import android.content.Intent
import android.net.Uri
import android.content.res.Configuration
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalContext
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activationCode by remember { mutableStateOf("") }
    val isLoggingIn by viewModel.isLoggingIn.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    val themeAccent by viewModel.themeAccent.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    // Cyber gorgeous gradient
    val cyberGradient = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07080A))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Ambient background glowing orb
        Box(
            modifier = Modifier
                .size(320.dp)
                .align(Alignment.Center)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Single continuous scrollable Column. Perfect for TV, tablets, and mobile landscape.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(scrollState)
                .padding(vertical = 32.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Brand Logo
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(cyberGradient)
                    .padding(1.5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF0F1115)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.loop_live_logo),
                        contentDescription = "Loop Live Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
            }

            // Brand text titles
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "LOOP LIVE",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 5.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (appLanguage == "ar") "بوابة البث والقنوات المباشرة الذكية" else if (appLanguage == "fr") "Portail Intelligent de Streaming Direct" else "Smart Live TV & Streaming Portal",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Responsive Pill Language Selector with custom DPAD Focus Support
            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131519)),
                modifier = Modifier
                    .wrapContentSize()
                    .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(30.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Triple("ar", "العربية", "🇸🇦"),
                        Triple("en", "English", "🇺🇸"),
                        Triple("fr", "Français", "🇫🇷")
                    ).forEach { (code, name, flag) ->
                        LanguageChip(
                            code = code,
                            name = name,
                            flag = flag,
                            isSelected = appLanguage == code,
                            onClick = { viewModel.setAppLanguage(code) }
                        )
                    }
                }
            }

            // Glassmorphic Input Card with Dynamic DPAD Glow Border
            var isCardFocused by remember { mutableStateOf(false) }
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131519)),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isCardFocused = it.isFocused }
                    .border(
                        1.5.dp,
                        if (isCardFocused) cyberGradient else Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.02f)
                            )
                        ),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = LocaleHelper.translate("activation_code", appLanguage),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Text(
                        text = LocaleHelper.translate("enter_code", appLanguage),
                        color = Color.Gray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 3.dp, bottom = 18.dp)
                    )

                    // Error presentation with animated container
                    AnimatedVisibility(
                        visible = loginError != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .background(Color(0xFFFF1744).copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFFFF1744).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = loginError ?: "",
                                color = Color(0xFFFF5252),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Input Text Field supporting TV OK/Enter, physical keyboards, and custom glowing borders on focus
                    var isInputFocused by remember { mutableStateOf(false) }
                    OutlinedTextField(
                        value = activationCode,
                        onValueChange = { activationCode = it },
                        placeholder = {
                            Text(
                                text = LocaleHelper.translate("code_example", appLanguage),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                color = Color.Gray.copy(alpha = 0.4f),
                                fontSize = 15.sp
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Center,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "Key logo indicator",
                                tint = if (isInputFocused) MaterialTheme.colorScheme.primary else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (activationCode.isNotBlank() && !isLoggingIn) {
                                    viewModel.login(activationCode)
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                            focusedContainerColor = Color.Black.copy(alpha = 0.25f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .onFocusChanged { isInputFocused = it.isFocused }
                            .border(
                                width = if (isInputFocused) 2.dp else 0.dp,
                                brush = if (isInputFocused) cyberGradient else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .onKeyEvent { keyEvent ->
                                if (keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter || keyEvent.nativeKeyEvent.keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER) {
                                    if (keyEvent.type == KeyEventType.KeyUp) {
                                        if (activationCode.isNotBlank() && !isLoggingIn) {
                                            viewModel.login(activationCode)
                                        }
                                    }
                                    true
                                } else {
                                    false
                                }
                            }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Premium login action button supporting remote DPAD focus and dynamic glowing borders
                    var isLoginBtnFocused by remember { mutableStateOf(false) }
                    Button(
                        onClick = { viewModel.login(activationCode) },
                        enabled = !isLoggingIn,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .onFocusChanged { isLoginBtnFocused = it.isFocused }
                            .border(
                                width = if (isLoginBtnFocused) 2.5.dp else 1.dp,
                                brush = if (isLoginBtnFocused) cyberGradient else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.05f))),
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (isLoggingIn) {
                                        Brush.linearGradient(listOf(Color.DarkGray, Color.Gray))
                                    } else {
                                        cyberGradient
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoggingIn) {
                                CircularProgressIndicator(
                                    color = Color.Black,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Text(
                                    text = LocaleHelper.translate("login", appLanguage),
                                    fontWeight = FontWeight.Black,
                                    color = if (themeAccent == "Magenta") Color.White else Color.Black,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Intellectual rights reserved Footer
            Text(
                text = LocaleHelper.translate("rights_reserved", appLanguage),
                color = Color.White.copy(alpha = 0.15f),
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LanguageChip(
    code: String,
    name: String,
    flag: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else if (isFocused) {
                    Color.White.copy(alpha = 0.15f)
                } else {
                    Color.Transparent
                }
            )
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = 1.5.dp,
                color = if (isFocused) MaterialTheme.colorScheme.secondary else if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = flag, fontSize = 14.sp)
            Text(
                text = name,
                color = if (isSelected) Color.Black else if (isFocused) Color.White else Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
