package com.example.parkolo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Car(
    val id: Int,
    val plate: String,
    val arrivalTime: Int,
    val departureTime: Int?,
    val fee: Int?
)

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "parking99.db", null, 1)
{
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
                CREATE TABLE parking (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    plate TEXT NOT NULL,
                    arrival_time INTEGER NOT NULL,
                    departure_time INTEGER,
                    fee INTEGER
                )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS parking")
        onCreate(db)
    }

    fun addCar(plate: String, arrivalTime: Int, departureTime: Int?, fee: Int?) {
        val values = ContentValues().apply {
            put("plate", plate)
            put("arrival_time", arrivalTime)
            put("departure_time", departureTime)
            put("fee", fee)
        }
        writableDatabase.insert("parking", null, values)
    }

    fun getAllActiveCars(): List<Car> {
        val cars = mutableListOf<Car>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM parking WHERE departure_time IS NULL ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                val car = Car(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    plate = it.getString(it.getColumnIndexOrThrow("plate")),
                    arrivalTime = it.getInt(it.getColumnIndexOrThrow("arrival_time")),
                    departureTime = if (it.isNull(it.getColumnIndexOrThrow("departure_time"))) null else it.getInt(it.getColumnIndexOrThrow("departure_time")),
                    fee = if (it.isNull(it.getColumnIndexOrThrow("fee"))) null else it.getInt(it.getColumnIndexOrThrow("fee"))
                )
                cars.add(car)
            }
        }
        return cars
    }

    fun updateCarDeparture(id: Int, departureTime: Int, fee: Int) {
        val values = ContentValues().apply {
            put("departure_time", departureTime)
            put("fee", fee)
        }
        writableDatabase.update(
            "parking",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }
}