package com.mrsanglier.tsumegohero.domain.common.utils

import com.mrsanglier.tsumegohero.data.model.game.LibraryAttemptStat
import kotlin.random.Random

/**
 * Picks problems of the bundled database. Problems and attempts live in two databases,
 * so the selection is done here instead of an SQL join.
 */
object LibraryTsumegoSelector {

    /**
     * Next problem of rank based training: the first never attempted, else the first never succeeded,
     * else the least recently attempted.
     *
     * @param candidateIds problems of the rank, in storage order
     * @param stats attempts history of the attempted problems
     */
    fun nextForTraining(candidateIds: List<String>, stats: List<LibraryAttemptStat>): String? {
        val statById = stats.associateBy { it.tsumegoId }
        val candidates = candidateIds.toSet()
        return candidateIds.firstOrNull { it !in statById }
            ?: candidateIds.firstOrNull { statById[it]?.succeeded == false }
            ?: stats.filter { it.tsumegoId in candidates }.minByOrNull { it.lastAttemptDate }?.tsumegoId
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
}
