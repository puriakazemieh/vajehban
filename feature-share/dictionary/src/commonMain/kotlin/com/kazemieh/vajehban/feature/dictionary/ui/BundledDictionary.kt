package com.kazemieh.vajehban.feature.dictionary.ui

import com.kazemieh.vajehban.feature.dictionary.generated.resources.Res
import com.kazemieh.vajehban.linguistics.DictEntryModel
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import com.kazemieh.vajehban.linguistics.OfflineDictionaryIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class BundledDictionary {
    private val mutex = Mutex()
    private var index: OfflineDictionaryIndex? = null

    val seed = OfflineDictionaryIndex(OfflineDictionaryEngine.entries)

    suspend fun load(): OfflineDictionaryIndex = mutex.withLock {
        index ?: withContext(Dispatchers.Default) {
            val rows = Res.readBytes("files/german-persian.tsv").decodeToString(throwOnInvalidSequence = true)
            OfflineDictionaryIndex(OfflineDictionaryEngine.entries + parseDictionaryRows(rows))
        }.also { index = it }
    }
}

internal fun parseDictionaryRows(rows: String): List<DictEntryModel> =
    rows.lineSequence().filter { it.isNotEmpty() }.map { line ->
        val columns = line.split('\t')
        require(columns.size >= 4)
        val (id, lemma, article) = columns
        val entryId = id.toLong()
        DictEntryModel(
            id = entryId,
            lemma = lemma,
            pos = "",
            article = article.ifEmpty { null },
            ipa = "",
            cefrLevel = "",
            freqRank = null,
            meaningsFa = columns.drop(3),
            examples = listOfNotNull(importedEntryExamples[entryId]),
            isImported = true,
        )
    }.toList()
