package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 3,
    exportSchema = false
)
abstract class EduSphereDatabase : RoomDatabase() {
    abstract fun erpDao(): ErpDao

    companion object {
        @Volatile
        private var INSTANCE: EduSphereDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transport_routes ADD COLUMN latitude REAL")
                db.execSQL("ALTER TABLE transport_routes ADD COLUMN longitude REAL")
                db.execSQL("ALTER TABLE transport_routes ADD COLUMN accuracyMeters REAL")
                db.execSQL("ALTER TABLE transport_routes ADD COLUMN lastLocationTime TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transport_routes ADD COLUMN isLiveDeviceGps INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE staff_members ADD COLUMN email TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE staff_members ADD COLUMN assignedModulesCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): EduSphereDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EduSphereDatabase::class.java,
                    "edusphere_erp.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build().also { INSTANCE = it }
            }
    }
}
