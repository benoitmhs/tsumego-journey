package com.mrsanglier.tsumegohero.domain.common

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

object Config {

    object Game {
        /** Precision and ranking problems solved later are out of time. */
        val CLASSICAL_TIME: Duration = 2.minutes
    }

    object DailyObjective {
        const val FLASH_TOTAL_OBJECTIVE: Int = 20
        const val CLASSICAL_TOTAL_OBJECTIVE: Int = 5
        const val DIFFICULT_TOTAL_OBJECTIVE: Int = 2
        const val RANKING_TOTAL_OBJECTIVE: Int = 5
    }

    /** Spaced repetition of reflex problems (SM-2 adapted to 5 grades). */
    object Srs {
        /** A reflex problem solved later is graded out of time. */
        val TIME_LIMIT: Duration = 20.seconds

        const val MIN_EASE: Double = 1.3

        /** A success raises the ease a little: without it, the ease could only go down ("ease hell"). */
        const val SUCCESS_EASE_BONUS: Double = 0.05
        const val HARD_INTERVAL_FACTOR: Double = 1.2
        const val HARD_EASE_PENALTY: Double = 0.15
        const val FAILURE_INTERVAL_FACTOR: Double = 0.5
        const val FAILURE_EASE_PENALTY: Double = 0.20
        const val TOTAL_FAILURE_EASE_PENALTY: Double = 0.30

        /** First interval and ease, from the first attempt during study. */
        const val FIRST_SUCCESS_INTERVAL_DAYS: Int = 3
        const val FIRST_SUCCESS_EASE: Double = 2.5
        const val FIRST_HARD_SUCCESS_INTERVAL_DAYS: Int = 2
        const val FIRST_HARD_SUCCESS_EASE: Double = 2.35
        const val FIRST_FAILURE_INTERVAL_DAYS: Int = 1
        const val FIRST_FAILURE_EASE: Double = 2.3

        /** A card reaching this interval is learned: out of the review pile. */
        const val LEARNED_INTERVAL_DAYS: Int = 90

        /** Review dates are spread by ± this ratio, from [FUZZ_MIN_INTERVAL_DAYS]. */
        const val FUZZ_RATIO: Double = 0.05
        const val FUZZ_MIN_INTERVAL_DAYS: Int = 3

        /** Failures after which a card is flagged as a leech. */
        const val LEECH_LAPSES: Int = 5

        /** The review pile is low when fewer cards than the daily objective are due within these days. */
        const val LOW_PILE_DAYS: Int = 7
    }

    object LevelProgression {
        const val WINDOW_SIZE = 20
        const val PROMOTION_SUCCESS_RATE = 0.9f
        const val DEMOTION_FAILURE_RATE = 0.4f
    }
}