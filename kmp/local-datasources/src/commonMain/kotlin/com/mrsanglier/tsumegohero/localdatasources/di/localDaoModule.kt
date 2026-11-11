package com.mrsanglier.tsumegohero.localdatasources.di

import com.mrsanglier.tsumegohero.localdatasources.room.AppDatabase
import com.mrsanglier.tsumegohero.localdatasources.room.UserDatabase
import com.mrsanglier.tsumegohero.localdatasources.room.collection.CollectionDao
import com.mrsanglier.tsumegohero.localdatasources.room.dao.AttemptDao
import com.mrsanglier.tsumegohero.localdatasources.room.dao.TsumegoDao
import com.mrsanglier.tsumegohero.localdatasources.room.dao.UserDao
import com.mrsanglier.tsumegohero.localdatasources.room.training.TrainingProgressDao
import org.koin.core.module.Module
import org.koin.dsl.module

val localDaoModule: Module = module {
    single<TsumegoDao> { get<AppDatabase>().tsumegoDao() }
    single<UserDao> { get<UserDatabase>().userDao() }
    single<AttemptDao> { get<UserDatabase>().attemptDao() }
    single<CollectionDao> { get<UserDatabase>().collectionDao() }
    single<TrainingProgressDao> { get<UserDatabase>().trainingProgressDao() }
}
