package com.example.autoszerviznaplo

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val carImages = listOf(
            R.drawable.opel_astra_1_removebg_preview,
            R.drawable.opel_astra_2_removebg_preview_2_removebg_preview,
            R.drawable.opel_astra_3_removebg_preview_2_removebg_preview,
            R.drawable.opel_astra_4_removebg_preview_2_removebg_preview

        )

        var currentImage = 0
        val carImageView = findViewById<ImageView>(R.id.imageView2)

        var touchStartX = 0f
        carImageView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    touchStartX = event.x
                    true
                }

                MotionEvent.ACTION_UP -> {
                    val distance = event.x - touchStartX

                    if (distance < -50) {
                        currentImage = (currentImage + 1) % carImages.size      //utolsó kép után vissza az elsőre
                    } else if (distance > 50) {
                        currentImage = (currentImage - 1 + carImages.size) % carImages.size
                    }

                    carImageView.setImageResource(carImages[currentImage])      //tényleges kép csere
                    true
                }

                else -> true
            }
        }

        // XML-elemeket keresünk meg az ott megadott id alapján.

        val addRecordButton = findViewById<Button>(R.id.buttonAddRecord)

        // A gombnyomáskor elindítjuk az adatbeviteli képernyőt.
        addRecordButton.setOnClickListener {
            val intent = Intent(this, AddRecordActivity::class.java) //nyissa meg a másik képernyőt /addrecordactivity
            startActivity(intent)
        }
    }

    // A private miatt csak ebben az osztályban hívható.
    // Lekérdezés az adatbázisból / lista megjelenítése / kattintások kezelése.
    private fun loadRecords() {
        val databaseHelper = DatabaseHelper(this)

        //minden sorhoz egy servicerekord objektumot rendelek

        val records = databaseHelper.getAllRecords()
        val recordsListView = findViewById<ListView>(R.id.listViewServiceRecords)

        val recordsAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            records.map { it.toDisplayString(this) }
        )
        recordsListView.adapter = recordsAdapter

        // RÖVID KATTINTÁS: megnyitjuk a kiválasztott sort szerkesztésre.
        // position: a megnyomott sor indexe (0-tól).
        // A _ azt jelenti: ezt a paramétert nem használjuk.

        recordsListView.setOnItemClickListener { _, _, position, _ ->
            val selectedRecord = records[position]
            val editIntent = Intent(this, AddRecordActivity::class.java)

            //átadom a kulcs-érték párokat az addrecordactivity-nek

            editIntent.putExtra("recordId", selectedRecord.id)
            editIntent.putExtra("date", selectedRecord.date)
            editIntent.putExtra("mileage", selectedRecord.mileage)
            editIntent.putExtra("category", selectedRecord.category)
            editIntent.putExtra("description", selectedRecord.description)
            editIntent.putExtra("cost", selectedRecord.cost)

            startActivity(editIntent)
        }

        // HOSSZÚ KATTINTÁS: megerősítő ablakot mutatunk, nem törlünk azonnal.
        recordsListView.setOnItemLongClickListener { _, _, position, _ ->       //csak a pozició érdekel
            val recordToDelete = records[position]

            AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.dialog_delete_confirm) { _, _ ->
                    // Csak a Törlés gomb lenyomásakor fut le ez a belső blokk.
                    val deletedRows = databaseHelper.deleteRecord(recordToDelete.id)
                    if (deletedRows > 0) {
                        loadRecords() // Újra kiolvassuk az adatbázist és frissítjük a listát.
                    }
                }
                .setNegativeButton(R.string.dialog_cancel, null) // Nincs extra művelet, bezáródik az ablak.
                .show()

            true // Jelzi, hogy a hosszú kattintás eseményét kezeltük.
        }
    }

    // A főképernyő előtérbe kerülésekor lefut (pl. mentés után visszalépve).
    override fun onResume() {
        super.onResume()
        loadRecords()
    }
}
