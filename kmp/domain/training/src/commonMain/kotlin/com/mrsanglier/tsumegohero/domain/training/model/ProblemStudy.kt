package com.mrsanglier.tsumegohero.domain.training.model

/** Study state of a problem of a studied collection. */
sealed interface ProblemStudy {
    /** Learned or known (reflex), validated (precision). */
    data object Mastered : ProblemStudy

    /** Reflex: assimilation level between 0 and 1. */
    data class Assimilation(val ratio: Float) : ProblemStudy

    /**
     * Precision: current successes in a row out of the [requiredCount] needed to validate.
     * @property isFailed the last attempt failed, no success since
     */
    data class Series(val successCount: Int, val requiredCount: Int, val isFailed: Boolean) : ProblemStudy
}
