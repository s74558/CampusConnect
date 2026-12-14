
package com.example.campusconnect.partA

object StudentRepository {

    private val data = mapOf(
        1 to Student("Aina", "S12345", 3.65),
        2 to Student("Hakim", "S12346", 3.20)
    )

    fun find(id: Int): Student? {
        return data[id]
    }
}
