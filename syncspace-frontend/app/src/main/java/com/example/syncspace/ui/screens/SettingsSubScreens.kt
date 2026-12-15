package com.example.syncspace.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens

@Composable
internal fun AvatarCircle(
    photoUri: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val bitmap: ImageBitmap? = remember(photoUri) {
        if (photoUri.isNullOrBlank()) {
            null
        } else {
            runCatching {
                val uri = Uri.parse(photoUri)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                var sampleSize = 1
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                while (maxDim / sampleSize > 512) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Black)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun EditProfileScreen(
    modifier: Modifier = Modifier,
    title: String = "Edit profile",
    subtitle: String = "Update your name, email, and profile photo.",
    workspaceName: String = "Personal",
    initialName: String = "",
    initialEmail: String = "",
    initialPhotoUri: String? = null,
    onBackClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onSaveProfile: (name: String, email: String, photoUri: String?) -> Unit = { _, _, _ -> }
) {
    val colors = SyncSpaceThemeTokens.colors
    var name by remember(initialName) { mutableStateOf(initialName) }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var photoUri by remember(initialPhotoUri) { mutableStateOf(initialPhotoUri) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceLightGray)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        HomeTopBar(
            workspaceName = workspaceName,
            onWorkspaceClick = onWorkspaceClick,
            onNotificationClick = onNotificationClick
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minContentHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = minContentHeight)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onBackClick),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                contentDescription = "Back",
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = title,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 32.sp,
                                color = colors.headingNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = subtitle,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.textSlateGray
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(vertical = 20.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarCircle(
                                photoUri = photoUri,
                                size = 84.dp,
                                onClick = { photoPicker.launch("image/*") }
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.infoCardBg)
                                        .clickable { photoPicker.launch("image/*") }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "Change photo",
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = colors.primaryNavy
                                    )
                                }

                                if (photoUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(colors.chipUnselectedBg)
                                            .clickable { photoUri = null }
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "Remove",
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = colors.textBodyGray
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        SettingsTextField(
                            label = "Full name",
                            value = name,
                            onValueChange = {
                                name = it
                                errorMessage = null
                            },
                            placeholder = "Enter your name"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SettingsTextField(
                            label = "Email address",
                            value = email,
                            onValueChange = {
                                email = it
                                errorMessage = null
                            },
                            placeholder = "Enter your email"
                        )

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            SettingsErrorBanner(message = errorMessage ?: "")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.38f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .clickable(onClick = onBackClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = colors.primaryNavy
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.62f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primaryNavy)
                                .clickable {
                                    when {
                                        name.isBlank() -> errorMessage = "Name cannot be empty"
                                        email.isBlank() || !email.contains("@") -> errorMessage = "Please enter a valid email address"
                                        else -> onSaveProfile(name.trim(), email.trim(), photoUri)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Save changes",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PasswordSecurityScreen(
    modifier: Modifier = Modifier,
    workspaceName: String = "Personal",
    onBackClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onPasswordUpdated: () -> Unit = {}
) {
    val colors = SyncSpaceThemeTokens.colors
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrentPassword by remember { mutableStateOf(false) }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var twoFactorEnabled by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceLightGray)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        HomeTopBar(
            workspaceName = workspaceName,
            onWorkspaceClick = onWorkspaceClick,
            onNotificationClick = onNotificationClick
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minContentHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = minContentHeight)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onBackClick),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                contentDescription = "Back",
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Password & security",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 32.sp,
                                color = colors.headingNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Keep your account protected with a strong password.",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.textSlateGray
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "Change password",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.headingNavy
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsTextField(
                            label = "Current password",
                            value = currentPassword,
                            onValueChange = {
                                currentPassword = it
                                errorMessage = null
                            },
                            placeholder = "Enter current password",
                            isPassword = true,
                            passwordVisible = showCurrentPassword,
                            onTogglePasswordVisibility = { showCurrentPassword = !showCurrentPassword }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        SettingsTextField(
                            label = "New password",
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                errorMessage = null
                            },
                            placeholder = "At least 6 characters",
                            isPassword = true,
                            passwordVisible = showNewPassword,
                            onTogglePasswordVisibility = { showNewPassword = !showNewPassword }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        SettingsTextField(
                            label = "Confirm new password",
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                errorMessage = null
                            },
                            placeholder = "Re-enter new password",
                            isPassword = true,
                            passwordVisible = showConfirmPassword,
                            onTogglePasswordVisibility = { showConfirmPassword = !showConfirmPassword }
                        )

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            SettingsErrorBanner(message = errorMessage ?: "")
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "Security",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.headingNavy
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .clickable { twoFactorEnabled = !twoFactorEnabled }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Two-factor authentication",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = colors.headingNavy
                                )
                                Text(
                                    text = "Require email OTP on new devices",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 12.sp,
                                    color = colors.textBodyGray
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (twoFactorEnabled) colors.primaryBlue else colors.black20)
                                    .padding(3.dp),
                                contentAlignment = if (twoFactorEnabled) Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.38f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .clickable(onClick = onBackClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = colors.primaryNavy
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.62f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primaryNavy)
                                .clickable {
                                    when {
                                        currentPassword.isBlank() -> errorMessage = "Please enter your current password"
                                        newPassword.length < 6 -> errorMessage = "New password must be at least 6 characters"
                                        newPassword != confirmPassword -> errorMessage = "New passwords do not match"
                                        else -> onPasswordUpdated()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Update password",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditGroupScreen(
    modifier: Modifier = Modifier,
    initialGroupName: String = "",
    initialPhotoUri: String? = null,
    onBackClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onSaveGroup: (name: String, photoUri: String?) -> Unit = { _, _ -> }
) {
    val colors = SyncSpaceThemeTokens.colors
    var groupName by remember(initialGroupName) { mutableStateOf(initialGroupName) }
    var photoUri by remember(initialPhotoUri) { mutableStateOf(initialPhotoUri) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceLightGray)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        HomeTopBar(
            workspaceName = initialGroupName.ifBlank { "Team" },
            onWorkspaceClick = onWorkspaceClick,
            onNotificationClick = onNotificationClick
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minContentHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = minContentHeight)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onBackClick),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                contentDescription = "Back",
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Edit group",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 32.sp,
                                color = colors.headingNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Update your group name and workspace photo.",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.textSlateGray
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(vertical = 20.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarCircle(
                                photoUri = photoUri,
                                size = 84.dp,
                                onClick = { photoPicker.launch("image/*") }
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.infoCardBg)
                                        .clickable { photoPicker.launch("image/*") }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "Change group photo",
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = colors.primaryNavy
                                    )
                                }

                                if (photoUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(colors.chipUnselectedBg)
                                            .clickable { photoUri = null }
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "Remove",
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = colors.textBodyGray
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        SettingsTextField(
                            label = "Group name",
                            value = groupName,
                            onValueChange = {
                                groupName = it
                                errorMessage = null
                            },
                            placeholder = "e.g. CompostMind"
                        )

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            SettingsErrorBanner(message = errorMessage ?: "")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.38f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .clickable(onClick = onBackClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = colors.primaryNavy
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.62f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primaryNavy)
                                .clickable {
                                    if (groupName.isBlank()) {
                                        errorMessage = "Group name cannot be empty"
                                    } else {
                                        onSaveGroup(groupName.trim(), photoUri)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Save group",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null
) {
    val colors = SyncSpaceThemeTokens.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = colors.headingNavy
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = colors.textMutedGray
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = colors.headingNavy
                    ),
                    singleLine = true,
                    visualTransformation = if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    cursorBrush = SolidColor(colors.primaryNavy)
                )
            }

            if (isPassword && onTogglePasswordVisibility != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (passwordVisible) "Hide" else "Show",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.primaryBlue,
                    modifier = Modifier
                        .clickable(onClick = onTogglePasswordVisibility)
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsErrorBanner(message: String) {
    val colors = SyncSpaceThemeTokens.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.red100.copy(alpha = 0.12f))
            .border(1.dp, colors.red100.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = colors.red100
        )
    }
}
