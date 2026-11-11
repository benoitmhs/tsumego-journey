package com.mrsanglier.tsumegohero.data.model.collection

/** A training source: the bundled database (rank system) or a user collection (repetition systems). */
sealed interface CollectionRef {
    data object Library : CollectionRef
    data class User(val collectionId: String) : CollectionRef
}
