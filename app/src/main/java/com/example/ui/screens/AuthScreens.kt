package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import android.content.ContextWrapper
import com.example.R
import com.example.ui.AppScreen
import com.example.ui.LogisticsViewModel
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

@Composable
fun OnboardingScreen(viewModel: LogisticsViewModel) {
    var currentSlide by remember { mutableStateOf(0) }
    val slides = listOf(
        Triple(
            "Quick Delivery At Your Doorstep",
            "Enjoy quick pick-up and delivery to your destination",
            Icons.Outlined.LocalShipping
        ),
        Triple(
            "Flexible Payment",
            "Different modes of payment either before and after delivery without stress",
            Icons.Outlined.AccountBalanceWallet
        ),
        Triple(
            "Real-time Tracking",
            "Track your packages/items from the comfort of your home till final destination",
            Icons.Outlined.LocationOn
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Logo Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_rehomove_logo_1785944135601),
                contentDescription = "REHOMOVE Logo",
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "REHOMOVE",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = BluePrimary,
                letterSpacing = 1.sp
            )
        }

        // Slide Graphic & Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(BluePrimary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = slides[currentSlide].third,
                    contentDescription = null,
                    tint = BluePrimary,
                    modifier = Modifier.size(100.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = slides[currentSlide].first,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = slides[currentSlide].second,
                fontSize = 15.sp,
                color = Slate500,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Page Indicator Dots
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (currentSlide == index) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (currentSlide == index) BluePrimary else Color.LightGray)
                    )
                }
            }
        }

        // Action Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentSlide < slides.size - 1) {
                OutlinedButton(
                    onClick = { viewModel.navigateTo(AppScreen.SIGN_IN) },
                    modifier = Modifier.testTag("onboarding_skip")
                ) {
                    Text("Skip", color = Slate500)
                }

                Button(
                    onClick = { currentSlide++ },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    modifier = Modifier.testTag("onboarding_next")
                ) {
                    Text("Next")
                }
            } else {
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SIGN_UP) },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_signup")
                ) {
                    Text("Sign Up", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SignUpScreen(viewModel: LogisticsViewModel) {
    var selectedRole by remember { mutableStateOf("Business") } // "Business" vs "Rider"
    var fullName by remember { mutableStateOf("Ken Nwaeze") }
    var email by remember { mutableStateOf("nwaezeken@gmail.com") }
    var vehicleTypeOrBusinessName by remember { mutableStateOf("070764480655") }
    var rcNumber by remember { mutableStateOf("RC-984572") }
    var password by remember { mutableStateOf("••••••••••••") }
    var passwordVisible by remember { mutableStateOf(false) }
    var agreeTerms by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Create an account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Complete the sign up process to get started",
            fontSize = 14.sp,
            color = Slate500
        )
        Text(
            text = "Step 1 of 2",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Slate500,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Role Selector Tabs (Business vs Rider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF1F5F9))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedRole == "Business") Color.White else Color.Transparent)
                    .clickable { selectedRole = "Business" },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BusinessCenter,
                        contentDescription = null,
                        tint = if (selectedRole == "Business") Slate900 else Slate500,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Business",
                        fontWeight = if (selectedRole == "Business") FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedRole == "Business") Slate900 else Slate500
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedRole == "Rider") Color.White else Color.Transparent)
                    .clickable { selectedRole = "Rider" },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TwoWheeler,
                        contentDescription = null,
                        tint = if (selectedRole == "Rider") Slate900 else Slate500,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Rider",
                        fontWeight = if (selectedRole == "Rider") FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedRole == "Rider") Slate900 else Slate500
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Full Name Field
        Text("Full Name", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = { Text("Abecd  fsgh") },
            modifier = Modifier.fillMaxWidth().testTag("signup_fullname_input"),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Email Address Field
        Text("Email Address", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("***********@mail.com") },
            modifier = Modifier.fillMaxWidth().testTag("signup_email_input"),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Dynamic Field based on Role
        Text(
            if (selectedRole == "Business") "Business Name" else "Vehicle Type / Phone",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = vehicleTypeOrBusinessName,
            onValueChange = { vehicleTypeOrBusinessName = it },
            placeholder = { Text("070764480655") },
            modifier = Modifier.fillMaxWidth().testTag("signup_role_field_input"),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        if (selectedRole == "Business") {
            Spacer(modifier = Modifier.height(14.dp))
            Text("RC Number", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = rcNumber,
                onValueChange = { rcNumber = it },
                placeholder = { Text("*********") },
                modifier = Modifier.fillMaxWidth().testTag("signup_rc_input"),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Password Field
        Text("Password", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("***********") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle password"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("signup_password_input"),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Terms Checkbox
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = agreeTerms,
                onCheckedChange = { agreeTerms = it },
                colors = CheckboxDefaults.colors(checkedColor = BluePrimary)
            )
            Text(
                text = "By ticking this box, you agree to our Terms and conditions and private policy",
                fontSize = 12.sp,
                color = Slate500,
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Submit Button
        Button(
            onClick = {
                val roleCode = if (selectedRole == "Business") "BUSINESS" else "RIDER"
                viewModel.setRole(roleCode)
                viewModel.navigateTo(AppScreen.MAIN_APP)
            },
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("signup_submit_button")
        ) {
            Text("Sign Up", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Already have an account? ", fontSize = 14.sp, color = Slate500)
            Text(
                "Sign in",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BluePrimary,
                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.SIGN_IN) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Social Logins & Third-Party Registrations
        Text(
            "or register using third-party account",
            fontSize = 12.sp,
            color = Slate500,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SocialIconBubble(
                letter = "f",
                color = Color(0xFF1877F2),
                onClick = { viewModel.registerWithThirdParty("Facebook", selectedRole) }
            )
            Spacer(modifier = Modifier.width(16.dp))
            SocialIconBubble(
                letter = "G",
                color = Color(0xFFEA4335),
                onClick = { viewModel.registerWithThirdParty("Google", selectedRole) }
            )
            Spacer(modifier = Modifier.width(16.dp))
            SocialIconBubble(
                letter = "",
                color = Color.Black,
                onClick = { viewModel.registerWithThirdParty("Apple", selectedRole) }
            )
        }
    }
}

@Composable
fun SignInScreen(viewModel: LogisticsViewModel) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
        ?: (context as? ContextWrapper)?.baseContext as? FragmentActivity

    var isAdminLogin by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("nwaezeken@gmail.com") }
    var password by remember { mutableStateOf("••••••••••••") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberPassword by remember { mutableStateOf(true) }
    var biometricFeedbackMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAdminLogin) "Admin Portal Sign In" else "Welcome Back",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            TextButton(onClick = {
                isAdminLogin = !isAdminLogin
                if (isAdminLogin) email = "admin@rehomove.com" else email = "nwaezeken@gmail.com"
            }) {
                Text(
                    text = if (isAdminLogin) "User Login" else "Admin Access",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BluePrimary
                )
            }
        }

        Text(
            text = if (isAdminLogin) "Sign in to access platform analytics & rider dispatch control" else "Fill in your email and password to continue",
            fontSize = 14.sp,
            color = Slate500,
            modifier = Modifier.padding(bottom = 28.dp)
        )

        // Email Address
        Text("Email Address", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth().testTag("signin_email_input"),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Password
        Text("Password", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle password"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("signin_password_input"),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberPassword,
                    onCheckedChange = { rememberPassword = it },
                    colors = CheckboxDefaults.colors(checkedColor = BluePrimary)
                )
                Text("Remember password", fontSize = 13.sp, color = Slate500)
            }

            Text(
                "Forgot Password?",
                fontSize = 13.sp,
                color = BluePrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.FORGOT_PASSWORD) }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        val targetRole = if (isAdminLogin || email.lowercase().contains("admin")) {
            "ADMIN"
        } else if (email.lowercase().contains("rider")) {
            "RIDER"
        } else {
            "BUSINESS"
        }

        // Log in Button
        Button(
            onClick = {
                viewModel.setRole(targetRole)
                viewModel.navigateTo(AppScreen.MAIN_APP)
            },
            colors = ButtonDefaults.buttonColors(containerColor = if (isAdminLogin) Slate900 else BluePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("signin_submit_button")
        ) {
            Text(
                text = if (isAdminLogin) "Log In to Admin Dashboard" else "Log In",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Biometric Sign In Button
        OutlinedButton(
            onClick = {
                if (activity != null) {
                    viewModel.authenticateWithBiometrics(
                        activity = activity,
                        targetRole = targetRole,
                        onSuccess = {
                            biometricFeedbackMessage = null
                        },
                        onError = { err ->
                            biometricFeedbackMessage = err
                        }
                    )
                } else {
                    // Fallback login if Activity context is wrapping
                    viewModel.setRole(targetRole)
                    viewModel.navigateTo(AppScreen.MAIN_APP)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("biometric_login_button"),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, BluePrimary),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = null,
                tint = BluePrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Fingerprint / Face ID Sign In",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BluePrimary
            )
        }

        biometricFeedbackMessage?.let { msg ->
            Text(
                text = msg,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Don't have an account? ", fontSize = 14.sp, color = Slate500)
            Text(
                "Sign Up",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BluePrimary,
                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.SIGN_UP) }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "or log in using third-party account",
            fontSize = 12.sp,
            color = Slate500,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SocialIconBubble(
                letter = "f",
                color = Color(0xFF1877F2),
                onClick = { viewModel.registerWithThirdParty("Facebook", "BUSINESS") }
            )
            Spacer(modifier = Modifier.width(16.dp))
            SocialIconBubble(
                letter = "G",
                color = Color(0xFFEA4335),
                onClick = { viewModel.registerWithThirdParty("Google", "BUSINESS") }
            )
            Spacer(modifier = Modifier.width(16.dp))
            SocialIconBubble(
                letter = "",
                color = Color.Black,
                onClick = { viewModel.registerWithThirdParty("Apple", "BUSINESS") }
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(viewModel: LogisticsViewModel) {
    var email by remember { mutableStateOf("nwaezeken@gmail.com") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        IconButton(onClick = { viewModel.navigateTo(AppScreen.SIGN_IN) }) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Forgot Password",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Enter your email address",
            fontSize = 14.sp,
            color = Slate500,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text("Email Address", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.navigateTo(AppScreen.OTP_VERIFICATION) },
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Send OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Remember password? Back to ", fontSize = 14.sp, color = Slate500)
            Text(
                "Sign in",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BluePrimary,
                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.SIGN_IN) }
            )
        }
    }
}

@Composable
fun OtpVerificationScreen(viewModel: LogisticsViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "OTP Verification",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Enter the 6 digit numbers sent to your email",
            fontSize = 14.sp,
            color = Slate500,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // 6 digit OTP boxes
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            val digits = listOf("2", "2", "2", "2", "2", "2")
            digits.forEach { digit ->
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .border(1.dp, BluePrimary, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(digit, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "If you didn't receive code, Resend",
            fontSize = 13.sp,
            color = BluePrimary,
            modifier = Modifier.clickable { }
        )

        Spacer(modifier = Modifier.height(36.dp))

        Button(
            onClick = { viewModel.navigateTo(AppScreen.SET_NEW_PASSWORD) },
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Set New Password", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SetNewPasswordScreen(viewModel: LogisticsViewModel) {
    var newPassword by remember { mutableStateOf("••••••••") }
    var confirmPassword by remember { mutableStateOf("••••••••") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Text(
            text = "New Password",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Enter new password",
            fontSize = 14.sp,
            color = Slate500,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text("New Password", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Confirm Password", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.navigateTo(AppScreen.SIGN_IN) },
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Log in", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SocialIconBubble(
    letter: String,
    color: Color,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.3f), CircleShape)
            .clickable { onClick() }
            .testTag("social_auth_$letter"),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
