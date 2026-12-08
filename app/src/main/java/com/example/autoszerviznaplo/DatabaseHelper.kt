package com.example.autoszerviznaplo

import android.content.Context
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "car_service_log.db", null, 1) {

    // Akkor fut, amikor az adatbázist legelőször létre kell hozni.
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE service_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL,
                mileage INTEGER NOT NULL,
                category TEXT NOT NULL,
                description TEXT NOT NULL,
                cost INTEGER NOT NULL
            )
        """.trimIndent())
    }

    // Akkor hívja az Android, ha a séma verziószámát később megnöveljük.
    // Most 1-es verziónál ez rendszerint nem fut, de frissítés előtt meg kell írni.
    override fun onUpgrade(
        db: SQLiteDatabase?,
        oldVersion: Int,
        newVersion: Int
    ) {
        TODO("Not yet implemented")
    }

    fun insertRecord(record: ServiceRecord): Long {
        val database = writableDatabase  // SQLite megnyitása írásra.
        val values = ContentValues()     // Oszlopnév -> mentendő érték párok.

        values.put("date", record.date)
        values.put("mileage", record.mileage)
        values.put("category", record.category)
        values.put("description", record.description)
        values.put("cost", record.cost)

        // Az id-t nem adjuk meg: azt az SQLite generálja.
        return database.insert("service_records", null, values)
    }

    // UPDATE: egy MEGLÉVŐ sor módosítása az id alapján.
    // Int eredmény: hány sor volt érintett (normál esetben 1).
    fun updateRecord(record: ServiceRecord): Int {
        val database = writableDatabase
        val values = ContentValues()

        values.put("date", record.date)
        values.put("mileage", record.mileage)
        values.put("category", record.category)
        values.put("description", record.description)
        values.put("cost", record.cost)

        return database.update(
            "service_records",                // Tábla neve.
            values,                           // Az új értékek.
            "id = ?",                         // Csak a megfelelő azonosítójú sor.
            arrayOf(record.id.toString())     // A ? paraméter értéke.
        )
    }

    // DELETE: egy sor eltávolítása az id alapján.
    fun deleteRecord(recordId: Long): Int {
        val database = writableDatabase
        return database.delete(
            "service_records",
            "id = ?",
            arrayOf(recordId.toString())
        )
    }

    // READ / SELECT: minden adatbázissorból ServiceRecord objektum készül.
    fun getAllRecords(): List<ServiceRecord> {

        // Az eredményeket ebben a bővíthető, kezdetben üres listában gyűjtjöm.
        val records = mutableListOf<ServiceRecord>()
        val database = readableDatabase

        // A dátumok YYYY-MM-DD formájában szövegként is időrendbe rendezhetők.
        val cursor = database.rawQuery(
            "SELECT * FROM service_records ORDER BY date DESC",
            null // Nincs külön SQL-paraméter.
        )

        // A Cursor a lekérdezés sorain tud lépkedni.
        // A use automatikusan bezárja a cursort a végén.
        cursor.use {
            while (it.moveToNext()) { // Amíg létezik következő sor
                val record = ServiceRecord(

                    // A számok OSZLOPINDEXEK: 0=id, 1=date stb.

                    id = it.getLong(0),
                    date = it.getString(1),
                    mileage = it.getInt(2),
                    category = it.getString(3),
                    description = it.getString(4),
                    cost = it.getInt(5)
                )
                records.add(record) // A lekérdezett sort eltesszük a listába.
            }
        }

        return records // A teljes eredménylista vissza a MainActivitynek.
    }
}
