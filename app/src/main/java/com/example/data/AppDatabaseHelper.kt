package com.example.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import org.json.JSONObject

data class DailyExperimentRecord(
    val id: Long = 0L,
    val fecha: String,
    val tk: String,
    val tempCObs: Double,
    val apiObs: Double,
    val api60f: Double,
    val ge60f: Double,
    val densidad15c: Double,
    // 50C Bath
    val t1Time50: Double,
    val t1Factor50: Double,
    val t1Result50: Double,
    val t2Time50: Double,
    val t2Factor50: Double,
    val t2Result50: Double,
    val prom50c: Double,
    // 80C Bath
    val t1Time80: Double,
    val t1Factor80: Double,
    val t1Result80: Double,
    val t2Time80: Double,
    val t2Factor80: Double,
    val t2Result80: Double,
    val prom80c: Double,
    // Walther Temperatures
    val reqTemp2_5E: Double,
    val reqTemp4_0E: Double,
    // Manual inputs
    val jPta: String,
    val op: String,
    val hora: String,
    val horaAmPm: String,
    val analista: String
)

data class DecenalComparisonReport(
    val id: Long = 0L,
    val fecha: String,
    val tk: String,
    val jPta: String,
    val op: String,
    val hora: String,
    val horaAmPm: String,
    val analista: String,
    
    // Muestra Diaria
    val dApi60f: Double,
    val dDens15c: Double,
    val dProm50c: Double,
    val dProm80c: Double,
    val dReqTemp2_5: Double,
    val dReqTemp4_0: Double,
    
    // Muestra Decenal
    val decApi60f: Double,
    val decDens15c: Double,
    val decProm50c: Double,
    val decProm80c: Double,
    val decReqTemp2_5: Double,
    val decReqTemp4_0: Double
)

data class TrashItem(
    val id: Long,
    val tipo: String, // "diaria", "decenal", "reporte"
    val fechaBorrado: Long, // timestamp
    val originalId: Long,
    val payload: String
)

class AppDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val TAG = "AppDatabaseHelper"
        private const val DATABASE_NAME = "hydrocarbon_experiments.db"
        private const val DATABASE_VERSION = 7

        private const val TABLE_NAME = "daily_experiments"
        private const val TABLE_DECENAL = "decenal_experiments"
        private const val TABLE_DECENAL_REPORTS = "decenal_comparison_reports"
        private const val TABLE_CUSTOM_VISCOSIMETROS = "custom_viscosimetros"
        
        private const val COLUMN_ID = "id"
        private const val COLUMN_FECHA = "fecha"
        private const val COLUMN_TK = "tk"
        private const val COLUMN_TEMP_C_OBS = "temp_c_obs"
        private const val COLUMN_API_OBS = "api_obs"
        private const val COLUMN_API_60F = "api_60f"
        private const val COLUMN_GE_60F = "ge_60f"
        private const val COLUMN_DENSIDAD_15C = "densidad_15c"
        
        // 50C
        private const val COLUMN_T1_TIME_50 = "t1_time_50"
        private const val COLUMN_T1_FACTOR_50 = "t1_factor_50"
        private const val COLUMN_T1_RESULT_50 = "t1_result_50"
        private const val COLUMN_T2_TIME_50 = "t2_time_50"
        private const val COLUMN_T2_FACTOR_50 = "t2_factor_50"
        private const val COLUMN_T2_RESULT_50 = "t2_result_50"
        private const val COLUMN_PROM_50C = "prom_50c"

        // 80C
        private const val COLUMN_T1_TIME_80 = "t1_time_80"
        private const val COLUMN_T1_FACTOR_80 = "t1_factor_80"
        private const val COLUMN_T1_RESULT_80 = "t1_result_80"
        private const val COLUMN_T2_TIME_80 = "t2_time_80"
        private const val COLUMN_T2_FACTOR_80 = "t2_factor_80"
        private const val COLUMN_T2_RESULT_80 = "t2_result_80"
        private const val COLUMN_PROM_80C = "prom_80c"

        // Walther
        private const val COLUMN_REQ_TEMP_2_5E = "req_temp_2_5e"
        private const val COLUMN_REQ_TEMP_4_0E = "req_temp_4_0e"

        // Manuals
        private const val COLUMN_J_PTA = "j_pta"
        private const val COLUMN_OP = "op"
        private const val COLUMN_HORA = "hora"
        private const val COLUMN_HORA_AM_PM = "hora_am_pm"
        private const val COLUMN_ANALISTA = "analista"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FECHA TEXT,
                $COLUMN_TK TEXT,
                $COLUMN_TEMP_C_OBS REAL,
                $COLUMN_API_OBS REAL,
                $COLUMN_API_60F REAL,
                $COLUMN_GE_60F REAL,
                $COLUMN_DENSIDAD_15C REAL,
                $COLUMN_T1_TIME_50 REAL,
                $COLUMN_T1_FACTOR_50 REAL,
                $COLUMN_T1_RESULT_50 REAL,
                $COLUMN_T2_TIME_50 REAL,
                $COLUMN_T2_FACTOR_50 REAL,
                $COLUMN_T2_RESULT_50 REAL,
                $COLUMN_PROM_50C REAL,
                $COLUMN_T1_TIME_80 REAL,
                $COLUMN_T1_FACTOR_80 REAL,
                $COLUMN_T1_RESULT_80 REAL,
                $COLUMN_T2_TIME_80 REAL,
                $COLUMN_T2_FACTOR_80 REAL,
                $COLUMN_T2_RESULT_80 REAL,
                $COLUMN_PROM_80C REAL,
                $COLUMN_REQ_TEMP_2_5E REAL,
                $COLUMN_REQ_TEMP_4_0E REAL,
                $COLUMN_J_PTA TEXT,
                $COLUMN_OP TEXT,
                $COLUMN_HORA TEXT,
                $COLUMN_HORA_AM_PM TEXT,
                $COLUMN_ANALISTA TEXT
            )
        """.trimIndent()
        
        val createDecenalQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_DECENAL (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FECHA TEXT,
                $COLUMN_TK TEXT,
                $COLUMN_TEMP_C_OBS REAL,
                $COLUMN_API_OBS REAL,
                $COLUMN_API_60F REAL,
                $COLUMN_GE_60F REAL,
                $COLUMN_DENSIDAD_15C REAL,
                $COLUMN_T1_TIME_50 REAL,
                $COLUMN_T1_FACTOR_50 REAL,
                $COLUMN_T1_RESULT_50 REAL,
                $COLUMN_T2_TIME_50 REAL,
                $COLUMN_T2_FACTOR_50 REAL,
                $COLUMN_T2_RESULT_50 REAL,
                $COLUMN_PROM_50C REAL,
                $COLUMN_T1_TIME_80 REAL,
                $COLUMN_T1_FACTOR_80 REAL,
                $COLUMN_T1_RESULT_80 REAL,
                $COLUMN_T2_TIME_80 REAL,
                $COLUMN_T2_FACTOR_80 REAL,
                $COLUMN_T2_RESULT_80 REAL,
                $COLUMN_PROM_80C REAL,
                $COLUMN_REQ_TEMP_2_5E REAL,
                $COLUMN_REQ_TEMP_4_0E REAL,
                $COLUMN_J_PTA TEXT,
                $COLUMN_OP TEXT,
                $COLUMN_HORA TEXT,
                $COLUMN_HORA_AM_PM TEXT,
                $COLUMN_ANALISTA TEXT
            )
        """.trimIndent()

        val createDecenalReportsQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_DECENAL_REPORTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                fecha TEXT,
                tk TEXT,
                j_pta TEXT,
                op TEXT,
                hora TEXT,
                hora_am_pm TEXT,
                analista TEXT,
                api_diario REAL,
                densidad_diaria REAL,
                prom50_diario REAL,
                prom80_diario REAL,
                temp25_diaria REAL,
                temp40_diaria REAL,
                api_decenal REAL,
                densidad_decenal REAL,
                prom50_decenal REAL,
                prom80_decenal REAL,
                temp25_decenal REAL,
                temp40_decenal REAL
            )
        """.trimIndent()

        val createCustomViscQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_CUSTOM_VISCOSIMETROS (
                id TEXT PRIMARY KEY,
                serie TEXT,
                temp_a REAL,
                factor_a1 REAL,
                factor_a2 REAL,
                temp_b REAL,
                factor_b1 REAL,
                factor_b2 REAL,
                factor_30c1 REAL,
                factor_30c2 REAL,
                factor_40c1 REAL,
                factor_40c2 REAL,
                factor_50c1 REAL,
                factor_50c2 REAL,
                factor_60c1 REAL,
                factor_60c2 REAL,
                factor_70c1 REAL,
                factor_70c2 REAL,
                factor_80c1 REAL,
                factor_80c2 REAL,
                factor_90c1 REAL,
                factor_90c2 REAL,
                factor_100c1 REAL,
                factor_100c2 REAL
            )
        """.trimIndent()

        try {
            db.execSQL(createTableQuery)
            db.execSQL(createDecenalQuery)
            db.execSQL(createDecenalReportsQuery)
            db.execSQL(createCustomViscQuery)
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS trash_bin (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    tipo TEXT,
                    fecha_borrado INTEGER,
                    original_id INTEGER,
                    payload TEXT
                )
            """.trimIndent())
            Log.d(TAG, "Tables created successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error creating tables", e)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE ${TABLE_NAME} ADD COLUMN temp_c_obs REAL DEFAULT 0.0")
            } catch (e: Exception) { Log.e(TAG, "Error adding column", e) }
        }
        if (oldVersion < 3) {
            try {
                val createDecenalQuery = """
                    CREATE TABLE IF NOT EXISTS $TABLE_DECENAL (
                        $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                        $COLUMN_FECHA TEXT,
                        $COLUMN_TK TEXT,
                        $COLUMN_TEMP_C_OBS REAL,
                        $COLUMN_API_OBS REAL,
                        $COLUMN_API_60F REAL,
                        $COLUMN_GE_60F REAL,
                        $COLUMN_DENSIDAD_15C REAL,
                        $COLUMN_T1_TIME_50 REAL,
                        $COLUMN_T1_FACTOR_50 REAL,
                        $COLUMN_T1_RESULT_50 REAL,
                        $COLUMN_T2_TIME_50 REAL,
                        $COLUMN_T2_FACTOR_50 REAL,
                        $COLUMN_T2_RESULT_50 REAL,
                        $COLUMN_PROM_50C REAL,
                        $COLUMN_T1_TIME_80 REAL,
                        $COLUMN_T1_FACTOR_80 REAL,
                        $COLUMN_T1_RESULT_80 REAL,
                        $COLUMN_T2_TIME_80 REAL,
                        $COLUMN_T2_FACTOR_80 REAL,
                        $COLUMN_T2_RESULT_80 REAL,
                        $COLUMN_PROM_80C REAL,
                        $COLUMN_REQ_TEMP_2_5E REAL,
                        $COLUMN_REQ_TEMP_4_0E REAL,
                        $COLUMN_J_PTA TEXT,
                        $COLUMN_OP TEXT,
                        $COLUMN_HORA TEXT,
                        $COLUMN_HORA_AM_PM TEXT,
                        $COLUMN_ANALISTA TEXT
                    )
                """.trimIndent()
                db.execSQL(createDecenalQuery)
            } catch (e: Exception) {
                Log.e(TAG, "Error migrating to v3", e)
            }
        }
        if (oldVersion < 4) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS $TABLE_DECENAL_REPORTS (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        fecha TEXT,
                        tk TEXT,
                        j_pta TEXT,
                        op TEXT,
                        hora TEXT,
                        hora_am_pm TEXT,
                        analista TEXT,
                        api_diario REAL,
                        densidad_diaria REAL,
                        prom50_diario REAL,
                        prom80_diario REAL,
                        temp25_diaria REAL,
                        temp40_diaria REAL,
                        api_decenal REAL,
                        densidad_decenal REAL,
                        prom50_decenal REAL,
                        prom80_decenal REAL,
                        temp25_decenal REAL,
                        temp40_decenal REAL
                    )
                """.trimIndent())
                Log.d(TAG, "Table $TABLE_DECENAL_REPORTS created in migration")
            } catch (e: Exception) {
                Log.e(TAG, "Error migrating to v4", e)
            }
        }
        if (oldVersion < 5) {
            try {
                val createCustomViscQuery = """
                    CREATE TABLE IF NOT EXISTS $TABLE_CUSTOM_VISCOSIMETROS (
                        id TEXT PRIMARY KEY,
                        serie TEXT,
                        factor_50c1 REAL,
                        factor_50c2 REAL,
                        factor_80c1 REAL,
                        factor_80c2 REAL
                    )
                """.trimIndent()
                db.execSQL(createCustomViscQuery)
                Log.d(TAG, "Table $TABLE_CUSTOM_VISCOSIMETROS created in migration to v5")
            } catch (e: Exception) {
                Log.e(TAG, "Error migrating to v5", e)
            }
        }
        if (oldVersion < 6) {
            try {
                db.execSQL("DROP TABLE IF EXISTS $TABLE_CUSTOM_VISCOSIMETROS")
                val createCustomViscQuery = """
                    CREATE TABLE IF NOT EXISTS $TABLE_CUSTOM_VISCOSIMETROS (
                        id TEXT PRIMARY KEY,
                        serie TEXT,
                        temp_a REAL,
                        factor_a1 REAL,
                        factor_a2 REAL,
                        temp_b REAL,
                        factor_b1 REAL,
                        factor_b2 REAL,
                        factor_30c1 REAL,
                        factor_30c2 REAL,
                        factor_40c1 REAL,
                        factor_40c2 REAL,
                        factor_50c1 REAL,
                        factor_50c2 REAL,
                        factor_60c1 REAL,
                        factor_60c2 REAL,
                        factor_70c1 REAL,
                        factor_70c2 REAL,
                        factor_80c1 REAL,
                        factor_80c2 REAL,
                        factor_90c1 REAL,
                        factor_90c2 REAL,
                        factor_100c1 REAL,
                        factor_100c2 REAL
                    )
                """.trimIndent()
                db.execSQL(createCustomViscQuery)
                Log.d(TAG, "Table $TABLE_CUSTOM_VISCOSIMETROS upgraded to v6")
            } catch (e: Exception) {
                Log.e(TAG, "Error migrating to v6", e)
            }
        }
        if (oldVersion < 7) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS trash_bin (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        tipo TEXT,
                        fecha_borrado INTEGER,
                        original_id INTEGER,
                        payload TEXT
                    )
                """.trimIndent())
                Log.d(TAG, "Table trash_bin created in migration to v7")
            } catch (e: Exception) {
                Log.e(TAG, "Error migrating to v7", e)
            }
        }
    }

    fun insertRecord(record: DailyExperimentRecord): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FECHA, record.fecha)
            put(COLUMN_TK, record.tk)
            put(COLUMN_TEMP_C_OBS, record.tempCObs)
            put(COLUMN_API_OBS, record.apiObs)
            put(COLUMN_API_60F, record.api60f)
            put(COLUMN_GE_60F, record.ge60f)
            put(COLUMN_DENSIDAD_15C, record.densidad15c)
            
            put(COLUMN_T1_TIME_50, record.t1Time50)
            put(COLUMN_T1_FACTOR_50, record.t1Factor50)
            put(COLUMN_T1_RESULT_50, record.t1Result50)
            put(COLUMN_T2_TIME_50, record.t2Time50)
            put(COLUMN_T2_FACTOR_50, record.t2Factor50)
            put(COLUMN_T2_RESULT_50, record.t2Result50)
            put(COLUMN_PROM_50C, record.prom50c)

            put(COLUMN_T1_TIME_80, record.t1Time80)
            put(COLUMN_T1_FACTOR_80, record.t1Factor80)
            put(COLUMN_T1_RESULT_80, record.t1Result80)
            put(COLUMN_T2_TIME_80, record.t2Time80)
            put(COLUMN_T2_FACTOR_80, record.t2Factor80)
            put(COLUMN_T2_RESULT_80, record.t2Result80)
            put(COLUMN_PROM_80C, record.prom80c)

            put(COLUMN_REQ_TEMP_2_5E, record.reqTemp2_5E)
            put(COLUMN_REQ_TEMP_4_0E, record.reqTemp4_0E)

            put(COLUMN_J_PTA, record.jPta)
            put(COLUMN_OP, record.op)
            put(COLUMN_HORA, record.hora)
            put(COLUMN_HORA_AM_PM, record.horaAmPm)
            put(COLUMN_ANALISTA, record.analista)
        }
        val id = db.insert(TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun getAllRecords(): List<DailyExperimentRecord> {
        val list = mutableListOf<DailyExperimentRecord>()
        val query = "SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_ID DESC"
        val db = this.readableDatabase
        val cursor = db.rawQuery(query, null)
        try {
            if (cursor.moveToFirst()) {
                do {
                    val record = DailyExperimentRecord(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                        tk = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TK)),
                        tempCObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TEMP_C_OBS)),
                        apiObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_OBS)),
                        api60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_60F)),
                        ge60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_GE_60F)),
                        densidad15c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_DENSIDAD_15C)),
                        
                        t1Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_50)),
                        t1Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_50)),
                        t1Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_50)),
                        t2Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_50)),
                        t2Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_50)),
                        t2Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_50)),
                        prom50c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_50C)),

                        t1Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_80)),
                        t1Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_80)),
                        t1Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_80)),
                        t2Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_80)),
                        t2Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_80)),
                        t2Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_80)),
                        prom80c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_80C)),

                        reqTemp2_5E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_2_5E)),
                        reqTemp4_0E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_4_0E)),

                        jPta = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_J_PTA)),
                        op = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OP)),
                        hora = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA)),
                        horaAmPm = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA_AM_PM)),
                        analista = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANALISTA))
                    )
                    list.add(record)
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading daily experiments", e)
        } finally {
            cursor.close()
            db.close()
        }
        return list
    }

    fun deleteRecord(id: Long): Boolean {
        val db = this.writableDatabase
        val count = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return count > 0
    }

    fun insertDecenalRecord(record: DailyExperimentRecord): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FECHA, record.fecha)
            put(COLUMN_TK, record.tk)
            put(COLUMN_TEMP_C_OBS, record.tempCObs)
            put(COLUMN_API_OBS, record.apiObs)
            put(COLUMN_API_60F, record.api60f)
            put(COLUMN_GE_60F, record.ge60f)
            put(COLUMN_DENSIDAD_15C, record.densidad15c)
            
            put(COLUMN_T1_TIME_50, record.t1Time50)
            put(COLUMN_T1_FACTOR_50, record.t1Factor50)
            put(COLUMN_T1_RESULT_50, record.t1Result50)
            put(COLUMN_T2_TIME_50, record.t2Time50)
            put(COLUMN_T2_FACTOR_50, record.t2Factor50)
            put(COLUMN_T2_RESULT_50, record.t2Result50)
            put(COLUMN_PROM_50C, record.prom50c)

            put(COLUMN_T1_TIME_80, record.t1Time80)
            put(COLUMN_T1_FACTOR_80, record.t1Factor80)
            put(COLUMN_T1_RESULT_80, record.t1Result80)
            put(COLUMN_T2_TIME_80, record.t2Time80)
            put(COLUMN_T2_FACTOR_80, record.t2Factor80)
            put(COLUMN_T2_RESULT_80, record.t2Result80)
            put(COLUMN_PROM_80C, record.prom80c)

            put(COLUMN_REQ_TEMP_2_5E, record.reqTemp2_5E)
            put(COLUMN_REQ_TEMP_4_0E, record.reqTemp4_0E)

            put(COLUMN_J_PTA, record.jPta)
            put(COLUMN_OP, record.op)
            put(COLUMN_HORA, record.hora)
            put(COLUMN_HORA_AM_PM, record.horaAmPm)
            put(COLUMN_ANALISTA, record.analista)
        }
        val id = db.insert(TABLE_DECENAL, null, values)
        db.close()
        return id
    }

    fun getAllDecenalRecords(): List<DailyExperimentRecord> {
        val list = mutableListOf<DailyExperimentRecord>()
        val query = "SELECT * FROM $TABLE_DECENAL ORDER BY $COLUMN_ID DESC"
        val db = this.readableDatabase
        val cursor = db.rawQuery(query, null)
        try {
            if (cursor.moveToFirst()) {
                do {
                    val record = DailyExperimentRecord(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                        tk = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TK)),
                        tempCObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TEMP_C_OBS)),
                        apiObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_OBS)),
                        api60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_60F)),
                        ge60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_GE_60F)),
                        densidad15c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_DENSIDAD_15C)),
                        
                        t1Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_50)),
                        t1Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_50)),
                        t1Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_50)),
                        t2Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_50)),
                        t2Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_50)),
                        t2Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_50)),
                        prom50c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_50C)),

                        t1Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_80)),
                        t1Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_80)),
                        t1Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_80)),
                        t2Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_80)),
                        t2Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_80)),
                        t2Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_80)),
                        prom80c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_80C)),

                        reqTemp2_5E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_2_5E)),
                        reqTemp4_0E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_4_0E)),

                        jPta = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_J_PTA)),
                        op = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OP)),
                        hora = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA)),
                        horaAmPm = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA_AM_PM)),
                        analista = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANALISTA))
                    )
                    list.add(record)
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading decenal experiments", e)
        } finally {
            cursor.close()
            db.close()
        }
        return list
    }

    fun deleteDecenalRecord(id: Long): Boolean {
        val db = this.writableDatabase
        val count = db.delete(TABLE_DECENAL, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return count > 0
    }

    fun insertDecenalComparisonReport(report: DecenalComparisonReport): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("fecha", report.fecha)
            put("tk", report.tk)
            put("j_pta", report.jPta)
            put("op", report.op)
            put("hora", report.hora)
            put("hora_am_pm", report.horaAmPm)
            put("analista", report.analista)
            
            put("api_diario", report.dApi60f)
            put("densidad_diaria", report.dDens15c)
            put("prom50_diario", report.dProm50c)
            put("prom80_diario", report.dProm80c)
            put("temp25_diaria", report.dReqTemp2_5)
            put("temp40_diaria", report.dReqTemp4_0)
            
            put("api_decenal", report.decApi60f)
            put("densidad_decenal", report.decDens15c)
            put("prom50_decenal", report.decProm50c)
            put("prom80_decenal", report.decProm80c)
            put("temp25_decenal", report.decReqTemp2_5)
            put("temp40_decenal", report.decReqTemp4_0)
        }
        val id = db.insert(TABLE_DECENAL_REPORTS, null, values)
        db.close()
        return id
    }

    fun getAllDecenalComparisonReports(): List<DecenalComparisonReport> {
        val list = mutableListOf<DecenalComparisonReport>()
        val query = "SELECT * FROM $TABLE_DECENAL_REPORTS ORDER BY id DESC"
        val db = this.readableDatabase
        val cursor = db.rawQuery(query, null)
        try {
            if (cursor.moveToFirst()) {
                do {
                    val report = DecenalComparisonReport(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                        tk = cursor.getString(cursor.getColumnIndexOrThrow("tk")),
                        jPta = cursor.getString(cursor.getColumnIndexOrThrow("j_pta")),
                        op = cursor.getString(cursor.getColumnIndexOrThrow("op")),
                        hora = cursor.getString(cursor.getColumnIndexOrThrow("hora")),
                        horaAmPm = cursor.getString(cursor.getColumnIndexOrThrow("hora_am_pm")),
                        analista = cursor.getString(cursor.getColumnIndexOrThrow("analista")),
                        
                        dApi60f = cursor.getDouble(cursor.getColumnIndexOrThrow("api_diario")),
                        dDens15c = cursor.getDouble(cursor.getColumnIndexOrThrow("densidad_diaria")),
                        dProm50c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom50_diario")),
                        dProm80c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom80_diario")),
                        dReqTemp2_5 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp25_diaria")),
                        dReqTemp4_0 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp40_diaria")),
                        
                        decApi60f = cursor.getDouble(cursor.getColumnIndexOrThrow("api_decenal")),
                        decDens15c = cursor.getDouble(cursor.getColumnIndexOrThrow("densidad_decenal")),
                        decProm50c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom50_decenal")),
                        decProm80c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom80_decenal")),
                        decReqTemp2_5 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp25_decenal")),
                        decReqTemp4_0 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp40_decenal"))
                    )
                    list.add(report)
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            Log.e("AppDatabaseHelper", "Error reading decenal comparison reports", e)
        } finally {
            cursor.close()
            db.close()
        }
        return list
    }

    fun deleteDecenalComparisonReport(id: Long): Boolean {
        val db = this.writableDatabase
        val count = db.delete(TABLE_DECENAL_REPORTS, "id = ?", arrayOf(id.toString()))
        db.close()
        return count > 0
    }

    fun insertCustomViscosimetro(visc: Viscosimetro): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id", visc.id)
            put("serie", visc.serie)
            put("temp_a", visc.tempA)
            put("factor_a1", visc.factorA1)
            put("factor_a2", visc.factorA2)
            put("temp_b", visc.tempB)
            put("factor_b1", visc.factorB1)
            put("factor_b2", visc.factorB2)
            put("factor_30c1", visc.factor30c1)
            put("factor_30c2", visc.factor30c2)
            put("factor_40c1", visc.factor40c1)
            put("factor_40c2", visc.factor40c2)
            put("factor_50c1", visc.factor50c1)
            put("factor_50c2", visc.factor50c2)
            put("factor_60c1", visc.factor60c1)
            put("factor_60c2", visc.factor60c2)
            put("factor_70c1", visc.factor70c1)
            put("factor_70c2", visc.factor70c2)
            put("factor_80c1", visc.factor80c1)
            put("factor_80c2", visc.factor80c2)
            put("factor_90c1", visc.factor90c1)
            put("factor_90c2", visc.factor90c2)
            put("factor_100c1", visc.factor100c1)
            put("factor_100c2", visc.factor100c2)
        }
        val result = db.insertWithOnConflict(TABLE_CUSTOM_VISCOSIMETROS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
        return result
    }

    fun getAllCustomViscosimetros(): List<Viscosimetro> {
        val list = mutableListOf<Viscosimetro>()
        val query = "SELECT * FROM $TABLE_CUSTOM_VISCOSIMETROS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(query, null)
        try {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getString(cursor.getColumnIndexOrThrow("id"))
                    val serie = cursor.getString(cursor.getColumnIndexOrThrow("serie"))
                    val tempA = cursor.getDouble(cursor.getColumnIndexOrThrow("temp_a"))
                    val factorA1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_a1"))
                    val factorA2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_a2"))
                    val tempB = cursor.getDouble(cursor.getColumnIndexOrThrow("temp_b"))
                    val factorB1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_b1"))
                    val factorB2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_b2"))
                    val f30c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_30c1"))
                    val f30c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_30c2"))
                    val f40c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_40c1"))
                    val f40c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_40c2"))
                    val f50c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_50c1"))
                    val f50c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_50c2"))
                    val f60c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_60c1"))
                    val f60c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_60c2"))
                    val f70c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_70c1"))
                    val f70c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_70c2"))
                    val f80c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_80c1"))
                    val f80c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_80c2"))
                    val f90c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_90c1"))
                    val f90c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_90c2"))
                    val f100c1 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_100c1"))
                    val f100c2 = cursor.getDouble(cursor.getColumnIndexOrThrow("factor_100c2"))

                    list.add(
                        Viscosimetro(
                            id = id,
                            serie = serie,
                            tempA = tempA,
                            factorA1 = factorA1,
                            factorA2 = factorA2,
                            tempB = tempB,
                            factorB1 = factorB1,
                            factorB2 = factorB2,
                            factor30c1 = f30c1,
                            factor30c2 = f30c2,
                            factor40c1 = f40c1,
                            factor40c2 = f40c2,
                            factor50c1 = f50c1,
                            factor50c2 = f50c2,
                            factor60c1 = f60c1,
                            factor60c2 = f60c2,
                            factor70c1 = f70c1,
                            factor70c2 = f70c2,
                            factor80c1 = f80c1,
                            factor80c2 = f80c2,
                            factor90c1 = f90c1,
                            factor90c2 = f90c2,
                            factor100c1 = f100c1,
                            factor100c2 = f100c2
                        )
                    )
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            Log.e("AppDatabaseHelper", "Error reading custom viscosimeters", e)
        } finally {
            cursor.close()
            db.close()
        }
        return list
    }

    fun deleteCustomViscosimetro(id: String): Boolean {
        val db = this.writableDatabase
        val count = db.delete(TABLE_CUSTOM_VISCOSIMETROS, "id = ?", arrayOf(id))
        db.close()
        return count > 0
    }

    fun recordToJson(record: DailyExperimentRecord): String {
        val obj = JSONObject()
        obj.put("id", record.id)
        obj.put("fecha", record.fecha)
        obj.put("tk", record.tk)
        obj.put("tempCObs", record.tempCObs)
        obj.put("apiObs", record.apiObs)
        obj.put("api60f", record.api60f)
        obj.put("ge60f", record.ge60f)
        obj.put("densidad15c", record.densidad15c)
        obj.put("t1Time50", record.t1Time50)
        obj.put("t1Factor50", record.t1Factor50)
        obj.put("t1Result50", record.t1Result50)
        obj.put("t2Time50", record.t2Time50)
        obj.put("t2Factor50", record.t2Factor50)
        obj.put("t2Result50", record.t2Result50)
        obj.put("prom50c", record.prom50c)
        obj.put("t1Time80", record.t1Time80)
        obj.put("t1Factor80", record.t1Factor80)
        obj.put("t1Result80", record.t1Result80)
        obj.put("t2Time80", record.t2Time80)
        obj.put("t2Factor80", record.t2Factor80)
        obj.put("t2Result80", record.t2Result80)
        obj.put("prom80c", record.prom80c)
        obj.put("reqTemp2_5E", record.reqTemp2_5E)
        obj.put("reqTemp4_0E", record.reqTemp4_0E)
        obj.put("jPta", record.jPta)
        obj.put("op", record.op)
        obj.put("hora", record.hora)
        obj.put("horaAmPm", record.horaAmPm)
        obj.put("analista", record.analista)
        return obj.toString()
    }

    fun jsonToRecord(jsonStr: String): DailyExperimentRecord {
        val obj = JSONObject(jsonStr)
        return DailyExperimentRecord(
            id = obj.optLong("id", 0L),
            fecha = obj.optString("fecha", ""),
            tk = obj.optString("tk", ""),
            tempCObs = obj.optDouble("tempCObs", 0.0),
            apiObs = obj.optDouble("apiObs", 0.0),
            api60f = obj.optDouble("api60f", 0.0),
            ge60f = obj.optDouble("ge60f", 0.0),
            densidad15c = obj.optDouble("densidad15c", 0.0),
            t1Time50 = obj.optDouble("t1Time50", 0.0),
            t1Factor50 = obj.optDouble("t1Factor50", 0.0),
            t1Result50 = obj.optDouble("t1Result50", 0.0),
            t2Time50 = obj.optDouble("t2Time50", 0.0),
            t2Factor50 = obj.optDouble("t2Factor50", 0.0),
            t2Result50 = obj.optDouble("t2Result50", 0.0),
            prom50c = obj.optDouble("prom50c", 0.0),
            t1Time80 = obj.optDouble("t1Time80", 0.0),
            t1Factor80 = obj.optDouble("t1Factor80", 0.0),
            t1Result80 = obj.optDouble("t1Result80", 0.0),
            t2Time80 = obj.optDouble("t2Time80", 0.0),
            t2Factor80 = obj.optDouble("t2Factor80", 0.0),
            t2Result80 = obj.optDouble("t2Result80", 0.0),
            prom80c = obj.optDouble("prom80c", 0.0),
            reqTemp2_5E = obj.optDouble("reqTemp2_5E", 0.0),
            reqTemp4_0E = obj.optDouble("reqTemp4_0E", 0.0),
            jPta = obj.optString("jPta", ""),
            op = obj.optString("op", ""),
            hora = obj.optString("hora", ""),
            horaAmPm = obj.optString("horaAmPm", ""),
            analista = obj.optString("analista", "")
        )
    }

    fun reportToJson(report: DecenalComparisonReport): String {
        val obj = JSONObject()
        obj.put("id", report.id)
        obj.put("fecha", report.fecha)
        obj.put("tk", report.tk)
        obj.put("jPta", report.jPta)
        obj.put("op", report.op)
        obj.put("hora", report.hora)
        obj.put("horaAmPm", report.horaAmPm)
        obj.put("analista", report.analista)
        obj.put("dApi60f", report.dApi60f)
        obj.put("dDens15c", report.dDens15c)
        obj.put("dProm50c", report.dProm50c)
        obj.put("dProm80c", report.dProm80c)
        obj.put("dReqTemp2_5", report.dReqTemp2_5)
        obj.put("dReqTemp4_0", report.dReqTemp4_0)
        obj.put("decApi60f", report.decApi60f)
        obj.put("decDens15c", report.decDens15c)
        obj.put("decProm50c", report.decProm50c)
        obj.put("decProm80c", report.decProm80c)
        obj.put("decReqTemp2_5", report.decReqTemp2_5)
        obj.put("decReqTemp4_0", report.decReqTemp4_0)
        return obj.toString()
    }

    fun jsonToReport(jsonStr: String): DecenalComparisonReport {
        val obj = JSONObject(jsonStr)
        return DecenalComparisonReport(
            id = obj.optLong("id", 0L),
            fecha = obj.optString("fecha", ""),
            tk = obj.optString("tk", ""),
            jPta = obj.optString("jPta", ""),
            op = obj.optString("op", ""),
            hora = obj.optString("hora", ""),
            horaAmPm = obj.optString("horaAmPm", ""),
            analista = obj.optString("analista", ""),
            dApi60f = obj.optDouble("dApi60f", 0.0),
            dDens15c = obj.optDouble("dDens15c", 0.0),
            dProm50c = obj.optDouble("dProm50c", 0.0),
            dProm80c = obj.optDouble("dProm80c", 0.0),
            dReqTemp2_5 = obj.optDouble("dReqTemp2_5", 0.0),
            dReqTemp4_0 = obj.optDouble("dReqTemp4_0", 0.0),
            decApi60f = obj.optDouble("decApi60f", 0.0),
            decDens15c = obj.optDouble("decDens15c", 0.0),
            decProm50c = obj.optDouble("decProm50c", 0.0),
            decProm80c = obj.optDouble("decProm80c", 0.0),
            decReqTemp2_5 = obj.optDouble("decReqTemp2_5", 0.0),
            decReqTemp4_0 = obj.optDouble("decReqTemp4_0", 0.0)
        )
    }

    fun getRecordById(id: Long): DailyExperimentRecord? {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(id.toString()))
        var item: DailyExperimentRecord? = null
        try {
            if (cursor.moveToFirst()) {
                item = DailyExperimentRecord(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                    tk = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TK)),
                    tempCObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TEMP_C_OBS)),
                    apiObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_OBS)),
                    api60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_60F)),
                    ge60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_GE_60F)),
                    densidad15c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_DENSIDAD_15C)),
                    t1Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_50)),
                    t1Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_50)),
                    t1Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_50)),
                    t2Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_50)),
                    t2Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_50)),
                    t2Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_50)),
                    prom50c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_50C)),
                    t1Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_80)),
                    t1Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_80)),
                    t1Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_80)),
                    t2Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_80)),
                    t2Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_80)),
                    t2Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_80)),
                    prom80c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_80C)),
                    reqTemp2_5E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_2_5E)),
                    reqTemp4_0E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_4_0E)),
                    jPta = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_J_PTA)),
                    op = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OP)),
                    hora = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA)),
                    horaAmPm = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA_AM_PM)),
                    analista = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANALISTA))
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getRecordById", e)
        } finally {
            cursor.close()
        }
        return item
    }

    fun getDecenalRecordById(id: Long): DailyExperimentRecord? {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_DECENAL WHERE $COLUMN_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(id.toString()))
        var item: DailyExperimentRecord? = null
        try {
            if (cursor.moveToFirst()) {
                item = DailyExperimentRecord(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                    tk = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TK)),
                    tempCObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TEMP_C_OBS)),
                    apiObs = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_OBS)),
                    api60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_API_60F)),
                    ge60f = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_GE_60F)),
                    densidad15c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_DENSIDAD_15C)),
                    t1Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_50)),
                    t1Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_50)),
                    t1Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_50)),
                    t2Time50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_50)),
                    t2Factor50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_50)),
                    t2Result50 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_50)),
                    prom50c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_50C)),
                    t1Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_TIME_80)),
                    t1Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_FACTOR_80)),
                    t1Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T1_RESULT_80)),
                    t2Time80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_TIME_80)),
                    t2Factor80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_FACTOR_80)),
                    t2Result80 = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_T2_RESULT_80)),
                    prom80c = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROM_80C)),
                    reqTemp2_5E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_2_5E)),
                    reqTemp4_0E = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REQ_TEMP_4_0E)),
                    jPta = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_J_PTA)),
                    op = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OP)),
                    hora = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA)),
                    horaAmPm = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA_AM_PM)),
                    analista = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANALISTA))
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getDecenalRecordById", e)
        } finally {
            cursor.close()
        }
        return item
    }

    fun getDecenalComparisonReportById(id: Long): DecenalComparisonReport? {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_DECENAL_REPORTS WHERE id = ?"
        val cursor = db.rawQuery(query, arrayOf(id.toString()))
        var item: DecenalComparisonReport? = null
        try {
            if (cursor.moveToFirst()) {
                item = DecenalComparisonReport(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                    tk = cursor.getString(cursor.getColumnIndexOrThrow("tk")),
                    jPta = cursor.getString(cursor.getColumnIndexOrThrow("j_pta")),
                    op = cursor.getString(cursor.getColumnIndexOrThrow("op")),
                    hora = cursor.getString(cursor.getColumnIndexOrThrow("hora")),
                    horaAmPm = cursor.getString(cursor.getColumnIndexOrThrow("hora_am_pm")),
                    analista = cursor.getString(cursor.getColumnIndexOrThrow("analista")),
                    dApi60f = cursor.getDouble(cursor.getColumnIndexOrThrow("api_diario")),
                    dDens15c = cursor.getDouble(cursor.getColumnIndexOrThrow("densidad_diaria")),
                    dProm50c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom50_diario")),
                    dProm80c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom80_diario")),
                    dReqTemp2_5 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp25_diaria")),
                    dReqTemp4_0 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp40_diaria")),
                    decApi60f = cursor.getDouble(cursor.getColumnIndexOrThrow("api_decenal")),
                    decDens15c = cursor.getDouble(cursor.getColumnIndexOrThrow("densidad_decenal")),
                    decProm50c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom50_decenal")),
                    decProm80c = cursor.getDouble(cursor.getColumnIndexOrThrow("prom80_decenal")),
                    decReqTemp2_5 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp25_decenal")),
                    decReqTemp4_0 = cursor.getDouble(cursor.getColumnIndexOrThrow("temp40_decenal"))
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getDecenalComparisonReportById", e)
        } finally {
            cursor.close()
        }
        return item
    }

    fun moveToTrash(id: Long, tipo: String): Boolean {
        var success = false
        try {
            val payload: String? = when (tipo) {
                "diaria" -> {
                    val record = getRecordById(id)
                    if (record != null) recordToJson(record) else null
                }
                "decenal" -> {
                    val record = getDecenalRecordById(id)
                    if (record != null) recordToJson(record) else null
                }
                "reporte" -> {
                    val report = getDecenalComparisonReportById(id)
                    if (report != null) reportToJson(report) else null
                }
                else -> null
            }
            if (payload != null) {
                val db = this.writableDatabase
                val cv = ContentValues().apply {
                    put("tipo", tipo)
                    put("fecha_borrado", System.currentTimeMillis())
                    put("original_id", id)
                    put("payload", payload)
                }
                val trashId = db.insert("trash_bin", null, cv)
                if (trashId != -1L) {
                    when (tipo) {
                        "diaria" -> db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
                        "decenal" -> db.delete(TABLE_DECENAL, "$COLUMN_ID = ?", arrayOf(id.toString()))
                        "reporte" -> db.delete(TABLE_DECENAL_REPORTS, "id = ?", arrayOf(id.toString()))
                    }
                    success = true
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error moving to trash", e)
        }
        return success
    }

    fun restoreFromTrash(trashId: Long): Boolean {
        val db = this.writableDatabase
        var success = false
        val cursor = db.rawQuery("SELECT * FROM trash_bin WHERE id = ?", arrayOf(trashId.toString()))
        try {
            if (cursor.moveToFirst()) {
                val tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"))
                val payload = cursor.getString(cursor.getColumnIndexOrThrow("payload"))
                when (tipo) {
                    "diaria" -> {
                        val record = jsonToRecord(payload)
                        val cv = ContentValues().apply {
                            put(COLUMN_FECHA, record.fecha)
                            put(COLUMN_TK, record.tk)
                            put(COLUMN_TEMP_C_OBS, record.tempCObs)
                            put(COLUMN_API_OBS, record.apiObs)
                            put(COLUMN_API_60F, record.api60f)
                            put(COLUMN_GE_60F, record.ge60f)
                            put(COLUMN_DENSIDAD_15C, record.densidad15c)
                            put(COLUMN_T1_TIME_50, record.t1Time50)
                            put(COLUMN_T1_FACTOR_50, record.t1Factor50)
                            put(COLUMN_T1_RESULT_50, record.t1Result50)
                            put(COLUMN_T2_TIME_50, record.t2Time50)
                            put(COLUMN_T2_FACTOR_50, record.t2Factor50)
                            put(COLUMN_T2_RESULT_50, record.t2Result50)
                            put(COLUMN_PROM_50C, record.prom50c)
                            put(COLUMN_T1_TIME_80, record.t1Time80)
                            put(COLUMN_T1_FACTOR_80, record.t1Factor80)
                            put(COLUMN_T1_RESULT_80, record.t1Result80)
                            put(COLUMN_T2_TIME_80, record.t2Time80)
                            put(COLUMN_T2_FACTOR_80, record.t2Factor80)
                            put(COLUMN_T2_RESULT_80, record.t2Result80)
                            put(COLUMN_PROM_80C, record.prom80c)
                            put(COLUMN_REQ_TEMP_2_5E, record.reqTemp2_5E)
                            put(COLUMN_REQ_TEMP_4_0E, record.reqTemp4_0E)
                            put(COLUMN_J_PTA, record.jPta)
                            put(COLUMN_OP, record.op)
                            put(COLUMN_HORA, record.hora)
                            put(COLUMN_HORA_AM_PM, record.horaAmPm)
                            put(COLUMN_ANALISTA, record.analista)
                        }
                        db.insert(TABLE_NAME, null, cv)
                    }
                    "decenal" -> {
                        val record = jsonToRecord(payload)
                        val cv = ContentValues().apply {
                            put(COLUMN_FECHA, record.fecha)
                            put(COLUMN_TK, record.tk)
                            put(COLUMN_TEMP_C_OBS, record.tempCObs)
                            put(COLUMN_API_OBS, record.apiObs)
                            put(COLUMN_API_60F, record.api60f)
                            put(COLUMN_GE_60F, record.ge60f)
                            put(COLUMN_DENSIDAD_15C, record.densidad15c)
                            put(COLUMN_T1_TIME_50, record.t1Time50)
                            put(COLUMN_T1_FACTOR_50, record.t1Factor50)
                            put(COLUMN_T1_RESULT_50, record.t1Result50)
                            put(COLUMN_T2_TIME_50, record.t2Time50)
                            put(COLUMN_T2_FACTOR_50, record.t2Factor50)
                            put(COLUMN_T2_RESULT_50, record.t2Result50)
                            put(COLUMN_PROM_50C, record.prom50c)
                            put(COLUMN_T1_TIME_80, record.t1Time80)
                            put(COLUMN_T1_FACTOR_80, record.t1Factor80)
                            put(COLUMN_T1_RESULT_80, record.t1Result80)
                            put(COLUMN_T2_TIME_80, record.t2Time80)
                            put(COLUMN_T2_FACTOR_80, record.t2Factor80)
                            put(COLUMN_T2_RESULT_80, record.t2Result80)
                            put(COLUMN_PROM_80C, record.prom80c)
                            put(COLUMN_REQ_TEMP_2_5E, record.reqTemp2_5E)
                            put(COLUMN_REQ_TEMP_4_0E, record.reqTemp4_0E)
                            put(COLUMN_J_PTA, record.jPta)
                            put(COLUMN_OP, record.op)
                            put(COLUMN_HORA, record.hora)
                            put(COLUMN_HORA_AM_PM, record.horaAmPm)
                            put(COLUMN_ANALISTA, record.analista)
                        }
                        db.insert(TABLE_DECENAL, null, cv)
                    }
                    "reporte" -> {
                        val report = jsonToReport(payload)
                        val cv = ContentValues().apply {
                            put("fecha", report.fecha)
                            put("tk", report.tk)
                            put("j_pta", report.jPta)
                            put("op", report.op)
                            put("hora", report.hora)
                            put("hora_am_pm", report.horaAmPm)
                            put("analista", report.analista)
                            put("api_diario", report.dApi60f)
                            put("densidad_diaria", report.dDens15c)
                            put("prom50_diario", report.dProm50c)
                            put("prom80_diario", report.dProm80c)
                            put("temp25_diaria", report.dReqTemp2_5)
                            put("temp40_diaria", report.dReqTemp4_0)
                            put("api_decenal", report.decApi60f)
                            put("densidad_decenal", report.decDens15c)
                            put("prom50_decenal", report.decProm50c)
                            put("prom80_decenal", report.decProm80c)
                            put("temp25_decenal", report.decReqTemp2_5)
                            put("temp40_decenal", report.decReqTemp4_0)
                        }
                        db.insert(TABLE_DECENAL_REPORTS, null, cv)
                    }
                }
                db.delete("trash_bin", "id = ?", arrayOf(trashId.toString()))
                success = true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error restoring from trash", e)
        } finally {
            cursor.close()
            db.close()
        }
        return success
    }

    fun getAllTrashItems(): List<TrashItem> {
        val list = mutableListOf<TrashItem>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM trash_bin ORDER BY id DESC", null)
        try {
            if (cursor.moveToFirst()) {
                do {
                    list.add(
                        TrashItem(
                            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                            tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                            fechaBorrado = cursor.getLong(cursor.getColumnIndexOrThrow("fecha_borrado")),
                            originalId = cursor.getLong(cursor.getColumnIndexOrThrow("original_id")),
                            payload = cursor.getString(cursor.getColumnIndexOrThrow("payload"))
                        )
                    )
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading trash bin", e)
        } finally {
            cursor.close()
            db.close()
        }
        return list
    }

    fun deleteTrashItemPermanently(id: Long): Boolean {
        val db = this.writableDatabase
        val count = db.delete("trash_bin", "id = ?", arrayOf(id.toString()))
        db.close()
        return count > 0
    }

    fun emptyTrashBin(): Boolean {
        val db = this.writableDatabase
        val count = db.delete("trash_bin", null, null)
        db.close()
        return count > 0
    }

    fun purgeOldTrashItems(): Int {
        val db = this.writableDatabase
        val ageThreshold = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        val count = db.delete("trash_bin", "fecha_borrado < ?", arrayOf(ageThreshold.toString()))
        db.close()
        return count
    }

    fun updateDailyRecordManualFields(
        id: Long,
        tk: String,
        hora: String,
        horaAmPm: String,
        jPta: String,
        op: String,
        analista: String
    ): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_TK, tk)
            put(COLUMN_HORA, hora)
            put(COLUMN_HORA_AM_PM, horaAmPm)
            put(COLUMN_J_PTA, jPta)
            put(COLUMN_OP, op)
            put(COLUMN_ANALISTA, analista)
        }
        val count = db.update(TABLE_NAME, cv, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return count > 0
    }

    fun updateDecenalRecordManualFields(
        id: Long,
        tk: String,
        hora: String,
        horaAmPm: String,
        jPta: String,
        op: String,
        analista: String
    ): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_TK, tk)
            put(COLUMN_HORA, hora)
            put(COLUMN_HORA_AM_PM, horaAmPm)
            put(COLUMN_J_PTA, jPta)
            put(COLUMN_OP, op)
            put(COLUMN_ANALISTA, analista)
        }
        val count = db.update(TABLE_DECENAL, cv, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return count > 0
    }

    fun updateDecenalComparisonReportManualFields(
        id: Long,
        tk: String,
        hora: String,
        horaAmPm: String,
        jPta: String,
        op: String,
        analista: String
    ): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply {
            put("tk", tk)
            put("hora", hora)
            put("hora_am_pm", horaAmPm)
            put("j_pta", jPta)
            put("op", op)
            put("analista", analista)
        }
        val count = db.update(TABLE_DECENAL_REPORTS, cv, "id = ?", arrayOf(id.toString()))
        db.close()
        return count > 0
    }

    fun clearAllTables() {
        val db = this.writableDatabase
        try {
            db.delete(TABLE_NAME, null, null)
            db.delete(TABLE_DECENAL, null, null)
            db.delete(TABLE_DECENAL_REPORTS, null, null)
            db.delete(TABLE_CUSTOM_VISCOSIMETROS, null, null)
            db.delete("trash_bin", null, null)
        } catch (e: Exception) {
            Log.e("AppDatabaseHelper", "Error clearing tables", e)
        } finally {
            db.close()
        }
    }
}
