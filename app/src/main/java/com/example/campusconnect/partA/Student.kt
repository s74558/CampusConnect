
package com.example.campusconnect.partA

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Student(
    val name: String,
    val matric: String,
    val cgpa: Double
) : Parcelable

data class StudentS(
    val name: String,
    val matric: String,
    val cgpa: Double
) : java.io.Serializable
