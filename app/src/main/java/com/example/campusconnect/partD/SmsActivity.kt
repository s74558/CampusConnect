
package com.example.campusconnect.partD

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.registerReceiver
import androidx.activity.result.contract.ActivityResultContracts
import com.example.campusconnect.databinding.ActivitySmsBinding


class SmsActivity : AppCompatActivity() {

    companion object {
        const val ACTION_SMS_SENT =
            "my.edu.umt.campusconnect.SMS_SENT"
    }

    private lateinit var binding: ActivitySmsBinding

    private var partsLeft = 0

    // Receive SMS sending status
    private val sentReceiver = object : BroadcastReceiver() {

        override fun onReceive(
            context: Context,
            intent: Intent
        ) {

            partsLeft--

            val result =
                if (resultCode == Activity.RESULT_OK) {
                    "Part sent"
                } else {
                    "Failed (code $resultCode)"
                }

            binding.tvStatus.text =
                "$result. Parts left: $partsLeft"
        }
    }

    // Request SEND_SMS permission
    private val askSms =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                sendDirect()
            } else {
                binding.tvStatus.text =
                    "Permission denied. Use the SMS app option instead."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySmsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Approach 1: Open the SMS application
        binding.btnApp.setOnClickListener {

            val number =
                binding.etNumber.text.toString().trim()

            val intent = Intent(
                Intent.ACTION_SENDTO,
                Uri.parse("smsto:$number")
            ).apply {

                putExtra(
                    "sms_body",
                    binding.etMessage.text.toString()
                )
            }

            try {
                startActivity(intent)

            } catch (e: ActivityNotFoundException) {

                binding.tvStatus.text = "No SMS app found"
            }
        }

        // Count SMS message parts
        binding.btnPreview.setOnClickListener {

            val parts = smsManager().divideMessage(
                binding.etMessage.text.toString()
            )

            binding.tvStatus.text =
                "${binding.etMessage.text.length} characters = " +
                        "${parts.size} SMS part(s)"
        }

        // Approach 2: Send SMS directly
        binding.btnDirect.setOnClickListener {

            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED

            if (granted) {
                sendDirect()
            } else {
                askSms.launch(Manifest.permission.SEND_SMS)
            }
        }
    }

    // Get SmsManager based on Android version
    private fun smsManager(): SmsManager {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            getSystemService(SmsManager::class.java)

        } else {

            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
    }

    // Send SMS directly
    @SuppressLint("MissingPermission")
    private fun sendDirect() {

        val number =
            binding.etNumber.text.toString().trim()

        val text =
            binding.etMessage.text.toString()

        if (number.isEmpty() || text.isBlank()) {

            binding.tvStatus.text =
                "Enter a number and a message"

            return
        }

        val sms = smsManager()

        // Split long messages
        val parts = sms.divideMessage(text)

        val sentIntent = PendingIntent.getBroadcast(
            this,
            0,
            Intent(ACTION_SMS_SENT).setPackage(packageName),
            PendingIntent.FLAG_IMMUTABLE
        )

        val sentIntents = ArrayList<PendingIntent>(
            parts.map { sentIntent }
        )

        partsLeft = parts.size

        // Send multipart SMS
        sms.sendMultipartTextMessage(
            number,
            null,
            parts,
            sentIntents,
            null
        )

        binding.tvStatus.text =
            "Sending ${parts.size} part(s)..."
    }

    // Register receiver
    override fun onStart() {
        super.onStart()

        ContextCompat.registerReceiver(
            this,
            sentReceiver,
            IntentFilter(ACTION_SMS_SENT),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    // Unregister receiver
    override fun onStop() {
        super.onStop()

        unregisterReceiver(sentReceiver)
    }
}
