package com.example.syncspace.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens

enum class MainTab {
    Home,
    Finance,
    Center,
    Calendar,
    Tasks
}

private fun buildCurvedBarPath(width: Float, height: Float, density: Float): Path {
    val center = width / 2f
    val notchHalfWidth = 70.106f * density
    val notchDepth = 40f * density

    return Path().apply {
        moveTo(0f, 0f)
        lineTo(center - notchHalfWidth, 0f)
        cubicTo(
            center - 56.981f * density, 0f,
            center - 46.641f * density, 11.504f * density,
            center - 38.672f * density, 21.932f * density
        )
        cubicTo(
            center - 30.348f * density, 32.824f * density,
            center - 16.135f * density, notchDepth,
            center, notchDepth
        )
        cubicTo(
            center + 16.135f * density, notchDepth,
            center + 30.348f * density, 32.824f * density,
            center + 38.672f * density, 21.932f * density
        )
        cubicTo(
            center + 46.641f * density, 11.504f * density,
            center + 56.981f * density, 0f,
            center + notchHalfWidth, 0f
        )
        lineTo(width, 0f)
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }
}

@Composable
fun MainBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SyncSpaceThemeTokens.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(104.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(72.dp)
                .drawBehind {
                    val path = buildCurvedBarPath(size.width, size.height, density)
                    drawIntoCanvas { canvas ->
                        val shadowPaint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            color = android.graphics.Color.WHITE
                            setShadowLayer(
                                18.dp.toPx(),
                                0f,
                                (-2).dp.toPx(),
                                android.graphics.Color.argb(38, 0, 0, 0)
                            )
                        }
                        canvas.nativeCanvas.drawPath(path.asAndroidPath(), shadowPaint)
                    }
                    drawPath(path = path, color = Color.White)
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(
                        iconRes = R.drawable.ic_nav_home,
                        contentDescription = "Home",
                        selected = selectedTab == MainTab.Home,
                        onClick = { onTabSelected(MainTab.Home) }
                    )
                    BottomNavItem(
                        iconRes = R.drawable.ic_nav_finance,
                        contentDescription = "Finance",
                        selected = selectedTab == MainTab.Finance,
                        onClick = { onTabSelected(MainTab.Finance) }
                    )
                }

                Spacer(modifier = Modifier.width(88.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(
                        iconRes = R.drawable.ic_nav_calendar,
                        contentDescription = "Calendar",
                        selected = selectedTab == MainTab.Calendar,
                        onClick = { onTabSelected(MainTab.Calendar) }
                    )
                    BottomNavItem(
                        iconRes = R.drawable.ic_nav_tasks,
                        contentDescription = "Tasks",
                        selected = selectedTab == MainTab.Tasks,
                        onClick = { onTabSelected(MainTab.Tasks) }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(64.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = colors.primaryBlue.copy(alpha = 0.45f),
                    spotColor = colors.primaryBlue.copy(alpha = 0.45f)
                )
                .clip(CircleShape)
                .background(brush = colors.middleButtonGradient)
                .clickable { onTabSelected(MainTab.Center) },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_syncspace_logo_white),
                contentDescription = "SyncSpace",
                modifier = Modifier.size(33.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    iconRes: Int,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(56.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = if (selected) colors.primaryNavy else colors.textBodyGray,
            modifier = Modifier.size(24.dp)
        )

        Box(
            modifier = Modifier
                .width(42.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(if (selected) colors.primaryNavy else Color.Transparent)
        )
    }
}
