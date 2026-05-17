package com.serviceapp.appteay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1A73E8),
                    onPrimary = Color.White,
                    surface = Color.White,
                    onSurface = Color.Black
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FortuneTellerScreen()
                }
            }
        }
    }
}

@Composable
fun FortuneTellerScreen() {
    var name by remember { mutableStateOf("") }
    var resultNumber by remember { mutableStateOf<Int?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            textAlign = TextAlign.Start
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                errorMessage = null
            },
            label = { Text(stringResource(R.string.enter_name_hint)) },
            modifier = Modifier.fillMaxWidth(),
            isError = errorMessage != null,
            supportingText = {
                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isBlank()) {
                    errorMessage = "Please enter your name"
                    resultNumber = null
                } else {
                    val num = calculateNumerology(name)
                    if (num > 0) {
                        resultNumber = num
                        errorMessage = null
                    } else {
                        errorMessage = "Please use Latin characters only"
                        resultNumber = null
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = stringResource(R.string.calculate_button),
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        AnimatedVisibility(
            visible = resultNumber != null,
            enter = fadeIn() + expandVertically()
        ) {
            resultNumber?.let { num ->
                FortuneResultCard(num)
            }
        }
    }
}

@Composable
fun FortuneResultCard(number: Int) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFFF8F9FA)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.result_title, number),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 20.dp),
                thickness = 1.dp,
                color = Color(0xFFE0E0E0)
            )

            Text(
                text = stringResource(R.string.fortune_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5F6368),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            val fortuneResId = when (number) {
                1 -> R.string.fortune_type_1
                2 -> R.string.fortune_type_2
                3 -> R.string.fortune_type_3
                4 -> R.string.fortune_type_4
                5 -> R.string.fortune_type_5
                6 -> R.string.fortune_type_6
                7 -> R.string.fortune_type_7
                8 -> R.string.fortune_type_8
                9 -> R.string.fortune_type_9
                else -> 0
            }

            if (fortuneResId != 0) {
                val fullText = stringResource(fortuneResId)
                // For a modern UI, we display the text. 
                // Note: Compose Text doesn't parse HTML. To keep it simple and clean, 
                // we'll display it as plain text or handle the bold part manually.
                // For this migration, we'll strip HTML tags for a cleaner look or use a simple regex.
                val cleanText = HtmlCompat.fromHtml(fullText, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
                
                Text(
                    text = cleanText,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 28.sp,
                    color = Color(0xFF202124)
                )
            }
        }
    }
}

private fun calculateNumerology(name: String): Int {
    var sum = 0
    for (char in name) {
        sum += getNumberForChar(char)
    }
    if (sum == 0) return 0
    var result = sum % 9
    if (result == 0) result = 9
    return result
}

private fun getNumberForChar(c: Char): Int {
    return when (c.uppercaseChar()) {
        'A', 'J', 'S' -> 1
        'B', 'K', 'T' -> 2
        'C', 'L', 'U' -> 3
        'D', 'M', 'V' -> 4
        'E', 'N', 'W' -> 5
        'F', 'O', 'X' -> 6
        'G', 'P', 'Y' -> 7
        'H', 'Q', 'Z' -> 8
        'I', 'R' -> 9
        else -> 0
    }
}
