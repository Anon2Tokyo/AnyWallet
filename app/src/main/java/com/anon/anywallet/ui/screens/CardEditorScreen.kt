package com.anon.anywallet.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anon.anywallet.data.WalletCardEntity
import com.anon.anywallet.model.CardPresets
import com.anon.anywallet.model.CardTextColor
import com.anon.anywallet.model.TextPosition
import com.anon.anywallet.ui.components.WalletCardView
import com.anon.anywallet.util.ImageStorage

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CardEditorScreen(
    existingCard: WalletCardEntity?,
    onBack: () -> Unit,
    onSave: (WalletCardEntity) -> Unit,
    onDelete: (Long) -> Unit
) {
    val context = LocalContext.current
    val isEditing = existingCard != null

    var title by remember { mutableStateOf(existingCard?.title ?: "我的自定义卡") }
    var subtitle by remember { mutableStateOf(existingCard?.subtitle ?: "点击去支付") }
    var backgroundImagePath by remember { mutableStateOf(existingCard?.backgroundImagePath) }
    var gradientPresetId by remember { mutableStateOf(existingCard?.gradientPresetId ?: "indigo") }
    var textPosition by remember { mutableStateOf(existingCard?.textPosition ?: TextPosition.BOTTOM_LEFT) }
    var textColor by remember { mutableStateOf(existingCard?.textColor ?: CardTextColor.LIGHT) }
    var enableTiltAndGloss by remember { mutableStateOf(existingCard?.enableTiltAndGloss ?: true) }
    var targetLabel by remember { mutableStateOf(existingCard?.targetLabel ?: "Google Wallet") }
    var targetPackageName by remember { mutableStateOf<String?>(existingCard?.targetPackageName ?: "com.google.android.apps.walletnfcrel") }
    var targetUri by remember { mutableStateOf<String?>(existingCard?.targetUri) }

    var showAppPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(existingCard?.id) {
        existingCard?.let {
            title = it.title
            subtitle = it.subtitle
            backgroundImagePath = it.backgroundImagePath
            gradientPresetId = it.gradientPresetId
            textPosition = it.textPosition
            textColor = it.textColor
            enableTiltAndGloss = it.enableTiltAndGloss
            targetLabel = it.targetLabel
            targetPackageName = it.targetPackageName
            targetUri = it.targetUri
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = ImageStorage.copyUriToInternalStorage(context, uri)
            if (savedPath != null) {
                backgroundImagePath = savedPath
            }
        }
    }

    val previewCard = WalletCardEntity(
        id = existingCard?.id ?: 0L,
        title = title.ifBlank { "未命名卡片" },
        subtitle = subtitle,
        backgroundImagePath = backgroundImagePath,
        gradientPresetId = gradientPresetId,
        textPosition = textPosition,
        textColor = textColor,
        enableTiltAndGloss = enableTiltAndGloss,
        targetLabel = targetLabel,
        targetPackageName = targetPackageName,
        targetUri = targetUri,
        sortOrder = existingCard?.sortOrder ?: 0
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "编辑卡面" else "新建卡片") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (isEditing && existingCard != null) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "删除卡片",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Card Preview
            WalletCardView(
                card = previewCard,
                interactiveTilt = true
            )

            // Background Image & Gradient Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                    Text("从相册选卡面图")
                }

                if (!backgroundImagePath.isNullOrBlank()) {
                    TextButton(onClick = { backgroundImagePath = null }) {
                        Text("清除图片")
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "渐变背景预设（无图片时生效）",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CardPresets.gradients.forEach { preset ->
                        val selected = gradientPresetId == preset.id && backgroundImagePath.isNullOrBlank()
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(preset.startColor), Color(preset.endColor))
                                    )
                                )
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    gradientPresetId = preset.id
                                    backgroundImagePath = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Title & Subtitle
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("卡片名称") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("副标题 / 尾号备注（纯展示）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Text Position
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("文字位置", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = textPosition == pos,
                            onClick = { textPosition = pos },
                            label = { Text(pos.displayName) }
                        )
                    }
                }
            }

            // Text Color
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("文字颜色", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardTextColor.entries.forEach { colorOption ->
                        FilterChip(
                            selected = textColor == colorOption,
                            onClick = { textColor = colorOption },
                            label = { Text(colorOption.displayName) }
                        )
                    }
                }
            }

            // 3D Tilt & Gloss Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("3D 倾斜与高光质感", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "拖动卡片时产生轻微 3D 透视与反光",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enableTiltAndGloss,
                    onCheckedChange = { enableTiltAndGloss = it }
                )
            }

            // Target App Picker Card
            ElevatedCard(
                onClick = { showAppPicker = true },
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "支付跳转目标",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = targetLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        if (!targetPackageName.isNullOrBlank()) {
                            Text(
                                text = targetPackageName ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "选择跳转应用",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Save Button
            Button(
                onClick = { onSave(previewCard) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(if (isEditing) "保存修改" else "添加到卡包")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAppPicker) {
        AppPickerSheet(
            onDismiss = { showAppPicker = false },
            onSelectTarget = { label, pkg, uri ->
                targetLabel = label
                targetPackageName = pkg
                targetUri = uri
            }
        )
    }

    if (showDeleteConfirm && existingCard != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除卡片") },
            text = { Text("确定要删除「${existingCard.title}」吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingCard.id)
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
}
