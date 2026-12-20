package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SchoolTenantEntity::class,
        StudentEntity::class,
        AttendanceRecordEntity::class,
        FeeInvoiceEntity::class,
        ExamResultEntity::class,
        TimetableSlotEntity::class,
        CommunicationEntity::class,
        InventoryItemEntity::class,
        StaffMemberEntity::class,
        LibraryBookEntity::class,
        TransportRouteEntity::class,
        HostelRoomEntity::class,
        LmsItemEntity::class,
        BiometricLogEntity::class,
        ActivityEventEntity::class,
        ErpSettingsEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class EduSphereDatabase : RoomDatabase() {
    abstract fun erpDao(): ErpDao

    companion object {
        @Volatile
        private var INSTANCE: EduSphereDatabase? = null

        fun getInstance(context: Context): EduSphereDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EduSphereDatabase::class.java,
                    "edusphere_erp.db"
                ).build().also { INSTANCE = it }
            }
    }
}
