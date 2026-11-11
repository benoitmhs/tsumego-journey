package com.mrsanglier.tsumegohero.localdatasources

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.mrsanglier.tsumegohero.localdatasources.room.UserDatabase
import com.mrsanglier.tsumegohero.localdatasources.utils.UserDatabasePath
import kotlinx.coroutines.Dispatchers

/** No destructive fallback: this database holds user data, future schema changes need real migrations. */
fun getUserDatabase(ctx: Context): UserDatabase {
    val appContext = ctx.applicationContext
    val dbFile = appContext.getDatabasePath(UserDatabasePath)
    return Room.databaseBuilder<UserDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
