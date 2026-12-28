package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.DonationEntity
import com.example.data.model.DonorEntity
import com.example.data.model.DonorWithDonations
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodDonationDao {

    @Transaction
    @Query("SELECT * FROM donors ORDER BY fullName COLLATE NOCASE ASC")
    fun observeAllDonorsWithDonations(): Flow<List<DonorWithDonations>>

    @Transaction
    @Query("SELECT * FROM donors WHERE id = :donorId")
    fun observeDonorWithDonations(donorId: Long): Flow<DonorWithDonations?>

    @Query("SELECT * FROM donors WHERE id = :donorId LIMIT 1")
    suspend fun getDonorById(donorId: Long): DonorEntity?

    @Query("SELECT * FROM donors WHERE tckn = :tckn LIMIT 1")
    suspend fun getDonorByTckn(tckn: String): DonorEntity?

    @Query("SELECT * FROM donations ORDER BY donationDateMillis DESC")
    fun observeAllDonations(): Flow<List<DonationEntity>>

    @Query("SELECT * FROM donations WHERE id = :donationId LIMIT 1")
    suspend fun getDonationById(donationId: Long): DonationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDonor(donor: DonorEntity): Long

    @Update
    suspend fun updateDonor(donor: DonorEntity)

    @Delete
    suspend fun deleteDonor(donor: DonorEntity)

    @Query("DELETE FROM donors WHERE id = :donorId")
    suspend fun deleteDonorById(donorId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonation(donation: DonationEntity): Long

    @Update
    suspend fun updateDonation(donation: DonationEntity)

    @Query(
        "UPDATE donations SET whatsappStatus = :status, whatsappResponseDetail = :detail, whatsappMessage = :message WHERE id = :donationId"
    )
    suspend fun updateDonationWhatsAppStatus(
        donationId: Long,
        status: String,
        detail: String,
        message: String
    )

    @Query("DELETE FROM donations WHERE id = :donationId")
    suspend fun deleteDonationById(donationId: Long)
}
