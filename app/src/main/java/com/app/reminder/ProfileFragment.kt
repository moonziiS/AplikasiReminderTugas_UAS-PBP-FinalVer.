package com.app.reminder

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.app.Dialog
import android.view.Window
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import com.google.android.material.card.MaterialCardView

class ProfileFragment : Fragment() {

    private lateinit var userManager: UserManager

    // =========================
    // View
    // =========================

    private lateinit var tvUsername: TextView
    private lateinit var tvProgramStudi: TextView

    private lateinit var btnEditProgramStudi: TextView
    private lateinit var btnEditPassword: TextView

    private lateinit var cardLogout: MaterialCardView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_profile,
            container,
            false
        )

        userManager = UserManager(requireContext())

        initView(view)

        loadProfile()

        setClickListener()

        return view

    }

    // =========================
    // Inisialisasi View
    // =========================

    private fun initView(view: View) {

        tvUsername =
            view.findViewById(R.id.tvUsername)

        tvProgramStudi =
            view.findViewById(R.id.tvProgramStudi)

        btnEditProgramStudi =
            view.findViewById(R.id.tvEditProgramStudi)

        btnEditPassword =
            view.findViewById(R.id.tvEditPassword)

        cardLogout =
            view.findViewById(R.id.cardLogout)

    }

    // =========================
    // Load Profile
    // =========================

    private fun loadProfile() {

        val currentUser =
            userManager.getCurrentUser()

        tvUsername.text =
            currentUser ?: "Username"

        val programStudi =
            userManager.getProgramStudi()

        if (programStudi.isEmpty()) {

            tvProgramStudi.text =
                "Belum dipilih"

            tvProgramStudi.setTextColor(
                Color.parseColor("#D32F2F")
            )

        } else {

            tvProgramStudi.text =
                programStudi

            tvProgramStudi.setTextColor(
                Color.BLACK
            )

        }

    }

    // =========================
    // Click Listener
    // =========================

    private fun setClickListener() {

        btnEditProgramStudi.setOnClickListener {
            showProgramStudiDialog()
        }

        btnEditPassword.setOnClickListener {
            showChangePasswordDialog()
        }

        cardLogout.setOnClickListener {
            showLogoutDialog()
        }

    }

    private fun showProgramStudiDialog() {

        val dialog = Dialog(requireContext())

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val view = layoutInflater.inflate(
            R.layout.dialog_program_studi,
            null
        )

        dialog.setContentView(view)

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        val spinner =
            view.findViewById<Spinner>(R.id.spProgramStudi)

        val btnCancel =
            view.findViewById<TextView>(R.id.tvCancel)

        val btnSave =
            view.findViewById<TextView>(R.id.tvSave)

        // ====================================
        // LIST PROGRAM STUDI
        // ====================================

        val daftarProdi = listOf(

            "-- Pilih Program Studi --",

            "Informatika",
            "Sistem Informasi",
            "Teknologi Informasi",

            "Teknik Elektro",
            "Teknik Mesin",
            "Teknik Industri",
            "Teknik Sipil",

            "Manajemen",
            "Akuntansi",
            "Ekonomi Pembangunan",

            "Ilmu Komunikasi",
            "Hubungan Internasional",
            "Administrasi Bisnis",
            "Administrasi Publik",

            "Ilmu Hukum",

            "Kedokteran",
            "Keperawatan",
            "Farmasi",
            "Kesehatan Masyarakat"

        )

        val adapter = ArrayAdapter(

            requireContext(),

            R.layout.spinner_item,

            daftarProdi

        )

        adapter.setDropDownViewResource(
            R.layout.spinner_dropdown_item
        )

        spinner.adapter = adapter

        // ====================================
        // CANCEL
        // ====================================

        btnCancel.setOnClickListener {

            dialog.dismiss()

        }

        // ====================================
        // SAVE
        // ====================================

        btnSave.setOnClickListener {

            val pilihan =
                spinner.selectedItem.toString()

            if (pilihan == "-- Pilih Program Studi --") {

                Toast.makeText(

                    requireContext(),

                    "Silakan pilih program studi terlebih dahulu.",

                    Toast.LENGTH_SHORT

                ).show()

                return@setOnClickListener

            }

            userManager.updateProgramStudi(
                pilihan
            )

            loadProfile()

            Toast.makeText(

                requireContext(),

                "Program studi berhasil diperbarui.",

                Toast.LENGTH_SHORT

            ).show()

            dialog.dismiss()

        }

        dialog.show()

    }

    private fun showChangePasswordDialog() {

        val dialog = Dialog(requireContext())

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val view = layoutInflater.inflate(
            R.layout.dialog_change_password,
            null
        )

        dialog.setContentView(view)

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        val etOldPassword =
            view.findViewById<EditText>(R.id.etOldPassword)

        val etNewPassword =
            view.findViewById<EditText>(R.id.etNewPassword)

        val etConfirmPassword =
            view.findViewById<EditText>(R.id.etConfirmPassword)

        val btnCancel =
            view.findViewById<TextView>(R.id.tvCancelPassword)

        val btnSave =
            view.findViewById<TextView>(R.id.tvSavePassword)

        btnCancel.setOnClickListener {

            dialog.dismiss()

        }

        btnSave.setOnClickListener {

            val oldPassword =
                etOldPassword.text.toString().trim()

            val newPassword =
                etNewPassword.text.toString().trim()

            val confirmPassword =
                etConfirmPassword.text.toString().trim()

            // ==========================
            // VALIDASI
            // ==========================

            if (
                oldPassword.isEmpty() ||
                newPassword.isEmpty() ||
                confirmPassword.isEmpty()
            ) {

                Toast.makeText(

                    requireContext(),

                    "Semua field harus diisi.",

                    Toast.LENGTH_SHORT

                ).show()

                return@setOnClickListener

            }

            if (newPassword != confirmPassword) {

                Toast.makeText(

                    requireContext(),

                    "Konfirmasi password tidak sesuai.",

                    Toast.LENGTH_SHORT

                ).show()

                return@setOnClickListener

            }

            val berhasil =
                userManager.updatePassword(
                    oldPassword,
                    newPassword
                )

            if (berhasil) {

                Toast.makeText(

                    requireContext(),

                    "Password berhasil diperbarui.",

                    Toast.LENGTH_SHORT

                ).show()

                dialog.dismiss()

            } else {

                Toast.makeText(

                    requireContext(),

                    "Password lama salah.",

                    Toast.LENGTH_SHORT

                ).show()

            }

        }

        dialog.show()

    }

    private fun showLogoutDialog() {

        AlertDialog.Builder(requireContext())

            .setTitle("Logout")

            .setMessage("Apakah Anda yakin ingin logout?")

            .setNegativeButton("Batal") { dialog, _ ->

                dialog.dismiss()

            }

            .setPositiveButton("Logout") { _, _ ->

                userManager.logout()

                Toast.makeText(

                    requireContext(),

                    "Berhasil logout.",

                    Toast.LENGTH_SHORT

                ).show()

                val intent = Intent(
                    requireContext(),
                    Login::class.java
                )

                startActivity(intent)

                requireActivity().finishAffinity()

            }

            .show()

    }

}