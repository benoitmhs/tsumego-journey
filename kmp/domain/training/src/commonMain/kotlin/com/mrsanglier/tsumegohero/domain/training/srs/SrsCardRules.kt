package com.mrsanglier.tsumegohero.domain.training.srs

import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.domain.common.Config

object SrsCardRules {
    /** A card failed again and again: the problem deserves a closer look rather than more repetition. */
    fun isLeech(card: SrsCard): Boolean = card.lapses >= Config.Srs.LEECH_LAPSES
}
