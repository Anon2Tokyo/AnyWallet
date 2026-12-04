package com.anon.anywallet.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletCardDao {
    @Query("SELECT * FROM wallet_cards ORDER BY sortOrder ASC, id ASC")
    fun observeCards(): Flow<List<WalletCardEntity>>

    @Query("SELECT * FROM wallet_cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: Long): WalletCardEntity?

    @Query("SELECT COUNT(*) FROM wallet_cards")
    suspend fun getCardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: WalletCardEntity): Long

    @Update
    suspend fun updateCard(card: WalletCardEntity)

    @Update
    suspend fun updateCards(cards: List<WalletCardEntity>)

    @Query("DELETE FROM wallet_cards WHERE id = :id")
    suspend fun deleteCardById(id: Long)
}
