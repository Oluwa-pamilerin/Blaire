package com.libro.app.ui.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.libro.app.analytics.*

/**
 * Demo screen showing how to use the analytics tracking system
 * This screen demonstrates LogRocket-like session tracking capabilities
 */
@Composable
fun AnalyticsDemoScreen() {
    // Track screen view automatically
    TrackScreenView("AnalyticsDemoScreen") {
        // Track time spent on this screen
        TrackScreenTime("AnalyticsDemoScreen") {
            AnalyticsDemoContent()
        }
    }
}

@Composable
private fun AnalyticsDemoContent() {
    val listState = rememberLazyListState()
    var buttonClickCount by remember { mutableIntStateOf(0) }
    var customEventCount by remember { mutableIntStateOf(0) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Analytics Demo Screen",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Text(
            text = "This screen demonstrates LogRocket-like session tracking capabilities. " +
                    "All interactions are being tracked and sent to Firebase Analytics.",
            style = MaterialTheme.typography.bodyMedium
        )
        
        // Track scroll position changes
        TrackScrollPosition(listState, "demo_list") {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(20) { index ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .trackClick(
                                eventType = "list_item_clicked",
                                elementId = "demo_item_$index",
                                elementType = "card",
                                metadata = mapOf(
                                    "item_index" to index,
                                    "item_content" to "Demo Item $index"
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Demo Item $index",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Click this card to track interactions",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
        
        // Demo buttons with different tracking
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    buttonClickCount++
                    trackEvent("demo_button_clicked", mapOf(
                        "button_type" to "primary",
                        "click_count" to buttonClickCount,
                        "timestamp" to System.currentTimeMillis()
                    ))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Track Click ($buttonClickCount)")
            }
            
            OutlinedButton(
                onClick = {
                    customEventCount++
                    trackEvent("custom_demo_event", mapOf(
                        "event_type" to "custom",
                        "event_count" to customEventCount,
                        "user_action" to "outlined_button_click"
                    ))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Custom Event ($customEventCount)")
            }
        }
        
        // Demo error tracking
        Button(
            onClick = {
                try {
                    // Simulate an error for demo purposes
                    throw RuntimeException("Demo error for analytics tracking")
                } catch (e: Exception) {
                    trackError(e, "Demo error button clicked")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Track Error (Demo)")
        }
        
        // Demo user identification
        var userId by remember { mutableStateOf("") }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = userId,
                onValueChange = { userId = it },
                label = { Text("User ID") },
                modifier = Modifier.weight(1f)
            )
            
            Button(
                onClick = {
                    if (userId.isNotBlank()) {
                        setUserId(userId)
                        trackEvent("user_identified", mapOf(
                            "user_id" to userId,
                            "identification_method" to "manual_input"
                        ))
                    }
                }
            ) {
                Text("Set User")
            }
        }
        
        // Show current session info
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Session Information",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // This would show real session data in a production app
                Text(
                    text = "Session tracking is active. Check Firebase Analytics dashboard to see the tracked events.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
