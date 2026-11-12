package levelprogression

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.TsumegoRef
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import com.mrsanglier.tsumegohero.data.model.user.Level
import com.mrsanglier.tsumegohero.game.delegate.UpdateLevelDelegateImpl
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private fun attempt(
    rank: Rank,
    result: Attempt.Result,
    timeMs: Long,
    index: Int,
) = Attempt(
    id = "id$index",
    userId = "user",
    tsumego = TsumegoRef(TsumegoSource.Library, "tsumego$index"),
    rank = rank,
    result = result,
    date = Instant.fromEpochMilliseconds(index.toLong()),
    context = GameContext.Ranking,
    resolutionTimeMs = timeMs,
)

private val level = Level(rank = Rank.`5K`)

private fun window(
    rank: Rank = Rank.`5K`,
    successes: Int,
    failures: Int = 0,
    slowSuccesses: Int = 0,
    successTimeMs: Long = 60_000L,
    slowTimeMs: Long = 300_000L,
): List<Attempt> {
    val attempts = List(successes) { attempt(rank, Attempt.Result.Success, successTimeMs, it) } +
        List(slowSuccesses) { attempt(rank, Attempt.Result.Success, slowTimeMs, successes + it) } +
        List(failures) { attempt(rank, Attempt.Result.Failure, successTimeMs, successes + slowSuccesses + it) }
    return attempts.reversed()
}

class UpdateLevelDelegateTest : FunSpec({
    val delegate = UpdateLevelDelegateImpl()

    test("18 fast successes out of 20 promote the rank by one rank") {
        val updated = delegate.updateLevel(level, window(successes = 18, failures = 2))

        updated shouldBe Level(rank = Rank.`5Kplus`)
    }

    test("a slow success is neutral, it does not count toward the promotion rate") {
        val updated = delegate.updateLevel(
            level,
            window(successes = 17, slowSuccesses = 3),
        )

        updated shouldBe null
    }

    test("8 failures out of 20 demote the rank by one rank") {
        val updated = delegate.updateLevel(level, window(successes = 12, failures = 8))

        updated shouldBe Level(rank = Rank.`6Kplus`)
    }

    test("an incomplete window is not decisive") {
        val updated = delegate.updateLevel(
            level,
            window(successes = 18, failures = 1),
        )

        updated shouldBe null
    }

    test("an attempt at another rank in the window blocks the decision") {
        val attempts = window(successes = 19, failures = 0) +
            attempt(Rank.`6K`, Attempt.Result.Success, timeMs = 60_000L, index = 99)

        val updated = delegate.updateLevel(level, attempts)

        updated shouldBe null
    }

    test("in between rates the rank is stable") {
        val updated = delegate.updateLevel(level, window(successes = 15, failures = 5))

        updated shouldBe null
    }

})
