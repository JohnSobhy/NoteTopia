package com.john_halaka.noteTopia.feature.note.domain.util

sealed class OrderType {

    object Ascending : OrderType() {
        override fun toString() = "Ascending"
    }

    object Descending : OrderType() {
        override fun toString() = "Descending"
    }

    companion object {
        fun fromString(orderTypeString: String): OrderType = when (orderTypeString) {
            "Ascending" -> Ascending
            "Descending" -> Descending
            else -> Descending
        }
    }
}
