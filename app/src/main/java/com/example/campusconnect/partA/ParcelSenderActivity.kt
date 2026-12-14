
package com.example.campusconnect.partA

import android.content.Intent
import android.os.Bundle
import android.os.Parcel
import androidx.appcompat.app.AppCompatActivity
import com.example.campusconnect.databinding.ActivityParcelSenderBinding

class ParcelSenderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityParcelSenderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityParcelSenderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = "A3 Parcelable"

        // Send the whole Parcelable object
        binding.btnParcel.setOnClickListener {

            val intent = Intent(
                this,
                StudentDetailActivity::class.java
            )

            intent.putExtra(
                StudentDetailActivity.EXTRA_STUDENT,
                Student("Aina", "S12345", 3.65)
            )

            startActivity(intent)
        }

        // Send only Student ID
        binding.btnId.setOnClickListener {

            val intent = Intent(
                this,
                StudentDetailActivity::class.java
            )

            intent.putExtra(
                StudentDetailActivity.EXTRA_ID,
                2
            )

            startActivity(intent)
        }

        // Compare Parcelable and Serializable
        binding.btnBench.setOnClickListener {
            binding.tvResult.text = benchmark()
        }

        // Deliberately send large data
        binding.btnTooBig.setOnClickListener {

            val intent = Intent(
                this,
                StudentDetailActivity::class.java
            )

            intent.putExtra(
                "blob",
                ByteArray(2 * 1024 * 1024)
            )

            startActivity(intent)
        }
    }

    private fun benchmark(): String {

        val p = Student("Aina", "S12345", 3.65)
        val s = StudentS("Aina", "S12345", 3.65)

        fun timeMs(write: (Parcel) -> Unit): Long {

            val start = System.nanoTime()

            repeat(5000) {

                val parcel = Parcel.obtain()

                write(parcel)

                parcel.recycle()
            }

            return (System.nanoTime() - start) / 1_000_000
        }

        // Warm-up
        timeMs { it.writeParcelable(p, 0) }
        timeMs { it.writeSerializable(s) }

        val parcelMs = timeMs {
            it.writeParcelable(p, 0)
        }

        val serialMs = timeMs {
            it.writeSerializable(s)
        }

        return "Parcelable: $parcelMs ms\n" +
                "Serializable: $serialMs ms (5000 writes)"
    }
}
