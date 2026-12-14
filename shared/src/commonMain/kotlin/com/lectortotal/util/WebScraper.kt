package com.lectortotal.util

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.network.parseGetRequest
import com.lectortotal.data.entity.ScrapingSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ScrapedChapter(
    val title: String,
    val content: String,
    val nextUrl: String?,
    val novelTitle: String? = null
)

data class SelectorCandidate(
    val selector: String,
    val sampleText: String,
    val type: CandidateType
)

enum class CandidateType { TITLE, CONTENT, NEXT_LINK, NOVEL_TITLE }

class WebScraper {

    /**
     * Scrapes a single chapter using a configured ScrapingSource.
     */
    suspend fun scrapeChapter(url: String, source: ScrapingSource): Result<ScrapedChapter> =
        withContext(Dispatchers.Default) {
            runCatching {
                val doc = Ksoup.parseGetRequest(url = url)

                val title = doc.select(source.titleSelector).firstOrNull()?.text()?.trim()
                    ?: "Capítulo sin título"

                val contentElement = doc.select(source.contentSelector).firstOrNull()
                    ?: error("No se encontró contenido con selector: ${source.contentSelector}")

                // Clean content: remove scripts, styles, ads
                contentElement.select("script, style, noscript, iframe, .ads, .advertisement").remove()
                val content = contentElement.text().trim()
                    .ifBlank { contentElement.html() }

                val nextUrl = doc.select(source.nextChapterSelector).firstOrNull()?.attr("abs:href")
                    ?.takeIf { it.isNotBlank() }

                val novelTitle = source.novelTitleSelector?.let {
                    doc.select(it).firstOrNull()?.text()?.trim()
                }

                ScrapedChapter(
                    title = title,
                    content = content,
                    nextUrl = nextUrl,
                    novelTitle = novelTitle
                )
            }
        }

    /**
     * Heuristic mode: tries to auto-detect selectors from a chapter URL.
     * Returns ranked candidates so the UI can let the user choose.
     */
    suspend fun detectCandidates(url: String): Result<List<SelectorCandidate>> =
        withContext(Dispatchers.Default) {
            runCatching {
                val doc = Ksoup.parseGetRequest(url = url)
                val candidates = mutableListOf<SelectorCandidate>()

                // Title candidates: h1, h2 with most text near content
                doc.select("h1, h2").forEach { el ->
                    val text = el.text().trim()
                    if (text.length in 5..200) {
                        candidates += SelectorCandidate(
                            selector = el.cssSelector(),
                            sampleText = text.take(80),
                            type = CandidateType.TITLE
                        )
                    }
                }

                // Content candidates: largest text blocks
                doc.select("article, .content, .chapter-content, .entry-content, #content, div[itemprop=articleBody], .post-content")
                    .forEach { el ->
                        val text = el.text().trim()
                        if (text.length > 300) {
                            candidates += SelectorCandidate(
                                selector = el.cssSelector(),
                                sampleText = text.take(120) + "…",
                                type = CandidateType.CONTENT
                            )
                        }
                    }

                // Fallback: find the div with the most text
                if (candidates.none { it.type == CandidateType.CONTENT }) {
                    doc.select("div, section").maxByOrNull { it.text().length }?.let { el ->
                        if (el.text().length > 200) {
                            candidates += SelectorCandidate(
                                selector = el.cssSelector(),
                                sampleText = el.text().take(120) + "…",
                                type = CandidateType.CONTENT
                            )
                        }
                    }
                }

                // Next link candidates
                val nextKeywords = listOf("next", "siguiente", "próximo", "→", "»", "next chapter", "siguiente capítulo")
                doc.select("a[href]").forEach { a ->
                    val text = a.text().lowercase().trim()
                    val rel = a.attr("rel").lowercase()
                    if (nextKeywords.any { text.contains(it) } || rel == "next") {
                        candidates += SelectorCandidate(
                            selector = a.cssSelector(),
                            sampleText = a.text().ifBlank { a.attr("href") }.take(60),
                            type = CandidateType.NEXT_LINK
                        )
                    }
                }

                candidates.distinctBy { it.selector }.sortedByDescending {
                    when (it.type) {
                        CandidateType.CONTENT -> it.sampleText.length
                        else -> 50
                    }
                }
            }
        }

    /**
     * Downloads multiple chapters following the "next" links.
     * Stops after [maxChapters] or when no next link is found.
     */
    suspend fun scrapeSeries(
        startUrl: String,
        source: ScrapingSource,
        maxChapters: Int = 50,
        onProgress: (Int, ScrapedChapter) -> Unit = { _, _ -> }
    ): Result<List<ScrapedChapter>> = withContext(Dispatchers.Default) {
        runCatching {
            val chapters = mutableListOf<ScrapedChapter>()
            var currentUrl: String? = startUrl
            var index = 0

            while (currentUrl != null && index < maxChapters) {
                val result = scrapeChapter(currentUrl, source).getOrThrow()
                chapters += result
                onProgress(index, result)
                currentUrl = result.nextUrl
                index++
            }
            chapters
        }
    }
}
