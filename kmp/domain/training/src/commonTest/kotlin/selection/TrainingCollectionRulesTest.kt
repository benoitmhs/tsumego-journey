package selection

import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.TrainingCollectionRules
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TrainingCollectionRulesTest : FunSpec({
    val userCollection = CollectionRef.User("collection")

    test("reflex only trains on user collections") {
        TrainingCollectionRules.isAllowed(TrainingMode.Flash, userCollection) shouldBe true
        TrainingCollectionRules.isAllowed(TrainingMode.Flash, CollectionRef.Library) shouldBe false
    }

    test("precision and depth accept the bundled database and user collections") {
        listOf(TrainingMode.Classical, TrainingMode.Difficult).forEach { mode ->
            TrainingCollectionRules.isAllowed(mode, userCollection) shouldBe true
            TrainingCollectionRules.isAllowed(mode, CollectionRef.Library) shouldBe true
        }
    }
})
