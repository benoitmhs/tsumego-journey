package com.mrsanglier.tsumegohero.localdatasources.room

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.mrsanglier.tsumegohero.localdatasources.room.collection.CollectionDao
import com.mrsanglier.tsumegohero.localdatasources.room.collection.RoomCollection
import com.mrsanglier.tsumegohero.localdatasources.room.collection.RoomUserTsumego
import com.mrsanglier.tsumegohero.localdatasources.room.converters.EpochDayConverter
import com.mrsanglier.tsumegohero.localdatasources.room.converters.GameContextConverter
import com.mrsanglier.tsumegohero.localdatasources.room.dao.AttemptDao
import com.mrsanglier.tsumegohero.localdatasources.room.dao.UserDao
import com.mrsanglier.tsumegohero.localdatasources.room.model.RoomAttempt
import com.mrsanglier.tsumegohero.localdatasources.room.model.RoomUser
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomProblemProgress
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomSrsCard
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomTrainingSelection
import com.mrsanglier.tsumegohero.localdatasources.room.training.TrainingProgressDao

/**
 * Everything belonging to the user lives here: the [AppDatabase] file is overwritten by the bundled tsumego asset
 * on each asset version bump, which would wipe user data.
 */
@Database(
    entities = [
        RoomUser::class,
        RoomAttempt::class,
        RoomCollection::class,
        RoomUserTsumego::class,
        RoomTrainingSelection::class,
        RoomProblemProgress::class,
        RoomSrsCard::class,
    ],
    version = 1,
)
@TypeConverters(
    InstantTypeConverter::class,
    EpochDayConverter::class,
    GameContextConverter::class,
)
@ConstructedBy(UserDatabaseConstructor::class)
abstract class UserDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun attemptDao(): AttemptDao
    abstract fun collectionDao(): CollectionDao
    abstract fun trainingProgressDao(): TrainingProgressDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object UserDatabaseConstructor : RoomDatabaseConstructor<UserDatabase> {
    override fun initialize(): UserDatabase
}
