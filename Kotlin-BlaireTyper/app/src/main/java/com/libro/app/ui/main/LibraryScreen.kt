package com.libro.app.ui.main

// import androidx.compose.foundation.layout.Box
// import androidx.compose.foundation.layout.fillMaxSize
// import androidx.compose.material3.Surface
// import androidx.compose.material3.Text
// import androidx.compose.runtime.Composable
// import androidx.compose.ui.Alignment
// import androidx.compose.ui.Modifier

// @Composable
// fun LibraryScreen() {
//   Surface(modifier = Modifier.fillMaxSize()) {
//     Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//       Text("Library")
//     }
//   }
// }







import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
//import com.rajat.pdfviewer.PdfRendererView
//import com.rajat.pdfviewer.compose.PdfRendererViewCompose
//import com.rajat.pdfviewer.util.PdfSource


@Composable
fun LibraryScreen() {
    var pdfUrl by remember { mutableStateOf("") }
    var showPdf by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Sample PDF URLs for quick testing
    val sampleUrls = listOf(
        "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
        "https://mozilla.github.io/pdf.js/web/compressed.tracemonkey-pldi-09.pdf"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (!showPdf) {
            // URL Input Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "PDF Viewer",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = pdfUrl,
                        onValueChange = { 
                            pdfUrl = it
                            errorMessage = null
                        },
                        label = { Text("PDF URL") },
                        placeholder = { Text("Enter PDF URL here...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF Icon"
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    // Quick sample URLs
                    Text(
                        text = "Quick Test URLs:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    sampleUrls.forEach { url ->
                        TextButton(
                            onClick = { pdfUrl = url },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = url.takeLast(50) + if (url.length > 50) "..." else "",
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    
                    Button(
                        onClick = {
                            if (pdfUrl.isNotBlank()) {
                                showPdf = true
                                errorMessage = null
                            } else {
                                errorMessage = "Please enter a valid PDF URL"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = pdfUrl.isNotBlank() && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(if (isLoading) "Loading..." else "Load PDF")
                    }
                    
                    errorMessage?.let { error ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        } else {
            // PDF Viewer Section
            Column {
                // Top bar with back button and URL info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { 
                                showPdf = false
                                isLoading = false
                                errorMessage = null
                            }
                        ) {
                            Text("← Back")
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Text(
                            text = pdfUrl.takeLast(40) + if (pdfUrl.length > 40) "..." else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // PDF Renderer
                // PdfRendererViewCompose(
                //     source = PdfSource.Remote(pdfUrl),
                //     lifecycleOwner = LocalLifecycleOwner.current,
                //     modifier = Modifier
                //         .fillMaxSize()
                //         .weight(1f),
                //     statusCallBack = object : PdfRendererView.StatusCallBack {
                //         fun onPdfLoadStart() {
                //             isLoading = true
                //             errorMessage = null
                //         }
                        
                //         override fun onPdfLoadProgress(
                //             progress: Int,
                //             downloadedBytes: Long,
                //             totalBytes: Long?
                //         ) {
                //             // Handle progress updates if needed
                //         }
                        
                //         override fun onPdfLoadSuccess(absolutePath: String) {
                //             isLoading = false
                //             errorMessage = null
                //         }
                        
                //         override fun onError(error: Throwable) {
                //             isLoading = false
                //             errorMessage = "Failed to load PDF: ${error.message}"
                //         }
                        
                //         override fun onPageChanged(currentPage: Int, totalPage: Int) {
                //             // Handle page changes if needed
                //         }
                //     },
                //     zoomListener = object : PdfRendererView.ZoomListener {
                //         override fun onZoomChanged(isZoomedIn: Boolean, scale: Float) {
                //             // Handle zoom changes if needed
                //         }
                //     }
                // )
                
                // Show loading indicator overlay
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Loading PDF...")
                            }
                        }
                    }
                }
                
                // Show error message if any
                errorMessage?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}