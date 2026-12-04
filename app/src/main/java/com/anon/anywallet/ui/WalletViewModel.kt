package com.anon.anywallet.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anon.anywallet.data.AnyWalletDatabase
import com.anon.anywallet.data.CardRepository
import com.anon.anywallet.data.WalletCardEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalletViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CardRepository

    val cards: StateFlow<List<WalletCardEntity>>

    init {
        val dao = AnyWalletDatabase.getInstance(application).walletCardDao()
        repository = CardRepository(dao)
        cards = repository.observeCards().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        viewModelScope.launch {
            repository.seedDefaultCardsIfEmpty()
        }
    }

    fun saveCard(card: WalletCardEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCard(card)
            onSaved()
        }
    }

    fun deleteCard(id: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCard(id)
            onDeleted()
        }
    }

    fun reorderCards(reordered: List<WalletCardEntity>) {
        viewModelScope.launch {
            repository.updateOrder(reordered)
        }
    }
}
