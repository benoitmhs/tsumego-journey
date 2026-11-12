package com.mrsanglier.tsumegohero.domain.common.utils

import com.mrsanglier.tsumegohero.data.model.game.LibraryAttemptStat
import kotlin.random.Random

/**
 * Picks problems of the bundled database. Problems and attempts live in two databases,
 * so the selection is done here instead of an SQL join.
 */
object LibraryTsumegoSelector {

    /**
     * Next ranking problem: the first never attempted, else the oldest failed (last attempt failed),
     * else the least recently attempted.
     *
     * @param candidateIds problems of the rank, in storage order
     * @param stats attempts history of the attempted problems
     */
    fun nextForRanking(candidateIds: List<String>, stats: List<LibraryAttemptStat>): String? {
        val statById = stats.associateBy { it.tsumegoId }
        val attempted = candidateIds.mapNotNull { statById[it] }
        return candidateIds.firstOrNull { it !in statById }
            ?: attempted.filterNot { it.lastSucceeded }.minByOrNull { it.lastAttemptDate }?.tsumegoId
            ?: attempted.minByOrNull { it.lastAttemptDate }?.tsumegoId
    }

    /** A random never attempted problem, null when all were attempted. */
    fun randomNeverAttempted(
        candidateIds: List<String>,
        stats: List<LibraryAttemptStat>,
        random: Random = Random,
    ): String? {
        val attempted = stats.mapTo(HashSet()) { it.tsumegoId }
        return candidateIds.filterNot { it in attempted }.randomOrNull(random)
    }

    /**
     * Problems of a generated collection: never attempted ones first, then the others, each group shuffled.
     *
     * @param excludedIds problems already copied in a collection
     * @return at most [count] problems, fewer when the rank has not enough left
     */
    fun forCollection(
        candidateIds: List<String>,
        stats: List<LibraryAttemptStat>,
        excludedIds: Set<String>,
        count: Int,
        random: Random = Random,
    ): List<String> {
        val attempted = stats.mapTo(HashSet()) { it.tsumegoId }
        val (neverAttempted, others) = candidateIds
            .filterNot { it in excludedIds }
            .partition { it !in attempted }
        return (neverAttempted.shuffled(random) + others.shuffled(random)).take(count)
    }
}
