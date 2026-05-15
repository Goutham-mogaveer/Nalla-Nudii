package com.example.nalla_nudii.data

import com.example.nalla_nudii.network.ClaudeApiClient
import com.example.nalla_nudii.network.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.min

class NallaNudiRepository(
    private val termDao: TermDao,
    private val savedTermDao: SavedTermDao,
    private val claudeApiClient: ClaudeApiClient,
    private val networkMonitor: NetworkMonitor
) {
    suspend fun ensureSeedData() {
        if (termDao.countTerms() == 0) {
            termDao.insertTerms(SeedData.terms())
        }
    }

    fun searchTerms(query: String, subject: Subject?): Flow<List<TermEntity>> {
        val baseFlow = if (subject == null) termDao.getAllTerms() else termDao.getAllTermsBySubject(subject.value)
        return baseFlow.map { terms -> rankTerms(terms, query) }
    }

    suspend fun getWordOfTheDay(): TermEntity? = withContext(Dispatchers.IO) {
        val count = termDao.countTerms().coerceAtLeast(1)
        val offset = LocalDate.now().dayOfYear % count
        termDao.getWordOfTheDay(offset)
    }

    fun isSaved(termId: Int): Flow<Boolean> = savedTermDao.isSaved(termId)

    fun getSavedTerms(): Flow<List<SavedTermWithTerm>> = savedTermDao.getSavedTerms()

    suspend fun toggleSave(termId: Int, currentlySaved: Boolean) {
        if (currentlySaved) savedTermDao.unsaveTerm(termId) else savedTermDao.saveTerm(SavedTermEntity(term_id = termId))
    }

    suspend fun updateFlashcardStatus(termId: Int, known: Boolean) {
        savedTermDao.updateStatus(termId, if (known) "known" else "pending")
    }

    suspend fun getTermById(termId: Int): TermEntity? = termDao.getTermById(termId)

    suspend fun getOrGenerateAiTerm(englishTerm: String): Result<TermEntity> = withContext(Dispatchers.IO) {
        if (!networkMonitor.isOnline()) {
            return@withContext Result.failure(IllegalStateException("Connect to internet to generate AI explanation"))
        }

        val aiResponse = claudeApiClient.generateKannadaExplanation(englishTerm)
            ?: return@withContext Result.failure(IllegalStateException("Unable to get AI response. Try again."))

        val inferredSubject = inferSubjectFromTerm(englishTerm)
        val generated = TermEntity(
            english = englishTerm.replaceFirstChar { it.uppercase() },
            kannada = aiResponse.kannadaWord ?: "AI ಪದ",
            explanation = aiResponse.explanation,
            example = aiResponse.example,
            subject = inferredSubject.value,
            phonetic = null,
            isAiGen = 1
        )
        val id = termDao.insertTerm(generated).toInt()
        Result.success(generated.copy(id = id))
    }

    fun offlineAiFallbackMessage(): Flow<String> = flowOf("Connect to internet to generate AI explanation")

    private fun rankTerms(terms: List<TermEntity>, query: String): List<TermEntity> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return terms

        return terms
            .mapNotNull { term ->
                val score = scoreTerm(term, normalized)
                if (score == Int.MAX_VALUE) null else term to score
            }
            .sortedWith(compareBy<Pair<TermEntity, Int>> { it.second }.thenBy { it.first.english })
            .map { it.first }
            .take(60)
    }

    private fun scoreTerm(term: TermEntity, query: String): Int {
        val english = term.english.lowercase()
        val kannada = term.kannada.lowercase()
        val containsEnglish = english.contains(query)
        val containsKannada = kannada.contains(query)
        if (!containsEnglish && !containsKannada) {
            val distance = min(levenshtein(english, query), levenshtein(kannada, query))
            return if (distance <= 2) 200 + distance else Int.MAX_VALUE
        }

        val prefixBonus = if (english.startsWith(query) || kannada.startsWith(query)) -50 else 0
        val distance = min(levenshtein(english, query), levenshtein(kannada, query))
        return distance + prefixBonus
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = IntArray(b.length + 1) { it }
        for (i in a.indices) {
            var prev = i
            dp[0] = i + 1
            for (j in b.indices) {
                val temp = dp[j + 1]
                dp[j + 1] = min(
                    min(dp[j + 1] + 1, dp[j] + 1),
                    prev + if (a[i] == b[j]) 0 else 1
                )
                prev = temp
            }
        }
        return dp[b.length]
    }

    private fun inferSubjectFromTerm(term: String): Subject {
        val value = term.lowercase()
        val science = listOf("gravity", "atom", "molecule", "photosynthesis", "energy", "cell", "ecosystem")
        val math = listOf("algebra", "equation", "geometry", "percentage", "ratio", "fraction", "integral")
        val commerce = listOf("profit", "loss", "invoice", "budget", "capital", "interest", "asset")
        val social = listOf("democracy", "constitution", "latitude", "inflation", "election", "geography", "civics")

        return when {
            science.any { value.contains(it) } -> Subject.SCIENCE
            math.any { value.contains(it) } -> Subject.MATH
            commerce.any { value.contains(it) } -> Subject.COMMERCE
            social.any { value.contains(it) } -> Subject.SOCIAL
            else -> Subject.SCIENCE
        }
    }
}
