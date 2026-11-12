package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.error.THAppError
import com.mrsanglier.tsumegohero.core.error.toError
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.collection.TsumegoCollection
import com.mrsanglier.tsumegohero.data.model.collection.UserTsumego
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.common.utils.LibraryTsumegoSelector
import com.mrsanglier.tsumegohero.repository.AttemptRepository
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import com.mrsanglier.tsumegohero.repository.TsumegoRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class GenerateCollectionUseCase(
    private val tsumegoRepository: TsumegoRepository,
    private val attemptRepository: AttemptRepository,
    private val collectionRepository: CollectionRepository,
) {
    /**
     * Copies problems of the bundled database at [rank] in a new collection: never attempted ones first,
     * never one already copied in another collection. Fewer than [count] when the rank has not enough left.
     *
     * @param mode study mode given to the collection, null to study it later
     * @return id of the created collection
     */
    @OptIn(ExperimentalUuidApi::class)
    suspend operator fun invoke(
        name: String,
        rank: Rank,
        count: Int,
        mode: TrainingMode?,
    ): THResult<String> = THResult.catchResult {
        val ids = LibraryTsumegoSelector.forCollection(
            candidateIds = tsumegoRepository.getIdsByRank(rank),
            stats = attemptRepository.getLibraryAttemptStats(rank),
            excludedIds = collectionRepository.getCopiedLibraryIds(),
            count = count,
        )
        if (ids.isEmpty()) throw THAppError.Code.ObjectNotFound.toError(message = "No problem left at $rank")

        val now = Clock.System.now()
        val collection = TsumegoCollection(
            id = Uuid.random().toString(),
            name = name.trim(),
            createdAt = now,
            trainingMode = mode,
            studyStartedAt = mode?.let { now },
        )
        val tsumegos = ids.mapIndexedNotNull { index, id ->
            val raw = tsumegoRepository.getGame(id) ?: return@mapIndexedNotNull null
            UserTsumego(
                id = Uuid.random().toString(),
                collectionId = collection.id,
                title = null,
                rank = raw.rank,
                notes = null,
                sgf = raw.data,
                // Keeps the selection order in the collection
                createdAt = now + index.milliseconds,
                libraryTsumegoId = raw.id,
            )
        }
        collectionRepository.upsertCollection(collection)
        collectionRepository.upsertTsumegos(tsumegos)
        collection.id
    }
}
