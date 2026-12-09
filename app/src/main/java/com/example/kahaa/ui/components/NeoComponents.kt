package com.example.kahaa.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.model.AppScreen
import com.example.kahaa.model.EventStatus
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizPlaceholderText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleSoftBg
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow

/**
 * Neo-brutalist card with thick dark navy border and solid offset drop shadow.
 */
@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = QuizWhite,
    borderColor: Color = QuizDarkInk,
    shadowColor: Color = QuizDarkInk,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 2.dp,
    shadowOffsetY: Dp = 4.dp,
    shadowOffsetX: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier.padding(
            end = if (shadowOffsetX > 0.dp) shadowOffsetX else 0.dp,
            bottom = shadowOffsetY
        )
    ) {
        if (shadowOffsetY > 0.dp || shadowOffsetX > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffsetX, y = shadowOffsetY)
                    .clip(shape)
                    .background(shadowColor)
            )
        }
        val clickableModifier = if (onClick != null) {
            Modifier.clickable(onClick = onClick)
        } else {
            Modifier
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(backgroundColor)
                .border(borderWidth, borderColor, shape)
                .then(clickableModifier)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun NeoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = QuizYellow,
    contentColor: Color = QuizDarkInk,
    borderColor: Color = QuizDarkInk,
    cornerRadius: Dp = 18.dp,
    height: Dp = 54.dp,
    shadowOffsetY: Dp = 4.dp,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveContainer = if (enabled) containerColor else containerColor.copy(alpha = 0.55f)
    val effectiveContent = if (enabled) contentColor else contentColor.copy(alpha = 0.6f)
    Box(
        modifier = modifier.padding(bottom = shadowOffsetY)
    ) {
        if (shadowOffsetY > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = shadowOffsetY)
                    .clip(shape)
                    .background(borderColor)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .background(effectiveContainer)
                .border(2.dp, borderColor, shape)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = effectiveContent,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun NeoSquareIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    backgroundColor: Color = QuizWhite,
    cornerRadius: Dp = 12.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier.padding(bottom = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(y = 3.dp)
                .clip(shape)
                .background(QuizDarkInk)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(backgroundColor)
                .border(2.dp, QuizDarkInk, shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun NeoIconBox(
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    cornerRadius: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(backgroundColor)
            .border(2.dp, QuizDarkInk, shape),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun NeoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    shadowOffsetY: Dp = 3.dp,
    singleLine: Boolean = true,
    isPassword: Boolean = false,
    minHeight: Dp = 52.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.padding(bottom = shadowOffsetY)) {
        if (shadowOffsetY > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = shadowOffsetY)
                    .clip(shape)
                    .background(QuizDarkInk)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(minHeight)
                .clip(shape)
                .background(QuizWhite)
                .border(2.dp, QuizDarkInk, shape)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = QuizPlaceholderText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                cursorBrush = SolidColor(QuizPurple),
                textStyle = TextStyle(
                    color = QuizDarkInk,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    textColor: Color = QuizDarkInk,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = backgroundColor,
        border = BorderStroke(1.5.dp, QuizDarkInk)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EventStatusPill(status: EventStatus) {
    val bg = when (status) {
        EventStatus.ACTIVE -> QuizMint
        EventStatus.UPCOMING -> QuizYellow
        EventStatus.FINISHED -> QuizPurpleSoftBg
    }
    StatusPill(text = status.label, backgroundColor = bg)
}

@Composable
fun DomainEventStatusPill(status: com.example.kahaa.domain.model.EventStatus) {
    val bg = when (status) {
        com.example.kahaa.domain.model.EventStatus.ACTIVE -> QuizMint
        com.example.kahaa.domain.model.EventStatus.UPCOMING -> QuizYellow
        com.example.kahaa.domain.model.EventStatus.FINISHED -> QuizPurpleSoftBg
    }
    StatusPill(text = status.label, backgroundColor = bg)
}

@Composable
fun AvatarCircle(
    letter: String,
    backgroundColor: Color = QuizCoral,
    size: Dp = 48.dp,
    textColor: Color = QuizDarkInk
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(2.5.dp, QuizDarkInk, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.uppercase(),
            color = textColor,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun PlayerBottomNavBar(
    currentScreen: AppScreen,
    onSelectScreen: (AppScreen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(QuizWhite)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 2.dp, color = QuizDarkInk)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                selected = currentScreen == AppScreen.HOME,
                onClick = { onSelectScreen(AppScreen.HOME) }
            ) { iconColor ->
                HomeNavIcon(color = iconColor)
            }
            NavTabItem(
                selected = currentScreen == AppScreen.EVENTS,
                onClick = { onSelectScreen(AppScreen.EVENTS) }
            ) { iconColor ->
                CalendarNavIcon(color = iconColor)
            }
            NavTabItem(
                selected = currentScreen == AppScreen.PROFILE,
                onClick = { onSelectScreen(AppScreen.PROFILE) }
            ) { iconColor ->
                UserNavIcon(color = iconColor)
            }
        }
    }
}

@Composable
private fun NavTabItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    if (selected) {
        Box(
            modifier = Modifier
                .padding(bottom = 3.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
        ) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(42.dp)
                    .offset(y = 3.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(QuizDarkInk)
            )
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(QuizPurple)
                    .border(2.dp, QuizDarkInk, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                icon(QuizWhite)
            }
        }
    } else {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(45.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            icon(QuizDarkInk)
        }
    }
}
