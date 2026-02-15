package com.example.shopapp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ShiftRepository(private val context: Context) {
    private val fileName = "shift_data.json"

    fun saveShiftReport(report: ShiftReport) {
        try {
            val json = JSONObject()
            
            // Staff
            val staffArray = JSONArray()
            report.staff.forEach { staff ->
                val staffObj = JSONObject()
                staffObj.put("id", staff.id)
                staffObj.put("name", staff.name)
                staffObj.put("shiftStart", staff.shiftStart)
                staffObj.put("shiftEnd", staff.shiftEnd)
                staffArray.put(staffObj)
            }
            json.put("staff", staffArray)

            // Scratch Cards
            val cardsArray = JSONArray()
            report.scratchCards.forEach { card ->
                val cardObj = JSONObject()
                cardObj.put("index", card.index)
                cardObj.put("price", card.price)
                cardObj.putOpt("opening", card.opening)
                cardObj.putOpt("closing", card.closing)
                cardObj.put("isRestocked", card.isRestocked)
                cardObj.put("isPackFinished", card.isPackFinished)
                cardObj.putOpt("newPackOpening", card.newPackOpening)
                cardsArray.put(cardObj)
            }
            json.put("scratchCards", cardsArray)

            // Temperatures
            val temps = JSONObject()
            
            val amObj = JSONObject()
            amObj.put("freezer1", report.temperatures.am.freezer1)
            amObj.put("freezer2", report.temperatures.am.freezer2)
            amObj.put("chiller", report.temperatures.am.chiller)
            amObj.put("fridge1", report.temperatures.am.fridge1)
            amObj.put("fridge2", report.temperatures.am.fridge2)
            temps.put("am", amObj)

            val noonObj = JSONObject()
            noonObj.put("freezer1", report.temperatures.noon.freezer1)
            noonObj.put("freezer2", report.temperatures.noon.freezer2)
            noonObj.put("chiller", report.temperatures.noon.chiller)
            noonObj.put("fridge1", report.temperatures.noon.fridge1)
            noonObj.put("fridge2", report.temperatures.noon.fridge2)
            temps.put("noon", noonObj)

            val eveningObj = JSONObject()
            eveningObj.put("freezer1", report.temperatures.evening.freezer1)
            eveningObj.put("freezer2", report.temperatures.evening.freezer2)
            eveningObj.put("chiller", report.temperatures.evening.chiller)
            eveningObj.put("fridge1", report.temperatures.evening.fridge1)
            eveningObj.put("fridge2", report.temperatures.evening.fridge2)
            temps.put("evening", eveningObj)

            json.put("temperatures", temps)

            val file = File(context.filesDir, fileName)
            file.writeText(json.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadShiftReport(): ShiftReport {
        val file = File(context.filesDir, fileName)
        if (!file.exists()) return ShiftReport()

        return try {
            val jsonStr = file.readText()
            val json = JSONObject(jsonStr)

            // Staff
            val staffList = mutableListOf<StaffShift>()
            val staffArray = json.optJSONArray("staff")
            if (staffArray != null) {
                for (i in 0 until staffArray.length()) {
                    val obj = staffArray.getJSONObject(i)
                    staffList.add(
                        StaffShift(
                            id = obj.optInt("id"),
                            name = obj.optString("name"),
                            shiftStart = obj.optString("shiftStart"),
                            shiftEnd = obj.optString("shiftEnd")
                        )
                    )
                }
            } else {
                staffList.addAll(listOf(StaffShift(1), StaffShift(2), StaffShift(3)))
            }

            // Cards
            val cardList = mutableListOf<ScratchCard>()
            val cardArray = json.optJSONArray("scratchCards")
            if (cardArray != null) {
                for (i in 0 until cardArray.length()) {
                    val obj = cardArray.getJSONObject(i)
                    val index = obj.optInt("index")
                    val price = obj.optInt("price")
                    val opening = if (obj.has("opening") && !obj.isNull("opening")) obj.getInt("opening") else null
                    val closing = if (obj.has("closing") && !obj.isNull("closing")) obj.getInt("closing") else null
                    val isRestocked = obj.optBoolean("isRestocked", false)
                    val isPackFinished = obj.optBoolean("isPackFinished", false)
                    val newPackOpening = if (obj.has("newPackOpening") && !obj.isNull("newPackOpening")) obj.getInt("newPackOpening") else null
                    
                    cardList.add(ScratchCard(index, price, opening, closing, isRestocked, isPackFinished, newPackOpening))
                }
            } else {
                 cardList.addAll((1..20).map { ScratchCard(it, getPrice(it)) })
            }

            // Temps
            val tempsObj = json.optJSONObject("temperatures")
            val temps = if (tempsObj != null) {
                val amObj = tempsObj.optJSONObject("am")
                val amSet = if (amObj != null) TemperatureSet(
                    freezer1 = amObj.optString("freezer1"),
                    freezer2 = amObj.optString("freezer2"),
                    chiller = amObj.optString("chiller"),
                    fridge1 = amObj.optString("fridge1"),
                    fridge2 = amObj.optString("fridge2")
                ) else TemperatureSet()

                val noonObj = tempsObj.optJSONObject("noon")
                val noonSet = if (noonObj != null) TemperatureSet(
                    freezer1 = noonObj.optString("freezer1"),
                    freezer2 = noonObj.optString("freezer2"),
                    chiller = noonObj.optString("chiller"),
                    fridge1 = noonObj.optString("fridge1"),
                    fridge2 = noonObj.optString("fridge2")
                ) else TemperatureSet()

                val eveningObj = tempsObj.optJSONObject("evening")
                val eveningSet = if (eveningObj != null) TemperatureSet(
                    freezer1 = eveningObj.optString("freezer1"),
                    freezer2 = eveningObj.optString("freezer2"),
                    chiller = eveningObj.optString("chiller"),
                    fridge1 = eveningObj.optString("fridge1"),
                    fridge2 = eveningObj.optString("fridge2")
                ) else TemperatureSet()

                Temperatures(am = amSet, noon = noonSet, evening = eveningSet)
            } else {
                Temperatures()
            }

            ShiftReport(
                staff = if (staffList.isNotEmpty()) staffList else listOf(StaffShift(1), StaffShift(2), StaffShift(3)),
                scratchCards = if (cardList.isNotEmpty()) cardList else (1..20).map { ScratchCard(it, getPrice(it)) },
                temperatures = temps
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ShiftReport()
        }
    }
    
    fun clearData() {
        val file = File(context.filesDir, fileName)
        if (file.exists()) {
            file.delete()
        }
    }
    fun saveToHistory(report: ShiftReport) {
        try {
            val historyDir = File(context.filesDir, "history")
            if (!historyDir.exists()) historyDir.mkdirs()

            val timestamp = System.currentTimeMillis()
            val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", java.util.Locale.getDefault())
            val dateStr = dateFormat.format(java.util.Date(timestamp))
            val file = File(historyDir, "ShiftReport_$dateStr.json")
            
            val json = JSONObject()
            
             // Staff
            val staffArray = JSONArray()
            report.staff.forEach { staff ->
                val staffObj = JSONObject()
                staffObj.put("id", staff.id)
                staffObj.put("name", staff.name)
                staffObj.put("shiftStart", staff.shiftStart)
                staffObj.put("shiftEnd", staff.shiftEnd)
                staffArray.put(staffObj)
            }
            json.put("staff", staffArray)

            // Scratch Cards
            val cardsArray = JSONArray()
            report.scratchCards.forEach { card ->
                val cardObj = JSONObject()
                cardObj.put("index", card.index)
                cardObj.put("price", card.price)
                cardObj.putOpt("opening", card.opening)
                cardObj.putOpt("closing", card.closing)
                cardObj.put("isRestocked", card.isRestocked)
                cardObj.put("isPackFinished", card.isPackFinished)
                cardObj.putOpt("newPackOpening", card.newPackOpening)
                cardsArray.put(cardObj)
            }
            json.put("scratchCards", cardsArray)

            // Temperatures
            val temps = JSONObject()
            
            val amObj = JSONObject()
            amObj.put("freezer1", report.temperatures.am.freezer1)
            amObj.put("freezer2", report.temperatures.am.freezer2)
            amObj.put("chiller", report.temperatures.am.chiller)
            amObj.put("fridge1", report.temperatures.am.fridge1)
            amObj.put("fridge2", report.temperatures.am.fridge2)
            temps.put("am", amObj)

            val noonObj = JSONObject()
            noonObj.put("freezer1", report.temperatures.noon.freezer1)
            noonObj.put("freezer2", report.temperatures.noon.freezer2)
            noonObj.put("chiller", report.temperatures.noon.chiller)
            noonObj.put("fridge1", report.temperatures.noon.fridge1)
            noonObj.put("fridge2", report.temperatures.noon.fridge2)
            temps.put("noon", noonObj)

            val eveningObj = JSONObject()
            eveningObj.put("freezer1", report.temperatures.evening.freezer1)
            eveningObj.put("freezer2", report.temperatures.evening.freezer2)
            eveningObj.put("chiller", report.temperatures.evening.chiller)
            eveningObj.put("fridge1", report.temperatures.evening.fridge1)
            eveningObj.put("fridge2", report.temperatures.evening.fridge2)
            temps.put("evening", eveningObj)

            json.put("temperatures", temps)
            
            json.put("timestamp", timestamp)

            file.writeText(json.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteHistoryItem(file: File) {
        if (file.exists()) {
            file.delete()
        }
    }

    fun getHistoryList(): List<File> {
        val historyDir = File(context.filesDir, "history")
        return historyDir.listFiles()?.toList()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
    
    fun loadHistoryReport(file: File): ShiftReport {
        return try {
             val jsonStr = file.readText()
             val json = JSONObject(jsonStr)
             
            val staffList = mutableListOf<StaffShift>()
            val staffArray = json.optJSONArray("staff")
            if (staffArray != null) {
                for (i in 0 until staffArray.length()) {
                    val obj = staffArray.getJSONObject(i)
                    staffList.add(
                        StaffShift(
                            id = obj.optInt("id"),
                            name = obj.optString("name"),
                            shiftStart = obj.optString("shiftStart"),
                            shiftEnd = obj.optString("shiftEnd")
                        )
                    )
                }
            } else {
                staffList.addAll(listOf(StaffShift(1), StaffShift(2), StaffShift(3)))
            }

            val cardList = mutableListOf<ScratchCard>()
            val cardArray = json.optJSONArray("scratchCards")
            if (cardArray != null) {
                for (i in 0 until cardArray.length()) {
                    val obj = cardArray.getJSONObject(i)
                    val index = obj.optInt("index")
                    val price = obj.optInt("price")
                    val opening = if (obj.has("opening") && !obj.isNull("opening")) obj.getInt("opening") else null
                    val closing = if (obj.has("closing") && !obj.isNull("closing")) obj.getInt("closing") else null
                    val isRestocked = obj.optBoolean("isRestocked", false)
                    val isPackFinished = obj.optBoolean("isPackFinished", false)
                    val newPackOpening = if (obj.has("newPackOpening") && !obj.isNull("newPackOpening")) obj.getInt("newPackOpening") else null
                    
                    cardList.add(ScratchCard(index, price, opening, closing, isRestocked, isPackFinished, newPackOpening))
                }
            } else {
                 cardList.addAll((1..20).map { ScratchCard(it, getPrice(it)) })
            }

            val tempsObj = json.optJSONObject("temperatures")
            val temps = if (tempsObj != null) {
                val amObj = tempsObj.optJSONObject("am")
                val amSet = if (amObj != null) TemperatureSet(
                    freezer1 = amObj.optString("freezer1"),
                    freezer2 = amObj.optString("freezer2"),
                    chiller = amObj.optString("chiller"),
                    fridge1 = amObj.optString("fridge1"),
                    fridge2 = amObj.optString("fridge2")
                ) else TemperatureSet()

                val noonObj = tempsObj.optJSONObject("noon")
                val noonSet = if (noonObj != null) TemperatureSet(
                    freezer1 = noonObj.optString("freezer1"),
                    freezer2 = noonObj.optString("freezer2"),
                    chiller = noonObj.optString("chiller"),
                    fridge1 = noonObj.optString("fridge1"),
                    fridge2 = noonObj.optString("fridge2")
                ) else TemperatureSet()

                val eveningObj = tempsObj.optJSONObject("evening")
                val eveningSet = if (eveningObj != null) TemperatureSet(
                    freezer1 = eveningObj.optString("freezer1"),
                    freezer2 = eveningObj.optString("freezer2"),
                    chiller = eveningObj.optString("chiller"),
                    fridge1 = eveningObj.optString("fridge1"),
                    fridge2 = eveningObj.optString("fridge2")
                ) else TemperatureSet()

                Temperatures(am = amSet, noon = noonSet, evening = eveningSet)
            } else {
                Temperatures()
            }

            ShiftReport(
                staff = if (staffList.isNotEmpty()) staffList else listOf(StaffShift(1), StaffShift(2), StaffShift(3)),
                scratchCards = if (cardList.isNotEmpty()) cardList else (1..20).map { ScratchCard(it, getPrice(it)) },
                temperatures = temps
            )
        } catch(e: Exception) {
            ShiftReport()
        }
    }

}
