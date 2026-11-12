package srs

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.domain.training.srs.Sm2SrsSchedulerDelegateImpl
import com.mrsanglier.tsumegohero.domain.training.srs.SrsCardRules
import com.mrsanglier.tsumegohero.domain.training.srs.SrsGrade
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private val today = LocalDate(2026, 11, 11)
private val timeLimitMs = Config.Srs.TIME_LIMIT.inWholeMilliseconds

/** No fuzz: intervals are deterministic */
private val scheduler = Sm2SrsSchedulerDelegateImpl(fuzz = { it })

private fun card(intervalDays: Int, ease: Double = 2.5, lapses: Int = 0, lastReviewDaysAgo: Int = intervalDays) =
    SrsCard(
        userTsumegoId = "a",
        status = SrsStatus.Active,
        intervalDays = intervalDays,
        dueDay = today,
        ease = ease,
        lapses = lapses,
        lastReviewDay = today.plus(-lastReviewDaysAgo, DateTimeUnit.DAY),
    )

class Sm2SrsSchedulerTest : FunSpec({

    context("grade") {
        test("result and time give the grade") {
            SrsGrade.of(Attempt.Result.Success, timeLimitMs) shouldBe SrsGrade.Success
            SrsGrade.of(Attempt.Result.Success, timeLimitMs + 1) shouldBe SrsGrade.HardSuccess
            SrsGrade.of(Attempt.Result.Failure, timeLimitMs) shouldBe SrsGrade.Failure
            SrsGrade.of(Attempt.Result.Failure, timeLimitMs + 1) shouldBe SrsGrade.TotalFailure
            SrsGrade.of(Attempt.Result.Skip, 0) shouldBe SrsGrade.Pass
        }
    }

    context("first card") {
        test("the first attempt of the study sets the first interval") {
            scheduler.firstCard("a", SrsGrade.Success, today).intervalDays shouldBe 3
            scheduler.firstCard("a", SrsGrade.HardSuccess, today).intervalDays shouldBe 2
            scheduler.firstCard("a", SrsGrade.Failure, today).intervalDays shouldBe 1
            scheduler.firstCard("a", SrsGrade.TotalFailure, today).intervalDays shouldBe 1
        }

        test("due after the interval, in the review pile") {
            val card = scheduler.firstCard("a", SrsGrade.Success, today)
            card.dueDay shouldBe LocalDate(2026, 11, 14)
            card.status shouldBe SrsStatus.Active
        }
    }

    context("review") {
        test("a success multiplies the interval by the ease and raises the ease a little") {
            val reviewed = scheduler.review(card(intervalDays = 10), SrsGrade.Success, today)
            reviewed.intervalDays shouldBe 25
            reviewed.ease shouldBe (2.55 plusOrMinus 1e-9)
            reviewed.dueDay shouldBe LocalDate(2026, 12, 6)
        }

        test("a late success counts half of the delay") {
            scheduler.review(card(intervalDays = 10, lastReviewDaysAgo = 14), SrsGrade.Success, today)
                .intervalDays shouldBe 30
        }

        test("a success out of time grows the interval a little and lowers the ease") {
            val reviewed = scheduler.review(card(intervalDays = 10), SrsGrade.HardSuccess, today)
            reviewed.intervalDays shouldBe 12
            reviewed.ease shouldBe (2.35 plusOrMinus 1e-9)
        }

        test("a success always goes further than the current interval") {
            scheduler.review(card(intervalDays = 1, ease = 1.3), SrsGrade.HardSuccess, today)
                .intervalDays shouldBe 2
        }

        test("a failure halves the interval and counts a lapse") {
            val reviewed = scheduler.review(card(intervalDays = 20), SrsGrade.Failure, today)
            reviewed.intervalDays shouldBe 10
            reviewed.ease shouldBe (2.3 plusOrMinus 1e-9)
            reviewed.lapses shouldBe 1
        }

        test("a failure out of time starts again from one day") {
            val reviewed = scheduler.review(card(intervalDays = 20), SrsGrade.TotalFailure, today)
            reviewed.intervalDays shouldBe 1
            reviewed.ease shouldBe (2.2 plusOrMinus 1e-9)
        }

        test("the interval stays of one day at least") {
            scheduler.review(card(intervalDays = 1), SrsGrade.Failure, today).intervalDays shouldBe 1
        }

        test("the ease never goes below its minimum") {
            scheduler.review(card(intervalDays = 4, ease = 1.4), SrsGrade.TotalFailure, today)
                .ease shouldBe Config.Srs.MIN_EASE
        }

        test("a skip only brings the card back tomorrow") {
            val card = card(intervalDays = 10)
            scheduler.review(card, SrsGrade.Pass, today) shouldBe card.copy(dueDay = LocalDate(2026, 11, 12))
        }

        test("a card reaching the learned interval leaves the pile") {
            val reviewed = scheduler.review(card(intervalDays = 40), SrsGrade.Success, today)
            reviewed.intervalDays shouldBe 100
            reviewed.status shouldBe SrsStatus.Learned
        }

        test("only successes: learned in 4 reviews after a successful study") {
            var card = scheduler.firstCard("a", SrsGrade.Success, today)
            var day = today
            val intervals = mutableListOf(card.intervalDays)
            while (card.status == SrsStatus.Active) {
                day = card.dueDay
                card = scheduler.review(card, SrsGrade.Success, day)
                intervals += card.intervalDays
            }
            intervals shouldBe listOf(3, 8, 20, 52, 138)
        }

        test("the fuzz spreads the next review around the computed interval") {
            val fuzzed = Sm2SrsSchedulerDelegateImpl()
            repeat(50) {
                fuzzed.review(card(intervalDays = 10), SrsGrade.Success, today).intervalDays shouldBeInRange 24..26
            }
        }
    }

    context("assimilation") {
        test("logarithmic from one day to the learned interval") {
            scheduler.assimilation(card(intervalDays = 1)) shouldBe 0f
            scheduler.assimilation(card(intervalDays = 10)) shouldBe (0.51f plusOrMinus 0.01f)
            scheduler.assimilation(card(intervalDays = Config.Srs.LEARNED_INTERVAL_DAYS)) shouldBe 1f
        }

        test("learned and known cards are fully assimilated") {
            scheduler.assimilation(card(intervalDays = 3).copy(status = SrsStatus.Learned)) shouldBe 1f
            scheduler.assimilation(card(intervalDays = 3).copy(status = SrsStatus.Known)) shouldBe 1f
        }
    }

    context("leech") {
        test("flagged from 5 lapses") {
            SrsCardRules.isLeech(card(intervalDays = 1, lapses = 4)) shouldBe false
            SrsCardRules.isLeech(card(intervalDays = 1, lapses = 5)) shouldBe true
        }
    }
})
