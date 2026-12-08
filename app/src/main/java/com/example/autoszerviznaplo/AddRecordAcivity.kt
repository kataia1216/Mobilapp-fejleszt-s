package com.example.autoszerviznaplo

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddRecordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_record_acivity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1) ELŐKÉSZÍTÉS: kategórialisták + XML-ben megrajzolt elemek elérése.
        // Két párhuzamos lista a strings.xml-ből, azonos sorrendben:
        //  - categoryKeys:   nyelvfüggetlen kulcs, EZ kerül az adatbázisba
        //  - categoryLabels: az aktuális nyelvű felirat, EZ látszik a Spinnerben

        val categoryKeys = resources.getStringArray(R.array.service_category_keys).toList()
        val categoryLabels = resources.getStringArray(R.array.service_category_labels).toList()
        val categorySpinner = findViewById<Spinner>(R.id.spinnerServiceCategory)
        val dateEditText = findViewById<EditText>(R.id.editTextServiceDate)
        val mileageEditText = findViewById<EditText>(R.id.editTextMileage)
        val costEditText = findViewById<EditText>(R.id.editTextCost)
        val descriptionEditText = findViewById<EditText>(R.id.editTextDescription)
        val saveRecordButton = findViewById<Button>(R.id.buttonSaveRecord)

        // Az adapter összekapcsolja a kategóriaadatokat a Spinner megjelenítésével.
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categoryLabels)
        categorySpinner.adapter = categoryAdapter

        // a MainActivity átadhatott egy korábban mentett rekordazonosítót.
        //  "recordId" kulcs kiolvasása; ha nincs, -1L a helyettesítő érték.
        val editRecordId = intent.getLongExtra("recordId", -1L)

        saveRecordButton.setOnClickListener {

            // Beolvasás: XML-mezők pillanatnyi értékei
            // A kiválasztott sor INDEXÉVEL a kulcsot vesszük ki
            val selectedCategory = categoryKeys[categorySpinner.selectedItemPosition]
            val serviceDate = dateEditText.text.toString()

            // Hibás adatra hibaüzenetet adunk, és nem folytatjuk a gombkezelőt.
            if (serviceDate.isBlank()) {
                dateEditText.error = getString(R.string.error_date_required)
                return@setOnClickListener
            }

            // EditText-ből szöveg jön; toIntOrNull() számmá alakít, vagy null-t ad.
            val mileage = mileageEditText.text.toString().toIntOrNull()
            if (mileage == null) {
                mileageEditText.error = getString(R.string.error_invalid_mileage)
                return@setOnClickListener
            }

            val serviceCost = costEditText.text.toString().toIntOrNull()
            if (serviceCost == null || serviceCost < 0) {
                costEditText.error = getString(R.string.error_invalid_cost)
                return@setOnClickListener
            }

            val serviceDescription = descriptionEditText.text.toString().trim()
            if (serviceDescription.isBlank()) {
                descriptionEditText.error = getString(R.string.error_description_required)
                return@setOnClickListener
            }

            //a beírt értéketket egy servicerecord csomagban összeállítom
            val serviceRecord = ServiceRecord(
                id = if (editRecordId == -1L) 0L else editRecordId,
                date = serviceDate,
                mileage = mileage,
                category = selectedCategory,
                description = serviceDescription,
                cost = serviceCost
            )

            // A DatabaseHelper végzi a mentést
            val databaseHelper = DatabaseHelper(this)
            val saveSuccessful = if (editRecordId == -1L) {
                databaseHelper.insertRecord(serviceRecord) != -1L // új létrehozásakor akkor sikeres ha nem -1
            } else {
                databaseHelper.updateRecord(serviceRecord) > 0    // Meglévő módosítása.
            }

            if (saveSuccessful) {
                Toast.makeText(this, R.string.toast_save_success, Toast.LENGTH_SHORT).show()
                finish() // Bezárjuk ezt az Activityt; visszatérés a főképernyőre.
            } else {
                Toast.makeText(this, R.string.toast_save_failed, Toast.LENGTH_SHORT).show()
            }

        }

        // 4) SZERKESZTÉSI MÓD: csak meglévő rekord esetén töltjük ki a mezőket.
        if (editRecordId != -1L) {
            val savedDate = intent.getStringExtra("date") //bekérem a szerkesztett mező dátumát
            dateEditText.setText(savedDate)                 // és kiiratom a dátum sorába.

            val savedMileage = intent.getIntExtra("mileage", 0)
            mileageEditText.setText(savedMileage.toString())

            val savedCost = intent.getIntExtra("cost", 0)
            costEditText.setText(savedCost.toString())

            val savedDescription = intent.getStringExtra("description")
            descriptionEditText.setText(savedDescription)

            // A Spinner a kiválasztott elem SORSZÁMÁT (indexét) kéri.
            val savedCategory = intent.getStringExtra("category")
            // A mentett KULCS helyét keressem; ugyanez az index a feliratok listájában.
            val categoryPosition = categoryKeys.indexOf(savedCategory)
            if (categoryPosition >= 0) { // -1 lenne, ha a kategória nem található.
                categorySpinner.setSelection(categoryPosition)
            }
        }
    }
}
