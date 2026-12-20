package com.example.data

import android.util.Log

data class Viscosimetro(
    val id: String,
    val serie: String,
    val tempA: Double,
    val factorA1: Double,
    val factorA2: Double,
    val tempB: Double,
    val factorB1: Double,
    val factorB2: Double,
    val factor30c1: Double,
    val factor30c2: Double,
    val factor40c1: Double,
    val factor40c2: Double,
    val factor50c1: Double,
    val factor50c2: Double,
    val factor60c1: Double,
    val factor60c2: Double,
    val factor70c1: Double,
    val factor70c2: Double,
    val factor80c1: Double,
    val factor80c2: Double,
    val factor90c1: Double,
    val factor90c2: Double,
    val factor100c1: Double,
    val factor100c2: Double
) {
    fun getFactor1(temp: Double): Double {
        return when (temp.toInt()) {
            30 -> factor30c1
            40 -> factor40c1
            50 -> factor50c1
            60 -> factor60c1
            70 -> factor70c1
            80 -> factor80c1
            90 -> factor90c1
            100 -> factor100c1
            else -> interpolateExtrapolate(tempA, factorA1, tempB, factorB1, temp)
        }
    }

    fun getFactor2(temp: Double): Double {
        return when (temp.toInt()) {
            30 -> factor30c2
            40 -> factor40c2
            50 -> factor50c2
            60 -> factor60c2
            70 -> factor70c2
            80 -> factor80c2
            90 -> factor90c2
            100 -> factor100c2
            else -> interpolateExtrapolate(tempA, factorA2, tempB, factorB2, temp)
        }
    }
}

fun interpolateExtrapolate(xA: Double, yA: Double, xB: Double, yB: Double, xTarget: Double): Double {
    if (Math.abs(xA - xB) < 1e-6) return yA
    return yA + (yB - yA) * (xTarget - xA) / (xB - xA)
}

fun createViscosimetro(
    id: String,
    serie: String,
    tempA: Double,
    factorA1: Double,
    factorA2: Double,
    tempB: Double,
    factorB1: Double,
    factorB2: Double
): Viscosimetro {
    val f30_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 30.0)
    val f30_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 30.0)
    val f40_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 40.0)
    val f40_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 40.0)
    val f50_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 50.0)
    val f50_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 50.0)
    val f60_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 60.0)
    val f60_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 60.0)
    val f70_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 70.0)
    val f70_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 70.0)
    val f80_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 80.0)
    val f80_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 80.0)
    val f90_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 90.0)
    val f90_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 90.0)
    val f100_1 = interpolateExtrapolate(tempA, factorA1, tempB, factorB1, 100.0)
    val f100_2 = interpolateExtrapolate(tempA, factorA2, tempB, factorB2, 100.0)
    return Viscosimetro(
        id = id,
        serie = serie,
        tempA = tempA,
        factorA1 = factorA1,
        factorA2 = factorA2,
        tempB = tempB,
        factorB1 = factorB1,
        factorB2 = factorB2,
        factor30c1 = f30_1,
        factor30c2 = f30_2,
        factor40c1 = f40_1,
        factor40c2 = f40_2,
        factor50c1 = f50_1,
        factor50c2 = f50_2,
        factor60c1 = f60_1,
        factor60c2 = f60_2,
        factor70c1 = f70_1,
        factor70c2 = f70_2,
        factor80c1 = f80_1,
        factor80c2 = f80_2,
        factor90c1 = f90_1,
        factor90c2 = f90_2,
        factor100c1 = f100_1,
        factor100c2 = f100_2
    )
}

data class ApiCorrectionRow(
    val tempC: Double,
    val tempF: Double,
    val apis: Map<Int, Double> // maps API integer (10 to 28) to apiBase
)

data class DensityConversion(
    val apiCorregido: Double,
    val gravedadEspecifica: Double,
    val densidad15C: Double
)

object HydrocarbonData {
    private const val TAG = "HydrocarbonData"

    private val defaultViscosimetros: List<Viscosimetro> by lazy {
        parseViscosimetros()
    }

    var customViscosimetros: List<Viscosimetro> = emptyList()

    private var defaultViscosimetrosLoaded: List<Viscosimetro>? = null
    private var apiCorrectionRowsLoaded: List<ApiCorrectionRow>? = null
    private var densityConversionsLoaded: List<DensityConversion>? = null

    val viscosimetros: List<Viscosimetro>
        get() = (defaultViscosimetrosLoaded ?: defaultViscosimetros) + customViscosimetros

    private val defaultApiCorrectionRows: List<ApiCorrectionRow> by lazy {
        parseApiCorrection()
    }

    val apiCorrectionRows: List<ApiCorrectionRow>
        get() = apiCorrectionRowsLoaded ?: defaultApiCorrectionRows

    private val defaultDensityConversions: List<DensityConversion> by lazy {
        parseDensityConversion()
    }

    val densityConversions: List<DensityConversion>
        get() = densityConversionsLoaded ?: defaultDensityConversions

    suspend fun loadAllAssetsAsync(context: android.content.Context) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            // Load viscosimetros.json
            try {
                val jsonString = context.assets.open("viscosimetros.json").bufferedReader().use { it.readText() }
                val array = org.json.JSONArray(jsonString)
                val list = mutableListOf<Viscosimetro>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.getString("id")
                    val serie = obj.getString("serie")
                    val f1_50 = obj.optDouble("f1_50", 0.0)
                    val f2_50 = obj.optDouble("f2_50", 0.0)
                    val f1_80 = obj.optDouble("f1_80", 0.0)
                    val f2_80 = obj.optDouble("f2_80", 0.0)
                    list.add(createViscosimetro(id, serie, 50.0, f1_50, f2_50, 80.0, f1_80, f2_80))
                }
                if (list.isNotEmpty()) {
                    defaultViscosimetrosLoaded = list
                    Log.d(TAG, "Cargado asíncronamente de assets: ${list.size} viscosímetros.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error asíncrono cargando viscosimetros de assets, usando fallback: ${e.message}")
            }

            // Load correccion_api.json
            try {
                val jsonString = context.assets.open("correccion_api.json").bufferedReader().use { it.readText() }
                val array = org.json.JSONArray(jsonString)
                val list = mutableListOf<ApiCorrectionRow>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val tempC = obj.getDouble("tempC")
                    val tempF = obj.getDouble("tempF")
                    val apisObj = obj.getJSONObject("apis")
                    val apisMap = mutableMapOf<Int, Double>()
                    for (apiVal in 10..28) {
                        val apiKey = apiVal.toString()
                        if (apisObj.has(apiKey)) {
                            apisMap[apiVal] = apisObj.getDouble(apiKey)
                        } else {
                            apisMap[apiVal] = apiVal.toDouble()
                        }
                    }
                    list.add(ApiCorrectionRow(tempC, tempF, apisMap))
                }
                if (list.isNotEmpty()) {
                    apiCorrectionRowsLoaded = list
                    Log.d(TAG, "Cargado asíncronamente de assets: ${list.size} filas de corrección API.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error asíncrono cargando correccion_api de assets, usando fallback: ${e.message}")
            }

            // Load conversion_densidad.json
            try {
                val jsonString = context.assets.open("conversion_densidad.json").bufferedReader().use { it.readText() }
                val array = org.json.JSONArray(jsonString)
                val list = mutableListOf<DensityConversion>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val api = obj.getDouble("apiCorregido")
                    val gEsp = obj.getDouble("gravedadEspecifica")
                    val dens = obj.getDouble("densidad15C")
                    list.add(DensityConversion(api, gEsp, dens))
                }
                if (list.isNotEmpty()) {
                    densityConversionsLoaded = list
                    Log.d(TAG, "Cargado asíncronamente de assets: ${list.size} conversiones de densidad.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error asíncrono cargando conversion_densidad de assets, usando fallback: ${e.message}")
            }
        }
    }

    // Lookup functions
    fun findViscosimetro(id: String): Viscosimetro? {
        return viscosimetros.find { it.id.equals(id, ignoreCase = true) }
    }

    /**
     * Algoritmo de Corrección API e Interpolación de Densidad:
     * 1. Convierte Temp_C a Temp_F: val tempF = (tempC * 1.8) + 32 y redondea al entero más cercano.
     * 2. Obtén el API Entero: val apiEntero = Math.floor(apiObs).toInt()
     * 3. Obtén la fracción decimal: val apiDecimal = apiObs - apiEntero
     * 4. Realiza la consulta en la tabla "Correccion_API" buscando la fila de tempF y columna de apiEntero -> apiBase
     * 5. Calcula API Corregido final: val apiCorregido60F = apiBase + apiDecimal
     */
    fun calculateApiCorrection(tempC: Double, apiObs: Double): ApiCorrectionResult? {
        try {
            val tempF = Math.round((tempC * 1.8) + 32).toInt()
            val apiEntero = Math.floor(apiObs).toInt()
            val apiDecimal = apiObs - apiEntero

            // Clamp tempC to tables range [24.0, 37.0] to prevent crashes
            val clampedTempC = tempC.coerceIn(24.0, 37.0)
            // Clamp apiEntero to [10, 28] to match our columns API_10 to API_28
            val clampedApiEntero = apiEntero.coerceIn(10, 28)

            val row = apiCorrectionRows.minByOrNull { Math.abs(it.tempC - clampedTempC) } 
                ?: return ApiCorrectionResult(tempF, apiObs, 1.0, 1.0, tempF, true)

            val apiBase = row.apis[clampedApiEntero] ?: clampedApiEntero.toDouble()
            val apiCorregido60F = apiBase + apiDecimal

            // Round to 1 decimal place to seek in Density table
            val apiLookup = Math.round(apiCorregido60F * 10.0) / 10.0

            // Find nearest row in Conversion_Densidad
            val conversion = densityConversions.minByOrNull { Math.abs(it.apiCorregido - apiLookup) }

            return ApiCorrectionResult(
                tempF = tempF,
                apiCorregido = apiCorregido60F,
                gravedadEspecifica = conversion?.gravedadEspecifica ?: 1.0000,
                densidad15C = conversion?.densidad15C ?: 0.9994,
                originalTempF = tempF,
                clamped = (tempC != clampedTempC || apiEntero != clampedApiEntero)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error en calculateApiCorrection, retornando valores por defecto seguros: ${e.message}")
            val tF = Math.round((tempC * 1.8) + 32).toInt()
            return ApiCorrectionResult(
                tempF = tF,
                apiCorregido = apiObs,
                gravedadEspecifica = 1.0000,
                densidad15C = 0.9994,
                originalTempF = tF,
                clamped = true
            )
        }
    }

    data class ApiCorrectionResult(
        val tempF: Int,
        val apiCorregido: Double,
        val gravedadEspecifica: Double,
        val densidad15C: Double,
        val originalTempF: Int,
        val clamped: Boolean
    )

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (char in line) {
            if (char == '"') {
                inQuotes = !inQuotes
            } else if (char == ',' && !inQuotes) {
                result.add(current.toString().trim())
                current.setLength(0)
            } else {
                current.append(char)
            }
        }
        result.add(current.toString().trim())
        return result
    }

    private fun parseViscosimetros(): List<Viscosimetro> {
        val list = mutableListOf<Viscosimetro>()
        val lines = RAW_VISCOSIMETROS.trim().split("\n")
        for (line in lines) {
            if (line.isBlank() || line.startsWith("ID_Viscosimetro")) continue
            val parts = parseCsvLine(line)
            if (parts.size >= 6) {
                val id = parts[0]
                val serie = parts[1]
                val f1_50 = parts[2].replace(',', '.').toDoubleOrNull() ?: 0.0
                val f2_50 = parts[3].replace(',', '.').toDoubleOrNull() ?: 0.0
                val f1_80 = parts[4].replace(',', '.').toDoubleOrNull() ?: 0.0
                val f2_80 = parts[5].replace(',', '.').toDoubleOrNull() ?: 0.0
                list.add(createViscosimetro(id, serie, 50.0, f1_50, f2_50, 80.0, f1_80, f2_80))
            }
        }
        return list
    }

    private fun parseApiCorrection(): List<ApiCorrectionRow> {
        val list = mutableListOf<ApiCorrectionRow>()
        val lines = RAW_CORRECCION_API.trim().split("\n")
        for (line in lines) {
            if (line.isBlank() || line.startsWith("Temp_C") || line.startsWith("TABLA")) continue
            val parts = parseCsvLine(line)
            if (parts.size >= 21) {
                val tempC = parts[0].replace(',', '.').toDoubleOrNull() ?: 0.0
                val tempF = parts[1].replace(',', '.').toDoubleOrNull() ?: 0.0
                val apisMap = mutableMapOf<Int, Double>()
                for (apiVal in 10..28) {
                    val partIndex = 2 + (apiVal - 10)
                    if (partIndex < parts.size) {
                        apisMap[apiVal] = parts[partIndex].replace(',', '.').toDoubleOrNull() ?: apiVal.toDouble()
                    }
                }
                list.add(ApiCorrectionRow(tempC, tempF, apisMap))
            }
        }
        return list
    }

    private fun parseDensityConversion(): List<DensityConversion> {
        val list = mutableListOf<DensityConversion>()
        val lines = RAW_CONVERSION_DENSIDAD.trim().split("\n")
        for (line in lines) {
            if (line.isBlank() || line.startsWith("API_Corregido")) continue
            val parts = parseCsvLine(line)
            if (parts.size >= 3) {
                val api = parts[0].replace(',', '.').toDoubleOrNull() ?: 0.0
                var gEsp = parts[1].replace(',', '.').toDoubleOrNull() ?: 0.0
                var dens = parts[2].replace(',', '.').toDoubleOrNull() ?: 0.0

                // Typo corrections from lab sheet
                if (api == 9.3 && gEsp == 0.1005) {
                    gEsp = 1.0050 // Corrected typo: specific gravity near 9.2 (1.0057) and 9.4 (1.0043)
                }
                if (api == 10.0 && dens == 0.00009994) {
                    dens = 0.9994 // Corrected typo: density near 0.9987 and 1.0001
                }
                if (api == 10.2 && dens == 0.099) {
                    dens = 0.9980 // Corrected typo: density near 0.9987 and 0.9973
                }
                if (api == 10.5 && dens == 0.9965) {
                    // This is ok or can be smoothed
                }
                if (api == 10.8 && dens == 0.0993) {
                    dens = 0.9938 // Corrected typo: density near 0.9945 and 0.9931
                }
                if (api == 16.5 && dens == 0.0955) {
                    dens = 0.9555 // Corrected typo: density near 0.9562 and 0.9549
                }
                if (api == 18.5 && gEsp == 0.9633) {
                    gEsp = 0.9433 // Corrected typo: gravity near 0.9440 and 0.9415
                }

                list.add(DensityConversion(api, gEsp, dens))
            }
        }
        return list
    }

    // Embedded CSV raw data sources
    private const val RAW_VISCOSIMETROS = """
ID_Viscosimetro,Serie,Factor_1_50C,Factor_2_50C,Factor_1_80C,Factor_2_80C
H 251,450,2.30900,1.79300,2.31600,1.80000
H 256,450,2.47100,1.87300,2.47900,1.88000
H 285,450,2.32000,1.62900,2.32700,1.63500
H 588,450,2.53500,1.86600,2.54330,1.87260
H 599,450,2.63400,1.89900,2.64100,1.90560
H 600,450,2.55800,1.92200,2.56700,1.92900
H 632,450,2.48300,1.85000,2.49140,1.85660
H 320,400,1.25000,0.90580,1.25400,0.90910
H 923,400,1.27600,0.96180,1.28130,0.96670
H 928,400,1.20800,0.88570,1.21160,0.88880
H 969,400,1.29900,0.95330,1.30300,0.95660
H 984,400,1.27900,0.92280,1.28230,0.92590
H 988,400,1.32500,0.99800,"1,33",1.00150
H 994,400,1.31000,0.99520,1.31400,0.99930
"""

    private const val RAW_CORRECCION_API = """
Temp_C,Temp_F,API_10,API_11,API_12,API_13,API_14,API_15,API_16,API_17,API_18,API_19,API_20,API_21,API_22,API_23,API_24,API_25,API_26,API_27,API_28
24.0,75.2,9.3,10.2,11.2,12.2,13.2,14.2,15.2,16.2,17.2,18.2,19.1,20.1,21.1,22.1,23.1,24.1,25.1,26.0,27.0
24.5,76.1,9.2,10.2,11.2,12.2,13.2,14.2,15.1,16.1,17.1,18.1,19.1,20.1,21.1,22.0,23.0,24.0,25.0,26.0,27.0
25.0,77.0,9.2,10.1,11.1,12.1,13.1,14.1,15.1,16.1,17.1,18.0,19.0,20.0,21.0,22.0,23.0,24.0,25.0,25.9,26.9
26.0,78.8,9.1,10.1,11.1,12.1,13.1,14.0,15.0,16.0,17.0,18.0,19.0,20.0,20.9,20.9,22.9,23.9,24.9,25.9,26.8
26.5,79.7,9.1,10.0,11.0,12.0,13.0,14.0,15.0,16.0,17.0,17.9,18.9,19.9,20.9,21.8,22.8,23.8,24.8,25.8,26.8
27.0,80.6,9.0,10.0,11.0,12.0,13.0,13.9,14.9,15.9,16.9,17.9,18.9,19.9,20.8,21.8,22.8,23.8,24.8,25.7,26.7
27.5,81.5,9.0,9.9,10.9,11.9,12.9,13.9,14.9,15.8,16.8,17.8,18.8,19.8,20.8,21.7,22.7,23.7,24.7,25.7,26.7
28.0,82.4,8.9,9.9,10.9,11.9,12.0,13.8,14.8,15.8,16.8,17.8,18.7,19.7,20.7,21.7,22.7,23.6,24.6,25.6,26.6
28.5,83.3,8.9,9.8,10.8,11.8,12.8,13.8,14.8,15.7,16.7,17.7,18.7,19.7,20.6,21.6,22.6,23.6,24.6,25.5,26.6
29.0,84.2,8.8,9.8,10.8,11.8,12.8,13.7,14.7,15.7,16.7,17.7,18.6,19.6,20.6,21.6,22.6,23.5,24.5,25.5,26.5
29.5,85.1,8.8,9.7,10.7,11.7,12.7,13.7,14.7,15.6,16.6,17.6,18.6,19.5,20.5,21.5,22.5,23.5,24.5,25.4,26.4
30.0,86.0,8.7,9.7,10.7,11.7,12.6,13.6,14.6,15.6,16.6,17.6,18.5,19.5,20.5,21.4,22.4,23.4,24.4,25.4,26.3
31.0,87.8,8.7,9.6,10.6,11.6,12.6,13.6,14.6,15.5,16.5,17.5,18.4,19.4,20.4,21.4,22.4,23.3,24.3,25.3,26.3
31.5,88.7,8.6,9.6,10.6,11.6,12.5,13.5,14.5,15.5,16.5,17.5,18.4,19.4,20.4,21.3,22.3,23.3,24.3,25.2,26.2
32.0,89.6,8.6,9.5,10.5,11.5,12.5,13.5,14.5,15.4,16.4,17.4,18.3,19.3,20.3,21.3,22.2,23.2,24.2,25.2,26.2
32.5,90.5,8.5,9.5,10.5,11.5,12.4,13.4,14.4,15.4,16.4,17.4,18.3,19.3,20.3,21.2,22.2,23.2,24.2,25.1,26.1
33.0,91.4,8.5,9.4,10.4,11.4,12.4,13.4,14.4,15.3,16.3,17.3,18.2,19.2,20.2,21.2,22.1,23.1,24.1,25.1,26.0
33.5,92.3,8.4,9.4,10.4,11.4,12.3,13.3,14.3,15.3,16.3,17.3,18.2,19.2,20.1,21.1,22.1,23.0,24.0,25.0,26.0
34.0,93.2,8.4,9.3,10.3,11.3,12.3,13.3,14.3,15.2,16.2,17.2,18.1,19.1,20.1,21.0,22.0,23.0,23.9,24.9,25.9
34.5,94.1,8.3,9.3,10.3,11.3,12.2,13.2,14.2,15.2,16.2,17.2,18.1,19.0,20.0,21.0,22.0,22.9,23.9,24.9,25.9
35.0,95.0,8.3,9.2,10.2,11.2,12.2,13.2,14.2,15.1,16.1,17.1,18.0,19.0,20.0,20.9,21.9,22.9,23.8,24.8,25.8
35.5,95.9,8.2,9.2,10.2,11.2,12.1,13.1,14.1,15.1,16.0,17.1,18.0,18.9,19.9,20.0,21.9,22.8,23.8,24.8,25.8
36.0,96.8,8.2,9.1,10.1,11.1,12.1,13.1,14.0,15.0,16.0,17.0,17.9,18.9,19.9,20.8,21.8,22.8,23.7,24.7,25.7
36.5,97.7,8.1,9.1,10.1,11.1,12.0,13.0,14.0,15.0,15.9,16.9,17.9,18.8,19.8,20.8,21.7,22.7,23.7,24.7,25.6
37.0,98.6,8.1,9.0,10.0,11.0,12.0,13.0,13.9,14.9,15.9,16.8,17.8,18.8,19.8,20.7,21.7,22.7,23.6,24.6,25.6
"""

    private const val RAW_CONVERSION_DENSIDAD = """
API_Corregido,Gravedad_Especifica,Densidad_15C
9.0,1.0071,1.0065
9.1,1.0064,1.0058
9.2,1.0057,1.0051
9.3,1.005,1.0044
9.4,1.0043,1.0037
9.5,1.0035,1.0029
9.6,1.0028,1.0022
9.7,1.0021,1.0015
9.8,1.0014,1.0008
9.9,1.0007,1.0001
10.0,1.0000,0.9994
10.1,0.9993,0.9987
10.2,0.9986,0.9980
10.3,0.9979,0.9973
10.4,0.9972,0.9966
10.5,0.9965,0.9954
10.6,0.9958,0.9952
10.7,0.9951,0.9945
10.8,0.9944,0.9938
10.9,0.9937,0.9931
11.0,0.9930,0.9924
11.1,0.9923,0.9917
11.2,0.9916,0.9910
11.3,0.9909,0.9903
11.4,0.9902,0.9896
11.5,0.9895,0.9889
11.6,0.9888,0.9882
11.7,0.9881,0.9875
11.8,0.9874,0.9869
11.9,0.9868,0.9862
12.0,0.9861,0.9855
12.1,0.9854,0.9848
12.2,0.9847,0.9841
12.3,0.9840,0.9835
12.4,0.9833,0.9828
12.5,0.9826,0.9821
12.6,0.9820,0.9814
12.7,0.9813,0.9807
12.8,0.9806,0.9801
12.9,0.9799,0.9794
13.0,0.9792,0.9787
13.1,0.9786,0.9780
13.2,0.9779,0.9780
13.3,0.9772,0.9767
13.4,0.9765,0.9760
13.5,0.9759,0.9753
13.6,0.9752,0.9746
13.7,0.9745,0.9739
13.8,0.9738,0.9733
13.9,0.9732,0.9726
14.0,0.9725,0.9719
14.1,0.9718,0.9712
14.2,0.9712,0.9706
14.3,0.9705,0.9699
14.4,0.9698,0.9692
14.5,0.9692,0.9686
14.6,0.9685,0.9679
14.7,0.9679,0.9673
14.8,0.9672,0.9666
14.9,0.9665,0.9659
15.0,0.9659,0.9653
15.1,0.9652,0.9644
15.2,0.9646,0.9640
15.3,0.9639,0.9633
15.4,0.9632,0.9627
15.5,0.9626,0.9620
15.6,0.9619,0.9614
15.7,0.9613,0.9607
15.8,0.9606,0.9601
15.9,0.9600,0.9593
16.0,0.9593,0.9588
16.1,0.9587,0.9581
16.2,0.9580,0.9575
16.3,0.9574,0.9568
16.4,0.9567,0.9562
16.5,0.9561,0.0955
16.6,0.9554,0.9549
16.7,0.9548,0.9542
16.8,0.9541,0.9536
16.9,0.9535,0.9529
17.0,0.9529,0.9523
17.1,0.9522,0.9516
17.2,0.9516,0.9510
17.3,0.9509,0.9504
17.4,0.9503,0.9498
17.5,0.9497,0.9491
17.6,0.9490,0.9485
17.7,0.9484,0.9478
17.8,0.9478,0.9472
17.9,0.9471,0.9466
18.0,0.9465,0.9459
18.1,0.9459,0.9453
18.2,0.9452,0.9447
18.3,0.9446,0.9441
18.4,0.9440,0.9434
18.5,0.9633,0.9428
18.8,0.9415,0.9409
18.9,0.9408,0.9403
19.0,0.9402,0.9397
19.1,0.9396,0.9391
19.2,0.9392,0.9385
19.3,0.9383,0.9378
19.7,0.9358,0.9353
19.8,0.9352,0.9347
19.9,0.9346,0.9341
20.0,0.9340,0.9335
20.1,0.9334,0.9328
20.2,0.9328,0.9322
20.3,0.9321,0.9316
20.4,0.9315,0.9310
20.5,0.9309,0.9304
20.6,0.9303,0.9298
20.7,0.9297,0.9292
20.8,0.9291,0.9286
20.9,0.9285,0.9280
21.0,0.9279,0.9273
"""
}
