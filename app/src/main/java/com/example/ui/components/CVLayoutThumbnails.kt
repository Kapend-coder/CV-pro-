package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelTheme

@Composable
fun CVLayoutMiniThumbnail(
    theme: CVModelTheme,
    modifier: Modifier = Modifier
) {
    when (theme.layoutStyle) {
        CVLayoutStyle.CONGOLESE_CLASSIC -> CongoleseClassicThumbnail(theme, modifier)
        CVLayoutStyle.SIDEBAR_LEFT -> SidebarLeftThumbnail(theme, modifier)
        CVLayoutStyle.TOP_BANNER_TWO_COLUMN -> TopBannerThumbnail(theme, modifier)
        CVLayoutStyle.ATS_SINGLE_COLUMN -> AtsSingleColumnThumbnail(theme, modifier)
        CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL -> SidebarRightThumbnail(theme, modifier)
        CVLayoutStyle.EUROPASS_STRUCTURED -> EuropassThumbnail(theme, modifier)
    }
}

@Composable
private fun CongoleseClassicThumbnail(theme: CVModelTheme, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            MiniBar(0.55f, theme.primaryCompose, 5)
        }
        Spacer(modifier = Modifier.height(3.dp))

        // I. IDENTITES
        MiniBar(0.36f, theme.primaryCompose, 3)
        Box(modifier = Modifier.fillMaxWidth(0.36f).height(0.8.dp).background(theme.primaryCompose))
        repeat(4) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MiniBar(0.35f, Color(0xFF475569), 2)
                MiniBar(0.6f, Color(0xFF94A3B8), 2)
            }
        }
        Spacer(modifier = Modifier.height(3.dp))

        // II. ETUDES FAITES
        MiniBar(0.42f, theme.primaryCompose, 3)
        Box(modifier = Modifier.fillMaxWidth(0.42f).height(0.8.dp).background(theme.primaryCompose))
        MiniBar(0.92f, Color(0xFF334155), 2)
        MiniBar(0.8f, Color(0xFFCBD5E1), 2)
        Spacer(modifier = Modifier.height(3.dp))

        // III. EXPERIENCES
        MiniBar(0.55f, theme.primaryCompose, 3)
        Box(modifier = Modifier.fillMaxWidth(0.55f).height(0.8.dp).background(theme.primaryCompose))
        MiniBar(0.95f, Color(0xFF334155), 2)
        MiniBar(0.88f, Color(0xFFCBD5E1), 2)
        MiniBar(0.76f, Color(0xFFCBD5E1), 2)
    }
}

@Composable
private fun SidebarLeftThumbnail(theme: CVModelTheme, modifier: Modifier) {
    Row(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(0.35f)
                .fillMaxSize()
                .background(theme.primaryCompose)
                .padding(6.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (theme.showPhoto) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(22.dp)) {}
                    Spacer(modifier = Modifier.height(7.dp))
                }
                MiniBar(0.8f, Color.White.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(4.dp))
                MiniBar(0.6f, Color.White.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(4.dp))
                MiniBar(0.7f, Color.White.copy(alpha = 0.6f))
            }
        }
        Column(
            modifier = Modifier
                .weight(0.65f)
                .fillMaxSize()
                .background(Color.White)
                .padding(6.dp)
        ) {
            MiniBar(0.78f, theme.primaryCompose, 5)
            Spacer(modifier = Modifier.height(3.dp))
            MiniBar(0.55f, theme.secondaryCompose, 3)
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(theme.accentCompose))
            Spacer(modifier = Modifier.height(6.dp))
            MiniBar(0.9f, theme.secondaryCompose, 3)
            Spacer(modifier = Modifier.height(3.dp))
            MiniBar(0.7f, Color(0xFFCBD5E1))
            Spacer(modifier = Modifier.height(6.dp))
            MiniBar(0.85f, theme.secondaryCompose, 3)
            Spacer(modifier = Modifier.height(3.dp))
            MiniBar(0.6f, Color(0xFFCBD5E1))
            Spacer(modifier = Modifier.height(3.dp))
            MiniBar(0.75f, Color(0xFFCBD5E1))
        }
    }
}

@Composable
private fun TopBannerThumbnail(theme: CVModelTheme, modifier: Modifier) {
    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(theme.primaryCompose)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (theme.showPhoto) {
                Surface(shape = RoundedCornerShape(4.dp), color = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(20.dp)) {}
                Spacer(modifier = Modifier.width(6.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                MiniBar(0.85f, Color.White, 4)
                Spacer(modifier = Modifier.height(3.dp))
                MiniBar(0.6f, theme.sidebarAccentCompose, 3)
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(theme.accentCompose))
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .background(Color(0xFFF8FAFC))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MiniBar(0.85f, theme.primaryCompose, 4)
                MiniBar(0.95f, theme.primaryCompose.copy(alpha = 0.25f), 6)
                MiniBar(0.75f, theme.primaryCompose.copy(alpha = 0.25f), 6)
                MiniBar(0.8f, Color(0xFFCBD5E1))
            }
            Column(
                modifier = Modifier
                    .weight(0.64f)
                    .fillMaxHeight()
                    .background(Color.White)
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MiniBar(0.7f, theme.primaryCompose, 4)
                MiniBar(0.9f, Color(0xFFCBD5E1))
                MiniBar(0.8f, Color(0xFFCBD5E1))
                Spacer(modifier = Modifier.height(3.dp))
                MiniBar(0.65f, theme.secondaryCompose, 4)
                MiniBar(0.85f, Color(0xFFCBD5E1))
            }
        }
    }
}

@Composable
private fun AtsSingleColumnThumbnail(theme: CVModelTheme, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                MiniBar(0.75f, theme.primaryCompose, 5)
                Spacer(modifier = Modifier.height(3.dp))
                MiniBar(0.55f, theme.secondaryCompose, 3)
            }
            if (theme.showPhoto) {
                Surface(shape = CircleShape, color = theme.primaryCompose.copy(alpha = 0.25f), modifier = Modifier.size(16.dp)) {}
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(theme.primaryCompose))
        Spacer(modifier = Modifier.height(2.dp))
        MiniBar(0.45f, theme.primaryCompose, 4)
        MiniBar(0.95f, Color(0xFFCBD5E1))
        MiniBar(0.88f, Color(0xFFCBD5E1))
        Spacer(modifier = Modifier.height(3.dp))
        MiniBar(0.5f, theme.primaryCompose, 4)
        MiniBar(0.92f, Color(0xFFCBD5E1))
        MiniBar(0.8f, Color(0xFFCBD5E1))
        Spacer(modifier = Modifier.height(3.dp))
        MiniBar(0.45f, theme.primaryCompose, 4)
        MiniBar(0.7f, Color(0xFFCBD5E1))
    }
}

@Composable
private fun SidebarRightThumbnail(theme: CVModelTheme, modifier: Modifier) {
    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(3.dp).height(16.dp).background(theme.accentCompose))
            Spacer(modifier = Modifier.width(5.dp))
            Column(modifier = Modifier.weight(1f)) {
                MiniBar(0.7f, theme.primaryCompose, 4)
                Spacer(modifier = Modifier.height(3.dp))
                MiniBar(0.5f, theme.secondaryCompose, 3)
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(0.64f)
                    .fillMaxHeight()
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MiniBar(0.6f, theme.primaryCompose, 4)
                MiniBar(0.9f, Color(0xFFCBD5E1))
                MiniBar(0.8f, Color(0xFFCBD5E1))
                Spacer(modifier = Modifier.height(3.dp))
                MiniBar(0.65f, theme.secondaryCompose, 4)
                MiniBar(0.85f, Color(0xFFCBD5E1))
            }
            Column(
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .background(theme.primaryCompose.copy(alpha = 0.08f))
                    .padding(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (theme.showPhoto) {
                    Surface(shape = CircleShape, color = theme.primaryCompose, modifier = Modifier.size(18.dp)) {}
                }
                MiniBar(0.8f, theme.primaryCompose, 3)
                MiniBar(0.7f, Color(0xFF94A3B8))
                MiniBar(0.75f, Color(0xFF94A3B8))
            }
        }
    }
}

@Composable
private fun EuropassThumbnail(theme: CVModelTheme, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.primaryCompose.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (theme.showPhoto) {
                Surface(shape = RoundedCornerShape(3.dp), color = theme.primaryCompose, modifier = Modifier.size(18.dp)) {}
                Spacer(modifier = Modifier.width(5.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                MiniBar(0.75f, theme.primaryCompose, 4)
                Spacer(modifier = Modifier.height(2.dp))
                MiniBar(0.6f, Color(0xFF94A3B8))
            }
        }
        repeat(4) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(0.28f).padding(end = 4.dp)) {
                    MiniBar(0.9f, theme.primaryCompose, 3)
                }
                Column(modifier = Modifier.weight(0.72f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    MiniBar(0.95f, Color(0xFFCBD5E1))
                    MiniBar(0.7f, Color(0xFFE2E8F0))
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(Color(0xFFE2E8F0)))
        }
    }
}

@Composable
private fun MiniBar(fraction: Float, color: Color, heightDp: Int = 3) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(heightDp.dp)
            .background(color, RoundedCornerShape(1.dp))
    )
}
