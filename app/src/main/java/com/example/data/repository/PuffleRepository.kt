package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.EggRecord
import com.example.data.model.EggType
import com.example.data.model.PetRecord
import com.example.data.model.UserProfile
import com.example.domain.GeneticsEngine
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PuffleRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireActiveUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    /** Logs a listener failure with its path/auth context, then rethrows for retry handling. */
    private fun rethrowListenError(
        error: Throwable,
        uid: String,
        operation: OperationType,
        path: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val toLog = (firestoreError ?: error) as? Exception
        if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, operation, path)
        }
        throw error
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireActiveUid(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> rethrowListenError(error, uid, OperationType.GET, path) }
        )
    }

    fun observePets(userId: String): Flow<List<PetRecord>> = flow {
        val uid = requireActiveUid(userId)
        val path = "users/$uid/pets"
        emitAll(
            db.collection("users").document(uid).collection("pets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PetRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> rethrowListenError(error, uid, OperationType.LIST, path) }
        )
    }

    fun observeEggs(userId: String): Flow<List<EggRecord>> = flow {
        val uid = requireActiveUid(userId)
        val path = "users/$uid/eggs"
        emitAll(
            db.collection("users").document(uid).collection("eggs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(EggRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> rethrowListenError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun ensureStarterSanctuary(userId: String, displayName: String): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireActiveUid(userId)
            val userDoc = db.collection("users").document(uid)
            val snap = userDoc.get().await()
            val existingProfile = snap.toObject(UserProfile::class.java)

            if (existingProfile == null) {
                val safeName = displayName.trim().take(60).ifBlank { "Puffle Keeper" }
                val profile = UserProfile(
                    userId = uid,
                    displayName = safeName,
                    coins = 350L,
                    researchPoints = 60L,
                    bestRolloScore = 0L,
                    totalRuns = 0L,
                    unlockedSpecies = listOf("frost_puffle", "ember_puffle", "slime_sprite"),
                    unlockedOutfits = listOf("hat_beanie", "acc_bowtie"),
                    discoveredMutations = emptyList(),
                    // Marked seeded only after the starter pets are safely written.
                    starterSeeded = false
                )
                userDoc.set(profile.toCreateMap()).await()
            }

            // Seed only an empty collection, so a retry after a partial failure never duplicates starters.
            val petsCol = userDoc.collection("pets")
            if (petsCol.limit(1).get().await().isEmpty) {
                val frostStarter = GeneticsEngine.createStarterPet(uid, "frost_puffle", "Pip", isFavorite = true)
                val blazeStarter = GeneticsEngine.createStarterPet(uid, "ember_puffle", "Sparky", isFavorite = false)
                petsCol.document().set(frostStarter.toCreateMap()).await()
                petsCol.document().set(blazeStarter.toCreateMap()).await()
            }
            val eggsCol = userDoc.collection("eggs")
            if (eggsCol.limit(1).get().await().isEmpty) {
                val starterEgg = GeneticsEngine.createEggFromSpecies(uid, "slime_sprite", EggType.WILD)
                eggsCol.document().set(starterEgg.toCreateMap()).await()
            }

            if (existingProfile?.starterSeeded != true) {
                userDoc.update(
                    mapOf(
                        "starterSeeded" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun applyCareAndReward(
        userId: String,
        petId: String,
        hunger: Long,
        hygiene: Long,
        happiness: Long,
        xp: Long,
        level: Long,
        newCoins: Long,
        newResearchPoints: Long,
        bestRolloScore: Long,
        totalRuns: Long
    ): Result<Unit> {
        val petPath = "users/$userId/pets/$petId"
        return try {
            val uid = requireActiveUid(userId)
            require(petId.isNotBlank()) { "Pet ID must not be blank" }
            val batch = db.batch()
            val petRef = db.collection("users").document(uid).collection("pets").document(petId)
            val userRef = db.collection("users").document(uid)

            batch.update(
                petRef,
                mapOf(
                    "hunger" to hunger.coerceIn(0L, 100L),
                    "hygiene" to hygiene.coerceIn(0L, 100L),
                    "happiness" to happiness.coerceIn(0L, 100L),
                    "xp" to xp.coerceIn(0L, 100_000L),
                    "level" to level.coerceIn(1L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins.coerceIn(0L, 1_000_000_000L),
                    "researchPoints" to newResearchPoints.coerceIn(0L, 1_000_000L),
                    "bestRolloScore" to bestRolloScore.coerceIn(0L, 1_000_000_000L),
                    "totalRuns" to totalRuns.coerceIn(0L, 1_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, petPath)
            Result.failure(e)
        }
    }

    suspend fun customizePet(
        userId: String,
        petId: String,
        name: String,
        primaryColorHex: String,
        secondaryColorHex: String,
        customTintHex: String?,
        finishStyle: String,
        animationStyle: String,
        eyeStyle: String,
        equippedHatId: String,
        equippedOutfitId: String,
        equippedAccessoryId: String,
        customLoreNote: String,
        favoriteFlag: Boolean
    ): Result<Unit> {
        val petPath = "users/$userId/pets/$petId"
        return try {
            val uid = requireActiveUid(userId)
            require(petId.isNotBlank()) { "Pet ID must not be blank" }
            val safeName = name.trim().take(32).ifBlank { "Puffle" }
            val payload = mutableMapOf<String, Any>(
                "name" to safeName,
                "primaryColorHex" to primaryColorHex,
                "secondaryColorHex" to secondaryColorHex,
                "finishStyle" to finishStyle,
                "animationStyle" to animationStyle,
                "eyeStyle" to eyeStyle,
                "equippedHatId" to equippedHatId.take(40),
                "equippedOutfitId" to equippedOutfitId.take(40),
                "equippedAccessoryId" to equippedAccessoryId.take(40),
                "customLoreNote" to customLoreNote.take(200),
                "favoriteFlag" to favoriteFlag,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (customTintHex != null) {
                payload["customTintHex"] = customTintHex
            } else {
                payload["customTintHex"] = FieldValue.delete()
            }
            db.collection("users").document(uid).collection("pets").document(petId)
                .update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, petPath)
            Result.failure(e)
        }
    }

    suspend fun updatePetAbilities(
        userId: String,
        petId: String,
        abilities: List<String>,
        xp: Long,
        level: Long,
        newCoins: Long,
        profile: UserProfile
    ): Result<Unit> {
        val petPath = "users/$userId/pets/$petId"
        return try {
            val uid = requireActiveUid(userId)
            require(petId.isNotBlank()) { "Pet ID must not be blank" }
            val batch = db.batch()
            val petRef = db.collection("users").document(uid).collection("pets").document(petId)
            val userRef = db.collection("users").document(uid)
            batch.update(
                petRef,
                mapOf(
                    "abilities" to abilities.distinct().take(6),
                    "xp" to xp.coerceIn(0L, 100_000L),
                    "level" to level.coerceIn(1L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins.coerceIn(0L, 1_000_000_000L),
                    "researchPoints" to profile.researchPoints,
                    "bestRolloScore" to profile.bestRolloScore,
                    "totalRuns" to profile.totalRuns,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, petPath)
            Result.failure(e)
        }
    }

    suspend fun updateUnlocks(
        userId: String,
        coins: Long,
        researchPoints: Long,
        unlockedSpecies: List<String>,
        unlockedOutfits: List<String>,
        discoveredMutations: List<String>
    ): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireActiveUid(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "coins" to coins.coerceIn(0L, 1_000_000_000L),
                    "researchPoints" to researchPoints.coerceIn(0L, 1_000_000L),
                    "unlockedSpecies" to unlockedSpecies.distinct().take(40),
                    "unlockedOutfits" to unlockedOutfits.distinct().take(60),
                    "discoveredMutations" to discoveredMutations.distinct().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateCherryBlossoms(userId: String, value: Long): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireActiveUid(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "cherryBlossoms" to value.coerceIn(0L, 1_000_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    /** Pushes offline Rollo Rush career bests into the online profile (max of offline/online). */
    suspend fun syncRolloCareer(
        userId: String,
        bestRolloScore: Long,
        totalRuns: Long
    ): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireActiveUid(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "bestRolloScore" to bestRolloScore.coerceIn(0L, 1_000_000_000L),
                    "totalRuns" to totalRuns.coerceIn(0L, 1_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun createEgg(
        userId: String,
        egg: EggRecord,
        updatedCoins: Long,
        profile: UserProfile
    ): Result<Unit> {
        val eggsPath = "users/$userId/eggs"
        return try {
            val uid = requireActiveUid(userId)
            val batch = db.batch()
            val eggRef = db.collection("users").document(uid).collection("eggs").document()
            val userRef = db.collection("users").document(uid)

            val updatedMutations = if (egg.rareMutationId != null && egg.rareMutationId !in profile.discoveredMutations) {
                (profile.discoveredMutations + egg.rareMutationId).distinct().take(60)
            } else {
                profile.discoveredMutations
            }

            batch.set(eggRef, egg.copy(userId = uid).toCreateMap())
            batch.update(
                userRef,
                mapOf(
                    "coins" to updatedCoins.coerceIn(0L, 1_000_000_000L),
                    "researchPoints" to profile.researchPoints,
                    "unlockedSpecies" to profile.unlockedSpecies,
                    "unlockedOutfits" to profile.unlockedOutfits,
                    "discoveredMutations" to updatedMutations,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, eggsPath)
            Result.failure(e)
        }
    }

    suspend fun tapEgg(userId: String, eggId: String, tapsRemaining: Long): Result<Unit> {
        val eggPath = "users/$userId/eggs/$eggId"
        return try {
            val uid = requireActiveUid(userId)
            require(eggId.isNotBlank()) { "Egg ID must not be blank" }
            val nextTaps = tapsRemaining.coerceIn(0L, 20L)
            db.collection("users").document(uid).collection("eggs").document(eggId)
                .update(
                    mapOf(
                        "tapsRemaining" to nextTaps,
                        "hatchReadyFlag" to (nextTaps == 0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, eggPath)
            Result.failure(e)
        }
    }

    suspend fun hatchEgg(userId: String, egg: EggRecord, petName: String): Result<Unit> {
        val petPath = "users/$userId/pets"
        return try {
            val uid = requireActiveUid(userId)
            require(egg.id.isNotBlank()) { "Egg ID must not be blank" }
            val newPet = GeneticsEngine.hatchEggToPet(egg.copy(userId = uid), petName)
            val batch = db.batch()
            val petRef = db.collection("users").document(uid).collection("pets").document()
            val eggRef = db.collection("users").document(uid).collection("eggs").document(egg.id)
            batch.set(petRef, newPet.toCreateMap())
            batch.delete(eggRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, petPath)
            Result.failure(e)
        }
    }

    suspend fun createDirectPet(userId: String, pet: PetRecord): Result<Unit> {
        val petPath = "users/$userId/pets"
        return try {
            val uid = requireActiveUid(userId)
            db.collection("users").document(uid).collection("pets").document()
                .set(pet.copy(userId = uid).toCreateMap())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, petPath)
            Result.failure(e)
        }
    }

    suspend fun releasePet(userId: String, petId: String): Result<Unit> {
        val petPath = "users/$userId/pets/$petId"
        return try {
            val uid = requireActiveUid(userId)
            require(petId.isNotBlank()) { "Pet ID must not be blank" }
            db.collection("users").document(uid).collection("pets").document(petId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, petPath)
            Result.failure(e)
        }
    }
}
