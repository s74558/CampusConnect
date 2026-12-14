package com.example.campusconnect.partA

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.campusconnect.R

class FragmentLabActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fragment_lab)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fcvHeader,
                    HeaderFragment.newInstance("Fragment communication lab")
                )
                .commit()
        }
    }
}