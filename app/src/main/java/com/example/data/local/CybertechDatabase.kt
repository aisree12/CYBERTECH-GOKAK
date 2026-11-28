package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_products")
data class CachedProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameKn: String,
    val brand: String,
    val model: String,
    val categoryId: String,
    val simpleSummaryEn: String,
    val simpleSummaryKn: String,
    val specsJson: String,
    val priceInr: Int?,
    val discountPriceInr: Int?,
    val isEstimate: Boolean,
    val availabilityStatus: String,
    val warrantyInfo: String,
    val isFeatured: Boolean,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "pending_enquiries")
data class PendingEnquiryEntity(
    @PrimaryKey val referenceId: String,
    val verificationCode: String,
    val enquiryType: String,
    val customerName: String,
    val mobileNumber: String,
    val village: String,
    val title: String,
    val payloadJson: String,
    val whatsappSummary: String,
    val syncedToServer: Boolean,
    val createdAtIso: String
)

@Entity(tableName = "local_service_tickets")
data class LocalServiceTicketEntity(
    @PrimaryKey val referenceId: String,
    val verificationCode: String,
    val customerName: String,
    val mobileLast4: String,
    val deviceType: String,
    val problemTitle: String,
    val brandModel: String,
    val urgency: String,
    val servicePreference: String,
    val village: String,
    val statusCode: Int,
    val diagnosisNotes: String,
    val quotationAmountInr: Int?,
    val customerApproved: Boolean,
    val approvalTimestamp: String?,
    val completedWorkNotes: String,
    val warrantyNotes: String,
    val createdAt: String,
    val updatedAt: String,
    val syncedToServer: Boolean
)

@Entity(tableName = "cached_tech_updates")
data class CachedTechUpdateEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val headlineEn: String,
    val headlineKn: String,
    val summaryEn: String,
    val summaryKn: String,
    val technicalDetailEn: String,
    val publishedDate: String,
    val sourceName: String,
    val indiaAvailability: String,
    val linkedActionRoute: String
)

@Dao
interface CybertechDao {
    @Query("SELECT * FROM cached_products ORDER BY isFeatured DESC, name ASC")
    fun observeProducts(): Flow<List<CachedProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(items: List<CachedProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(item: CachedProductEntity)

    @Query("DELETE FROM cached_products WHERE id = :id")
    suspend fun deleteProduct(id: String)

    @Query("SELECT * FROM pending_enquiries ORDER BY createdAtIso DESC")
    fun observePendingEnquiries(): Flow<List<PendingEnquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEnquiry(item: PendingEnquiryEntity)

    @Query("SELECT * FROM pending_enquiries WHERE syncedToServer = 0")
    suspend fun getUnsyncedEnquiries(): List<PendingEnquiryEntity>

    @Query("UPDATE pending_enquiries SET syncedToServer = 1 WHERE referenceId = :referenceId")
    suspend fun markEnquirySynced(referenceId: String)

    @Query("SELECT * FROM local_service_tickets ORDER BY createdAt DESC")
    fun observeServiceTickets(): Flow<List<LocalServiceTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServiceTicket(ticket: LocalServiceTicketEntity)

    @Query(
        "SELECT * FROM local_service_tickets WHERE UPPER(referenceId) = UPPER(:refId) " +
            "AND (verificationCode = :code OR mobileLast4 = :code) LIMIT 1"
    )
    suspend fun lookupTicket(refId: String, code: String): LocalServiceTicketEntity?

    @Query("SELECT * FROM cached_tech_updates ORDER BY publishedDate DESC")
    fun observeTechUpdates(): Flow<List<CachedTechUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTechUpdates(items: List<CachedTechUpdateEntity>)
}

@Database(
    entities = [
        CachedProductEntity::class,
        PendingEnquiryEntity::class,
        LocalServiceTicketEntity::class,
        CachedTechUpdateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CybertechDatabase : RoomDatabase() {
    abstract fun cybertechDao(): CybertechDao

    companion object {
        @Volatile
        private var instance: CybertechDatabase? = null

        fun getInstance(context: Context): CybertechDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CybertechDatabase::class.java,
                    "cybertech_gokak_cache.db"
                ).build().also { instance = it }
            }
        }
    }
}
