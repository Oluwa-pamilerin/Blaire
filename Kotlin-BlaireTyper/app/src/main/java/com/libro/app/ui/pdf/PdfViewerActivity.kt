package com.libro.app.ui.pdf

import android.content.Intent
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.artifex.mupdf.viewer.DocumentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import com.libro.app.ui.theme.AppTheme
import com.libro.app.common.UiState
import com.libro.app.viewmodel.StartReadingViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import com.libro.app.data.local.OfflineBooksManager
import android.app.AlertDialog
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

@AndroidEntryPoint
class PdfViewerActivity : AppCompatActivity() {
    
    companion object {
        private const val EXTRA_PDF_URI = "pdf_uri"
        private const val EXTRA_BOOK_UUID = "book_uuid"
        
        fun createIntent(context: android.content.Context, pdfUri: Uri): Intent {
            return Intent(context, PdfViewerActivity::class.java).apply {
                putExtra(EXTRA_PDF_URI, pdfUri.toString())
            }
        }

        fun createIntentForBookUuid(context: android.content.Context, bookUuid: String): Intent {
            return Intent(context, PdfViewerActivity::class.java).apply {
                putExtra(EXTRA_BOOK_UUID, bookUuid)
            }
        }
    }
    
    private val viewModel: StartReadingViewModel by viewModels()

    private val downloadProgress: MutableStateFlow<Int?> = MutableStateFlow(null)
    
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Show loading using Compose with themed background
        setContent {
            AppTheme {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val composition = rememberLottieComposition(LottieCompositionSpec.RawRes(com.libro.app.R.raw.three_dot_loading))
                    val progressPercent by downloadProgress.collectAsState()
                    if (progressPercent != null) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .padding(top = 16.dp),
                            tonalElevation = 4.dp,
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                        ) {
                            Text(
                                text = "${progressPercent}%",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LottieAnimation(
                            composition = composition.value,
                            iterations = LottieConstants.IterateForever
                        )
                    }
                }
            }
        }

        val pdfUriString = intent.getStringExtra(EXTRA_PDF_URI)
        val bookUuid = intent.getStringExtra(EXTRA_BOOK_UUID)

        when {
            pdfUriString != null -> {
                val pdfUri = Uri.parse(pdfUriString)
                openPdfWithMuPDF(pdfUri)
            }
            !bookUuid.isNullOrBlank() -> {
                fetchAndOpenFromBookUuid(bookUuid)
            }
            else -> finish()
        }
    }
    
    private fun fetchAndOpenFromBookUuid(bookUuid: String) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.start(bookUuid, location = "home")
                viewModel.state.collect { s ->
                    when (s) {
                        is UiState.Success -> {
                            val bookData = s.data?.data
                            val format = bookData?.format
                            
                            // Check if format is supported
                            if (!isSupportedFormat(format)) {
                                showUnsupportedFormatDialog()
                            } else {
                                val offline = OfflineBooksManager.getOfflineUriIfExists(this@PdfViewerActivity, bookUuid)
                                if (offline != null) {
                                    openPdfWithMuPDF(offline, bookUuid)
                                } else {
                                    val url = bookData?.parts?.firstOrNull()?.content
                                    if (!url.isNullOrBlank()) {
                                        try {
                                            downloadProgress.value = 0
                                            val local = OfflineBooksManager.downloadAndStore(
                                                context = this@PdfViewerActivity,
                                                urlString = url,
                                                bookUuid = bookUuid
                                            ) { p ->
                                                downloadProgress.value = p
                                            }
                                            downloadProgress.value = null
                                            if (local != null) {
                                                OfflineBooksManager.saveMetadata(
                                                    context = this@PdfViewerActivity,
                                                    bookUuid = bookUuid,
                                                    title = bookData.title,
                                                    coverImgFront = bookData.cover_img_front
                                                )
                                                openPdfWithMuPDF(local, bookUuid)
                                            } else {
                                                showOpenErrorDialog("Could not download the book. Please check your internet connection and try again.") { retryDownload(url, bookUuid) }
                                            }
                                        } catch (e: Exception) {
                                            downloadProgress.value = null
                                            val reason = e.message ?: e.toString()
                                            if (isInternetIssue(reason, e)) {
                                                showOpenErrorDialog("Cannot download book due to internet connectivity. Please connect to the internet and try again.\n\nDetails: ${reason}") { retryDownload(url, bookUuid) }
                                            } else {
                                                showOpenErrorDialog("Failed to download book. Reason: ${reason}") { retryDownload(url, bookUuid) }
                                            }
                                        }
                                    } else {
                                        showOpenErrorDialog("This book has no available content URL.")
                                    }
                                }
                            }
                        }
                        is UiState.Error -> {
                            val reason = s.toString()
                            if (isInternetIssue(reason, null)) {
                                showOpenErrorDialog("Cannot open book due to internet connectivity. Please connect to the internet and try again.\n\nDetails: ${reason}")
                            } else {
                                showOpenErrorDialog("Unable to open book. Reason: ${reason}")
                            }
                        }
                        is UiState.Loading -> Unit
                        null -> Unit
                    }
                }
            }
        }
    }
    
    private fun openPdfWithMuPDF(pdfUri: Uri, bookUuid: String? = null) {
        try {
            val intent = Intent(this, DocumentActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                setDataAndType(pdfUri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                if (bookUuid != null) {
                    putExtra("book_uuid", bookUuid)
                }
            }
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            val reason = e.message ?: e.toString()
            if (isInternetIssue(reason, e)) {
                showOpenErrorDialog("Failed to open document due to internet connectivity. Please connect to the internet and try again.\n\nDetails: ${reason}") { openPdfWithMuPDF(pdfUri, bookUuid) }
            } else {
                showOpenErrorDialog("Failed to open document. Reason: ${reason}") { openPdfWithMuPDF(pdfUri, bookUuid) }
            }
        }
    }

    private fun isSupportedFormat(format: String?): Boolean {
        return when (format?.lowercase()) {
            "pdf", "epub" -> true
            else -> false
        }
    }

    private fun showUnsupportedFormatDialog() {
        AlertDialog.Builder(this)
            .setTitle("Cannot open document")
            .setMessage("Only PDF and EPUB formats are supported at the moment")
            .setPositiveButton("Dismiss") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun showOpenErrorDialog(message: String, onRetry: (() -> Unit)? = null) {
        runOnUiThread {
            AlertDialog.Builder(this)
                .setTitle("Cannot open book")
                .setMessage(message)
                .apply {
                    if (onRetry != null) {
                        setPositiveButton("Retry") { _, _ -> onRetry.invoke() }
                        setNegativeButton("Dismiss") { _, _ -> finish() }
                    } else {
                        setPositiveButton("Dismiss") { _, _ -> finish() }
                    }
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun retryDownload(urlString: String, bookUuid: String) {
        lifecycleScope.launch {
            try {
                downloadProgress.value = 0
                val local = OfflineBooksManager.downloadAndStore(
                    context = this@PdfViewerActivity,
                    urlString = urlString,
                    bookUuid = bookUuid
                ) { p ->
                    downloadProgress.value = p
                }
                downloadProgress.value = null
                if (local != null) {
                    openPdfWithMuPDF(local, bookUuid)
                } else {
                    showOpenErrorDialog("Could not download the book. The file is unavailable. Please check your internet connection and try again.") { retryDownload(urlString, bookUuid) }
                }
            } catch (e: Exception) {
                downloadProgress.value = null
                val reason = e.message ?: e.toString()
                if (isInternetIssue(reason, e)) {
                    showOpenErrorDialog("Cannot download book due to internet connectivity. Please connect to the internet and try again.\n\nDetails: ${reason}") { retryDownload(urlString, bookUuid) }
                } else {
                    showOpenErrorDialog("Failed to download book. Reason: ${reason}") { retryDownload(urlString, bookUuid) }
                }
            }
        }
    }

    private fun isLikelyNetworkError(reason: String?, throwable: Throwable?): Boolean {
        if (throwable is UnknownHostException ||
            throwable is SocketTimeoutException ||
            throwable is ConnectException) return true
        if (throwable is IOException && (reason?.contains("ENETUNREACH", true) == true ||
                    reason?.contains("EHOSTUNREACH", true) == true ||
                    reason?.contains("No route to host", true) == true)) return true
        val r = reason ?: return false
        return r.contains("UnknownHostException", true) ||
                r.contains("timeout", true) ||
                r.contains("Failed to connect", true) ||
                r.contains("Unable to resolve host", true) ||
                r.contains("No address associated with hostname", true) ||
                r.contains("ENETUNREACH", true) ||
                r.contains("EHOSTUNREACH", true)
    }

    private fun hasActiveInternetConnection(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        // Consider internet an issue if there is no validated internet capability
        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        return hasInternet && isValidated
    }

    private fun isInternetIssue(reason: String?, throwable: Throwable?): Boolean {
        return !hasActiveInternetConnection() || isLikelyNetworkError(reason, throwable)
    }
}