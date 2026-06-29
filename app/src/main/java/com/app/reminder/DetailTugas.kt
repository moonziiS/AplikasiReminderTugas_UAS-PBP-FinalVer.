package com.app.reminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class DetailTugas : Fragment() {

    companion object {
        fun newInstance(index: Int): DetailTugas {
            val fragment = DetailTugas()
            val bundle = Bundle()
            bundle.putInt("index", index)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_detail_tugas, container, false)

        val judul = arguments?.getString("judul")
        val matkul = arguments?.getString("matkul")
        val deadline = arguments?.getString("deadline")
        val deskripsi = arguments?.getString("deskripsi")

        view.findViewById<TextView>(R.id.tvDetailJudul).text = judul
        view.findViewById<TextView>(R.id.tvDetailMatkul).text = "Mata Kuliah: $matkul"
        view.findViewById<TextView>(R.id.tvDetailDeadline).text = "Deadline: $deadline"
        view.findViewById<TextView>(R.id.tvDetailDeskripsi).text = deskripsi

        return view
    }
}