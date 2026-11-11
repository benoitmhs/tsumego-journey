package com.mrsanglier.tsumegohero.domain.authentication.delegate

import com.mrsanglier.tsumegohero.repository.AttemptRepository
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import com.mrsanglier.tsumegohero.repository.UserRepository

interface LogoutCleanDelegate {
    suspend fun logoutClean()
}

class LogoutCleanDelegateImpl(
    private val trainingProgressRepository: TrainingProgressRepository,
    private val collectionRepository: CollectionRepository,
    private val attemptRepository: AttemptRepository,
    private val userRepository: UserRepository,
) : LogoutCleanDelegate {
    /** Wipes every user data. Training progress first: it references the collections problems. */
    override suspend fun logoutClean() {
        trainingProgressRepository.clean()
        collectionRepository.clean()
        attemptRepository.clean()
        userRepository.clean()
    }
}
