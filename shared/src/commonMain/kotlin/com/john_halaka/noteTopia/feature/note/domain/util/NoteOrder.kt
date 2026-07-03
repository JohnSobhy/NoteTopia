package com.john_halaka.noteTopia.feature.note.domain.util

sealed class NoteOrder(val orderType: OrderType) {

    class Title(orderType: OrderType) : NoteOrder(orderType) {
        override fun toString() = "Title"
    }

    class Date(orderType: OrderType) : NoteOrder(orderType) {
        override fun toString() = "Date"
    }

    class Color(orderType: OrderType) : NoteOrder(orderType) {
        override fun toString() = "Color"
    }

    companion object {
        val DEFAULT = Date(OrderType.Descending)

        fun fromString(orderString: String, orderType: OrderType): NoteOrder = when (orderString) {
            "Title" -> Title(orderType)
            "Date" -> Date(orderType)
            "Color" -> Color(orderType)
            else -> DEFAULT
        }
    }
}
