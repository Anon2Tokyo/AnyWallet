package com.anon.anywallet.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.anon.anywallet.model.CardTextColor
import com.anon.anywallet.model.TextPosition

@Entity(tableName = "wallet_cards")
data class WalletCardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val subtitle: String = "",
    val backgroundImagePath: String? = null,
    val gradientPresetId: String = "indigo",
    val textPosition: TextPosition = TextPosition.BOTTOM_LEFT,
    val textColor: CardTextColor = CardTextColor.LIGHT,
    val enableTiltAndGloss: Boolean = true,
    val targetLabel: String = "Google Wallet",
    val targetPackageName: String? = "com.google.android.apps.walletnfcrel",
    val targetUri: String? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
