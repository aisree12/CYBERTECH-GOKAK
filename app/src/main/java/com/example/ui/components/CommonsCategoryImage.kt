package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

private data class CommonsImageResult(
    val thumbnailUrl: String,
    val originalUrl: String,
    val credit: String
)

private val commonsImageHttpClient = OkHttpClient()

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
                    if (!response.isSuccessful) error("Commons image search failed: ${response.code}")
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
                        if (!original.startsWith("https://")) continue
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
                    selected ?: error("No usable image found")
                }
            }
        } catch (_: Exception) {
            failed = true
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val image = result
        if (image != null && !failed) {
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
            if (!imageLoaded) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(imageHeight),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(modifier = Modifier.padding(12.dp)) {
                        Text("Loading product image…", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (showCredit && imageLoaded && image.credit.isNotBlank()) {
                Text(
                    text = "Image credit: ${image.credit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth().height(imageHeight),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (failed) "Image temporarily unavailable" else "Finding product image…",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
