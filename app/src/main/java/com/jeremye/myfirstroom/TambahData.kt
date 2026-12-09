package com.jeremye.myfirstroom

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jeremye.myfirstroom.database.Note
import com.jeremye.myfirstroom.database.NoteRoomDatabase
import com.jeremye.myfirstroom.databinding.ActivityTambahDataBinding
import com.jeremye.myfirstroom.helper.DataHelper.getCurrentDate
import com.jeremye.myfirstroom.helper.DateHelper.getCurrentDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class TambahData : AppCompatActivity() {

    private lateinit var binding: ActivityTambahDataBinding
    private lateinit var DB: NoteRoomDatabase
    private var tanggal: String = getCurrentDate()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        DB = NoteRoomDatabase.getDatabase(this)

        binding.btnTambah.setOnClickListener {
            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().insert(
                    Note(
                        id = 0,
                        judul = binding.etJudul.text.toString(),
                        deskripsi = binding.etDeskripsi.text.toString(),
                        tanggal = tanggal
                    )
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }

    }
}