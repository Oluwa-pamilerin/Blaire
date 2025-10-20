package com.libro.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.VibrationEffect
import android.os.Vibrator

@Composable
fun SocialScreen() {
    var text by remember { mutableStateOf("") }
    var braillePattern by remember { mutableStateOf(BooleanArray(6) { false }) }
    
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Text Input Field
            TextInputField(
                text = text,
                onTextChange = { text = it },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Braille Input Grid
            BrailleInputGrid(
                braillePattern = braillePattern,
                onPatternChange = { newPattern ->
                    braillePattern = newPattern
                    val brailleChar = brailleToChar(braillePattern)
                    if (brailleChar != null) {
                        text += brailleChar
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Clear and Space buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { 
                        braillePattern = BooleanArray(6) { false }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                ) {
                    Text(
                        "Clear Braille",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Button(
                    onClick = { 
                        text += " "
                        braillePattern = BooleanArray(6) { false }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                ) {
                    Text(
                        "Space",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TextInputField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
        Card(
            modifier = modifier,
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .height(80.dp),
                textStyle = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                decorationBox = { innerTextField ->
                    if (text.isEmpty()) {
                        Text(
                            "Type using Braille input below...",
                            color = Color.Gray,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    innerTextField()
                }
            )
        }
}

@Composable
fun BrailleInputGrid(
    braillePattern: BooleanArray,
    onPatternChange: (BooleanArray) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    
        Card(
            modifier = modifier,
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Braille Input (6-dot grid)",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            
            // Braille grid layout (2 columns, 3 rows)
            Column(
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Row 1: dots 1 and 4
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    BrailleDot(
                        isActive = braillePattern[0],
                        dotNumber = 1,
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            val newPattern = braillePattern.clone()
                            newPattern[0] = !newPattern[0]
                            onPatternChange(newPattern)
                        }
                    )
                    BrailleDot(
                        isActive = braillePattern[3],
                        dotNumber = 4,
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            val newPattern = braillePattern.clone()
                            newPattern[3] = !newPattern[3]
                            onPatternChange(newPattern)
                        }
                    )
                }
                
                // Row 2: dots 2 and 5
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    BrailleDot(
                        isActive = braillePattern[1],
                        dotNumber = 2,
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            val newPattern = braillePattern.clone()
                            newPattern[1] = !newPattern[1]
                            onPatternChange(newPattern)
                        }
                    )
                    BrailleDot(
                        isActive = braillePattern[4],
                        dotNumber = 5,
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            val newPattern = braillePattern.clone()
                            newPattern[4] = !newPattern[4]
                            onPatternChange(newPattern)
                        }
                    )
                }
                
                // Row 3: dots 3 and 6
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    BrailleDot(
                        isActive = braillePattern[2],
                        dotNumber = 3,
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            val newPattern = braillePattern.clone()
                            newPattern[2] = !newPattern[2]
                            onPatternChange(newPattern)
                        }
                    )
                    BrailleDot(
                        isActive = braillePattern[5],
                        dotNumber = 6,
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            val newPattern = braillePattern.clone()
                            newPattern[5] = !newPattern[5]
                            onPatternChange(newPattern)
                        }
                    )
                }
            }
            
            // Current pattern display
            Text(
                text = "Current pattern: ${braillePattern.joinToString("") { if (it) "●" else "○" }}",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun BrailleDot(
    isActive: Boolean,
    dotNumber: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    
    Box(
        modifier = modifier
            .size(120.dp)
            // .clip(CircleShape)
            .background(
                if (isActive) Color(0xFF1976D2) 
                else Color(0xFFF5F5F5)
            )
            .border(
                width = 6.dp,
                color = if (isActive) Color(0xFF0D47A1) 
                else Color(0xFF424242),
                shape = CircleShape
            )
            .clickable { 
                // System haptic (does not require VIBRATE permission)
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)

                // Optional vibrator usage guarded by permission
                val hasVibratePermission = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.VIBRATE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (hasVibratePermission) {
                    val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as Vibrator
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        val durationMs = if (isActive) 50L else 100L
                        vibrator.vibrate(VibrationEffect.createOneShot(
                            durationMs, VibrationEffect.DEFAULT_AMPLITUDE
                        ))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(if (isActive) 50L else 100L)
                    }
                }

                // Audio feedback with valid tone constants
                val tone = when (dotNumber) {
                    1 -> ToneGenerator.TONE_DTMF_1
                    2 -> ToneGenerator.TONE_DTMF_2
                    3 -> ToneGenerator.TONE_DTMF_3
                    4 -> ToneGenerator.TONE_DTMF_4
                    5 -> ToneGenerator.TONE_DTMF_5
                    6 -> ToneGenerator.TONE_DTMF_6
                    else -> ToneGenerator.TONE_PROP_BEEP
                }
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                try {
                    tg.startTone(tone, 150)
                } finally {
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ tg.release() }, 200)
                }

                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dotNumber.toString(),
            color = if (isActive) Color.White 
            else Color(0xFF212121),
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp
        )
    }
}

// Basic Braille to character conversion
fun brailleToChar(pattern: BooleanArray): Char? {
    if (pattern.all { !it }) return null
    
    // Basic Braille patterns for common letters
    val brailleMap = mapOf(
        "100000" to 'a', // dot 1
        "110000" to 'b', // dots 1,2
        "100100" to 'c', // dots 1,4
        "100110" to 'd', // dots 1,4,5
        "100010" to 'e', // dots 1,5
        "110100" to 'f', // dots 1,2,4
        "110110" to 'g', // dots 1,2,4,5
        "110010" to 'h', // dots 1,2,5
        "010100" to 'i', // dots 2,4
        "010110" to 'j', // dots 2,4,5
        "101000" to 'k', // dots 1,3
        "111000" to 'l', // dots 1,2,3
        "101100" to 'm', // dots 1,3,4
        "101110" to 'n', // dots 1,3,4,5
        "101010" to 'o', // dots 1,3,5
        "111100" to 'p', // dots 1,2,3,4
        "111110" to 'q', // dots 1,2,3,4,5
        "111010" to 'r', // dots 1,2,3,5
        "011100" to 's', // dots 2,3,4
        "011110" to 't', // dots 2,3,4,5
        "101001" to 'u', // dots 1,3,6
        "111001" to 'v', // dots 1,2,3,6
        "010111" to 'w', // dots 2,4,5,6
        "101101" to 'x', // dots 1,3,4,6
        "101111" to 'y', // dots 1,3,4,5,6
        "101011" to 'z'  // dots 1,3,5,6
    )
    
    val patternString = pattern.joinToString("") { if (it) "1" else "0" }
    return brailleMap[patternString]
}


