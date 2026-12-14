package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.tasks.await

class GrimoireRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUid: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUid != null) {
            check(uid == expectedUid) { "Signed-in user changed; refusing cross-user write." }
        }
        return uid
    }

    private fun charactersCollection(uid: String) =
        db.collection("users").document(uid).collection("characters")

    private fun powersCollection(uid: String, characterId: String) =
        charactersCollection(uid).document(characterId).collection("powers")

    private fun statusesCollection(uid: String, characterId: String) =
        charactersCollection(uid).document(characterId).collection("statuses")

    private suspend fun ensureAuthTokenReady(userId: String, forceRefresh: Boolean = false): Boolean {
        val currentUser = auth.currentUser ?: return false
        if (currentUser.uid != userId) return false
        return try {
            currentUser.getIdToken(forceRefresh).await()
            auth.currentUser?.uid == userId
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Allow offline cached reads if token refresh fails due to transient network absence
            auth.currentUser?.uid == userId
        }
    }

    private fun extractFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    fun observeCharacters(userId: String): Flow<List<CharacterSheet>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/characters"
        if (!ensureAuthTokenReady(userId)) return@flow
        emitAll(
            charactersCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CharacterSheet::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .retryWhen { error, attempt ->
                    val firestoreError = extractFirestoreException(error)
                    if (attempt < 2 &&
                        firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                        auth.currentUser?.uid == userId
                    ) {
                        delay(350L * (attempt + 1))
                        ensureAuthTokenReady(userId, forceRefresh = true)
                    } else {
                        false
                    }
                }
                .catch { error ->
                    val firestoreError = extractFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePowers(userId: String, characterId: String): Flow<List<SpecialPower>> = flow {
        require(userId.isNotBlank() && characterId.isNotBlank()) { "IDs must not be blank" }
        val path = "users/$userId/characters/$characterId/powers"
        if (!ensureAuthTokenReady(userId)) return@flow
        emitAll(
            powersCollection(userId, characterId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SpecialPower::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .retryWhen { error, attempt ->
                    val firestoreError = extractFirestoreException(error)
                    if (attempt < 2 &&
                        firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                        auth.currentUser?.uid == userId
                    ) {
                        delay(350L * (attempt + 1))
                        ensureAuthTokenReady(userId, forceRefresh = true)
                    } else {
                        false
                    }
                }
                .catch { error ->
                    val firestoreError = extractFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeStatuses(userId: String, characterId: String): Flow<List<ActiveStatus>> = flow {
        require(userId.isNotBlank() && characterId.isNotBlank()) { "IDs must not be blank" }
        val path = "users/$userId/characters/$characterId/statuses"
        if (!ensureAuthTokenReady(userId)) return@flow
        emitAll(
            statusesCollection(userId, characterId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ActiveStatus::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .retryWhen { error, attempt ->
                    val firestoreError = extractFirestoreException(error)
                    if (attempt < 2 &&
                        firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                        auth.currentUser?.uid == userId
                    ) {
                        delay(350L * (attempt + 1))
                        ensureAuthTokenReady(userId, forceRefresh = true)
                    } else {
                        false
                    }
                }
                .catch { error ->
                    val firestoreError = extractFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createCharacterWithPowers(
        userId: String,
        name: String,
        charClass: String,
        level: Int,
        armorClass: Int,
        maxHp: Int,
        spellSlotsMax: List<Int>,
        pactSlotLevel: Int,
        pactSlotsMax: Int,
        starterPowers: List<StarterPowerTemplate> = emptyList(),
    ): Result<String> {
        var docPath = "users/$userId/characters"
        return try {
            val uid = requireUserId(userId)
            val cleanName = name.trim().take(60)
            val cleanClass = charClass.trim().take(40)
            require(cleanName.isNotEmpty()) { "Character name cannot be blank" }
            require(cleanClass.isNotEmpty()) { "Character class cannot be blank" }

            val safeLevel = level.coerceIn(1, 20)
            val safeAc = armorClass.coerceIn(1, 40)
            val safeMaxHp = maxHp.coerceIn(1, 999)
            val safeMaxSlots = List(9) { idx -> (spellSlotsMax.getOrNull(idx) ?: 0).coerceIn(0, 10) }
            val safeUsedSlots = List(9) { 0 }
            val safePactLevel = pactSlotLevel.coerceIn(0, 9)
            val safePactMax = pactSlotsMax.coerceIn(0, 6)

            val charRef = charactersCollection(uid).document()
            docPath = charRef.path

            val charPayload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "charClass" to cleanClass,
                "level" to safeLevel,
                "armorClass" to safeAc,
                "maxHp" to safeMaxHp,
                "currentHp" to safeMaxHp,
                "tempHp" to 0,
                "deathSaveSuccesses" to 0,
                "deathSaveFailures" to 0,
                "heroicInspiration" to false,
                "heroicInspirationCount" to 0,
                "exhaustionLevel" to 0,
                "concentrationSpell" to "",
                "spellSlotsMax" to safeMaxSlots,
                "spellSlotsUsed" to safeUsedSlots,
                "pactSlotLevel" to safePactLevel,
                "pactSlotsMax" to safePactMax,
                "pactSlotsUsed" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            val batch = db.batch()
            batch.set(charRef, charPayload)

            starterPowers.forEach { power ->
                val pName = power.name.trim().take(60)
                if (pName.isNotEmpty()) {
                    val pMax = power.maxUses.coerceIn(0, 200)
                    val pRef = powersCollection(uid, charRef.id).document()
                    batch.set(
                        pRef,
                        mapOf(
                            "userId" to uid,
                            "characterId" to charRef.id,
                            "name" to pName,
                            "description" to power.description.trim().take(300),
                            "maxUses" to pMax,
                            "currentUses" to pMax,
                            "rechargeType" to power.rechargeType.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(charRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateVitals(
        userId: String,
        characterId: String,
        currentHp: Int,
        maxHp: Int,
        tempHp: Int,
        deathSaveSuccesses: Int,
        deathSaveFailures: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val safeMax = maxHp.coerceIn(1, 999)
            val safeHp = currentHp.coerceIn(0, safeMax)
            val safeTemp = tempHp.coerceIn(0, 999)
            val safeSucc = if (safeHp > 0) 0 else deathSaveSuccesses.coerceIn(0, 3)
            val safeFail = if (safeHp > 0) 0 else deathSaveFailures.coerceIn(0, 3)

            charactersCollection(uid).document(characterId).update(
                mapOf(
                    "currentHp" to safeHp,
                    "tempHp" to safeTemp,
                    "deathSaveSuccesses" to safeSucc,
                    "deathSaveFailures" to safeFail,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setHeroicInspirationCount(
        userId: String,
        characterId: String,
        count: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val safeCount = count.coerceIn(0, CharacterSheet.MAX_HEROIC_INSPIRATION)
            charactersCollection(uid).document(characterId).update(
                mapOf(
                    "heroicInspiration" to (safeCount > 0),
                    "heroicInspirationCount" to safeCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateExhaustion(
        userId: String,
        characterId: String,
        exhaustionLevel: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val safeLevel = exhaustionLevel.coerceIn(0, CharacterSheet.MAX_EXHAUSTION)
            charactersCollection(uid).document(characterId).update(
                mapOf(
                    "exhaustionLevel" to safeLevel,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSpellcasting(
        userId: String,
        characterId: String,
        spellSlotsMax: List<Int>,
        spellSlotsUsed: List<Int>,
        pactSlotsMax: Int,
        pactSlotsUsed: Int,
        concentrationSpell: String,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val safeUsed = List(9) { idx ->
                val max = (spellSlotsMax.getOrNull(idx) ?: 0).coerceIn(0, 10)
                (spellSlotsUsed.getOrNull(idx) ?: 0).coerceIn(0, max)
            }
            val safePactUsed = pactSlotsUsed.coerceIn(0, pactSlotsMax.coerceIn(0, 6))
            val safeConcentration = concentrationSpell.trim().take(80)

            charactersCollection(uid).document(characterId).update(
                mapOf(
                    "spellSlotsUsed" to safeUsed,
                    "pactSlotsUsed" to safePactUsed,
                    "concentrationSpell" to safeConcentration,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCharacterProfile(
        userId: String,
        characterId: String,
        name: String,
        charClass: String,
        level: Int,
        armorClass: Int,
        maxHp: Int,
        currentHp: Int,
        spellSlotsMax: List<Int>,
        spellSlotsUsed: List<Int>,
        pactSlotLevel: Int,
        pactSlotsMax: Int,
        pactSlotsUsed: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val cleanName = name.trim().take(60)
            val cleanClass = charClass.trim().take(40)
            require(cleanName.isNotEmpty()) { "Character name cannot be blank" }
            require(cleanClass.isNotEmpty()) { "Character class cannot be blank" }

            val safeMaxHp = maxHp.coerceIn(1, 999)
            val safeCurrentHp = currentHp.coerceIn(0, safeMaxHp)
            val safeMaxSlots = List(9) { idx -> (spellSlotsMax.getOrNull(idx) ?: 0).coerceIn(0, 10) }
            val safeUsedSlots = List(9) { idx ->
                (spellSlotsUsed.getOrNull(idx) ?: 0).coerceIn(0, safeMaxSlots[idx])
            }
            val safePactLevel = pactSlotLevel.coerceIn(0, 9)
            val safePactMax = pactSlotsMax.coerceIn(0, 6)
            val safePactUsed = pactSlotsUsed.coerceIn(0, safePactMax)

            charactersCollection(uid).document(characterId).update(
                mapOf(
                    "name" to cleanName,
                    "charClass" to cleanClass,
                    "level" to level.coerceIn(1, 20),
                    "armorClass" to armorClass.coerceIn(1, 40),
                    "maxHp" to safeMaxHp,
                    "currentHp" to safeCurrentHp,
                    "spellSlotsMax" to safeMaxSlots,
                    "spellSlotsUsed" to safeUsedSlots,
                    "pactSlotLevel" to safePactLevel,
                    "pactSlotsMax" to safePactMax,
                    "pactSlotsUsed" to safePactUsed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun performShortRest(
        userId: String,
        character: CharacterSheet,
        powers: List<SpecialPower>,
        healAmount: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/${character.id}"
        return try {
            val uid = requireUserId(userId)
            require(character.id.isNotBlank()) { "Character ID cannot be blank" }
            val safeHeal = healAmount.coerceAtLeast(0)
            val newHp = (character.currentHp + safeHeal).coerceIn(0, character.maxHp)
            val safeSucc = if (newHp > 0) 0 else character.deathSaveSuccesses
            val safeFail = if (newHp > 0) 0 else character.deathSaveFailures

            val batch = db.batch()
            batch.update(
                charactersCollection(uid).document(character.id),
                mapOf(
                    "currentHp" to newHp,
                    "tempHp" to character.tempHp.coerceIn(0, 999),
                    "deathSaveSuccesses" to safeSucc,
                    "deathSaveFailures" to safeFail,
                    "spellSlotsUsed" to character.normalizedUsedSlots(),
                    "pactSlotsUsed" to 0,
                    "concentrationSpell" to character.concentrationSpell.take(80),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            powers.filter { !it.isPassive() && it.recharge() == RechargeType.SHORT_REST }
                .forEach { power ->
                    if (power.id.isNotBlank() && power.currentUses != power.maxUses) {
                        batch.update(
                            powersCollection(uid, character.id).document(power.id),
                            mapOf(
                                "currentUses" to power.maxUses.coerceIn(0, 200),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun performLongRest(
        userId: String,
        character: CharacterSheet,
        powers: List<SpecialPower>,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/${character.id}"
        return try {
            val uid = requireUserId(userId)
            require(character.id.isNotBlank()) { "Character ID cannot be blank" }

            val reducedExhaustion = (character.safeExhaustionLevel() - 1).coerceAtLeast(0)
            val batch = db.batch()
            batch.update(
                charactersCollection(uid).document(character.id),
                mapOf(
                    "currentHp" to character.maxHp.coerceIn(1, 999),
                    "tempHp" to 0,
                    "deathSaveSuccesses" to 0,
                    "deathSaveFailures" to 0,
                    "exhaustionLevel" to reducedExhaustion,
                    "spellSlotsUsed" to List(9) { 0 },
                    "pactSlotsUsed" to 0,
                    "concentrationSpell" to "",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            powers.filter { !it.isPassive() }.forEach { power ->
                if (power.id.isNotBlank() && power.currentUses != power.maxUses) {
                    batch.update(
                        powersCollection(uid, character.id).document(power.id),
                        mapOf(
                            "currentUses" to power.maxUses.coerceIn(0, 200),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCharacter(userId: String, characterId: String): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val powersSnapshot = powersCollection(uid, characterId).get().await()
            val statusesSnapshot = statusesCollection(uid, characterId).get().await()
            val batch = db.batch()
            powersSnapshot.documents.forEach { doc -> batch.delete(doc.reference) }
            statusesSnapshot.documents.forEach { doc -> batch.delete(doc.reference) }
            batch.delete(charactersCollection(uid).document(characterId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addPower(
        userId: String,
        characterId: String,
        name: String,
        description: String,
        maxUses: Int,
        rechargeType: RechargeType,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/powers"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Power name cannot be blank" }
            val safeMax = if (rechargeType == RechargeType.PASSIVE) 0 else maxUses.coerceIn(0, 200)

            val docRef = powersCollection(uid, characterId).document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "characterId" to characterId,
                    "name" to cleanName,
                    "description" to description.trim().take(300),
                    "maxUses" to safeMax,
                    "currentUses" to safeMax,
                    "rechargeType" to rechargeType.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePowerUses(
        userId: String,
        characterId: String,
        powerId: String,
        currentUses: Int,
        maxUses: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/powers/$powerId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank() && powerId.isNotBlank()) { "IDs cannot be blank" }
            val safeUses = currentUses.coerceIn(0, maxUses.coerceIn(0, 200))
            powersCollection(uid, characterId).document(powerId).update(
                mapOf(
                    "currentUses" to safeUses,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePowerDetails(
        userId: String,
        characterId: String,
        powerId: String,
        name: String,
        description: String,
        maxUses: Int,
        currentUses: Int,
        rechargeType: RechargeType,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/powers/$powerId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank() && powerId.isNotBlank()) { "IDs cannot be blank" }
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Power name cannot be blank" }
            val safeMax = if (rechargeType == RechargeType.PASSIVE) 0 else maxUses.coerceIn(0, 200)
            val safeCurrent = currentUses.coerceIn(0, safeMax)

            powersCollection(uid, characterId).document(powerId).update(
                mapOf(
                    "name" to cleanName,
                    "description" to description.trim().take(300),
                    "maxUses" to safeMax,
                    "currentUses" to safeCurrent,
                    "rechargeType" to rechargeType.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePower(
        userId: String,
        characterId: String,
        powerId: String,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/powers/$powerId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank() && powerId.isNotBlank()) { "IDs cannot be blank" }
            powersCollection(uid, characterId).document(powerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Active Statuses (Debuffs, Effects, Summons) ---

    suspend fun addStatus(
        userId: String,
        characterId: String,
        category: StatusCategory,
        name: String,
        notes: String,
        durationLabel: String,
        roundsRemaining: Int,
        maxHp: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/statuses"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Status name cannot be blank" }
            val safeMaxHp = maxHp.coerceIn(0, 999)
            val safeRounds = roundsRemaining.coerceIn(0, 999)

            val docRef = statusesCollection(uid, characterId).document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "characterId" to characterId,
                    "category" to category.name,
                    "name" to cleanName,
                    "notes" to notes.trim().take(300),
                    "durationLabel" to durationLabel.trim().take(40),
                    "roundsRemaining" to safeRounds,
                    "maxHp" to safeMaxHp,
                    "currentHp" to safeMaxHp,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStatusCombatTick(
        userId: String,
        characterId: String,
        statusId: String,
        currentHp: Int,
        maxHp: Int,
        roundsRemaining: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/statuses/$statusId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank() && statusId.isNotBlank()) { "IDs cannot be blank" }
            val safeMaxHp = maxHp.coerceIn(0, 999)
            val safeHp = currentHp.coerceIn(0, safeMaxHp)
            val safeRounds = roundsRemaining.coerceIn(0, 999)

            statusesCollection(uid, characterId).document(statusId).update(
                mapOf(
                    "currentHp" to safeHp,
                    "roundsRemaining" to safeRounds,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun advanceAllRounds(
        userId: String,
        characterId: String,
        statuses: List<ActiveStatus>,
    ): Result<Int> {
        val docPath = "users/$userId/characters/$characterId/statuses"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID cannot be blank" }
            val timed = statuses.filter { it.id.isNotBlank() && it.roundsRemaining > 0 }
            if (timed.isEmpty()) return Result.success(0)

            var expiredCount = 0
            val batch = db.batch()
            timed.forEach { status ->
                val nextRounds = (status.roundsRemaining - 1).coerceAtLeast(0)
                if (nextRounds == 0) expiredCount++
                batch.update(
                    statusesCollection(uid, characterId).document(status.id),
                    mapOf(
                        "roundsRemaining" to nextRounds,
                        "currentHp" to status.currentHp.coerceIn(0, status.maxHp.coerceIn(0, 999)),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(expiredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStatusDetails(
        userId: String,
        characterId: String,
        statusId: String,
        category: StatusCategory,
        name: String,
        notes: String,
        durationLabel: String,
        roundsRemaining: Int,
        maxHp: Int,
        currentHp: Int,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/statuses/$statusId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank() && statusId.isNotBlank()) { "IDs cannot be blank" }
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Status name cannot be blank" }
            val safeMaxHp = maxHp.coerceIn(0, 999)
            val safeCurrentHp = currentHp.coerceIn(0, safeMaxHp)
            val safeRounds = roundsRemaining.coerceIn(0, 999)

            statusesCollection(uid, characterId).document(statusId).update(
                mapOf(
                    "category" to category.name,
                    "name" to cleanName,
                    "notes" to notes.trim().take(300),
                    "durationLabel" to durationLabel.trim().take(40),
                    "roundsRemaining" to safeRounds,
                    "maxHp" to safeMaxHp,
                    "currentHp" to safeCurrentHp,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStatus(
        userId: String,
        characterId: String,
        statusId: String,
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId/statuses/$statusId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank() && statusId.isNotBlank()) { "IDs cannot be blank" }
            statusesCollection(uid, characterId).document(statusId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
