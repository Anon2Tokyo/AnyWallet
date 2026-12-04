package com.anon.anywallet.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.anon.anywallet.model.CardTextColor
import com.anon.anywallet.model.TextPosition

class CardTypeConverters {
    @TypeConverter
    fun fromTextPosition(value: TextPosition): String = value.name

    @TypeConverter
    fun toTextPosition(value: String): TextPosition =
        runCatching { TextPosition.valueOf(value) }.getOrDefault(TextPosition.BOTTOM_LEFT)

    @TypeConverter
    fun fromCardTextColor(value: CardTextColor): String = value.name

    @TypeConverter
    fun toCardTextColor(value: String): CardTextColor =
        runCatching { CardTextColor.valueOf(value) }.getOrDefault(CardTextColor.LIGHT)
}

@Database(entities = [WalletCardEntity::class], version = 1, exportSchema = false)
@TypeConverters(CardTypeConverters::class)
abstract class AnyWalletDatabase : RoomDatabase() {
    abstract fun walletCardDao(): WalletCardDao

    companion object {
        @Volatile
        private var INSTANCE: AnyWalletDatabase? = null

        fun getInstance(context: Context): AnyWalletDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnyWalletDatabase::class.java,
                    "anywallet.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
