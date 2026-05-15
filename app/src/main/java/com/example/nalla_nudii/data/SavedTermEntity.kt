package com.example.nalla_nudii.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "saved_terms",
    primaryKeys = ["term_id"],
    foreignKeys = [
        ForeignKey(
            entity = TermEntity::class,
            parentColumns = ["id"],
            childColumns = ["term_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["term_id"])]
)
data class SavedTermEntity(
    val term_id: Int,
    val saved_at: Long = System.currentTimeMillis(),
    val status: String = "pending"
)
