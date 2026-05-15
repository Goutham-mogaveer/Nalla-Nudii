package com.example.nalla_nudii.data

import androidx.room.Embedded
import androidx.room.Relation

data class SavedTermWithTerm(
    @Embedded val saved: SavedTermEntity,
    @Relation(parentColumn = "term_id", entityColumn = "id")
    val term: TermEntity
)
