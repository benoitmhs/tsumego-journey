package com.mrsanglier.tsumegohero.localdatasources.room

import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.game.TrainingPhase
import com.mrsanglier.tsumegohero.localdatasources.room.converters.EpochDayConverter
import com.mrsanglier.tsumegohero.localdatasources.room.converters.GameContextConverter
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomTrainingSelection
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import kotlinx.datetime.LocalDate

class ConvertersTest : FunSpec({

    context("GameContextConverter") {
        val converter = GameContextConverter()

        test("round trips every context") {
            val contexts = listOf<GameContext>(GameContext.RankEstimation) +
                TrainingMode.entries.flatMap { mode ->
                    TrainingPhase.entries.map { phase -> GameContext.Training(mode, phase) }
                }
            contexts.forEach { context ->
                converter.toGameContext(converter.fromGameContext(context)) shouldBe context
            }
        }

        test("training contexts keep the prefix used by daily queries") {
            converter.fromGameContext(GameContext.Training(TrainingMode.Flash, TrainingPhase.Review)) shouldStartWith
                "TRAINING:"
        }

        test("standard training of a mode is stored as before plus its phase") {
            converter.fromGameContext(GameContext.Training(TrainingMode.Classical, TrainingPhase.Standard)) shouldBe
                "TRAINING:Classical:Standard"
        }
    }

    context("EpochDayConverter") {
        val converter = EpochDayConverter()

        test("round trips a day") {
            val day = LocalDate(2026, 11, 11)
            converter.toLocalDate(converter.fromLocalDate(day)) shouldBe day
        }

        test("keeps chronological order") {
            (converter.fromLocalDate(LocalDate(2026, 1, 31)) < converter.fromLocalDate(LocalDate(2026, 2, 1))) shouldBe
                true
        }
    }

    context("RoomTrainingSelection") {
        test("round trips a user collection") {
            val ref = CollectionRef.User("collection")
            RoomTrainingSelection.fromAppModel(TrainingMode.Classical, ref).toAppModel() shouldBe ref
        }

        test("stores the bundled database as no collection") {
            val room = RoomTrainingSelection.fromAppModel(TrainingMode.Difficult, CollectionRef.Library)
            room.collectionId shouldBe null
            room.toAppModel() shouldBe CollectionRef.Library
        }
    }
})
