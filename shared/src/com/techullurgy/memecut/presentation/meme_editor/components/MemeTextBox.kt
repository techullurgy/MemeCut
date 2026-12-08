package com.techullurgy.memecut.presentation.meme_editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techullurgy.memecut.presentation.core.util.rememberFillTextStyle
import com.techullurgy.memecut.presentation.core.util.rememberStrokeTextStyle
import com.techullurgy.memecut.presentation.meme_editor.core.MemeText
import com.techullurgy.memecut.presentation.meme_editor.core.TextBoxInteractionState
import com.techullurgy.memecut.ui.theme.icons.icon_close
import kotlinx.coroutines.delay
import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.delete_text
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun MemeTextBox(
    memeText: MemeText,
    textBoxInteractionState: TextBoxInteractionState,
    maxWidth: Dp,
    maxHeight: Dp,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    onTextChange: (String) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val memeTextFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(textBoxInteractionState) {
        if(textBoxInteractionState is TextBoxInteractionState.Editing) {
            memeTextFocusRequester.requestFocus()
            delay(100.milliseconds)
            keyboardController?.show()
        }
    }

    LaunchedEffect(textBoxInteractionState, memeText.id) {
        if(textBoxInteractionState !is TextBoxInteractionState.Selected) {
            focusManager.clearFocus()
        }
    }

    Box(modifier) {
        val isMemeTextSelected = (textBoxInteractionState is TextBoxInteractionState.Selected &&
                textBoxInteractionState.textBoxId == memeText.id) ||
                (textBoxInteractionState is TextBoxInteractionState.Editing &&
                        textBoxInteractionState.textBoxId == memeText.id)
        Box(
            modifier = Modifier
                .sizeIn(maxWidth = maxWidth, maxHeight = maxHeight)
                .border(
                    width = 2.dp,
                    color = if(isMemeTextSelected) {
                        MaterialTheme.colorScheme.primary
                    } else Color.Transparent,
                    shape = RoundedCornerShape(4.dp)
                )
                .background(
                    color = if(textBoxInteractionState is TextBoxInteractionState.Editing &&
                        textBoxInteractionState.textBoxId == memeText.id) {
                        Color.Black.copy(alpha = 0.15f)
                    } else Color.Transparent,
                    shape = RoundedCornerShape(4.dp)
                )
                .combinedClickable(
                    onClick = onClick,
                    onDoubleClick = onDoubleClick
                )
        ) {
            val strokeTextStyle = rememberStrokeTextStyle()
            val fillTextStyle = rememberFillTextStyle()
            val textPadding = 8.dp
            if(textBoxInteractionState is TextBoxInteractionState.Editing &&
                textBoxInteractionState.textBoxId == memeText.id) {
                OutlinedImpactTextField(
                    text = memeText.text,
                    onTextChange = onTextChange,
                    strokeTextStyle = strokeTextStyle,
                    fillTextStyle = fillTextStyle,
                    maxWidth = maxWidth - (textPadding * 2),
                    maxHeight = maxHeight - (textPadding * 2),
                    modifier = Modifier
                        .focusRequester(memeTextFocusRequester)
                        .padding(textPadding)
                )
            } else {
                OutlinedImpactText(
                    text = memeText.text,
                    strokeTextStyle = strokeTextStyle,
                    fillTextStyle = fillTextStyle,
                    modifier = Modifier
                        .padding(textPadding)
                )
            }
        }
        if(isMemeTextSelected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopEnd)
                    .offset(
                        x = 12.dp,
                        y = -(12).dp
                    )
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
                    .clickable {
                        onDeleteClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon_close,
                    contentDescription = stringResource(Res.string.delete_text),
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}