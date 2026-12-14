package study

import com.mrsanglier.tsumegohero.data.model.collection.TsumegoCollection
import com.mrsanglier.tsumegohero.data.model.collection.TsumegoCollectionSummary
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.domain.training.model.ProblemStudy
import kotlinx.datetime.LocalDate
import com.mrsanglier.tsumegohero.data.model.training.CollectionProgressCount
import com.mrsanglier.tsumegohero.data.model.training.CollectionStudiedCount
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import io.kotest.matchers.floats.plusOrMinus
import com.mrsanglier.tsumegohero.domain.training.CollectionStudyRules
import com.mrsanglier.tsumegohero.domain.training.model.CollectionStudy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private fun summary(mode: TrainingMode?, problemCount: Int, id: String = "c") = TsumegoCollectionSummary(
    collection = TsumegoCollection(
        id = id,
        name = id,
        createdAt = Instant.fromEpochMilliseconds(0),
        trainingMode = mode,
        studyStartedAt = mode?.let { Instant.fromEpochMilliseconds(1) },
    ),
    problemCount = problemCount,
)

private fun count(mode: TrainingMode, consecutiveSuccess: Int, count: Int) =
    CollectionProgressCount(collectionId = "c", mode = mode, consecutiveSuccess = consecutiveSuccess, count = count)

private fun studied(status: SrsStatus, count: Int, intervalDays: Int = 1) =
    CollectionStudiedCount(collectionId = "c", status = status, intervalDays = intervalDays, count = count)

/** Assimilation of the tests: learned or known 1, active the interval out of 10 days. */
private fun assimilation(status: SrsStatus, intervalDays: Int): Float =
    if (status == SrsStatus.Active) intervalDays / 10f else 1f

private fun study(
    summary: TsumegoCollectionSummary,
    progressCounts: List<CollectionProgressCount>,
    studiedCounts: List<CollectionStudiedCount>,
) = CollectionStudyRules.study(summary, progressCounts, studiedCounts, ::assimilation)

private fun study(id: String, mode: TrainingMode, startedAtMs: Long, problemCount: Int, completedCount: Int) =
    CollectionStudy(
        collectionId = id,
        mode = mode,
        startedAt = Instant.fromEpochMilliseconds(startedAtMs),
        problemCount = problemCount,
        completedCount = completedCount,
        masteredCount = completedCount,
        inProgressCount = 0,
        hasProgress = completedCount > 0,
        progress = 0f,
    )

class CollectionStudyRulesTest : FunSpec({

    context("study") {
        test("a collection without mode is not studied") {
            study(summary(null, 3), emptyList(), emptyList()).shouldBeNull()
        }

        test("precision counts the problems validated by two successes in a row") {
            val study = study(
                summary = summary(TrainingMode.Classical, 5),
                progressCounts = listOf(
                    count(TrainingMode.Classical, consecutiveSuccess = 0, count = 1),
                    count(TrainingMode.Classical, consecutiveSuccess = 1, count = 1),
                    count(TrainingMode.Classical, consecutiveSuccess = 2, count = 2),
                ),
                studiedCounts = emptyList(),
            ).shouldNotBeNull()
            study.completedCount shouldBe 2
            study.hasProgress.shouldBeTrue()
            study.isFinished.shouldBeFalse()
        }

        test("depth counts the succeeded problems") {
            study(
                summary = summary(TrainingMode.Difficult, 2),
                progressCounts = listOf(
                    count(TrainingMode.Difficult, consecutiveSuccess = 0, count = 1),
                    count(TrainingMode.Difficult, consecutiveSuccess = 1, count = 1),
                ),
                studiedCounts = emptyList(),
            )?.completedCount shouldBe 1
        }

        test("reflex: studied problems finish the study, learned and known ones are mastered") {
            val study = study(
                summary = summary(TrainingMode.Flash, 4),
                progressCounts = emptyList(),
                studiedCounts = listOf(
                    studied(SrsStatus.Active, 1),
                    studied(SrsStatus.Learned, 1),
                    studied(SrsStatus.Known, 1),
                ),
            ).shouldNotBeNull()
            study.completedCount shouldBe 3
            study.masteredCount shouldBe 2
            study.inProgressCount shouldBe 1
            study.isFinished.shouldBeFalse()
        }

        test("precision: validated problems are mastered, the other attempted ones in progress") {
            val study = study(
                summary = summary(TrainingMode.Classical, 10),
                progressCounts = listOf(
                    count(TrainingMode.Classical, consecutiveSuccess = 0, count = 2),
                    count(TrainingMode.Classical, consecutiveSuccess = 1, count = 2),
                    count(TrainingMode.Classical, consecutiveSuccess = 2, count = 2),
                ),
                studiedCounts = emptyList(),
            ).shouldNotBeNull()
            study.masteredRatio shouldBe 0.2f
            study.startedRatio shouldBe 0.6f
        }

        test("precision progress: successes in a row out of the successes required") {
            val study = study(
                summary = summary(TrainingMode.Classical, 10),
                progressCounts = listOf(
                    count(TrainingMode.Classical, consecutiveSuccess = 0, count = 2),
                    count(TrainingMode.Classical, consecutiveSuccess = 1, count = 2),
                    count(TrainingMode.Classical, consecutiveSuccess = 2, count = 2),
                ),
                studiedCounts = emptyList(),
            ).shouldNotBeNull()
            // (2 × 1 + 2 × 2) / (10 × 2)
            study.progress shouldBe (0.3f plusOrMinus 1e-6f)
        }

        test("reflex progress: average assimilation, never studied problems count for 0") {
            val study = study(
                summary = summary(TrainingMode.Flash, 4),
                progressCounts = emptyList(),
                studiedCounts = listOf(
                    studied(SrsStatus.Active, count = 2, intervalDays = 5),
                    studied(SrsStatus.Learned, count = 1, intervalDays = 90),
                ),
            ).shouldNotBeNull()
            // (2 × 0.5 + 1) / 4
            study.progress shouldBe (0.5f plusOrMinus 1e-6f)
        }

        test("depth progress: average of the mastered and started shares") {
            val study = study(
                summary = summary(TrainingMode.Difficult, 10),
                progressCounts = listOf(
                    count(TrainingMode.Difficult, consecutiveSuccess = 0, count = 4),
                    count(TrainingMode.Difficult, consecutiveSuccess = 1, count = 2),
                ),
                studiedCounts = emptyList(),
            ).shouldNotBeNull()
            study.progress shouldBe (0.4f plusOrMinus 1e-6f)
        }

        test("progress of another mode is ignored") {
            val study = study(
                summary = summary(TrainingMode.Classical, 2),
                progressCounts = listOf(count(TrainingMode.Difficult, consecutiveSuccess = 1, count = 2)),
                studiedCounts = listOf(studied(SrsStatus.Active, 2)),
            ).shouldNotBeNull()
            study.completedCount shouldBe 0
            study.hasProgress.shouldBeFalse()
        }

        test("an empty collection is never finished") {
            study(summary(TrainingMode.Classical, 0), emptyList(), emptyList())
                ?.isFinished shouldBe false
        }
    }

    context("problemStudy") {
        fun progress(consecutiveSuccess: Int, lastResult: Attempt.Result) = ProblemProgress(
            mode = TrainingMode.Classical,
            userTsumegoId = "a",
            consecutiveSuccess = consecutiveSuccess,
            lastResult = lastResult,
            lastAttemptAt = Instant.fromEpochMilliseconds(0),
        )

        test("precision: never done, failed, in series, validated") {
            CollectionStudyRules.problemStudy(null).shouldBeNull()
            CollectionStudyRules.problemStudy(progress(0, Attempt.Result.Failure)) shouldBe
                ProblemStudy.Series(successCount = 0, requiredCount = 2, isFailed = true)
            CollectionStudyRules.problemStudy(progress(0, Attempt.Result.Skip)) shouldBe
                ProblemStudy.Series(successCount = 0, requiredCount = 2, isFailed = false)
            CollectionStudyRules.problemStudy(progress(1, Attempt.Result.Success)) shouldBe
                ProblemStudy.Series(successCount = 1, requiredCount = 2, isFailed = false)
            CollectionStudyRules.problemStudy(progress(2, Attempt.Result.Success)) shouldBe ProblemStudy.Mastered
        }

        test("reflex: never studied, assimilating, learned or known") {
            fun card(status: SrsStatus) = SrsCard(
                userTsumegoId = "a",
                status = status,
                intervalDays = 5,
                dueDay = LocalDate(2026, 1, 1),
                ease = 2.5,
                lapses = 0,
                lastReviewDay = LocalDate(2026, 1, 1),
            )
            CollectionStudyRules.problemStudy(card = null, assimilation = 0f).shouldBeNull()
            CollectionStudyRules.problemStudy(card(SrsStatus.Active), 0.4f) shouldBe ProblemStudy.Assimilation(0.4f)
            CollectionStudyRules.problemStudy(card(SrsStatus.Learned), 1f) shouldBe ProblemStudy.Mastered
            CollectionStudyRules.problemStudy(card(SrsStatus.Known), 1f) shouldBe ProblemStudy.Mastered
        }
    }

    context("pile") {
        test("keeps the unfinished collections of the mode, first started first") {
            val pile = CollectionStudyRules.pile(
                mode = TrainingMode.Classical,
                studies = listOf(
                    study("late", TrainingMode.Classical, startedAtMs = 30, problemCount = 4, completedCount = 1),
                    study("early", TrainingMode.Classical, startedAtMs = 10, problemCount = 4, completedCount = 0),
                    study("finished", TrainingMode.Classical, startedAtMs = 5, problemCount = 4, completedCount = 4),
                    study("empty", TrainingMode.Classical, startedAtMs = 1, problemCount = 0, completedCount = 0),
                    study("depth", TrainingMode.Difficult, startedAtMs = 2, problemCount = 4, completedCount = 0),
                ),
            )
            pile.map { it.collectionId } shouldBe listOf("early", "late")
        }
    }
})
