package com.app.reminder

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import android.text.Editable
import android.text.TextWatcher
import com.app.reminder.database.TaskEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTaskDialogFragment : DialogFragment() {

    companion object {
        fun newInstance(task: TaskEntity): EditTaskDialogFragment {
            return EditTaskDialogFragment().apply {
                arguments = Bundle().apply {
                    putInt("id", task.id)
                    putString("judul", task.judul)
                    putString("matkul", task.matkul)
                    putString("deadline", task.deadline)
                    putString("deskripsi", task.deskripsi)
                    putBoolean("selesai", task.selesai)
                }
            }
        }
    }

    // =========================
    // Backend & State
    // =========================
    private lateinit var taskManager: TaskManager
    private var isEditMode = false
    private var taskId = 0
    private var isSelesai = false

    // =========================
    // Header
    // =========================
    private lateinit var btnBack: TextView
    private lateinit var btnEdit: TextView

    // =========================
    // Layout
    // =========================
    private lateinit var layoutViewMode: View
    private lateinit var layoutEditMode: View

    // =========================
    // View Mode
    // =========================
    private lateinit var tvJudul: TextView
    private lateinit var tvMatkul: TextView
    private lateinit var tvDeadline: TextView
    private lateinit var tvDeskripsi: TextView

    // =========================
    // Edit Mode
    // =========================
    private lateinit var tilJudul: TextInputLayout
    private lateinit var tilDeadline: TextInputLayout
    private lateinit var etJudul: TextInputEditText
    private lateinit var tvMatkulEdit: TextView
    private lateinit var tvMatkulInfo: TextView
    private lateinit var etDeadline: TextInputEditText
    private lateinit var etDeskripsi: TextInputEditText

    // =========================
    // Data Awal
    // =========================
    private var originalJudul = ""
    private var originalDeadline = ""
    private var originalDeskripsi = ""

    // =========================
    // Calendar
    // =========================
    private val calendar = Calendar.getInstance()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_task, null)
        dialog.setContentView(view)

        // Inisialisasi TaskManager
        taskManager = TaskManager(requireContext())

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Find Views
        btnBack = view.findViewById(R.id.tvBack)
        btnEdit = view.findViewById(R.id.tvEdit)
        layoutViewMode = view.findViewById(R.id.layoutViewMode)
        layoutEditMode = view.findViewById(R.id.layoutEditMode)
        tvJudul = view.findViewById(R.id.tvDialogJudul)
        tvMatkul = view.findViewById(R.id.tvDialogMatkul)
        tvDeadline = view.findViewById(R.id.tvDialogDeadline)
        tvDeskripsi = view.findViewById(R.id.tvDialogDeskripsi)
        tilJudul = view.findViewById(R.id.tilJudul)
        tilDeadline = view.findViewById(R.id.tilDeadline)
        etJudul = view.findViewById(R.id.etJudul)
        tvMatkulEdit = view.findViewById(R.id.tvDialogMatkulEdit)
        tvMatkulInfo = view.findViewById(R.id.tvMatkulInfo)
        etDeadline = view.findViewById(R.id.etDeadline)
        etDeskripsi = view.findViewById(R.id.etDeskripsi)

        // Ambil Data dari Arguments
        taskId = arguments?.getInt("id") ?: 0
        originalJudul = arguments?.getString("judul") ?: ""
        originalDeadline = arguments?.getString("deadline") ?: ""
        originalDeskripsi = arguments?.getString("deskripsi") ?: ""
        isSelesai = arguments?.getBoolean("selesai") ?: false
        val matkul = arguments?.getString("matkul") ?: ""

        // Isi View Mode
        tvJudul.text = originalJudul
        tvMatkul.text = matkul
        tvDeadline.text = "Deadline: $originalDeadline"
        tvDeskripsi.text = originalDeskripsi

        // Isi Edit Mode
        etJudul.setText(originalJudul)
        etDeadline.setText(originalDeadline)
        etDeskripsi.setText(originalDeskripsi)
        tvMatkulEdit.text = matkul
        tvMatkulInfo.visibility = View.GONE

        setupValidation()

        etJudul.isEnabled = false
        etDeadline.isEnabled = false
        etDeskripsi.isEnabled = false

        // Tombol EDIT / SAVE
        btnEdit.setOnClickListener {
            if (!isEditMode) {
                showEditMode()
            } else {
                saveTask()
            }
        }

        // Calendar Picker
        etDeadline.setOnClickListener {
            if (isEditMode) {
                openCalendar()
            }
        }

        // Back Button
        btnBack.setOnClickListener {
            handleBack()
        }

        return dialog
    }

    private fun showViewMode() {
        layoutEditMode.visibility = View.GONE
        layoutViewMode.alpha = 1f
        layoutViewMode.visibility = View.VISIBLE
        btnEdit.text = "EDIT ✏"
        tvMatkulInfo.visibility = View.GONE
        etJudul.isEnabled = false
        etDeadline.isEnabled = false
        etDeskripsi.isEnabled = false
        isEditMode = false
    }

    private fun showEditMode() {
        layoutViewMode.animate()
            .alpha(0f)
            .setDuration(180)
            .withEndAction {
                layoutViewMode.visibility = View.GONE
                layoutEditMode.alpha = 0f
                layoutEditMode.visibility = View.VISIBLE
                layoutEditMode.animate().alpha(1f).setDuration(180).start()
            }
            .start()

        btnEdit.text = "SAVE 💾"
        tvMatkulInfo.visibility = View.VISIBLE
        etJudul.isEnabled = true
        etDeadline.isEnabled = true
        etDeskripsi.isEnabled = true
        etJudul.requestFocus()
        isEditMode = true
    }

    private fun hasChanged(): Boolean {
        return etJudul.text.toString().trim() != originalJudul ||
                etDeadline.text.toString().trim() != originalDeadline ||
                etDeskripsi.text.toString().trim() != originalDeskripsi
    }

    private fun saveTask() {
        if (!validateInput()) return

        if (!hasChanged()) {
            Toast.makeText(requireContext(), "Tidak ada data yang diubah.", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Simpan Perubahan")
            .setMessage("Apakah Anda yakin ingin menyimpan perubahan?")
            .setPositiveButton("Simpan") { _, _ ->
                val newJudul = etJudul.text.toString().trim()
                val newDeadline = etDeadline.text.toString().trim()
                val newDeskripsi = etDeskripsi.text.toString().trim()
                val matkul = tvMatkulEdit.text.toString()

                // =====================================
                // DATABASE ROOM ACTION
                // =====================================
                val updatedTask = TaskEntity(
                    id = taskId,
                    judul = newJudul,
                    matkul = matkul,
                    deadline = newDeadline,
                    deskripsi = newDeskripsi,
                    selesai = isSelesai
                )

                // Simpan ke database via background thread/proses manual
                // (Disarankan pakai thread/coroutine jika diperlukan, namun langsung panggil method database kita)
                taskManager.updateTask(updatedTask)

                // Update Local UI State
                originalJudul = newJudul
                originalDeadline = newDeadline
                originalDeskripsi = newDeskripsi

                tvJudul.text = originalJudul
                tvDeadline.text = "Deadline: $originalDeadline"
                tvDeskripsi.text = originalDeskripsi

                showViewMode()

                Toast.makeText(requireContext(), "Perubahan berhasil disimpan.", Toast.LENGTH_SHORT).show()

                // Memberikan sinyal ke fragment pemanggil agar merefresh halaman jika diperlukan
                // (Bisa memicu dismiss atau custom interface callback)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun openCalendar() {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)
                val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                etDeadline.setText(formatter.format(calendar.time))
            }, year, month, day
        ).show()
    }

    private fun handleBack() {
        if (!isEditMode) {
            dismiss()
            return
        }

        if (!hasChanged()) {
            showViewMode()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Perubahan belum disimpan")
            .setMessage("Yakin ingin keluar dari mode edit?")
            .setPositiveButton("Tetap Keluar") { _, _ ->
                etJudul.setText(originalJudul)
                etDeadline.setText(originalDeadline)
                etDeskripsi.setText(originalDeskripsi)
                showViewMode()
            }
            .setNegativeButton("Lanjut Edit", null)
            .show()
    }

    private fun clearInputErrors() {
        tilJudul.error = null
        tilDeadline.error = null
    }

    private fun validateInput(): Boolean {
        clearInputErrors()
        var isValid = true

        if (etJudul.text.toString().trim().isEmpty()) {
            tilJudul.error = "Judul tugas wajib diisi."
            isValid = false
        }
        if (etDeadline.text.toString().trim().isEmpty()) {
            tilDeadline.error = "Deadline wajib dipilih."
            isValid = false
        }
        return isValid
    }

    private fun setupValidation() {
        etJudul.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.toString().trim().isNotEmpty()) tilJudul.error = null
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        etDeadline.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.toString().trim().isNotEmpty()) tilDeadline.error = null
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}