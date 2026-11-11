package selection

import com.mrsanglier.tsumegohero.data.model.game.LibraryAttemptStat
import com.mrsanglier.tsumegohero.domain.common.utils.LibraryTsumegoSelector
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.random.Random
import kotlin.time.Instant

private fun stat(id: String, succeeded: Boolean, lastAttemptMs: Long) = LibraryAttemptStat(
    tsumegoId = id,
    succeeded = succeeded,
    lastAttemptDate = Instant.fromEpochMilliseconds(lastAttemptMs),
)

class LibraryTsumegoSelectorTest : FunSpec({

    val ids = listOf("a", "b", "c")

    context("nextForTraining") {
        test("picks the first never attempted problem in storage order") {
            LibraryTsumegoSelector.nextForTraining(
                candidateIds = ids,
                stats = listOf(stat("a", succeeded = false, lastAttemptMs = 1)),
            ) shouldBe "b"
        }

        test("then the first never succeeded problem") {
            LibraryTsumegoSelector.nextForTraining(
                candidateIds = ids,
                stats = listOf(
                    stat("a", succeeded = true, lastAttemptMs = 1),
                    stat("b", succeeded = true, lastAttemptMs = 2),
                    stat("c", succeeded = false, lastAttemptMs = 3),
                ),
            ) shouldBe "c"
        }

        test("then the least recently attempted problem") {
            LibraryTsumegoSelector.nextForTraining(
                candidateIds = ids,
                stats = listOf(
                    stat("a", succeeded = true, lastAttemptMs = 30),
                    stat("b", succeeded = true, lastAttemptMs = 10),
                    stat("c", succeeded = true, lastAttemptMs = 20),
                ),
            ) shouldBe "b"
        }

        test("ignores attempts on problems out of the candidates") {
            LibraryTsumegoSelector.nextForTraining(
                candidateIds = listOf("a"),
                stats = listOf(
                    stat("a", succeeded = true, lastAttemptMs = 30),
                    stat("removed", succeeded = true, lastAttemptMs = 10),
                ),
            ) shouldBe "a"
        }

        test("null without candidate") {
            LibraryTsumegoSelector.nextForTraining(candidateIds = emptyList(), stats = emptyList()).shouldBeNull()
        }
    }

    context("randomNeverAttempted") {
        test("only picks never attempted problems") {
            repeat(20) { seed ->
                LibraryTsumegoSelector.randomNeverAttempted(
                    candidateIds = ids,
                    stats = listOf(
                        stat("a", succeeded = false, lastAttemptMs = 1),
                        stat("c", succeeded = true, lastAttemptMs = 2),
                    ),
                    random = Random(seed),
                ) shouldBe "b"
            }
        }

        test("null when every problem was attempted") {
            LibraryTsumegoSelector.randomNeverAttempted(
                candidateIds = listOf("a"),
                stats = listOf(stat("a", succeeded = true, lastAttemptMs = 1)),
            ).shouldBeNull()
        }
    }
})
