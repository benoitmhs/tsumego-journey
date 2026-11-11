package com.mrsanglier.tsumegohero.localdatasources.room

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.mrsanglier.tsumegohero.localdatasources.room.dao.TsumegoDao
import com.mrsanglier.tsumegohero.localdatasources.room.model.RoomTsumego

/** Bundled problems only, read only: the file is replaced by the bundled asset, user data belongs to [UserDatabase]. */
@Database(
    entities = [
        RoomTsumego::class,
    ],
    version = 1
)
@TypeConverters(
    InstantTypeConverter::class,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tsumegoDao(): TsumegoDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
