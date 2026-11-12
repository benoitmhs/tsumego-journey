package selection

import com.mrsanglier.tsumegohero.data.model.game.LibraryAttemptStat
import com.mrsanglier.tsumegohero.domain.common.utils.LibraryTsumegoSelector
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.random.Random
import kotlin.time.Instant

private fun stat(id: String, lastSucceeded: Boolean, lastAttemptMs: Long) = LibraryAttemptStat(
    tsumegoId = id,
    lastSucceeded = lastSucceeded,
    lastAttemptDate = Instant.fromEpochMilliseconds(lastAttemptMs),
)

class LibraryTsumegoSelectorTest : FunSpec({

    val ids = listOf("a", "b", "c")

    context("nextForRanking") {
        test("the first never attempted problem comes first") {
            LibraryTsumegoSelector.nextForRanking(
                candidateIds = ids,
                stats = listOf(stat("a", lastSucceeded = false, lastAttemptMs = 1)),
            ) shouldBe "b"
        }

        test("then the oldest failed problem") {
            LibraryTsumegoSelector.nextForRanking(
                candidateIds = ids,
                stats = listOf(
                    stat("a", lastSucceeded = true, lastAttemptMs = 1),
                    stat("b", lastSucceeded = false, lastAttemptMs = 30),
                    stat("c", lastSucceeded = false, lastAttemptMs = 20),
                ),
            ) shouldBe "c"
        }

        test("a problem succeeded after a failure is not failed anymore") {
            LibraryTsumegoSelector.nextForRanking(
                candidateIds = listOf("a", "b"),
                stats = listOf(
                    stat("a", lastSucceeded = true, lastAttemptMs = 10),
                    stat("b", lastSucceeded = true, lastAttemptMs = 20),
                ),
            ) shouldBe "a"
        }

        test("then the least recently attempted problem") {
            LibraryTsumegoSelector.nextForRanking(
                candidateIds = ids,
                stats = listOf(
                    stat("a", lastSucceeded = true, lastAttemptMs = 30),
                    stat("b", lastSucceeded = true, lastAttemptMs = 10),
                    stat("c", lastSucceeded = true, lastAttemptMs = 20),
                ),
            ) shouldBe "b"
        }

        test("ignores stats of problems out of the candidates") {
            LibraryTsumegoSelector.nextForRanking(
                candidateIds = listOf("a"),
                stats = listOf(
                    stat("a", lastSucceeded = true, lastAttemptMs = 30),
                    stat("removed", lastSucceeded = false, lastAttemptMs = 10),
                ),
            ) shouldBe "a"
        }

        test("null without candidates") {
            LibraryTsumegoSelector.nextForRanking(candidateIds = emptyList(), stats = emptyList()).shouldBeNull()
        }
    }

    context("randomNeverAttempted") {
        test("only picks never attempted problems") {
            repeat(20) { seed ->
                LibraryTsumegoSelector.randomNeverAttempted(
                    candidateIds = ids,
                    stats = listOf(
                        stat("a", lastSucceeded = false, lastAttemptMs = 1),
                        stat("c", lastSucceeded = true, lastAttemptMs = 2),
                    ),
                    random = Random(seed),
                ) shouldBe "b"
            }
        }

        test("null when every problem was attempted") {
            LibraryTsumegoSelector.randomNeverAttempted(
                candidateIds = listOf("a"),
                stats = listOf(stat("a", lastSucceeded = true, lastAttemptMs = 1)),
            ).shouldBeNull()
        }
    }

    context("forCollection") {
        val candidates = listOf("a", "b", "c", "d", "e")
        val stats = listOf(
            stat("a", lastSucceeded = true, lastAttemptMs = 1),
            stat("b", lastSucceeded = false, lastAttemptMs = 2),
        )

        test("never attempted problems come first") {
            repeat(20) { seed ->
                LibraryTsumegoSelector.forCollection(
                    candidateIds = candidates,
                    stats = stats,
                    excludedIds = emptySet(),
                    count = 3,
                    random = Random(seed),
                ) shouldContainExactlyInAnyOrder listOf("c", "d", "e")
            }
        }

        test("attempted problems complete the collection") {
            val selection = LibraryTsumegoSelector.forCollection(
                candidateIds = candidates,
                stats = stats,
                excludedIds = emptySet(),
                count = 4,
                random = Random(0),
            )
            selection.take(3) shouldContainExactlyInAnyOrder listOf("c", "d", "e")
            selection shouldHaveSize 4
        }

        test("problems already copied in a collection are left out") {
            LibraryTsumegoSelector.forCollection(
                candidateIds = candidates,
                stats = stats,
                excludedIds = setOf("c", "a"),
                count = 10,
                random = Random(0),
            ) shouldContainExactlyInAnyOrder listOf("d", "e", "b")
        }

        test("fewer problems than asked when the rank has not enough left") {
            LibraryTsumegoSelector.forCollection(
                candidateIds = listOf("a"),
                stats = emptyList(),
                excludedIds = emptySet(),
                count = 20,
            ) shouldBe listOf("a")
        }
    }
})
