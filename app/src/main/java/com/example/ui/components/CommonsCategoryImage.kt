package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private data class CommonsImageResult(
    val thumbnailUrl: String,
    val originalUrl: String,
    val credit: String
)

private val commonsImageHttpClient = OkHttpClient.Builder()
    .connectTimeout(5, TimeUnit.SECONDS)
    .readTimeout(5, TimeUnit.SECONDS)
    .callTimeout(6, TimeUnit.SECONDS)
    .build()

@Composable
fun CommonsCategoryImage(
    query: String,
    imageHeight: Dp = 156.dp,
    showCredit: Boolean = false
) {
    var result by remember(query) { mutableStateOf<CommonsImageResult?>(null) }
    var failed by remember(query) { mutableStateOf(false) }
    var useOriginal by remember(query) { mutableStateOf(false) }
    var imageLoaded by remember(query) { mutableStateOf(false) }

    LaunchedEffect(query) {
        result = null
        failed = false
        useOriginal = false
        imageLoaded = false
        try {
            result = withContext(Dispatchers.IO) {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val apiUrl = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$encoded&gsrnamespace=6&gsrlimit=12&prop=imageinfo&iiprop=url%7Cextmetadata&iiurlwidth=1200&format=json"
                val request = Request.Builder()
                    .url(apiUrl)
                    .header("User-Agent", "CYBERTECH-GOKAK-Android/1.0 (product image viewer)")
                    .build()
                commonsImageHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Image lookup failed")
                    val json = JSONObject(response.body?.string() ?: error("Empty image response"))
                    val pages = json.optJSONObject("query")?.optJSONObject("pages")
                        ?: error("No matching images")
                    val keys = pages.keys()
                    var selected: CommonsImageResult? = null
                    while (keys.hasNext() && selected == null) {
                        val page = pages.optJSONObject(keys.next()) ?: continue
                        val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                        val original = info.optString("url")
                        val thumbnail = info.optString("thumburl").ifBlank { original }
                        if (!original.startsWith("https://") || !thumbnail.startsWith("https://")) continue
                        val metadata = info.optJSONObject("extmetadata")
                        fun meta(name: String): String = metadata?.optJSONObject(name)
                            ?.optString("value").orEmpty()
                            .replace(Regex("<[^>]*>"), "")
                            .replace("&nbsp;", " ")
                            .trim()
                        val artist = meta("Artist").take(100)
                        val license = meta("LicenseShortName").take(40)
                        val credit = listOf(artist, license).filter { it.isNotBlank() }.joinToString(" · ")
                        selected = CommonsImageResult(thumbnail, original, credit)
                    }
                    selected ?: error("No usable image")
                }
            }
        } catch (_: Exception) {
            failed = true
        }
    }

    val image = result
    LaunchedEffect(image, query) {
        if (image != null && !imageLoaded && !failed) {
            delay(6000)
            if (!imageLoaded) failed = true
        }
    }

    if (image != null && !failed) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            AsyncImage(
                model = if (useOriginal) image.originalUrl else image.thumbnailUrl,
                contentDescription = "Illustrative $query image",
                contentScale = ContentScale.Crop,
                onState = { state ->
                    when (state) {
                        is AsyncImagePainter.State.Success -> imageLoaded = true
                        is AsyncImagePainter.State.Error -> {
                            if (!useOriginal && image.originalUrl != image.thumbnailUrl) {
                                useOriginal = true
                                imageLoaded = false
                            } else {
                                failed = true
                            }
                        }
                        else -> Unit
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .clip(RoundedCornerShape(12.dp))
            )
            if (showCredit && imageLoaded && image.credit.isNotBlank()) {
                Text(
                    text = "Image credit: ${image.credit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
