package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.util.AppLanguage
import com.example.util.LanguageState
import com.example.util.ThemeState
import com.example.util.currentStrings

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ThemeToggleButton(
    modifier: Modifier = Modifier
) {
    val isDark = ThemeState.isDarkMode

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
        modifier = modifier
            .clickable {
                ThemeState.isDarkMode = !ThemeState.isDarkMode
            }
            .testTag("theme_toggle_btn")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = isDark,
                transitionSpec = { fadeIn() with fadeOut() },
                label = "themeToggle"
            ) { dark ->
                Text(
                    text = if (dark) "🌙" else "☀️",
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun HeaderControlButtons(
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        ThemeToggleButton()
        Spacer(modifier = Modifier.width(6.dp))
        LanguageToggleButton()
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun LanguageToggleButton(
    modifier: Modifier = Modifier
) {
    val current = LanguageState.currentLanguage

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = modifier
            .clickable {
                LanguageState.currentLanguage = if (current == AppLanguage.BURMESE) {
                    AppLanguage.ENGLISH
                } else {
                    AppLanguage.BURMESE
                }
            }
            .testTag("language_toggle_btn")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = current,
                transitionSpec = { fadeIn() with fadeOut() },
                label = "langToggle"
            ) { targetLang ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = targetLang.flag, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = targetLang.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
