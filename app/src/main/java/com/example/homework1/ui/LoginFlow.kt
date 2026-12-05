package com.example.homework1.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.example.homework1.ui.theme.*
import kotlinx.coroutines.delay

enum class LoginState {
    SPLASH, LOGIN, VALIDATING, OTP, SUCCESS
}

@Composable
fun LoginFlow(
    onFlowComplete: () -> Unit
) {
    var currentState by remember { mutableStateOf(LoginState.SPLASH) }

    AnimatedContent(
        targetState = currentState,
        transitionSpec = {
            fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
        },
        label = "LoginFlowTransition"
    ) { state ->
        when (state) {
            LoginState.SPLASH -> SplashView { currentState = LoginState.LOGIN }
            LoginState.LOGIN -> DigitalVerifyLoginView(
                onLoginClick = { currentState = LoginState.VALIDATING }
            )
            LoginState.VALIDATING -> ValidatingView { currentState = LoginState.OTP }
            LoginState.OTP -> OtpView(
                onVerifyClick = { currentState = LoginState.SUCCESS }
            )
            LoginState.SUCCESS -> SuccessView(
                onContinueClick = onFlowComplete
            )
        }
    }
}

@Composable
fun SplashView(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinArenaBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            DigitalVerifyLogo(size = 120.dp)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Digital Verify",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "BACKOFFICE",
                color = WinArenaPrimary,
                fontSize = 14.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(64.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = WinArenaPrimary,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading...",
                color = WinArenaTextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun DigitalVerifyLoginView(onLoginClick: () -> Unit) {
    var email by remember { mutableStateOf("emp90210@verify.com") }
    var password by remember { mutableStateOf("••••••••••••") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinArenaBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                DigitalVerifyLogo(size = 32.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Digital Verify",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.height(64.dp))
            
            Text(
                text = "Control Desk",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Enter your credentials",
                color = WinArenaTextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Email", color = WinArenaTextSecondary, fontSize = 14.sp)
                WinArenaTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "email@verify.com"
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text("Password", color = WinArenaTextSecondary, fontSize = 14.sp)
                WinArenaTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Password",
                    isPassword = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Forgot your password?",
                color = WinArenaPrimary,
                modifier = Modifier.align(Alignment.End).clickable { },
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WinArenaPrimary)
            ) {
                Text("Log in", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(48.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = WinArenaDivider)
                Text("or continue with", color = WinArenaTextSecondary, modifier = Modifier.padding(horizontal = 16.dp), fontSize = 12.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = WinArenaDivider)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialIconSmall(assetName = "twitch.svg")
                SocialIconSmall(assetName = "gmail.svg")
                SocialIconSmall(assetName = "steam.svg")
                SocialIconSmall(assetName = "telegram.svg")
            }
        }
    }
}

@Composable
fun ValidatingView(onComplete: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2500)
        onComplete()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinArenaBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            DigitalVerifyLogo(size = 32.dp, modifier = Modifier.align(Alignment.Start).padding(24.dp))
            Spacer(modifier = Modifier.weight(1f))
            CircularProgressIndicator(
                modifier = Modifier.size(80.dp),
                color = WinArenaPrimary,
                strokeWidth = 6.dp
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Validating credentials",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Please wait...",
                color = WinArenaTextSecondary,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.weight(1.2f))
        }
    }
}

@Composable
fun OtpView(onVerifyClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinArenaBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DigitalVerifyLogo(size = 32.dp, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(64.dp))
            Text(
                text = "Two-step\nverification",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "We have sent a verification\ncode to your email.",
                color = WinArenaTextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("2", "4", "7", "1", "6", "9").forEach { digit ->
                    OtpDigit(digit)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Resend code in 00:45",
                color = WinArenaTextSecondary,
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onVerifyClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WinArenaPrimary)
            ) {
                Text("Verify", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Use backup code",
                color = WinArenaPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SuccessView(onContinueClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinArenaBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(WinArenaPrimary.copy(alpha = 0.2f), CircleShape)
                    .border(2.dp, WinArenaPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Welcome back!",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Successful login",
                color = WinArenaTextSecondary,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(64.dp))
            Button(
                onClick = onContinueClick,
                modifier = Modifier.fillMaxWidth(0.8f).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WinArenaPrimary)
            ) {
                Text("Continue", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DigitalVerifyLogo(size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data("file:///android_asset/img/logo.svg")
            .decoderFactory(SvgDecoder.Factory())
            .build(),
        contentDescription = "Logo",
        modifier = modifier.size(size)
    )
}

@Composable
fun OtpDigit(digit: String) {
    Surface(
        modifier = Modifier.size(45.dp),
        shape = RoundedCornerShape(8.dp),
        color = WinArenaSecondary,
        border = androidx.compose.foundation.BorderStroke(1.dp, WinArenaBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = digit, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SocialIconSmall(assetName: String) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier.size(56.dp),
        shape = RoundedCornerShape(12.dp),
        color = WinArenaSecondary,
        border = androidx.compose.foundation.BorderStroke(1.dp, WinArenaBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data("file:///android_asset/img/$assetName")
                    .decoderFactory(SvgDecoder.Factory())
                    .build(),
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginFlowPreview() {
    Homework1Theme {
        LoginFlow(onFlowComplete = {})
    }
}
