package com.example.nalla_nudii.data

enum class Subject(val value: String, val displayName: String) {
    SCIENCE("science", "Science"),
    MATH("math", "Math"),
    COMMERCE("commerce", "Commerce"),
    SOCIAL("social", "Social");

    companion object {
        fun fromValue(value: String): Subject {
            return entries.firstOrNull { it.value == value } ?: SCIENCE
        }
    }
}
