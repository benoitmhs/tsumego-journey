package generation

import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionGenerationRules
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CollectionGenerationRulesTest : FunSpec({

    test("without mode, the ranking rank is proposed") {
        CollectionGenerationRules.suggestedRank(Rank.`5K`, mode = null) shouldBe Rank.`5K`
        CollectionGenerationRules.suggestedRank(Rank.`5K`, TrainingMode.Classical) shouldBe Rank.`5K`
    }

    test("without ranking rank, 10k is proposed") {
        CollectionGenerationRules.suggestedRank(rank = null, mode = null) shouldBe Rank.`10K`
    }

    test("reflex problems are 2 kyu easier, depth ones 2 kyu harder") {
        CollectionGenerationRules.suggestedRank(Rank.`5K`, TrainingMode.Flash) shouldBe Rank.`7K`
        CollectionGenerationRules.suggestedRank(Rank.`5K`, TrainingMode.Difficult) shouldBe Rank.`3K`
    }

    test("the proposed rank stays within the ranks") {
        CollectionGenerationRules.suggestedRank(Rank.entries.first(), TrainingMode.Flash) shouldBe Rank.entries.first()
        CollectionGenerationRules.suggestedRank(Rank.entries.last(), TrainingMode.Difficult) shouldBe Rank.entries.last()
    }
})
