package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AttendanceRecord
import com.example.data.model.LeaveApplication
import com.example.data.model.Student

@Database(
    entities = [
        Student::class,
        AttendanceRecord::class,
        LeaveApplication::class,
        com.example.data.model.McqTestResult::class,
        com.example.data.model.Teacher::class,
        com.example.data.model.AppreciationCertificate::class,
        com.example.data.model.StudentMarksheet::class,
        com.example.data.model.SchoolNotice::class,
        com.example.data.model.AppControlSettings::class
    ],
    version = 6,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao

    companion object {
        @Volatile
        private var INSTANCE: SchoolDatabase? = null

        fun getDatabase(context: Context): SchoolDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SchoolDatabase::class.java,
                    "umv_gangauli_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
