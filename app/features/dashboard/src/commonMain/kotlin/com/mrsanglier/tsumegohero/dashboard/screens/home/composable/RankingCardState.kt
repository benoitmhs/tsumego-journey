package com.mrsanglier.tsumegohero.dashboard.screens.home.composable

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.mrsanglier.tsumegohero.app.coreui.resources.home_ranking_title
import com.mrsanglier.tsumegohero.app.coreui.resources.home_ranking_unranked
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_trophy
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.extension.thCard
import com.mrsanglier.tsumegohero.coreui.extension.thClickable
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme

/** @property rank ranking rank ("5k"), null until estimated */
@Immutable
internal data class RankingCardState(
    val rank: String?,
    val onClick: () -> Unit,
) {
    @Composable
    fun Content(modifier: Modifier = Modifier) {
        CardTitle(
            title = THString.home_ranking_title.toTextSpec(),
            icon = THDrawable.ic_trophy.toIconSpec { THTheme.colors.content },
            modifier = modifier
                .fillMaxWidth()
                .thCard()
                .thClickable(onClick)
                .padding(THTheme.spacing.large),
        ) {
            if (rank != null) {
                THText(text = rank.toTextSpec(), style = THTheme.typography.title100, color = THTheme.colors.contentTint)
            } else {
                THText(
                    text = THString.home_ranking_unranked.toTextSpec(),
                    style = THTheme.typography.content100,
                    color = THTheme.colors.contentSecondary,
                )
            }
        }
    }
}
