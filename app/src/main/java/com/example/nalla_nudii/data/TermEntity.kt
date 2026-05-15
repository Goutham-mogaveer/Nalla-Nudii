package com.example.nalla_nudii.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "terms")
data class TermEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val english: String,
    val kannada: String,
    val explanation: String,
    val example: String?,
    val subject: String,
    val phonetic: String?,
    val isAiGen: Int = 0
)
