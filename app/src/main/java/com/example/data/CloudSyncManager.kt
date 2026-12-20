package com.example.data

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

data class SyncResult(
    val success: Boolean,
    val message: String,
    val insertedDaily: Int = 0,
    val insertedDecenal: Int = 0,
    val insertedReports: Int = 0,
    val insertedViscosimetros: Int = 0
)

object CloudSyncManager {
    private const val TAG = "CloudSyncManager"
    private const val PREFS_NAME = "CloudSyncPrefs"
    private const val KEY_LAST_SYNC = "last_sync_timestamp"
    private const val PREF_LAST_V50_ID = "last_used_v50_id"
    private const val PREF_LAST_V80_ID = "last_used_v80_id"

    @Synchronized
    fun syncAll(context: Context): SyncResult {
        Log.d(TAG, "Starting bi-directional cloud synchronization...")
        val dbHelper = AppDatabaseHelper(context)
        
        var success = true
        val errorMessages = mutableListOf<String>()
        
        var insertedDaily = 0
        var insertedDecenal = 0
        var insertedReports = 0
        var insertedViscosimetros = 0

        // 1. Sync custom viscosimeters (important to do first so they can be resolved)
        try {
            val responseVec = syncTable(
                endpoint = "custom_viscosimetros.json",
                getLocalItems = { dbHelper.getAllCustomViscosimetros() },
                getKey = { it.id },
                parseItem = { objStr ->
                    val obj = JSONObject(objStr)
                    Viscosimetro(
                        id = obj.getString("id"),
                        serie = obj.optString("serie", ""),
                        tempA = obj.optDouble("tempA", 0.0),
                        factorA1 = obj.optDouble("factorA1", 0.0),
                        factorA2 = obj.optDouble("factorA2", 0.0),
                        tempB = obj.optDouble("tempB", 0.0),
                        factorB1 = obj.optDouble("factorB1", 0.0),
                        factorB2 = obj.optDouble("factorB2", 0.0),
                        factor30c1 = obj.optDouble("factor30c1", 0.0),
                        factor30c2 = obj.optDouble("factor30c2", 0.0),
                        factor40c1 = obj.optDouble("factor40c1", 0.0),
                        factor40c2 = obj.optDouble("factor40c2", 0.0),
                        factor50c1 = obj.optDouble("factor50c1", 0.0),
                        factor50c2 = obj.optDouble("factor50c2", 0.0),
                        factor60c1 = obj.optDouble("factor60c1", 0.0),
                        factor60c2 = obj.optDouble("factor60c2", 0.0),
                        factor70c1 = obj.optDouble("factor70c1", 0.0),
                        factor70c2 = obj.optDouble("factor70c2", 0.0),
                        factor80c1 = obj.optDouble("factor80c1", 0.0),
                        factor80c2 = obj.optDouble("factor80c2", 0.0),
                        factor90c1 = obj.optDouble("factor90c1", 0.0),
                        factor90c2 = obj.optDouble("factor90c2", 0.0),
                        factor100c1 = obj.optDouble("factor100c1", 0.0),
                        factor100c2 = obj.optDouble("factor100c2", 0.0)
                    )
                },
                insertLocal = { item -> dbHelper.insertCustomViscosimetro(item) },
                toJson = { item ->
                    val obj = JSONObject()
                    obj.put("id", item.id)
                    obj.put("serie", item.serie)
                    obj.put("tempA", item.tempA)
                    obj.put("factorA1", item.factorA1)
                    obj.put("factorA2", item.factorA2)
                    obj.put("tempB", item.tempB)
                    obj.put("factorB1", item.factorB1)
                    obj.put("factorB2", item.factorB2)
                    obj.put("factor30c1", item.factor30c1)
                    obj.put("factor30c2", item.factor30c2)
                    obj.put("factor40c1", item.factor40c1)
                    obj.put("factor40c2", item.factor40c2)
                    obj.put("factor50c1", item.factor50c1)
                    obj.put("factor50c2", item.factor50c2)
                    obj.put("factor60c1", item.factor60c1)
                    obj.put("factor60c2", item.factor60c2)
                    obj.put("factor70c1", item.factor70c1)
                    obj.put("factor70c2", item.factor70c2)
                    obj.put("factor80c1", item.factor80c1)
                    obj.put("factor80c2", item.factor80c2)
                    obj.put("factor90c1", item.factor90c1)
                    obj.put("factor90c2", item.factor90c2)
                    obj.put("factor100c1", item.factor100c1)
                    obj.put("factor100c2", item.factor100c2)
                    obj.toString()
                }
            )
            insertedViscosimetros = responseVec.insertedCount
            if (!responseVec.success) {
                success = false
                errorMessages.add("Viscosímetros: ${responseVec.error}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing viscosímetros", e)
            success = false
            errorMessages.add("Viscosímetros: ${e.message}")
        }

        // 2. Sync daily experiments
        try {
            val responseVec = syncTable(
                endpoint = "daily.json",
                getLocalItems = { dbHelper.getAllRecords() },
                getKey = { "${it.fecha}_${it.tk}" },
                parseItem = { dbHelper.jsonToRecord(it) },
                insertLocal = { dbHelper.insertRecord(it.copy(id = 0L)) },
                toJson = { dbHelper.recordToJson(it) }
            )
            insertedDaily = responseVec.insertedCount
            if (!responseVec.success) {
                success = false
                errorMessages.add("Pruebas diarias: ${responseVec.error}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing daily experiments", e)
            success = false
            errorMessages.add("Pruebas diarias: ${e.message}")
        }

        // 3. Sync decenal experiments
        try {
            val responseVec = syncTable(
                endpoint = "decenal.json",
                getLocalItems = { dbHelper.getAllDecenalRecords() },
                getKey = { "${it.fecha}_${it.tk}" },
                parseItem = { dbHelper.jsonToRecord(it) },
                insertLocal = { dbHelper.insertDecenalRecord(it.copy(id = 0L)) },
                toJson = { dbHelper.recordToJson(it) }
            )
            insertedDecenal = responseVec.insertedCount
            if (!responseVec.success) {
                success = false
                errorMessages.add("Pruebas decenales: ${responseVec.error}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing decenal experiments", e)
            success = false
            errorMessages.add("Pruebas decenales: ${e.message}")
        }

        // 4. Sync comparison reports
        try {
            val responseVec = syncTable(
                endpoint = "reports.json",
                getLocalItems = { dbHelper.getAllDecenalComparisonReports() },
                getKey = { "${it.fecha}_${it.tk}" },
                parseItem = { dbHelper.jsonToReport(it) },
                insertLocal = { dbHelper.insertDecenalComparisonReport(it.copy(id = 0L)) },
                toJson = { dbHelper.reportToJson(it) }
            )
            insertedReports = responseVec.insertedCount
            if (!responseVec.success) {
                success = false
                errorMessages.add("Reportes: ${responseVec.error}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing comparison reports", e)
            success = false
            errorMessages.add("Reportes: ${e.message}")
        }

        // Apply preselection logic after successful sync
        try {
            inferAndSaveLastUsedViscosimeters(context, dbHelper)
        } catch (e: java.lang.Exception) {
            Log.e(TAG, "Error inferring last used viscosimètres", e)
        }

        if (success) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putLong(KEY_LAST_SYNC, System.currentTimeMillis()).apply()
            Log.i(TAG, "Cloud sync complete. Integrated Daily: $insertedDaily, Decenal: $insertedDecenal, Reports: $insertedReports, Viscosimeters: $insertedViscosimetros")
            return SyncResult(
                success = true,
                message = "Sincronización completada con éxito.",
                insertedDaily = insertedDaily,
                insertedDecenal = insertedDecenal,
                insertedReports = insertedReports,
                insertedViscosimetros = insertedViscosimetros
            )
        } else {
            val joinedErrors = errorMessages.joinToString(" | ")
            Log.e(TAG, "Sync failed with errors: $joinedErrors")
            return SyncResult(
                success = false,
                message = "Fallo la sincronización parcial: $joinedErrors",
                insertedDaily = insertedDaily,
                insertedDecenal = insertedDecenal,
                insertedReports = insertedReports,
                insertedViscosimetros = insertedViscosimetros
            )
        }
    }

    private data class SyncTableResult(
        val success: Boolean,
        val insertedCount: Int,
        val error: String? = null
    )

    /**
     * Generic bi-directional table sync helper
     */
    private fun <T> syncTable(
        endpoint: String,
        getLocalItems: () -> List<T>,
        getKey: (T) -> String,
        parseItem: (String) -> T,
        insertLocal: (T) -> Long,
        toJson: (T) -> String
    ): SyncTableResult {
        // A. Download from cloud
        val responseStr = FirebaseSyncHelper.downloadData(endpoint)
        val cloudItems = mutableListOf<T>()
        if (responseStr != null && responseStr.trim() != "null" && responseStr.trim().isNotEmpty()) {
            val trimmed = responseStr.trim()
            try {
                if (trimmed.startsWith("[")) {
                    val arr = JSONArray(trimmed)
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        cloudItems.add(parseItem(obj.toString()))
                    }
                } else if (trimmed.startsWith("{")) {
                    val root = JSONObject(trimmed)
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val child = root.getJSONObject(key)
                        cloudItems.add(parseItem(child.toString()))
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing downloaded string from $endpoint", e)
                return SyncTableResult(false, 0, "Error en parseo de datos: ${e.message}")
            }
        }

        // B. Get Local Items
        val localItems = getLocalItems()

        // C. Merge logic: Create a map keyed by unique signature (fecha+tk or id)
        val mergedMap = java.util.LinkedHashMap<String, T>()

        // 1. Add cloud items
        for (item in cloudItems) {
            val k = getKey(item)
            mergedMap[k] = item
        }

        // 2. Add local items, preserving local modifications / items
        val localKeys = localItems.map { getKey(it) }.toSet()
        for (item in localItems) {
            val k = getKey(item)
            // Local item takes precedence over cloud item for same key,
            // which prevents downloaded older fields overriding user's offline edits.
            mergedMap[k] = item
        }

        // D. Insert missing items into Local Database
        var insertedCount = 0
        for ((key, item) in mergedMap) {
            if (!localKeys.contains(key)) {
                try {
                    val newId = insertLocal(item)
                    if (newId != -1L) {
                        insertedCount++
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error inserting item with key $key to local DB from $endpoint", e)
                }
            }
        }

        // E. Upload merged complete list back to the cloud via PUT (or POST)
        val outArray = JSONArray()
        for (item in mergedMap.values) {
            try {
                val itemJsonStr = toJson(item)
                outArray.put(JSONObject(itemJsonStr))
            } catch (e: Exception) {
                Log.e(TAG, "Error toJSon for key ${getKey(item)}", e)
            }
        }

        val uploadRes = FirebaseSyncHelper.uploadData(endpoint, outArray.toString(), "PUT")
        if (!uploadRes.success) {
            val errMsg = uploadRes.errorMsg ?: "Error de red o conexión"
            return SyncTableResult(
                success = false,
                insertedCount = insertedCount,
                error = "Fallo al subir a $endpoint (Code: ${uploadRes.responseCode}): $errMsg"
            )
        }

        return SyncTableResult(true, insertedCount)
    }

    /**
     * Punto 3: Preselección Automatizada de Viscosímetros
     */
    fun inferAndSaveLastUsedViscosimeters(context: Context, database: AppDatabaseHelper) {
        val dailyRecords = database.getAllRecords()
        if (dailyRecords.isEmpty()) return

        // Take last record (highest ID or latest fecha)
        val lastRecord = dailyRecords.firstOrNull() ?: return // db is ORDER BY ID DESC so first is latest

        val t1Factor50 = lastRecord.t1Factor50
        val t1Factor80 = lastRecord.t1Factor80

        if (t1Factor50 == 0.0 || t1Factor80 == 0.0) return

        // Query both standard ones and custom ones
        val allViscosimetros = mutableListOf<Viscosimetro>()
        allViscosimetros.addAll(HydrocarbonData.viscosimetros)
        allViscosimetros.addAll(database.getAllCustomViscosimetros())

        // Find match for 50C
        val found50 = allViscosimetros.find {
            Math.abs(it.getFactor1(50.0) - t1Factor50) < 0.0001
        }

        // Find match for 80C
        val found80 = allViscosimetros.find {
            Math.abs(it.getFactor1(80.0) - t1Factor80) < 0.0001
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        
        if (found50 != null) {
            editor.putString(PREF_LAST_V50_ID, found50.id)
            Log.d(TAG, "Inferido viscosímetro de 50°C como: ${found50.id}")
        }
        if (found80 != null) {
            editor.putString(PREF_LAST_V80_ID, found80.id)
            Log.d(TAG, "Inferido viscosímetro de 80°C como: ${found80.id}")
        }
        editor.apply()
    }

    fun getLastUsedV50Id(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREF_LAST_V50_ID, null)
    }

    fun getLastUsedV80Id(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREF_LAST_V80_ID, null)
    }
    
    fun getLastSyncTime(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_LAST_SYNC, 0L)
    }
}
