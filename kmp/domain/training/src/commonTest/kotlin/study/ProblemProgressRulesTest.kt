package study

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.domain.training.ProblemProgressRules
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private val date = Instant.fromEpochMilliseconds(1_000)
private val inTime = Config.Game.CLASSICAL_TIME.inWholeMilliseconds
private val outOfTime = inTime + 1

private fun previous(mode: TrainingMode, consecutiveSuccess: Int) = ProblemProgress(
    mode = mode,
    userTsumegoId = "a",
    consecutiveSuccess = consecutiveSuccess,
    lastResult = Attempt.Result.Success,
    lastAttemptAt = Instant.fromEpochMilliseconds(0),
)

private fun after(
    mode: TrainingMode,
    previous: ProblemProgress?,
    result: Attempt.Result,
    timeMs: Long = inTime,
) = ProblemProgressRules.afterAttempt(mode, "a", previous, result, timeMs, date)

class ProblemProgressRulesTest : FunSpec({

    context("precision") {
        val mode = TrainingMode.Classical

        test("a success in time adds a success in a row") {
            after(mode, previous = null, result = Attempt.Result.Success).consecutiveSuccess shouldBe 1
            after(mode, previous(mode, 1), Attempt.Result.Success).consecutiveSuccess shouldBe 2
        }

        test("successes in a row stop at validation") {
            after(mode, previous(mode, 2), Attempt.Result.Success).consecutiveSuccess shouldBe 2
        }

        test("a success out of time keeps the successes in a row, but moves the attempt date") {
            val progress = after(mode, previous(mode, 1), Attempt.Result.Success, timeMs = outOfTime)
            progress.consecutiveSuccess shouldBe 1
            progress.lastAttemptAt shouldBe date
        }

        test("a failure resets the successes in a row") {
            after(mode, previous(mode, 1), Attempt.Result.Failure).consecutiveSuccess shouldBe 0
        }

        test("a skip keeps the successes in a row") {
            after(mode, previous(mode, 1), Attempt.Result.Skip).consecutiveSuccess shouldBe 1
            after(mode, previous = null, result = Attempt.Result.Skip).consecutiveSuccess shouldBe 0
        }
    }

    context("depth") {
        val mode = TrainingMode.Difficult

        test("time does not matter") {
            after(mode, previous = null, result = Attempt.Result.Success, timeMs = Long.MAX_VALUE)
                .consecutiveSuccess shouldBe 1
        }

        test("a failure keeps the problem to do") {
            after(mode, previous = null, result = Attempt.Result.Failure).consecutiveSuccess shouldBe 0
        }
    }
})
