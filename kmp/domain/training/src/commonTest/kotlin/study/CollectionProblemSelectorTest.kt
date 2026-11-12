package study

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.domain.training.CollectionProblemSelector
import com.mrsanglier.tsumegohero.domain.training.CollectionSelection
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

private val timeZone = TimeZone.UTC
private val today = LocalDate(2026, 11, 11)

/** An attempt [daysAgo] days ago, [hour] o'clock. */
private fun at(daysAgo: Int, hour: Int = 10): Instant =
    LocalDate.fromEpochDays(today.toEpochDays() - daysAgo).atStartOfDayIn(timeZone) + hour.hours

private fun progress(
    id: String,
    consecutiveSuccess: Int,
    lastAttemptAt: Instant,
    mode: TrainingMode = TrainingMode.Classical,
) = id to ProblemProgress(
    mode = mode,
    userTsumegoId = id,
    consecutiveSuccess = consecutiveSuccess,
    lastResult = if (consecutiveSuccess > 0) Attempt.Result.Success else Attempt.Result.Failure,
    lastAttemptAt = lastAttemptAt,
)

private fun select(
    ids: List<String>,
    progress: Map<String, ProblemProgress>,
    mode: TrainingMode = TrainingMode.Classical,
) = CollectionProblemSelector.select(mode, ids, progress, today, timeZone)

class CollectionProblemSelectorTest : FunSpec({

    context("precision") {
        test("never done first, in display order") {
            select(
                ids = listOf("a", "b", "c"),
                progress = mapOf(progress("a", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 3))),
            ) shouldBe CollectionSelection.Next("b")
        }

        test("then failed ones, before the ones succeeded once") {
            select(
                ids = listOf("a", "b"),
                progress = mapOf(
                    progress("a", consecutiveSuccess = 1, lastAttemptAt = at(daysAgo = 5)),
                    progress("b", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 1)),
                ),
            ) shouldBe CollectionSelection.Next("b")
        }

        test("equal priorities: least recently attempted first") {
            select(
                ids = listOf("a", "b"),
                progress = mapOf(
                    progress("a", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 1)),
                    progress("b", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 4)),
                ),
            ) shouldBe CollectionSelection.Next("b")
        }

        test("a problem attempted today waits for tomorrow") {
            select(
                ids = listOf("a", "b"),
                progress = mapOf(
                    progress("a", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 0)),
                    progress("b", consecutiveSuccess = 1, lastAttemptAt = at(daysAgo = 1, hour = 23)),
                ),
            ) shouldBe CollectionSelection.Next("b")
        }

        test("nothing today when every remaining problem was attempted today") {
            select(
                ids = listOf("a", "b"),
                progress = mapOf(
                    progress("a", consecutiveSuccess = 2, lastAttemptAt = at(daysAgo = 2)),
                    progress("b", consecutiveSuccess = 1, lastAttemptAt = at(daysAgo = 0)),
                ),
            ) shouldBe CollectionSelection.NothingToday
        }

        test("finished when every problem is validated") {
            select(
                ids = listOf("a"),
                progress = mapOf(progress("a", consecutiveSuccess = 2, lastAttemptAt = at(daysAgo = 0))),
            ) shouldBe CollectionSelection.Finished
        }

        test("empty collection") {
            select(ids = emptyList(), progress = emptyMap()) shouldBe CollectionSelection.Empty
        }
    }

    context("depth") {
        test("a failed problem can be played again the same day") {
            select(
                ids = listOf("a"),
                progress = mapOf(
                    progress("a", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 0), mode = TrainingMode.Difficult),
                ),
                mode = TrainingMode.Difficult,
            ) shouldBe CollectionSelection.Next("a")
        }

        test("never seen first, then the oldest failure") {
            select(
                ids = listOf("a", "b", "c"),
                progress = mapOf(
                    progress("a", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 0, hour = 9), mode = TrainingMode.Difficult),
                    progress("b", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 0, hour = 8), mode = TrainingMode.Difficult),
                ),
                mode = TrainingMode.Difficult,
            ) shouldBe CollectionSelection.Next("c")
        }

        test("a succeeded problem is done") {
            select(
                ids = listOf("a", "b"),
                progress = mapOf(
                    progress("a", consecutiveSuccess = 1, lastAttemptAt = at(daysAgo = 3), mode = TrainingMode.Difficult),
                    progress("b", consecutiveSuccess = 0, lastAttemptAt = at(daysAgo = 0), mode = TrainingMode.Difficult),
                ),
                mode = TrainingMode.Difficult,
            ) shouldBe CollectionSelection.Next("b")
        }
    }
})
