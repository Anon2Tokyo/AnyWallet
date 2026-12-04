package com.anon.anywallet.data

import com.anon.anywallet.model.CardTextColor
import com.anon.anywallet.model.TextPosition
import kotlinx.coroutines.flow.Flow

class CardRepository(private val dao: WalletCardDao) {
    fun observeCards(): Flow<List<WalletCardEntity>> = dao.observeCards()

    suspend fun getCardById(id: Long): WalletCardEntity? = dao.getCardById(id)

    suspend fun saveCard(card: WalletCardEntity): Long {
        return if (card.id == 0L) {
            val nextOrder = dao.getCardCount()
            dao.insertCard(card.copy(sortOrder = nextOrder))
        } else {
            dao.updateCard(card)
            card.id
        }
    }

    suspend fun updateOrder(reordered: List<WalletCardEntity>) {
        val updated = reordered.mapIndexed { index, card ->
            card.copy(sortOrder = index)
        }
        dao.updateCards(updated)
    }

    suspend fun deleteCard(id: Long) {
        dao.deleteCardById(id)
    }

    suspend fun seedDefaultCardsIfEmpty() {
        if (dao.getCardCount() > 0) return
        val defaults = listOf(
            WalletCardEntity(
                title = "Google Wallet 主力卡",
                subtitle = "•••• 8888  •  点击去支付",
                gradientPresetId = "indigo",
                textPosition = TextPosition.BOTTOM_LEFT,
                textColor = CardTextColor.LIGHT,
                enableTiltAndGloss = true,
                targetLabel = "Google Wallet",
                targetPackageName = "com.google.android.apps.walletnfcrel",
                sortOrder = 0
            ),
            WalletCardEntity(
                title = "支付宝付款码",
                subtitle = "Alipay Quick Pay",
                gradientPresetId = "ocean",
                textPosition = TextPosition.BOTTOM_LEFT,
                textColor = CardTextColor.LIGHT,
                enableTiltAndGloss = true,
                targetLabel = "支付宝付款码",
                targetPackageName = "com.eg.android.AlipayGphone",
                targetUri = "alipayqr://platformapi/startapp?saId=20000056",
                sortOrder = 1
            ),
            WalletCardEntity(
                title = "曜石黑金卡",
                subtitle = "点击右上角编辑自定义卡面",
                gradientPresetId = "obsidian",
                textPosition = TextPosition.BOTTOM_LEFT,
                textColor = CardTextColor.LIGHT,
                enableTiltAndGloss = true,
                targetLabel = "微信",
                targetPackageName = "com.tencent.mm",
                sortOrder = 2
            )
        )
        defaults.forEach { dao.insertCard(it) }
    }
}
