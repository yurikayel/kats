package kayel.app.kats.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import kayel.app.kats.presentation.KatsUiState
import kayel.app.kats.presentation.KatsViewModel

private val Purple950 = Color(0xFF1E1033)
private val Purple900 = Color(0xFF2D1B4E)
private val Purple700 = Color(0xFF6B46C1)
private val Pink500 = Color(0xFFEC4899)
private val Purple200 = Color(0xFFD8B4FE)

@Composable
fun KatsApp(viewModel: KatsViewModel) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple700,
            secondary = Pink500,
            background = Purple950,
            surface = Purple900,
        ),
    ) {
        val uiState by viewModel.uiState.collectAsState()
        KatsScreen(
            uiState = uiState,
            onTagChanged = viewModel::onTagChanged,
            onCaptionChanged = viewModel::onCaptionChanged,
            onRefresh = viewModel::refreshCat,
            onSurprise = viewModel::surpriseMe,
            onReset = viewModel::reset,
            onRetry = viewModel::retry,
            onImageError = viewModel::onImageLoadError,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatsScreen(
    uiState: KatsUiState,
    onTagChanged: (String) -> Unit,
    onCaptionChanged: (String) -> Unit,
    onRefresh: () -> Unit,
    onSurprise: () -> Unit,
    onReset: () -> Unit,
    onRetry: () -> Unit,
    onImageError: () -> Unit,
) {
    val background = Brush.verticalGradient(
        colors = listOf(Purple950, Purple900, Color(0xFF120A22)),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Kats",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = Purple200,
            )
            Text(
                text = "Cat GIF Explorer — one app, three platforms",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFC4B5FD),
                textAlign = TextAlign.Center,
            )

            CatMediaCard(uiState = uiState, onRetry = onRetry, onImageError = onImageError)

            ControlsCard(
                uiState = uiState,
                onTagChanged = onTagChanged,
                onCaptionChanged = onCaptionChanged,
                onRefresh = onRefresh,
                onSurprise = onSurprise,
                onReset = onReset,
            )

            StatusCard(uiState = uiState)
        }
    }
}

@Composable
private fun CatMediaCard(
    uiState: KatsUiState,
    onRetry: () -> Unit,
    onImageError: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Purple900.copy(alpha = 0.7f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0F071A)),
            contentAlignment = Alignment.Center,
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(color = Pink500)
                uiState.currentGif != null -> AsyncImage(
                    model = uiState.currentGif.url,
                    contentDescription = uiState.currentGif.altText,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onState = { state ->
                        if (state is AsyncImagePainter.State.Error) onImageError()
                    },
                )
                else -> Text("Waiting for a cat...", color = Purple200)
            }
        }

        uiState.errorMessage?.let { message ->
            Text(text = message, color = Color(0xFFFCA5A5), textAlign = TextAlign.Center)
            TextButton(onClick = onRetry) {
                Text("Try again", color = Pink500)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ControlsCard(
    uiState: KatsUiState,
    onTagChanged: (String) -> Unit,
    onCaptionChanged: (String) -> Unit,
    onRefresh: () -> Unit,
    onSurprise: () -> Unit,
    onReset: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Purple900.copy(alpha = 0.55f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded && !uiState.tagsLoading },
        ) {
            OutlinedTextField(
                value = uiState.selectedTag.ifEmpty { "Any mood" },
                onValueChange = {},
                readOnly = true,
                label = { Text("Pick a vibe") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = fieldColors(),
                enabled = !uiState.tagsLoading,
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("Any mood") },
                    onClick = {
                        onTagChanged("")
                        expanded = false
                    },
                )
                uiState.availableTags.forEach { tag ->
                    DropdownMenuItem(
                        text = { Text(tag) },
                        onClick = {
                            onTagChanged(tag)
                            expanded = false
                        },
                    )
                }
            }
        }

        OutlinedTextField(
            value = uiState.caption,
            onValueChange = onCaptionChanged,
            label = { Text("Add a caption") },
            placeholder = { Text("Meow!") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onRefresh,
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Purple700),
            ) {
                Text("Show me a cat")
            }
            OutlinedButton(
                onClick = onSurprise,
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f),
            ) {
                Text("Surprise me")
            }
        }

        TextButton(onClick = onReset, enabled = !uiState.isLoading) {
            Text("Reset", color = Purple200)
        }

        uiState.tagsError?.let { message ->
            Text(text = message, color = Color(0xFFFDE68A), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StatusCard(uiState: KatsUiState) {
    val message = uiState.statusMessage ?: return
    Text(
        text = message,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Purple900.copy(alpha = 0.4f))
            .padding(16.dp),
        color = Purple200,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Pink500,
    unfocusedBorderColor = Purple700,
    focusedLabelColor = Pink500,
    unfocusedLabelColor = Purple200,
    cursorColor = Pink500,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color(0xFFE9D5FF),
)
