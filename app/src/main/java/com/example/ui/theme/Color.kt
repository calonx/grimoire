package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Illuminated Parchment (Light Medieval Palette) ---
val ParchmentBackground = Color(0xFFF6EFE0)
val ParchmentSurface = Color(0xFFFDF8EC)
val ParchmentSurfaceVariant = Color(0xFFECE1CA)
val ParchmentSurfaceHigh = Color(0xFFE5D7BC)
val IronGallInk = Color(0xFF231A13)
val FadedInk = Color(0xFF5D4C3C)
val CrimsonSeal = Color(0xFF8C1D24)
val CrimsonSealLight = Color(0xFFF7DADC)
val CrimsonOnContainer = Color(0xFF3E070B)
val ArcaneSapphire = Color(0xFF1E4E6E)
val ArcaneSapphireContainer = Color(0xFFD5E6F2)
val ArcaneOnContainer = Color(0xFF0A2438)
val AntiqueGold = Color(0xFFA6761B)
val AntiqueGoldContainer = Color(0xFFF9E9C2)
val AntiqueGoldOnContainer = Color(0xFF3A2703)
val BronzeOutline = Color(0xFFC5B18C)
val BronzeOutlineSubtle = Color(0xFFDDD0B6)

// --- Candlelit Keep (Dark Medieval Palette) ---
val ObsidianBackground = Color(0xFF15110E)
val HearthstoneSurface = Color(0xFF201A15)
val HearthstoneSurfaceVariant = Color(0xFF2B231C)
val HearthstoneSurfaceHigh = Color(0xFF352B22)
val VellumText = Color(0xFFF2E8D5)
val MutedVellumText = Color(0xFFC2B39C)
val EmberCrimson = Color(0xFFE06363)
val EmberCrimsonContainer = Color(0xFF56181C)
val EmberOnContainer = Color(0xFFFFDAD9)
val StarlightAzure = Color(0xFF7BB8E2)
val StarlightContainer = Color(0xFF153750)
val StarlightOnContainer = Color(0xFFD3ECFF)
val GildedGold = Color(0xFFE5B84B)
val GildedGoldContainer = Color(0xFF473308)
val GildedGoldOnContainer = Color(0xFFFFEAB8)
val DarkBronzeOutline = Color(0xFF5A4A3A)
val DarkBronzeSubtle = Color(0xFF3A2F25)

@Immutable
data class GrimoireExtendedColors(
    val hpHealthy: Color,
    val hpBloodied: Color,
    val hpCritical: Color,
    val tempHpShield: Color,
    val tempHpContainer: Color,
    val inspirationGold: Color,
    val inspirationGlow: Color,
    val inspirationContainer: Color,
    val arcaneRuneActive: Color,
    val arcaneRuneGlow: Color,
    val arcaneRuneSpent: Color,
    val pactAmethyst: Color,
    val pactAmethystContainer: Color,
    val shortRestBadge: Color,
    val shortRestContainer: Color,
    val longRestBadge: Color,
    val longRestContainer: Color,
    val goldBorder: Color,
    val cardBorder: Color,
    val bannerScrimTop: Color,
    val bannerScrimBottom: Color,
    val bannerTextPrimary: Color,
    val bannerTextGold: Color,
    val bannerTextMuted: Color,
    val bannerBadgeBg: Color,
    val bannerButtonGold: Color,
    val bannerButtonScrim: Color,
    val onGoldAccent: Color,
    val onArcaneAccent: Color,
    val debuffColor: Color,
    val debuffContainer: Color,
    val effectColor: Color,
    val effectContainer: Color,
    val summonColor: Color,
    val summonContainer: Color,
    val exhaustionColor: Color,
    val exhaustionContainer: Color,
)

val LightGrimoireExtendedColors = GrimoireExtendedColors(
    hpHealthy = Color(0xFF2B6A44),
    hpBloodied = Color(0xFFB36818),
    hpCritical = Color(0xFF9E1F24),
    tempHpShield = Color(0xFF255B7E),
    tempHpContainer = Color(0xFFD6E8F5),
    inspirationGold = Color(0xFFB07B16),
    inspirationGlow = Color(0xFFE8B94B),
    inspirationContainer = Color(0xFFFCF0CF),
    arcaneRuneActive = Color(0xFF1B527A),
    arcaneRuneGlow = Color(0xFF4E97CC),
    arcaneRuneSpent = Color(0xFFD5C7AE),
    pactAmethyst = Color(0xFF6B2F70),
    pactAmethystContainer = Color(0xFFEFDDF2),
    shortRestBadge = Color(0xFF1F6357),
    shortRestContainer = Color(0xFFD4ECE6),
    longRestBadge = Color(0xFF7C3E18),
    longRestContainer = Color(0xFFF5E1D1),
    goldBorder = Color(0xFFC29743),
    cardBorder = Color(0xFFCBB894),
    bannerScrimTop = Color(0xCC1B1410),
    bannerScrimBottom = Color(0xEE1B1410),
    bannerTextPrimary = Color(0xFFF6EFE0),
    bannerTextGold = Color(0xFFE5C882),
    bannerTextMuted = Color(0xFFD5C5A3),
    bannerBadgeBg = Color(0xFF281F17),
    bannerButtonGold = Color(0xFFB07B16),
    bannerButtonScrim = Color(0x331B1410),
    onGoldAccent = Color(0xFFFFFBF0),
    onArcaneAccent = Color(0xFFF5FAFF),
    debuffColor = Color(0xFF9A232B),
    debuffContainer = Color(0xFFF7DADF),
    effectColor = Color(0xFF246642),
    effectContainer = Color(0xFFD6EFE0),
    summonColor = Color(0xFF68327A),
    summonContainer = Color(0xFFEDE0F5),
    exhaustionColor = Color(0xFF8C4516),
    exhaustionContainer = Color(0xFFF7E4D2),
)

val DarkGrimoireExtendedColors = GrimoireExtendedColors(
    hpHealthy = Color(0xFF56B076),
    hpBloodied = Color(0xFFE69D45),
    hpCritical = Color(0xFFE85D5D),
    tempHpShield = Color(0xFF72B4E0),
    tempHpContainer = Color(0xFF193549),
    inspirationGold = Color(0xFFEAC054),
    inspirationGlow = Color(0xFFFFD97D),
    inspirationContainer = Color(0xFF3E2D0C),
    arcaneRuneActive = Color(0xFF6BB5E8),
    arcaneRuneGlow = Color(0xFFA7DAFF),
    arcaneRuneSpent = Color(0xFF3C3228),
    pactAmethyst = Color(0xFFC98AD0),
    pactAmethystContainer = Color(0xFF3B1E40),
    shortRestBadge = Color(0xFF64C2AF),
    shortRestContainer = Color(0xFF153A33),
    longRestBadge = Color(0xFFE49B68),
    longRestContainer = Color(0xFF432512),
    goldBorder = Color(0xFF8C6C30),
    cardBorder = Color(0xFF4A3C2E),
    bannerScrimTop = Color(0xB815110E),
    bannerScrimBottom = Color(0xF015110E),
    bannerTextPrimary = Color(0xFFF6EFE0),
    bannerTextGold = Color(0xFFE5C882),
    bannerTextMuted = Color(0xFFD5C5A3),
    bannerBadgeBg = Color(0xFF281F17),
    bannerButtonGold = Color(0xFFB07B16),
    bannerButtonScrim = Color(0x331B1410),
    onGoldAccent = Color(0xFFFFFBF0),
    onArcaneAccent = Color(0xFFF5FAFF),
    debuffColor = Color(0xFFEB7379),
    debuffContainer = Color(0xFF4B191E),
    effectColor = Color(0xFF68C28B),
    effectContainer = Color(0xFF163A26),
    summonColor = Color(0xFFC990DE),
    summonContainer = Color(0xFF391D44),
    exhaustionColor = Color(0xFFE89B62),
    exhaustionContainer = Color(0xFF422410),
)

val LocalGrimoireColors = staticCompositionLocalOf { LightGrimoireExtendedColors }
