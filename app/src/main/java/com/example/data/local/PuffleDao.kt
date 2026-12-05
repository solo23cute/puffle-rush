package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PuffleDao {
    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    fun observeUserProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getUserProfile(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM pets WHERE userId = :userId")
    fun observePets(userId: String): Flow<List<PetEntity>>

    @Query("SELECT COUNT(*) FROM pets WHERE userId = :userId")
    suspend fun getPetCount(userId: String): Int

    @Query("SELECT * FROM pets WHERE id = :petId LIMIT 1")
    suspend fun getPetById(petId: String): PetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPet(pet: PetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPets(pets: List<PetEntity>)

    @Query("DELETE FROM pets WHERE id = :petId AND userId = :userId")
    suspend fun deletePet(petId: String, userId: String)

    @Query("SELECT * FROM eggs WHERE userId = :userId")
    fun observeEggs(userId: String): Flow<List<EggEntity>>

    @Query("SELECT * FROM eggs WHERE id = :eggId LIMIT 1")
    suspend fun getEggById(eggId: String): EggEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEgg(egg: EggEntity)

    @Query("DELETE FROM eggs WHERE id = :eggId AND userId = :userId")
    suspend fun deleteEgg(eggId: String, userId: String)
}
