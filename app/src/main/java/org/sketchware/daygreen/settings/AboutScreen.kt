package org.sketchware.daygreen.settings

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import pro.sketchware.BuildConfig
import pro.sketchware.R

private const val REPO_OWNER = "fora2323"
private const val REPO_NAME = "Sketchware-DayGreen"
private const val REPO_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
private const val REPO_API_URL = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME"
private const val CONTRIBUTORS_API_URL = "$REPO_API_URL/contributors?per_page=100"

private data class GithubContributor(
    val login: String,
    val avatarUrl: String,
    val htmlUrl: String,
    val contributions: Int,
)

private val sharedHttpClient = OkHttpClient()

private suspend fun fetchStarCount(): Int? = withContext(Dispatchers.IO) {
    runCatching {
        val request = Request.Builder()
            .url(REPO_API_URL)
            .header("Accept", "application/vnd.github+json")
            .build()
        sharedHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            val body = response.body?.string() ?: return@use null
            JSONObject(body).optInt("stargazers_count", -1).takeIf { it >= 0 }
        }
    }.getOrNull()
}

private suspend fun fetchContributors(): List<GithubContributor>? = withContext(Dispatchers.IO) {
    runCatching {
        val request = Request.Builder()
            .url(CONTRIBUTORS_API_URL)
            .header("Accept", "application/vnd.github+json")
            .build()
        sharedHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            val body = response.body?.string() ?: return@use null
            val array = JSONArray(body)
            val list = ArrayList<GithubContributor>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val login = obj.optString("login")
                if (login.isBlank()) continue
                list.add(
                    GithubContributor(
                        login = login,
                        avatarUrl = obj.optString("avatar_url"),
                        htmlUrl = obj.optString("html_url", "https://github.com/$login"),
                        contributions = obj.optInt("contributions", 0),
                    )
                )
            }
            list.sortedByDescending { it.contributions }
        }
    }.getOrNull()
}

private suspend fun fetchAvatarBitmap(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    if (url.isBlank()) return@withContext null
    runCatching {
        val request = Request.Builder().url(url).build()
        sharedHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            val bytes = response.body?.bytes() ?: return@use null
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    MaterialTheme(colorScheme = sketchwareColorScheme()) {
        val colors = MaterialTheme.colorScheme
        val context = LocalContext.current
        val discordUrl = stringResource(R.string.link_discord_invite)
        val telegramUrl = stringResource(R.string.link_telegram_invite)
        val whatsappUrl = stringResource(R.string.link_whatsapp_channel)
        val starCount by produceState<Int?>(initialValue = null) {
            value = fetchStarCount()
        }
        val contributorsState by produceState<Pair<Boolean, List<GithubContributor>>>(
            initialValue = true to emptyList()
        ) {
            val loaded = fetchContributors()
            value = false to (loaded ?: emptyList())
        }
        val logo = remember {
            ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
                ?.toBitmap(256, 256)
                ?.asImageBitmap()
        }
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

        fun openUrl(url: String) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = colors.background,
            topBar = {
                LargeTopAppBar(
                    title = { Text("About") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = colors.background,
                        scrolledContainerColor = colors.surfaceVariant,
                        titleContentColor = colors.onBackground,
                        navigationIconContentColor = colors.onBackground,
                    ),
                )
            },
        ) { padding ->
            LazyColumn(contentPadding = padding) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        logo?.let {
                            Image(
                                bitmap = it,
                                contentDescription = null,
                                modifier = Modifier.size(96.dp),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Sketchware DayGreen",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.onBackground,
                        )
                        Text(
                            text = BuildConfig.VERSION_NAME,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.primary,
                        )
                    }
                }

                item {
                    SectionTitle("Build info")
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
                    ) {
                        InfoRow("Version", BuildConfig.VERSION_NAME)
                        HorizontalDivider(color = colors.outline)
                        InfoRow("Version code", BuildConfig.VERSION_CODE.toString())
                        HorizontalDivider(color = colors.outline)
                        InfoRow("Git commit hash", BuildConfig.GIT_HASH)
                    }
                }

                item {
                    SectionTitle("Community")
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
                    ) {
                        InfoRow("GitHub stars", starCount?.toString() ?: "-")
                        HorizontalDivider(color = colors.outline)
                        LinkRow(
                            title = "GitHub",
                            subtitle = "Star it on GitHub ⭐",
                            onClick = { openUrl(REPO_URL) },
                        )
                        HorizontalDivider(color = colors.outline)
                        LinkRow(
                            title = "Discord",
                            subtitle = "Join the community",
                            onClick = { openUrl(discordUrl) },
                        )
                        HorizontalDivider(color = colors.outline)
                        LinkRow(
                            title = "Telegram",
                            subtitle = "Report issues, feature requests etc.",
                            onClick = { openUrl(telegramUrl) },
                        )
                        HorizontalDivider(color = colors.outline)
                        LinkRow(
                            title = "WhatsApp",
                            subtitle = "Join the channel",
                            onClick = { openUrl(whatsappUrl) },
                        )
                    }
                }

                item {
                    SectionTitle("Contributors")
                }
                item {
                    val (isLoading, contributors) = contributorsState
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
                    ) {
                        when {
                            isLoading -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                    )
                                    Text(
                                        text = "Loading contributors...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                            contributors.isEmpty() -> {
                                Text(
                                    text = "Unable to load contributors",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                                )
                            }
                            else -> {
                                contributors.forEachIndexed { index, contributor ->
                                    ContributorRow(
                                        contributor = contributor,
                                        isOwner = contributor.login.equals(REPO_OWNER, ignoreCase = true),
                                        onClick = { openUrl(contributor.htmlUrl) },
                                    )
                                    if (index < contributors.lastIndex) {
                                        HorizontalDivider(color = colors.outline)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ContributorRow(
    contributor: GithubContributor,
    isOwner: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val avatar by produceState<ImageBitmap?>(initialValue = null, key1 = contributor.avatarUrl) {
        value = fetchAvatarBitmap(contributor.avatarUrl)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val loadedAvatar = avatar
        if (loadedAvatar != null) {
            Image(
                bitmap = loadedAvatar,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = contributor.login,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                if (isOwner) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.primary,
                    ) {
                        Text(
                            text = "Owner",
                            color = colors.onPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = if (contributor.contributions == 1) {
                    "1 commit"
                } else {
                    "${contributor.contributions} commits"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun InfoRow(title: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}