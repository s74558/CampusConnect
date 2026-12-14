
package com.example.campusconnect.partA

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.example.campusconnect.databinding.ActivityResultApiBinding

class ResultApiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultApiBinding

    // STEP 1 + STEP 2: Register and select contract
    private val pickImage =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->

            // STEP 3: Receive result
            if (uri != null) {
                binding.imgPreview.setImageURI(uri)
                binding.tvInfo.text = "Picked: $uri"
            } else {
                binding.tvInfo.text = "No image chosen"
            }
        }

    private val takePhoto =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap: Bitmap? ->

            if (bitmap != null) {
                binding.imgPreview.setImageBitmap(bitmap)
                binding.tvInfo.text = "Photo captured"
            } else {
                binding.tvInfo.text = "No photo taken"
            }
        }

    private val askChoice =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val choice = result.data?.getStringExtra(
                    ChoiceActivity.EXTRA_CHOICE
                )

                binding.tvInfo.text = "Choice: $choice"

            } else {
                binding.tvInfo.text = "Cancelled"
            }
        }

    private val askLocation =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            binding.tvInfo.text =
                if (granted) {
                    "Permission granted"
                } else {
                    "Permission denied"
                }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityResultApiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = "A4 Activity Result API"

        // Pick image from gallery
        binding.btnPick.setOnClickListener {
            pickImage.launch("image/*")
        }

        // Take photo
        binding.btnPhoto.setOnClickListener {
            takePhoto.launch(null)
        }

        // Ask another Activity for result
        binding.btnAsk.setOnClickListener {

            val intent = Intent(
                this,
                ChoiceActivity::class.java
            )

            askChoice.launch(intent)
        }

        // Request location permission
        binding.btnPermission.setOnClickListener {
            askLocation.launch(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }
}
