package com.pezoncio.leyelectoral

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.barteksc.pdfviewer.PDFView
import com.pezoncio.leyelectoral.ui.theme.LeyElectoralTheme
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LeyElectoralTheme {
                LegalHomeScreen()
            }
        }
    }
}

private enum class LegalTab(val title: String) {
    Article211("Artículo 211"),
    Ley127("Ley No. 127")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LegalHomeScreen() {
    var selectedTab by remember { mutableStateOf(LegalTab.Article211) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.app_name)) }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab.ordinal) {
                LegalTab.values().forEach { tab ->
                    Tab(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.title) }
                    )
                }
            }
            when (selectedTab) {
                LegalTab.Article211 -> ArticleContentScreen()
                LegalTab.Ley127 -> Ley127PdfScreen()
            }
        }
    }
}

@Composable
private fun ArticleContentScreen() {
    val context = LocalContext.current
    val articleText = remember {
        context.readAssetText("articulo_211.txt").ifBlank {
            context.getString(R.string.placeholder_articulo_211)
        }
    }
    SearchableTextCard(
        title = "Constitución de la República de Cuba",
        subtitle = "Artículo 211",
        body = articleText
    )
}

@Composable
private fun Ley127PdfScreen() {
    val context = LocalContext.current
    val pdfExists = remember {
        runCatching { context.assets.open("ley-electoral.pdf").close() }.isSuccess
    }
    if (!pdfExists) {
        MissingPdfCard()
        return
    }
    PdfViewerCard(assetName = "ley-electoral.pdf")
}

@Composable
private fun MissingPdfCard() {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Archivo pendiente",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Copia el archivo oficial \"ley-electoral.pdf\" en la carpeta " +
                    "app/src/main/assets para que la aplicación muestre el texto completo.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SearchableTextCard(
    title: String,
    subtitle: String,
    body: String
) {
    var query by remember { mutableStateOf("") }
    val paragraphs = remember(body) {
        body.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val filtered = remember(query, paragraphs) {
        if (query.isBlank()) paragraphs
        else paragraphs.filter { it.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar dentro del texto") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            filtered.forEach { paragraph ->
                Text(
                    text = paragraph,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 20.sp
                )
            }
            if (filtered.isEmpty()) {
                Text(
                    text = "Sin coincidencias para \"$query\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun PdfViewerCard(assetName: String) {
    val context = LocalContext.current
    var pageCount by remember { mutableIntStateOf(1) }
    var currentPage by remember { mutableIntStateOf(0) }

    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ley No. 127 \"Ley Electoral\"",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            PdfControls(
                currentPage = currentPage,
                pageCount = pageCount,
                onPrevious = { if (currentPage > 0) currentPage-- },
                onNext = { if (currentPage < pageCount - 1) currentPage++ }
            )
            androidx.compose.ui.viewinterop.AndroidView(
                modifier = Modifier
                    .fillMaxSize(),
                factory = { ctx ->
                    PDFView(ctx, null).apply {
                        fromAsset(assetName)
                            .defaultPage(currentPage)
                            .enableSwipe(true)
                            .swipeHorizontal(false)
                            .onPageChange { page, count ->
                                currentPage = page
                                pageCount = count
                            }
                            .onLoad { count -> pageCount = count }
                            .load()
                    }
                },
                update = { view ->
                    view.jumpTo(currentPage, true)
                }
            )
        }
    }
}

@Composable
private fun PdfControls(
    currentPage: Int,
    pageCount: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious, enabled = currentPage > 0) {
            Icon(
                painter = painterResource(id = android.R.drawable.ic_media_previous),
                contentDescription = "Página anterior"
            )
        }
        Text(
            text = "Página ${currentPage + 1} / $pageCount",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onNext, enabled = currentPage < pageCount - 1) {
            Icon(
                painter = painterResource(id = android.R.drawable.ic_media_next),
                contentDescription = "Página siguiente"
            )
        }
    }
}

private fun android.content.Context.readAssetText(assetName: String): String {
    return runCatching {
        assets.open(assetName).use { input ->
            BufferedReader(InputStreamReader(input)).readText()
        }
    }.getOrElse { "" }
}

