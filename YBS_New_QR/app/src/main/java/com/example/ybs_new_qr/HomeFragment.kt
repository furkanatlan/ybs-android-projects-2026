package com.example.ybs_new_qr

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnCreateQR = view.findViewById<Button>(R.id.btnCreateQR)
        val btnReadQR = view.findViewById<Button>(R.id.btnReadQR)

        btnCreateQR.setOnClickListener {

            val intent = Intent(
                requireContext(),
                QRCreateActivity::class.java
            )

            startActivity(intent)
        }

        btnReadQR.setOnClickListener {

            val intent = Intent(
                requireContext(),
                QRReadActivity::class.java
            )

            startActivity(intent)
        }
    }
}