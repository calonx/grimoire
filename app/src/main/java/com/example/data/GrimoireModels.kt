package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RechargeType(val label: String, val shortLabel: String) {
    SHORT_REST("Short Rest", "Short"),
    LONG_REST("Long Rest", "Long"),
    DAWN("At Dawn", "Dawn"),
    PASSIVE("At Will / Passive", "Passive");

    companion object {
        fun fromRaw(raw: String): RechargeType =
            entries.firstOrNull { it.name == raw } ?: LONG_REST
    }
}

@Keep
@IgnoreExtraProperties
data class CharacterSheet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val charClass: String = "",
    val level: Int = 1,
    val armorClass: Int = 10,
    val maxHp: Int = 10,
    val currentHp: Int = 10,
    val tempHp: Int = 0,
    val deathSaveSuccesses: Int = 0,
    val deathSaveFailures: Int = 0,
    val heroicInspiration: Boolean = false,
    val heroicInspirationCount: Int? = null,
    val exhaustionLevel: Int = 0,
    val concentrationSpell: String = "",
    val spellSlotsMax: List<Int> = List(9) { 0 },
    val spellSlotsUsed: List<Int> = List(9) { 0 },
    val pactSlotLevel: Int = 0,
    val pactSlotsMax: Int = 0,
    val pactSlotsUsed: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun inspirationCount(): Int =
        (heroicInspirationCount ?: if (heroicInspiration) 1 else 0)
            .coerceIn(0, MAX_HEROIC_INSPIRATION)

    fun safeExhaustionLevel(): Int = exhaustionLevel.coerceIn(0, MAX_EXHAUSTION)

    fun normalizedMaxSlots(): List<Int> = List(9) { idx ->
        (spellSlotsMax.getOrNull(idx) ?: 0).coerceIn(0, 10)
    }

    fun normalizedUsedSlots(): List<Int> {
        val max = normalizedMaxSlots()
        return List(9) { idx ->
            (spellSlotsUsed.getOrNull(idx) ?: 0).coerceIn(0, max[idx])
        }
    }

    fun totalRemainingStandardSlots(): Int {
        val max = normalizedMaxSlots()
        val used = normalizedUsedSlots()
        return max.indices.sumOf { (max[it] - used[it]).coerceAtLeast(0) }
    }

    fun totalMaxStandardSlots(): Int = normalizedMaxSlots().sum()

    fun remainingPactSlots(): Int = (pactSlotsMax - pactSlotsUsed).coerceAtLeast(0)

    companion object {
        const val MAX_HEROIC_INSPIRATION = 2
        const val MAX_EXHAUSTION = 6
    }
}

enum class StatusCategory(val label: String, val pluralLabel: String) {
    DEBUFF("Debuff", "Debuffs"),
    EFFECT("Effect", "Effects"),
    SUMMON("Summon", "Summons");

    companion object {
        fun fromRaw(raw: String): StatusCategory =
            entries.firstOrNull { it.name == raw } ?: EFFECT
    }
}

@Keep
@IgnoreExtraProperties
data class ActiveStatus(
    @DocumentId val id: String = "",
    val userId: String = "",
    val characterId: String = "",
    val category: String = StatusCategory.EFFECT.name,
    val name: String = "",
    val notes: String = "",
    val durationLabel: String = "",
    val roundsRemaining: Int = 0,
    val maxHp: Int = 0,
    val currentHp: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun statusCategory(): StatusCategory = StatusCategory.fromRaw(category)
    fun hasHpPool(): Boolean = maxHp > 0
    fun hasRoundTimer(): Boolean = roundsRemaining > 0
}

data class StatusPreset(
    val category: StatusCategory,
    val name: String,
    val notes: String,
    val durationLabel: String = "",
    val defaultRounds: Int = 0,
    val defaultMaxHp: Int = 0,
)

@Keep
@IgnoreExtraProperties
data class SpecialPower(
    @DocumentId val id: String = "",
    val userId: String = "",
    val characterId: String = "",
    val name: String = "",
    val description: String = "",
    val maxUses: Int = 1,
    val currentUses: Int = 1,
    val rechargeType: String = RechargeType.LONG_REST.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun recharge(): RechargeType = RechargeType.fromRaw(rechargeType)
    fun isPassive(): Boolean = maxUses == 0 || recharge() == RechargeType.PASSIVE
}

data class StarterPowerTemplate(
    val name: String,
    val description: String,
    val maxUses: Int,
    val rechargeType: RechargeType,
)

data class StarterClassPreset(
    val id: String,
    val defaultName: String,
    val charClass: String,
    val subtitle: String,
    val level: Int,
    val armorClass: Int,
    val maxHp: Int,
    val spellSlotsMax: List<Int>,
    val pactSlotLevel: Int = 0,
    val pactSlotsMax: Int = 0,
    val starterPowers: List<StarterPowerTemplate>,
)

object GrimoirePresets {
    val romanNumerals = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX")

    val starterClasses: List<StarterClassPreset> = listOf(
        StarterClassPreset(
            id = "paladin",
            defaultName = "Ser Aldric",
            charClass = "Paladin",
            subtitle = "Oathbound knight with divine smites & healing pool",
            level = 5,
            armorClass = 18,
            maxHp = 44,
            spellSlotsMax = listOf(4, 2, 0, 0, 0, 0, 0, 0, 0),
            starterPowers = listOf(
                StarterPowerTemplate(
                    name = "Lay on Hands",
                    description = "Touch a creature to restore HP from your sacred healing pool (5 x Paladin level).",
                    maxUses = 25,
                    rechargeType = RechargeType.LONG_REST,
                ),
                StarterPowerTemplate(
                    name = "Channel Divinity",
                    description = "Channel oath-bound sacred energy for Sacred Weapon, Vow of Enmity, or Abjure Foes.",
                    maxUses = 2,
                    rechargeType = RechargeType.SHORT_REST,
                ),
                StarterPowerTemplate(
                    name = "Divine Sense",
                    description = "Sense celestials, fiends, and undead within 60 feet until the end of your next turn.",
                    maxUses = 4,
                    rechargeType = RechargeType.LONG_REST,
                ),
            ),
        ),
        StarterClassPreset(
            id = "wizard",
            defaultName = "Lyra Vance",
            charClass = "Wizard",
            subtitle = "Arcane scholar wielding tiered spellcraft",
            level = 5,
            armorClass = 13,
            maxHp = 32,
            spellSlotsMax = listOf(4, 3, 2, 0, 0, 0, 0, 0, 0),
            starterPowers = listOf(
                StarterPowerTemplate(
                    name = "Arcane Recovery",
                    description = "Once per day during a short rest, recover expended spell slots totaling up to half your level.",
                    maxUses = 1,
                    rechargeType = RechargeType.LONG_REST,
                ),
                StarterPowerTemplate(
                    name = "Portent Dice",
                    description = "Replace any attack roll, saving throw, or ability check with a foretold d20 roll.",
                    maxUses = 2,
                    rechargeType = RechargeType.LONG_REST,
                ),
            ),
        ),
        StarterClassPreset(
            id = "cleric",
            defaultName = "Brother Cedric",
            charClass = "Cleric",
            subtitle = "Devoted warden of radiant wards & restoration",
            level = 5,
            armorClass = 18,
            maxHp = 38,
            spellSlotsMax = listOf(4, 3, 2, 0, 0, 0, 0, 0, 0),
            starterPowers = listOf(
                StarterPowerTemplate(
                    name = "Channel Divinity",
                    description = "Invoke divine power to Turn Undead, Spark of Life, or Radiance of the Dawn.",
                    maxUses = 2,
                    rechargeType = RechargeType.SHORT_REST,
                ),
                StarterPowerTemplate(
                    name = "Warding Flare",
                    description = "Use your reaction to impose disadvantage on an attacker within 30 feet.",
                    maxUses = 4,
                    rechargeType = RechargeType.LONG_REST,
                ),
            ),
        ),
        StarterClassPreset(
            id = "warlock",
            defaultName = "Mordecai Ash",
            charClass = "Warlock",
            subtitle = "Pact-bound caster whose slots renew on short rest",
            level = 5,
            armorClass = 14,
            maxHp = 38,
            spellSlotsMax = List(9) { 0 },
            pactSlotLevel = 3,
            pactSlotsMax = 2,
            starterPowers = listOf(
                StarterPowerTemplate(
                    name = "Magical Cunning",
                    description = "Perform a 1-minute rite to regain half your expended Pact Magic slots once per long rest.",
                    maxUses = 1,
                    rechargeType = RechargeType.LONG_REST,
                ),
                StarterPowerTemplate(
                    name = "Dark One's Own Luck",
                    description = "Add 1d10 to an ability check or saving throw after seeing the roll.",
                    maxUses = 3,
                    rechargeType = RechargeType.LONG_REST,
                ),
            ),
        ),
        StarterClassPreset(
            id = "fighter",
            defaultName = "Rowan Ironhand",
            charClass = "Fighter",
            subtitle = "Relentless tactician fueled by short-rest surges",
            level = 5,
            armorClass = 19,
            maxHp = 49,
            spellSlotsMax = List(9) { 0 },
            starterPowers = listOf(
                StarterPowerTemplate(
                    name = "Action Surge",
                    description = "Take one additional action on your turn in combat.",
                    maxUses = 1,
                    rechargeType = RechargeType.SHORT_REST,
                ),
                StarterPowerTemplate(
                    name = "Second Wind",
                    description = "Bonus action to regain 1d10 + Fighter level hit points.",
                    maxUses = 3,
                    rechargeType = RechargeType.SHORT_REST,
                ),
                StarterPowerTemplate(
                    name = "Superiority Dice",
                    description = "Fuel Battle Master maneuvers such as Trip Attack, Riposte, or Precision Attack.",
                    maxUses = 4,
                    rechargeType = RechargeType.SHORT_REST,
                ),
            ),
        ),
        StarterClassPreset(
            id = "bard",
            defaultName = "Isolde Lark",
            charClass = "Bard",
            subtitle = "Silver-tongued chronicler of inspiration & illusion",
            level = 5,
            armorClass = 15,
            maxHp = 38,
            spellSlotsMax = listOf(4, 3, 2, 0, 0, 0, 0, 0, 0),
            starterPowers = listOf(
                StarterPowerTemplate(
                    name = "Bardic Inspiration",
                    description = "Grant an ally within 60 feet a d8 inspiration die to bolster an attack, check, or save.",
                    maxUses = 4,
                    rechargeType = RechargeType.SHORT_REST,
                ),
            ),
        ),
    )

    val quickPowerSuggestions: List<StarterPowerTemplate> = listOf(
        StarterPowerTemplate("Action Surge", "Take one extra action on your turn.", 1, RechargeType.SHORT_REST),
        StarterPowerTemplate("Second Wind", "Bonus action to recover 1d10 + level HP.", 2, RechargeType.SHORT_REST),
        StarterPowerTemplate("Channel Divinity", "Invoke sacred class power.", 2, RechargeType.SHORT_REST),
        StarterPowerTemplate("Lay on Hands", "Healing pool equal to 5 x Paladin level.", 25, RechargeType.LONG_REST),
        StarterPowerTemplate("Bardic Inspiration", "Grant an ally an Inspiration die.", 4, RechargeType.SHORT_REST),
        StarterPowerTemplate("Rage", "Bonus action for bonus melee damage & resistance.", 3, RechargeType.LONG_REST),
        StarterPowerTemplate("Wild Shape", "Transform into a beast you have seen.", 2, RechargeType.SHORT_REST),
        StarterPowerTemplate("Sorcery Points", "Fuel Metamagic or create spell slots.", 5, RechargeType.LONG_REST),
        StarterPowerTemplate("Focus / Ki Points", "Spend on Flurry of Blows, Step of the Wind, or Stunning Strike.", 5, RechargeType.SHORT_REST),
        StarterPowerTemplate("Lucky", "Reroll an attack roll, ability check, or saving throw.", 3, RechargeType.LONG_REST),
    )

    val exhaustionPenalties: List<String> = listOf(
        "Disadvantage on ability checks",
        "Speed halved",
        "Disadvantage on attack rolls & saves",
        "Hit point maximum halved",
        "Speed reduced to 0",
        "Death",
    )

    val premadeStatuses: List<StatusPreset> = listOf(
        // --- Debuffs & Conditions ---
        StatusPreset(StatusCategory.DEBUFF, "Blinded", "Auto-fail sight checks; your attacks have disadvantage; attacks against you have advantage.", "Until cured"),
        StatusPreset(StatusCategory.DEBUFF, "Charmed", "Cannot attack or target the charmer with harmful effects; charmer has advantage on social checks.", "Until ended"),
        StatusPreset(StatusCategory.DEBUFF, "Deafened", "Cannot hear and automatically fail ability checks requiring hearing.", "Until cured"),
        StatusPreset(StatusCategory.DEBUFF, "Frightened", "Disadvantage on checks & attacks while source is in sight; cannot move closer to source.", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.DEBUFF, "Grappled", "Speed becomes 0 and cannot benefit from bonuses to speed.", "Until escaped"),
        StatusPreset(StatusCategory.DEBUFF, "Incapacitated", "Cannot take actions, bonus actions, or reactions.", "1 round", defaultRounds = 1),
        StatusPreset(StatusCategory.DEBUFF, "Paralyzed", "Incapacitated; auto-fail STR/DEX saves; attacks have advantage; melee hits within 5 ft are criticals.", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.DEBUFF, "Petrified", "Transformed to solid substance; incapacitated; resistant to all damage; immune to poison/disease.", "Until cured"),
        StatusPreset(StatusCategory.DEBUFF, "Poisoned", "Disadvantage on attack rolls and ability checks.", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.DEBUFF, "Prone", "Disadvantage on attacks; melee attacks within 5 ft have advantage, ranged attacks have disadvantage.", "Until standing"),
        StatusPreset(StatusCategory.DEBUFF, "Restrained", "Speed 0; disadvantage on attacks & DEX saves; attacks against you have advantage.", "Until freed"),
        StatusPreset(StatusCategory.DEBUFF, "Stunned", "Incapacitated; auto-fail STR/DEX saves; attacks against you have advantage.", "1 round", defaultRounds = 1),
        StatusPreset(StatusCategory.DEBUFF, "Bane", "Subtract 1d4 from all attack rolls and saving throws.", "Concentration", defaultRounds = 10),
        StatusPreset(StatusCategory.DEBUFF, "Hexed", "Disadvantage on chosen ability checks; take +1d6 necrotic damage on hits from caster.", "1 hour"),
        // --- Effects & Buffs ---
        StatusPreset(StatusCategory.EFFECT, "Bless", "Add 1d4 to all attack rolls and saving throws.", "Concentration", defaultRounds = 10),
        StatusPreset(StatusCategory.EFFECT, "Haste", "+2 AC, doubled speed, advantage on DEX saves, and one extra limited action each turn.", "Concentration", defaultRounds = 10),
        StatusPreset(StatusCategory.EFFECT, "Shield of Faith", "+2 bonus to Armor Class while active.", "Concentration", defaultRounds = 100),
        StatusPreset(StatusCategory.EFFECT, "Rage", "Advantage on STR checks/saves, bonus melee damage, resistance to bludgeoning/piercing/slashing.", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.EFFECT, "Guidance", "Add 1d4 to one ability check before the spell ends.", "Concentration", defaultRounds = 10),
        StatusPreset(StatusCategory.EFFECT, "Invisible", "Unseen without special senses; your attacks have advantage; attacks against you have disadvantage.", "1 hour"),
        StatusPreset(StatusCategory.EFFECT, "Mirror Image", "3 illusory duplicates deflect incoming attacks (d20 roll 6+/8+/11+).", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.EFFECT, "Spirit Guardians", "15-ft aura halves enemy speed and deals 3d8 radiant/necrotic damage (WIS save half).", "Concentration", defaultRounds = 100),
        StatusPreset(StatusCategory.EFFECT, "Fly", "Gain a 60-foot flying speed.", "Concentration", defaultRounds = 100),
        StatusPreset(StatusCategory.EFFECT, "Heroism", "Immune to being Frightened and gain Temp HP equal to spellcasting mod each turn.", "Concentration", defaultRounds = 10),
        StatusPreset(StatusCategory.EFFECT, "Sanctuary", "Attackers must pass a WIS save to target you with an attack or harmful spell.", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.EFFECT, "Bardic Inspiration", "Add your Bardic Inspiration die to one attack roll, ability check, or saving throw.", "10 minutes"),
        // --- Summons & Companions ---
        StatusPreset(StatusCategory.SUMMON, "Find Familiar", "AC 11 • Telepathy within 100 ft; can deliver touch spells and take Help action.", "Until dismissed", defaultMaxHp = 1),
        StatusPreset(StatusCategory.SUMMON, "Battle Familiar", "AC 11 + spell lvl (+2 Brute) • Flyer/Stalker 20 HP or Brute 30 HP (+5 per lvl above 2nd). No Concentration.", "1 hour", defaultMaxHp = 20),
        StatusPreset(StatusCategory.SUMMON, "Spiritual Weapon", "Floating spectral weapon; bonus action to move 20 ft and deal 1d8 + mod force damage.", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.SUMMON, "Flaming Sphere", "5-ft sphere of fire; bonus action to ram (2d6 fire, DEX save half).", "Concentration", defaultRounds = 10),
        StatusPreset(StatusCategory.SUMMON, "Summon Beast", "AC 11 + spell level • Loyal primal spirit fighting on your turn.", "Concentration (1 hr)", defaultMaxHp = 20),
        StatusPreset(StatusCategory.SUMMON, "Summon Fey", "AC 12 + spell level • Fey Step 30 ft + shortsword force strikes.", "Concentration (1 hr)", defaultMaxHp = 30),
        StatusPreset(StatusCategory.SUMMON, "Summon Undead", "AC 11 + spell level • Ghostly, Putrid, or Skeletal spirit.", "Concentration (1 hr)", defaultMaxHp = 30),
        StatusPreset(StatusCategory.SUMMON, "Find Steed", "AC 11 • Intelligent bonded mount sharing spells targeting only you.", "Until dismissed", defaultMaxHp = 19),
        StatusPreset(StatusCategory.SUMMON, "Skeleton Minion", "AC 13 • Shortsword / Shortbow (+4 to hit, 1d6+2 damage).", "24 hours", defaultMaxHp = 13),
        StatusPreset(StatusCategory.SUMMON, "Mage Hand", "Spectral hand within 30 ft; manipulates objects up to 10 lbs.", "1 minute", defaultRounds = 10),
        StatusPreset(StatusCategory.SUMMON, "Unseen Servant", "Invisible mindless force performing simple tasks within 60 ft.", "1 hour", defaultMaxHp = 1),
    )
}
