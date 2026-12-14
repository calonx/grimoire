package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveStatus
import com.example.data.CharacterSheet
import com.example.data.GrimoireRepository
import com.example.data.RechargeType
import com.example.data.SpecialPower
import com.example.data.StarterClassPreset
import com.example.data.StatusCategory
import com.example.data.StatusPreset
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class PowerFilter(val label: String) {
    ALL("All"),
    READY("Ready"),
    SHORT_REST("Short Rest"),
    LONG_REST("Long Rest"),
}

enum class StatusFilter(val label: String) {
    ALL("All"),
    DEBUFF("Debuffs"),
    EFFECT("Effects"),
    SUMMON("Summons"),
}

@OptIn(ExperimentalCoroutinesApi::class)
class GrimoireViewModel(
    private val repository: GrimoireRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val _sessionToken = MutableStateFlow(1)
    private val _selectedCharacterId = MutableStateFlow<String?>(null)
    private val _powerFilter = MutableStateFlow(PowerFilter.ALL)
    val powerFilter: StateFlow<PowerFilter> = _powerFilter.asStateFlow()

    private val _statusFilter = MutableStateFlow(StatusFilter.ALL)
    val statusFilter: StateFlow<StatusFilter> = _statusFilter.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val charactersState: StateFlow<UiState<List<CharacterSheet>>> =
        _sessionToken
            .flatMapLatest { token ->
                if (token <= 0) {
                    flowOf<UiState<List<CharacterSheet>>>(UiState.Loading)
                } else {
                    repository.observeCharacters(currentUserId)
                        .map<List<CharacterSheet>, UiState<List<CharacterSheet>>> { UiState.Success(it) }
                        .onStart { emit(UiState.Loading) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing characters", rootError)
                            emit(UiState.Error(rootError.message ?: "Failed to load characters"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val activeCharacter: StateFlow<CharacterSheet?> =
        combine(charactersState, _selectedCharacterId) { state, selectedId ->
            val list = (state as? UiState.Success)?.data ?: return@combine null
            list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null,
        )

    val powersState: StateFlow<UiState<List<SpecialPower>>> =
        combine(_sessionToken, activeCharacter.map { it?.id }) { token, charId -> token to charId }
            .flatMapLatest { (token, charId) ->
                if (token <= 0 || charId.isNullOrBlank()) {
                    flowOf<UiState<List<SpecialPower>>>(UiState.Success(emptyList()))
                } else {
                    repository.observePowers(currentUserId, charId)
                        .map<List<SpecialPower>, UiState<List<SpecialPower>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing powers", rootError)
                            emit(UiState.Error(rootError.message ?: "Failed to load special powers"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val statusesState: StateFlow<UiState<List<ActiveStatus>>> =
        combine(_sessionToken, activeCharacter.map { it?.id }) { token, charId -> token to charId }
            .flatMapLatest { (token, charId) ->
                if (token <= 0 || charId.isNullOrBlank()) {
                    flowOf<UiState<List<ActiveStatus>>>(UiState.Success(emptyList()))
                } else {
                    repository.observeStatuses(currentUserId, charId)
                        .map<List<ActiveStatus>, UiState<List<ActiveStatus>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing active statuses", rootError)
                            emit(UiState.Error(rootError.message ?: "Failed to load active effects"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    fun prepareForSignOut() {
        _sessionToken.value = 0
        _selectedCharacterId.value = null
        _powerFilter.value = PowerFilter.ALL
        _statusFilter.value = StatusFilter.ALL
    }

    fun ensureSessionActive() {
        if (_sessionToken.value <= 0 || charactersState.value is UiState.Error) {
            _sessionToken.value = (_sessionToken.value + 1).coerceAtLeast(1)
        }
    }

    fun retryLoading() {
        _sessionToken.value = (_sessionToken.value + 1).coerceAtLeast(1)
    }

    fun selectCharacter(characterId: String) {
        _selectedCharacterId.value = characterId
    }

    fun setPowerFilter(filter: PowerFilter) {
        _powerFilter.value = filter
    }

    fun setStatusFilter(filter: StatusFilter) {
        _statusFilter.value = filter
    }

    fun createFromPreset(preset: StarterClassPreset) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createCharacterWithPowers(
                userId = currentUserId,
                name = preset.defaultName,
                charClass = preset.charClass,
                level = preset.level,
                armorClass = preset.armorClass,
                maxHp = preset.maxHp,
                spellSlotsMax = preset.spellSlotsMax,
                pactSlotLevel = preset.pactSlotLevel,
                pactSlotsMax = preset.pactSlotsMax,
                starterPowers = preset.starterPowers,
            )
            _isBusy.value = false
            result.onSuccess { newId ->
                _selectedCharacterId.value = newId
                _snackbarEvents.tryEmit("${preset.defaultName} inscribed into your Grimoire.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not create hero")
            }
        }
    }

    fun createCustomCharacter(
        name: String,
        charClass: String,
        level: Int,
        armorClass: Int,
        maxHp: Int,
        spellSlotsMax: List<Int>,
        pactSlotLevel: Int,
        pactSlotsMax: Int,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createCharacterWithPowers(
                userId = currentUserId,
                name = name,
                charClass = charClass,
                level = level,
                armorClass = armorClass,
                maxHp = maxHp,
                spellSlotsMax = spellSlotsMax,
                pactSlotLevel = pactSlotLevel,
                pactSlotsMax = pactSlotsMax,
            )
            _isBusy.value = false
            result.onSuccess { newId ->
                _selectedCharacterId.value = newId
                _snackbarEvents.tryEmit("$name inscribed into your Grimoire.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not create character")
            }
        }
    }

    fun updateCharacterProfile(
        character: CharacterSheet,
        name: String,
        charClass: String,
        level: Int,
        armorClass: Int,
        maxHp: Int,
    ) {
        viewModelScope.launch {
            val clampedHp = character.currentHp.coerceIn(0, maxHp.coerceIn(1, 999))
            val result = repository.updateCharacterProfile(
                userId = currentUserId,
                characterId = character.id,
                name = name,
                charClass = charClass,
                level = level,
                armorClass = armorClass,
                maxHp = maxHp,
                currentHp = clampedHp,
                spellSlotsMax = character.normalizedMaxSlots(),
                spellSlotsUsed = character.normalizedUsedSlots(),
                pactSlotLevel = character.pactSlotLevel,
                pactSlotsMax = character.pactSlotsMax,
                pactSlotsUsed = character.pactSlotsUsed,
            )
            result.onSuccess {
                _snackbarEvents.tryEmit("Character sheet updated.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to update character")
            }
        }
    }

    fun deleteCharacter(character: CharacterSheet) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteCharacter(currentUserId, character.id)
            _isBusy.value = false
            result.onSuccess {
                if (_selectedCharacterId.value == character.id) {
                    _selectedCharacterId.value = null
                }
                _snackbarEvents.tryEmit("${character.name} removed from ledger.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to delete character")
            }
        }
    }

    // --- Vitals Actions (D&D 5e Rules: Damage absorbs Temp HP first) ---
    fun applyDamage(character: CharacterSheet, damage: Int) {
        if (damage <= 0) return
        val absorbed = minOf(character.tempHp, damage)
        val newTempHp = character.tempHp - absorbed
        val remainingDamage = damage - absorbed
        val newHp = (character.currentHp - remainingDamage).coerceAtLeast(0)
        viewModelScope.launch {
            repository.updateVitals(
                userId = currentUserId,
                characterId = character.id,
                currentHp = newHp,
                maxHp = character.maxHp,
                tempHp = newTempHp,
                deathSaveSuccesses = character.deathSaveSuccesses,
                deathSaveFailures = character.deathSaveFailures,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update HP")
            }
        }
    }

    fun applyHealing(character: CharacterSheet, heal: Int) {
        if (heal <= 0) return
        val newHp = (character.currentHp + heal).coerceAtMost(character.maxHp)
        viewModelScope.launch {
            repository.updateVitals(
                userId = currentUserId,
                characterId = character.id,
                currentHp = newHp,
                maxHp = character.maxHp,
                tempHp = character.tempHp,
                deathSaveSuccesses = 0,
                deathSaveFailures = 0,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not heal HP")
            }
        }
    }

    fun setTempHp(character: CharacterSheet, tempHp: Int) {
        viewModelScope.launch {
            repository.updateVitals(
                userId = currentUserId,
                characterId = character.id,
                currentHp = character.currentHp,
                maxHp = character.maxHp,
                tempHp = tempHp.coerceIn(0, 999),
                deathSaveSuccesses = character.deathSaveSuccesses,
                deathSaveFailures = character.deathSaveFailures,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update Temp HP")
            }
        }
    }

    fun updateDeathSaves(character: CharacterSheet, successes: Int, failures: Int) {
        viewModelScope.launch {
            repository.updateVitals(
                userId = currentUserId,
                characterId = character.id,
                currentHp = character.currentHp,
                maxHp = character.maxHp,
                tempHp = character.tempHp,
                deathSaveSuccesses = successes.coerceIn(0, 3),
                deathSaveFailures = failures.coerceIn(0, 3),
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update death saves")
            }
        }
    }

    // --- Heroic Inspiration (House Rules: Bank up to 2) ---
    fun setHeroicInspirationCount(character: CharacterSheet, targetCount: Int) {
        val safeCount = targetCount.coerceIn(0, CharacterSheet.MAX_HEROIC_INSPIRATION)
        if (safeCount == character.inspirationCount()) return
        viewModelScope.launch {
            repository.setHeroicInspirationCount(
                userId = currentUserId,
                characterId = character.id,
                count = safeCount,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update Heroic Inspiration")
            }
        }
    }

    // --- Exhaustion Levels (0-6) ---
    fun setExhaustionLevel(character: CharacterSheet, targetLevel: Int) {
        val safeLevel = targetLevel.coerceIn(0, CharacterSheet.MAX_EXHAUSTION)
        if (safeLevel == character.safeExhaustionLevel()) return
        viewModelScope.launch {
            repository.updateExhaustion(
                userId = currentUserId,
                characterId = character.id,
                exhaustionLevel = safeLevel,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update Exhaustion")
            }
        }
    }

    // --- Spell Slots & Concentration ---
    fun toggleSpellSlotOrb(character: CharacterSheet, levelIndex: Int, orbIndex: Int) {
        val maxList = character.normalizedMaxSlots()
        val usedList = character.normalizedUsedSlots().toMutableList()
        val maxForLevel = maxList[levelIndex]
        val availableCount = maxForLevel - usedList[levelIndex]
        // Clicking an available orb spends a slot; clicking an expended orb restores a slot
        val newUsed = if (orbIndex < availableCount) {
            (usedList[levelIndex] + 1).coerceAtMost(maxForLevel)
        } else {
            (usedList[levelIndex] - 1).coerceAtLeast(0)
        }
        usedList[levelIndex] = newUsed
        viewModelScope.launch {
            repository.updateSpellcasting(
                userId = currentUserId,
                characterId = character.id,
                spellSlotsMax = maxList,
                spellSlotsUsed = usedList,
                pactSlotsMax = character.pactSlotsMax,
                pactSlotsUsed = character.pactSlotsUsed,
                concentrationSpell = character.concentrationSpell,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update spell slot")
            }
        }
    }

    fun adjustSpellSlotRemaining(character: CharacterSheet, levelIndex: Int, deltaRemaining: Int) {
        val maxList = character.normalizedMaxSlots()
        val usedList = character.normalizedUsedSlots().toMutableList()
        val maxForLevel = maxList[levelIndex]
        val newUsed = (usedList[levelIndex] - deltaRemaining).coerceIn(0, maxForLevel)
        usedList[levelIndex] = newUsed
        viewModelScope.launch {
            repository.updateSpellcasting(
                userId = currentUserId,
                characterId = character.id,
                spellSlotsMax = maxList,
                spellSlotsUsed = usedList,
                pactSlotsMax = character.pactSlotsMax,
                pactSlotsUsed = character.pactSlotsUsed,
                concentrationSpell = character.concentrationSpell,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update spell slots")
            }
        }
    }

    fun togglePactSlotOrb(character: CharacterSheet, orbIndex: Int) {
        val available = character.remainingPactSlots()
        val newUsed = if (orbIndex < available) {
            (character.pactSlotsUsed + 1).coerceAtMost(character.pactSlotsMax)
        } else {
            (character.pactSlotsUsed - 1).coerceAtLeast(0)
        }
        viewModelScope.launch {
            repository.updateSpellcasting(
                userId = currentUserId,
                characterId = character.id,
                spellSlotsMax = character.normalizedMaxSlots(),
                spellSlotsUsed = character.normalizedUsedSlots(),
                pactSlotsMax = character.pactSlotsMax,
                pactSlotsUsed = newUsed,
                concentrationSpell = character.concentrationSpell,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update Pact slot")
            }
        }
    }

    fun setConcentrationSpell(character: CharacterSheet, spellName: String) {
        viewModelScope.launch {
            repository.updateSpellcasting(
                userId = currentUserId,
                characterId = character.id,
                spellSlotsMax = character.normalizedMaxSlots(),
                spellSlotsUsed = character.normalizedUsedSlots(),
                pactSlotsMax = character.pactSlotsMax,
                pactSlotsUsed = character.pactSlotsUsed,
                concentrationSpell = spellName,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update concentration")
            }
        }
    }

    fun configureSpellSlotMaximums(
        character: CharacterSheet,
        newMaxSlots: List<Int>,
        pactSlotLevel: Int,
        pactSlotsMax: Int,
    ) {
        val clampedUsed = List(9) { idx ->
            val max = (newMaxSlots.getOrNull(idx) ?: 0).coerceIn(0, 10)
            character.normalizedUsedSlots()[idx].coerceIn(0, max)
        }
        val clampedPactUsed = character.pactSlotsUsed.coerceIn(0, pactSlotsMax.coerceIn(0, 6))
        viewModelScope.launch {
            repository.updateCharacterProfile(
                userId = currentUserId,
                characterId = character.id,
                name = character.name,
                charClass = character.charClass,
                level = character.level,
                armorClass = character.armorClass,
                maxHp = character.maxHp,
                currentHp = character.currentHp,
                spellSlotsMax = newMaxSlots,
                spellSlotsUsed = clampedUsed,
                pactSlotLevel = pactSlotLevel,
                pactSlotsMax = pactSlotsMax,
                pactSlotsUsed = clampedPactUsed,
            ).onSuccess {
                _snackbarEvents.tryEmit("Spell slot tiers updated.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to save spell slots")
            }
        }
    }

    // --- Rest Actions ---
    fun performShortRest(character: CharacterSheet, healAmount: Int) {
        val powers = (powersState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.performShortRest(
                userId = currentUserId,
                character = character,
                powers = powers,
                healAmount = healAmount,
            ).onSuccess {
                _snackbarEvents.tryEmit("Short Rest complete — Pact slots & short-rest powers restored.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Short rest failed")
            }
        }
    }

    fun performLongRest(character: CharacterSheet) {
        val powers = (powersState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.performLongRest(
                userId = currentUserId,
                character = character,
                powers = powers,
            ).onSuccess {
                _snackbarEvents.tryEmit("Long Rest complete — Full HP, spell slots & powers restored.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Long rest failed")
            }
        }
    }

    // --- Special Powers Actions ---
    fun addPower(
        characterId: String,
        name: String,
        description: String,
        maxUses: Int,
        rechargeType: RechargeType,
    ) {
        viewModelScope.launch {
            repository.addPower(
                userId = currentUserId,
                characterId = characterId,
                name = name,
                description = description,
                maxUses = maxUses,
                rechargeType = rechargeType,
            ).onSuccess {
                _snackbarEvents.tryEmit("$name inscribed.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not add power")
            }
        }
    }

    fun adjustPowerUses(characterId: String, power: SpecialPower, delta: Int) {
        val newUses = (power.currentUses + delta).coerceIn(0, power.maxUses)
        if (newUses == power.currentUses) return
        viewModelScope.launch {
            repository.updatePowerUses(
                userId = currentUserId,
                characterId = characterId,
                powerId = power.id,
                currentUses = newUses,
                maxUses = power.maxUses,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update power")
            }
        }
    }

    fun setPowerUses(characterId: String, power: SpecialPower, targetUses: Int) {
        val safeUses = targetUses.coerceIn(0, power.maxUses)
        if (safeUses == power.currentUses) return
        viewModelScope.launch {
            repository.updatePowerUses(
                userId = currentUserId,
                characterId = characterId,
                powerId = power.id,
                currentUses = safeUses,
                maxUses = power.maxUses,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update power")
            }
        }
    }

    fun updatePowerDetails(
        characterId: String,
        power: SpecialPower,
        name: String,
        description: String,
        maxUses: Int,
        rechargeType: RechargeType,
    ) {
        val adjustedCurrent = if (rechargeType == RechargeType.PASSIVE) 0 else power.currentUses.coerceIn(0, maxUses)
        viewModelScope.launch {
            repository.updatePowerDetails(
                userId = currentUserId,
                characterId = characterId,
                powerId = power.id,
                name = name,
                description = description,
                maxUses = maxUses,
                currentUses = adjustedCurrent,
                rechargeType = rechargeType,
            ).onSuccess {
                _snackbarEvents.tryEmit("$name updated.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update power")
            }
        }
    }

    fun deletePower(characterId: String, power: SpecialPower) {
        viewModelScope.launch {
            repository.deletePower(
                userId = currentUserId,
                characterId = characterId,
                powerId = power.id,
            ).onSuccess {
                _snackbarEvents.tryEmit("${power.name} removed.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not delete power")
            }
        }
    }

    // --- Active Statuses (Debuffs, Effects, Summons) ---
    fun addStatusFromPreset(characterId: String, preset: StatusPreset) {
        addStatus(
            characterId = characterId,
            category = preset.category,
            name = preset.name,
            notes = preset.notes,
            durationLabel = preset.durationLabel,
            roundsRemaining = preset.defaultRounds,
            maxHp = preset.defaultMaxHp,
        )
    }

    fun addStatus(
        characterId: String,
        category: StatusCategory,
        name: String,
        notes: String,
        durationLabel: String,
        roundsRemaining: Int,
        maxHp: Int,
    ) {
        viewModelScope.launch {
            repository.addStatus(
                userId = currentUserId,
                characterId = characterId,
                category = category,
                name = name,
                notes = notes,
                durationLabel = durationLabel,
                roundsRemaining = roundsRemaining,
                maxHp = maxHp,
            ).onSuccess {
                _snackbarEvents.tryEmit("${name.trim()} added.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not add effect")
            }
        }
    }

    fun adjustStatusHp(characterId: String, status: ActiveStatus, delta: Int) {
        val nextHp = (status.currentHp + delta).coerceIn(0, status.maxHp)
        if (nextHp == status.currentHp) return
        viewModelScope.launch {
            repository.updateStatusCombatTick(
                userId = currentUserId,
                characterId = characterId,
                statusId = status.id,
                currentHp = nextHp,
                maxHp = status.maxHp,
                roundsRemaining = status.roundsRemaining,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update summon HP")
            }
        }
    }

    fun adjustStatusRounds(characterId: String, status: ActiveStatus, delta: Int) {
        val nextRounds = (status.roundsRemaining + delta).coerceIn(0, 999)
        if (nextRounds == status.roundsRemaining) return
        viewModelScope.launch {
            repository.updateStatusCombatTick(
                userId = currentUserId,
                characterId = characterId,
                statusId = status.id,
                currentHp = status.currentHp,
                maxHp = status.maxHp,
                roundsRemaining = nextRounds,
            ).onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update rounds")
            }
        }
    }

    fun advanceCombatRound(characterId: String) {
        val statuses = (statusesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.advanceAllRounds(currentUserId, characterId, statuses)
                .onSuccess { expired ->
                    if (expired > 0) {
                        _snackbarEvents.tryEmit("Round advanced — $expired effect(s) reached 0 rounds.")
                    } else {
                        _snackbarEvents.tryEmit("Round timers decremented by 1.")
                    }
                }.onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not advance round")
                }
        }
    }

    fun updateStatusDetails(
        characterId: String,
        status: ActiveStatus,
        category: StatusCategory,
        name: String,
        notes: String,
        durationLabel: String,
        roundsRemaining: Int,
        maxHp: Int,
    ) {
        val adjustedHp = if (maxHp == 0) {
            0
        } else if (status.maxHp == 0) {
            maxHp
        } else {
            status.currentHp.coerceIn(0, maxHp)
        }
        viewModelScope.launch {
            repository.updateStatusDetails(
                userId = currentUserId,
                characterId = characterId,
                statusId = status.id,
                category = category,
                name = name,
                notes = notes,
                durationLabel = durationLabel,
                roundsRemaining = roundsRemaining,
                maxHp = maxHp,
                currentHp = adjustedHp,
            ).onSuccess {
                _snackbarEvents.tryEmit("${name.trim()} updated.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update effect")
            }
        }
    }

    fun deleteStatus(characterId: String, status: ActiveStatus) {
        viewModelScope.launch {
            repository.deleteStatus(
                userId = currentUserId,
                characterId = characterId,
                statusId = status.id,
            ).onSuccess {
                _snackbarEvents.tryEmit("${status.name} cleared.")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not remove effect")
            }
        }
    }

    private companion object {
        const val TAG = "GrimoireVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
