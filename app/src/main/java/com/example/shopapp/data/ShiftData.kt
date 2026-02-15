package com.example.shopapp.data

data class ShiftReport(
    val staff: List<StaffShift> = listOf(
        StaffShift(1), StaffShift(2), StaffShift(3)
    ),
    val scratchCards: List<ScratchCard> = (1..20).map { ScratchCard(it, getPrice(it)) },
    val temperatures: Temperatures = Temperatures()
)

data class StaffShift(
    val id: Int,
    val name: String = "",
    val shiftStart: String = "",
    val shiftEnd: String = ""
) {
    fun duration(): String {
        return if (shiftStart.isNotEmpty() && shiftEnd.isNotEmpty()) {
            try {
                // Formatting helper handling primitive strings "HH:mm"
                val startParts = shiftStart.split(":")
                val endParts = shiftEnd.split(":")
                val startMin = startParts[0].toInt() * 60 + startParts[1].toInt()
                val endMin = endParts[0].toInt() * 60 + endParts[1].toInt()
                val diff = endMin - startMin
                if (diff >= 0) {
                    "${diff / 60}h ${diff % 60}m"
                } else {
                    "Invalid"
                }

            } catch (e: Exception) {
                ""
            }
        } else {
            ""
        }
    }
}

data class ScratchCard(
    val index: Int,
    val price: Int,
    val opening: Int? = null,
    val closing: Int? = null,
    val isRestocked: Boolean = false,
    val isPackFinished: Boolean = false,
    val newPackOpening: Int? = null
) {
    val sold: Int
        get() {
            return if (isRestocked) {
                // Old pack sold completely (Open..0) + New pack sold (NewOpen..Close)
                // Count of cards from Open down to 0 is (Open - 0 + 1)
                val oldPackSold = (opening ?: 0) + 1
                val newPackSold = (newPackOpening ?: 0) - (closing ?: 0)
                (oldPackSold + newPackSold).coerceAtLeast(0)
            } else if (isPackFinished) {
                 // Pack sold completely (Open..0)
                 (opening ?: 0) + 1
            } else {
                 // Normal case
                 ((opening ?: 0) - (closing ?: 0)).coerceAtLeast(0)
            }
        }
    
    val total: Int
        get() = sold * price
}

data class TemperatureSet(
    val freezer1: String = "",
    val freezer2: String = "",
    val chiller: String = "",
    val fridge1: String = "",
    val fridge2: String = ""
)

data class Temperatures(
    val am: TemperatureSet = TemperatureSet(),
    val noon: TemperatureSet = TemperatureSet(),
    val evening: TemperatureSet = TemperatureSet()
)

fun getPrice(index: Int): Int {
    return when (index) {
        in 1..8 -> 5
        in 9..13 -> 3
        in 14..18 -> 2
        in 19..20 -> 1
        else -> 0
    }
}
