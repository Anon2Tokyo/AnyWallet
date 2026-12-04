package com.anon.anywallet.model

enum class TextPosition(val displayName: String) {
    BOTTOM_LEFT("左下角"),
    TOP_LEFT("左上角"),
    BOTTOM_RIGHT("右下角"),
    TOP_RIGHT("右上角"),
    HIDDEN("隐藏文字")
}

enum class CardTextColor(val displayName: String) {
    LIGHT("浅色文字"),
    DARK("深色文字")
}

data class CardGradientPreset(
    val id: String,
    val name: String,
    val startColor: Long,
    val endColor: Long
)

object CardPresets {
    val gradients = listOf(
        CardGradientPreset("indigo", "午夜靛蓝", 0xFF1A237E, 0xFF3949AB),
        CardGradientPreset("obsidian", "曜石流金", 0xFF1C1C1E, 0xFF3A3A3C),
        CardGradientPreset("emerald", "翡翠森绿", 0xFF004D40, 0xFF00897B),
        CardGradientPreset("coral", "日落珊瑚", 0xFFBF360C, 0xFFFF7043),
        CardGradientPreset("sakura", "樱雾粉紫", 0xFF880E4F, 0xFFEC407A),
        CardGradientPreset("ocean", "深海极光", 0xFF01579B, 0xFF26C6DA)
    )

    fun findGradient(id: String): CardGradientPreset =
        gradients.firstOrNull { it.id == id } ?: gradients.first()
}

data class PresetLaunchTarget(
    val id: String,
    val label: String,
    val subtitle: String,
    val packageName: String,
    val deepLinkUri: String? = null
)

object PresetLaunchTargets {
    val all = listOf(
        PresetLaunchTarget(
            id = "google_wallet",
            label = "Google Wallet",
            subtitle = "拉起 Google 钱包刷卡",
            packageName = "com.google.android.apps.walletnfcrel"
        ),
        PresetLaunchTarget(
            id = "alipay_pay",
            label = "支付宝付款码",
            subtitle = "直达支付宝付款码页面",
            packageName = "com.eg.android.AlipayGphone",
            deepLinkUri = "alipayqr://platformapi/startapp?saId=20000056"
        ),
        PresetLaunchTarget(
            id = "alipay_scan",
            label = "支付宝扫一扫",
            subtitle = "直达支付宝扫码页面",
            packageName = "com.eg.android.AlipayGphone",
            deepLinkUri = "alipayqr://platformapi/startapp?saId=10000007"
        ),
        PresetLaunchTarget(
            id = "wechat",
            label = "微信",
            subtitle = "打开微信",
            packageName = "com.tencent.mm"
        )
    )
}
