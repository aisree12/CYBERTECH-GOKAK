package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

private data class CommonsImageResult(
    val imageUrl: String,
    val credit: String
)

private val commonsImageHttpClient = OkHttpClient()

@Composable
fun CommonsCategoryImage(query: String) {
    var result by remember(query) { mutableStateOf<CommonsImageResult?>(null) }
    var failed by remember(query) { mutableStateOf(false) }

    LaunchedEffect(query) {
        result = null
        failed = false
        try {
            result = withContext(Dispatchers.IO) {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val apiUrl = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$encoded&gsrnamespace=6&gsrlimit=8&prop=imageinfo&iiprop=url%7Cextmetadata&iiurlwidth=900&format=json"
                val request = Request.Builder()
                    .url(apiUrl)
                    .header("User-Agent", "CYBERTECH-GOKAK-Android/1.0 (category image viewer)")
                    .build()
                commonsImageHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Commons image request failed")
                    val json = JSONObject(response.body?.string() ?: error("Empty image response"))
                    val pages = json.optJSONObject("query")?.optJSONObject("pages")
                        ?: error("No category images found")
                    val keys = pages.keys()
                    var selected: CommonsImageResult? = null
                    while (keys.hasNext() && selected == null) {
                        val page = pages.optJSONObject(keys.next()) ?: continue
                        val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                        val imageUrl = info.optString("thumburl").ifBlank { info.optString("url") }
                        if (!imageUrl.startsWith("https://")) continue
                        val metadata = info.optJSONObject("extmetadata")
                        fun meta(name: String): String = metadata?.optJSONObject(name)
                            ?.optString("value").orEmpty()
                            .replace(Regex("<[^>]*>"), "")
                            .replace("&nbsp;", " ")
                            .trim()
                        val artist = meta("Artist").take(100)
                        val license = meta("LicenseShortName").take(40)
                        val credit = listOf(artist, license).filter { it.isNotBlank() }.joinToString(" · ")
                        selected = CommonsImageResult(imageUrl, credit)
                    }
                    selected ?: error("No usable category image found")
                }
            }
        } catch (_: Exception) {
            failed = true
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        if (result != null) {
            AsyncImage(
                model = result!!.imageUrl,
                contentDescription = "Illustrative $query image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            if (result!!.credit.isNotBlank()) {
                Text(
                    text = "Image credit: ${result!!.credit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth().height(88.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = if (failed) "Image temporarily unavailable" else "Loading image…",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
