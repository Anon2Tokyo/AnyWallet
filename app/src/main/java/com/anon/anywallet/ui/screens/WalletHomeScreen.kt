package com.anon.anywallet.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.anon.anywallet.data.WalletCardEntity
import com.anon.anywallet.ui.components.WalletCardView
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun WalletHomeScreen(
    cards: List<WalletCardEntity>,
    snackbarHostState: SnackbarHostState,
    onAddCard: () -> Unit,
    onEditCard: (Long) -> Unit,
    onLaunchCard: (WalletCardEntity) -> Unit,
    onReorderCards: (List<WalletCardEntity>) -> Unit
) {
    var selectedCardId by remember { mutableStateOf<Long?>(null) }
    var workingCards by remember(cards) { mutableStateOf(cards) }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(cards) {
        workingCards = cards
        if (selectedCardId != null && cards.none { it.id == selectedCardId }) {
            selectedCardId = null
        }
    }

    val selectedCard = workingCards.firstOrNull { it.id == selectedCardId }
    val density = LocalDensity.current
    val peekStepPx = with(density) { 80.dp.toPx() }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AnyWallet",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    if (selectedCard != null) {
                        IconButton(onClick = { selectedCardId = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "收起卡片"
                            )
                        }
                    }
                    IconButton(onClick = onAddCard) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "添加卡片"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (workingCards.isEmpty()) {
            EmptyWalletState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                onAddCard = onAddCard
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Focused / Extracted Card Area
                AnimatedVisibility(
                    visible = selectedCard != null,
                    enter = expandVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    selectedCard?.let { activeCard ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            WalletCardView(
                                card = activeCard,
                                interactiveTilt = true,
                                modifier = Modifier.combinedClickable(
                                    onClick = {},
                                    onDoubleClick = { onLaunchCard(activeCard) }
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { onLaunchCard(activeCard) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(text = "去支付 · ${activeCard.targetLabel}")
                                }

                                FilledTonalButton(
                                    onClick = { onEditCard(activeCard.id) },
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                    Text("编辑")
                                }
                            }
                        }
                    }
                }

                // Stacked Wallet Deck
                val stackCards = if (selectedCard != null) {
                    workingCards.filter { it.id != selectedCard.id }
                } else {
                    workingCards
                }

                if (stackCards.isNotEmpty()) {
                    if (selectedCard != null) {
                        Text(
                            text = "其他卡片（点击切换）",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    } else {
                        Text(
                            text = "点击抽出卡片 · 长按上下拖拽排序",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    val deckHeight = ((stackCards.size - 1) * 80 + 230).dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(deckHeight)
                    ) {
                        stackCards.forEachIndexed { index, card ->
                            val isDragging = draggingIndex == index
                            val baseOffsetDp by animateDpAsState(
                                targetValue = (index * 80).dp,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "stackOffset_$index"
                            )

                            val dragModifier = if (selectedCard == null) {
                                Modifier.pointerInput(stackCards.size) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            draggingIndex = index
                                            dragOffsetY = 0f
                                        },
                                        onDragEnd = {
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                            onReorderCards(workingCards)
                                        },
                                        onDragCancel = {
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val currentIdx = draggingIndex ?: return@detectDragGesturesAfterLongPress
                                            dragOffsetY += dragAmount.y
                                            val targetIdx = (currentIdx + (dragOffsetY / peekStepPx).roundToInt())
                                                .coerceIn(0, workingCards.lastIndex)
                                            if (targetIdx != currentIdx) {
                                                val mutable = workingCards.toMutableList()
                                                val moved = mutable.removeAt(currentIdx)
                                                mutable.add(targetIdx, moved)
                                                workingCards = mutable
                                                dragOffsetY -= (targetIdx - currentIdx) * peekStepPx
                                                draggingIndex = targetIdx
                                            }
                                        }
                                    )
                                }
                            } else {
                                Modifier
                            }

                            WalletCardView(
                                card = card,
                                interactiveTilt = false,
                                modifier = Modifier
                                    .zIndex(if (isDragging) 100f else index.toFloat())
                                    .offset {
                                        val extraY = if (isDragging) dragOffsetY.roundToInt() else 0
                                        IntOffset(0, baseOffsetDp.roundToPx() + extraY)
                                    }
                                    .combinedClickable(
                                        onClick = { selectedCardId = card.id },
                                        onDoubleClick = { onLaunchCard(card) }
                                    )
                                    .then(dragModifier)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun EmptyWalletState(
    modifier: Modifier = Modifier,
    onAddCard: () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.CreditCard,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = "还没有自定义卡片",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "上传喜欢的卡面图片，一键拉起 Google Wallet 或其他支付应用",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onAddCard) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
            Text("创建第一张卡片")
        }
    }
}
