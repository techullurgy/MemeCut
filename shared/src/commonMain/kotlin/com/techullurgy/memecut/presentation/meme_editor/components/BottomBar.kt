package com.techullurgy.memecut.presentation.meme_editor.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techullurgy.memecut.ui.theme.icons.icon_share
import com.techullurgy.memecut.ui.theme.icons.icon_text_add
import memecut.shared.generated.resources.Res
import memecut.shared.generated.resources.add_text
import memecut.shared.generated.resources.editor_hint
import memecut.shared.generated.resources.editor_title
import memecut.shared.generated.resources.share_action
import org.jetbrains.compose.resources.stringResource

/** Compact layout: a floating pill toolbar docked to the bottom of the screen. */
@Composable
internal fun BottomBar(
    onAddTextClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 12.dp,
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .widthIn(max = 480.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AddTextButton(onClick = onAddTextClick, modifier = Modifier.weight(1f))
            ShareButton(onClick = onSaveClick, modifier = Modifier.weight(1f))
        }
    }
}

/** Wide layout: a persistent side panel with the same actions plus a short hint. */
@Composable
internal fun SidePanel(
    onAddTextClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(Res.string.editor_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(Res.string.editor_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            AddTextButton(onClick = onAddTextClick, modifier = Modifier.fillMaxWidth())
            ShareButton(onClick = onSaveClick, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun AddTextButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(icon_text_add, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.padding(start = 8.dp))
        Text(stringResource(Res.string.add_text), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ShareButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Icon(icon_share, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.padding(start = 8.dp))
        Text(stringResource(Res.string.share_action), style = MaterialTheme.typography.labelLarge)
    }
}
