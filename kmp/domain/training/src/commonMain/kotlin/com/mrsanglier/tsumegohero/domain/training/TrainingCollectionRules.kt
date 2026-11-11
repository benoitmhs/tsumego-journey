package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

object TrainingCollectionRules {
    /** Reflex relies on spaced repetition, which only exists for user collections. */
    fun isAllowed(mode: TrainingMode, collection: CollectionRef): Boolean = when (mode) {
        TrainingMode.Flash -> collection is CollectionRef.User
        TrainingMode.Classical, TrainingMode.Difficult -> true
    }
}
