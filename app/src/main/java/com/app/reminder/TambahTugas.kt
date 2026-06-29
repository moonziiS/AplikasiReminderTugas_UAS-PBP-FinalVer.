package com.app.reminder

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.app.reminder.database.TaskEntity
import com.app.reminder.utils.ReminderScheduler
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TambahTugas : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(
            R.layout.fragement_tambah_tugas,
            container,
            false
        )

        val etJudul = view.findViewById<TextInputEditText>(R.id.etJudulTugas)
        val etMatkul = view.findViewById<TextInputEditText>(R.id.etMatkul)
        val etDeadline = view.findViewById<TextInputEditText>(R.id.etDeadline)
        val etDeskripsi = view.findViewById<TextInputEditText>(R.id.etDeskripsi)
        val btnSimpan = view.findViewById<Button>(R.id.btnSimpanTugas)

        // Date Picker
        val calendar = Calendar.getInstance()

        etDeadline.setOnClickListener {

            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->

                    calendar.set(year, month, dayOfMonth)

                    val formatter = SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.ENGLISH
                    )

                    etDeadline.setText(formatter.format(calendar.time))

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnSimpan.setOnClickListener {

            val judul = etJudul.text.toString().trim()
            val matkul = etMatkul.text.toString().trim()
            val deadline = etDeadline.text.toString().trim()
            val deskripsi = etDeskripsi.text.toString().trim()

            if (
                judul.isNotEmpty() &&
                matkul.isNotEmpty() &&
                deadline.isNotEmpty()
            ) {

                // Sekarang TaskEntity sudah dikenali dengan aman
                val task = TaskEntity(
                    judul = judul,
                    matkul = matkul,
                    deadline = deadline,
                    deskripsi = deskripsi,
                    selesai = false
                )

                val taskManager = TaskManager(requireContext())
                taskManager.addTask(task)

                ReminderScheduler(
                    requireContext()
                ).schedule(deadline)

                Toast.makeText(
                    context,
                    "Tugas berhasil ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(
                    context,
                    "Judul, mata kuliah, dan deadline wajib diisi",
                    Toast.LENGTH_SHORT
                ).show()

            }
        }
        return view
    }
}