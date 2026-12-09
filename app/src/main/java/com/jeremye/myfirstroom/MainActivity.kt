package com.jeremye.myfirstroom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.jeremye.myfirstroom.database.Note
import com.jeremye.myfirstroom.database.NoteRoomDatabase
import com.jeremye.myfirstroom.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var DB: NoteRoomDatabase
    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        DB = NoteRoomDatabase.getDatabase(this)

        adapterN = adapterNote(mutableListOf())
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapterN

        adapterN.setOnItemClickCallback(
            object : adapterNote.OnItemClickCallback {
                override fun delData(note: Note) {
                    CoroutineScope(Dispatchers.IO).async {
                        DB.noteDao().delete(note)
                        arNote = DB.noteDao().selectAll()
                        Log.d("data ROOM", arNote.toString())

                        withContext(Dispatchers.Main) {
                            adapterN.isiData(arNote)
                        }
                    }
                }
            }
        )

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TambahData::class.java))
        }

        binding.etSearch.doOnTextChanged { text, start, before, count ->
            val filter = text?.toString().orEmpty().trim()
            val hasilFilter = if (filter.isEmpty()) {
                arNote
            } else {
                arNote.filter { item ->
                    item.judul.orEmpty().contains(
                        other = filter,
                        ignoreCase = true
                    ) || item.deskripsi.orEmpty().contains(
                        other = filter,
                        ignoreCase = true
                    )
                }
            }
            adapterN.isiData(hasilFilter)
        }
    }

    override fun onStart() {
        super.onStart()
        CoroutineScope(Dispatchers.Main).async {
            arNote = DB.noteDao().selectAll()
            Log.d("data ROOM", arNote.toString())
            adapterN.isiData(arNote)
        }
    }
}