package dailystreak

import com.mrsanglier.tsumegohero.game.rule.DailyStreakRule
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

private val Utc = TimeZone.UTC
private fun at(day: Int, hour: Int) = LocalDateTime(2026, 11, day, hour, 0).toInstant(Utc)

class DailyStreakRuleTest : FunSpec({

    test("first success ever starts the streak") {
        DailyStreakRule.afterSuccess(streak = 0, lastSuccessDate = null, now = at(12, 10), timeZone = Utc) shouldBe 1
    }

    test("another success the same day keeps the streak") {
        DailyStreakRule.afterSuccess(streak = 4, lastSuccessDate = at(12, 8), now = at(12, 22), timeZone = Utc) shouldBe 4
    }

    test("a success the day after grows the streak, even less than 24 hours later") {
        DailyStreakRule.afterSuccess(streak = 4, lastSuccessDate = at(11, 23), now = at(12, 1), timeZone = Utc) shouldBe 5
    }

    test("a missed day restarts the streak") {
        DailyStreakRule.afterSuccess(streak = 4, lastSuccessDate = at(10, 12), now = at(12, 12), timeZone = Utc) shouldBe 1
    }
})
