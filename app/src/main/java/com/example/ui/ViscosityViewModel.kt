package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.HydrocarbonData
import com.example.data.Viscosimetro
import com.example.data.AppDatabaseHelper
import com.example.data.DailyExperimentRecord
import com.example.data.DecenalComparisonReport
import com.example.data.TrashItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

enum class AppScreen {
    CALCULATOR, HISTORY, DECENAL, DECENAL_HISTORY, DECENAL_REPORTS, VISCOSIMETROS, EXPORT_BACKUP, PAPELERA
}

data class ViscosityUiState(
    // Section 1 Inputs
    val tempCObsText: String = "25.0",
    val apiObsText: String = "15.3",

    // Section 1 Outputs
    val calculatedTempFStr: String = "77",
    val calculatedApi60FStr: String = "14.5",
    val calculatedSpecGravityStr: String = "0.9692",
    val calculatedDensity15CStr: String = "0.9686",

    // Section 2 - 50C Sub-section
    val selectedVisc50Series: String = "450",
    val selectedVisc50Id: String = "H 251",
    val factor50_1: Double = 2.30900,
    val factor50_2: Double = 1.79300,
    val t1_50Text: String = "65.2",
    val t2_50Text: String = "65.5",
    val v1_50Str: String = "150.55",
    val v2_50Str: String = "117.44",
    val prom50Str: String = "134.00",
    val prom50Val: Double? = 134.00,

    // Section 2 - 80C Sub-section
    val selectedVisc80Series: String = "400",
    val selectedVisc80Id: String = "H 320",
    val factor80_1: Double = 1.25400,
    val factor80_2: Double = 0.90910,
    val t1_80Text: String = "18.3",
    val t2_80Text: String = "18.5",
    val v1_80Str: String = "22.95",
    val v2_80Str: String = "16.82",
    val prom80Str: String = "19.88",
    val prom80Val: Double? = 19.883275,

    // Section 3 Outputs
    val reqTemp2_5EStr: String = "105", // Target: 2.5 °E or 16.7 cSt
    val reqTemp4_0EStr: String = "89",  // Target: 4.0 °E or 29.5 cSt

    // Errors & Warnings
    val densityErrorStr: String = "",
    val viscosityWarningMessage: String = "",
    val isViscosityError: Boolean = false,

    // ==========================================
    // PARALLEL DECENAL SAMPLE STATE
    // ==========================================
    val decTempCObsText: String = "25.0",
    val decApiObsText: String = "15.3",
    val decCalculatedTempFStr: String = "77",
    val decCalculatedApi60FStr: String = "14.5",
    val decCalculatedSpecGravityStr: String = "0.9692",
    val decCalculatedDensity15CStr: String = "0.9686",

    val decSelectedVisc50Series: String = "450",
    val decSelectedVisc50Id: String = "H 251",
    val decFactor50_1: Double = 2.30900,
    val decFactor50_2: Double = 1.79300,
    val decT1_50Text: String = "65.2",
    val decT2_50Text: String = "65.5",
    val decV1_50Str: String = "150.55",
    val decV2_50Str: String = "117.44",
    val decProm50Str: String = "134.00",
    val decProm50Val: Double? = 134.00,

    val decSelectedVisc80Series: String = "400",
    val decSelectedVisc80Id: String = "H 320",
    val decFactor80_1: Double = 1.25400,
    val decFactor80_2: Double = 0.90910,
    val decT1_80Text: String = "18.3",
    val decT2_80Text: String = "18.5",
    val decV1_80Str: String = "22.95",
    val decV2_80Str: String = "16.82",
    val decProm80Str: String = "19.88",
    val decProm80Val: Double? = 19.883275,

    val decReqTemp2_5EStr: String = "105",
    val decReqTemp4_0EStr: String = "89",

    val decDensityErrorStr: String = "",
    val decViscosityWarningMessage: String = "",
    val decIsViscosityError: Boolean = false,

    // Validation results (Step 1 ASTM control)
    val selectedTempBath1: Double = 50.0,
    val selectedTempBath2: Double = 80.0,
    val decSelectedTempBath1: Double = 50.0,
    val decSelectedTempBath2: Double = 80.0,

    val validationErrorCode: Int? = null, // 101, 102, 201, 0 (Success)
    val bWaltherVal: Double = 0.0,
    val decValidationErrorCode: Int? = null,
    val decBWaltherVal: Double = 0.0,

    // Navigation and History DB integration
    val currentScreen: AppScreen = AppScreen.CALCULATOR,
    val dailyRecords: List<com.example.data.DailyExperimentRecord> = emptyList(),
    val decenalRecords: List<com.example.data.DailyExperimentRecord> = emptyList(),
    val decenalComparisonReports: List<com.example.data.DecenalComparisonReport> = emptyList(),
    val customViscosimetros: List<com.example.data.Viscosimetro> = emptyList(),
    val trashRecords: List<TrashItem> = emptyList(),
    val selectedTrashIds: Set<Long> = emptySet(),
    val isCloudSyncing: Boolean = false,
    val cloudSyncMessage: String? = null,
    val cloudSyncSuccess: Boolean? = null,
    val userSelectedDarkMode: Boolean? = null
) {
    val uniqueDailyDaysCount: Int
        get() {
            val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            val lastDecenalDate = decenalRecords
                .mapNotNull {
                    try { sdf.parse(it.fecha) } catch (e: Exception) { null }
                }
                .maxOrNull() ?: java.util.Date(0)

            val dailyDatesAfterDecenal = dailyRecords
                .filter {
                    val d = try { sdf.parse(it.fecha) } catch (e: Exception) { null }
                    d != null && d.after(lastDecenalDate)
                }
                .map { it.fecha }
                .distinct()

            return dailyDatesAfterDecenal.size
        }
}

class ViscosityViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ViscosityUiState())
    val uiState: StateFlow<ViscosityUiState> = _uiState.asStateFlow()

    init {
        // Initial calculations
        recalculateAll()
        recalculateDecenalAll()
    }

    fun updateTempCObs(input: String) {
        _uiState.update { it.copy(tempCObsText = input) }
        recalculateDensity()
    }

    fun updateApiObs(input: String) {
        _uiState.update { it.copy(apiObsText = input) }
        recalculateDensity()
    }

    fun selectVisc50Series(series: String) {
        val list = HydrocarbonData.viscosimetros.filter { it.serie.equals(series, ignoreCase = true) }
        val firstVisc = list.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                selectedVisc50Series = series,
                selectedVisc50Id = firstVisc.id,
                factor50_1 = firstVisc.getFactor1(it.selectedTempBath1),
                factor50_2 = firstVisc.getFactor2(it.selectedTempBath1)
            )
        }
        recalculateViscosity50()
    }

    fun selectVisc80Series(series: String) {
        val list = HydrocarbonData.viscosimetros.filter { it.serie.equals(series, ignoreCase = true) }
        val firstVisc = list.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                selectedVisc80Series = series,
                selectedVisc80Id = firstVisc.id,
                factor80_1 = firstVisc.getFactor1(it.selectedTempBath2),
                factor80_2 = firstVisc.getFactor2(it.selectedTempBath2)
            )
        }
        recalculateViscosity80()
    }

    fun selectViscosimetro50(id: String) {
        if (id.isEmpty()) {
            _uiState.update {
                it.copy(
                    selectedVisc50Id = "",
                    factor50_1 = 0.0,
                    factor50_2 = 0.0
                )
            }
            recalculateViscosity50()
            return
        }
        val visc = HydrocarbonData.findViscosimetro(id) ?: return
        _uiState.update {
            it.copy(
                selectedVisc50Id = id,
                selectedVisc50Series = visc.serie,
                factor50_1 = visc.getFactor1(it.selectedTempBath1),
                factor50_2 = visc.getFactor2(it.selectedTempBath1)
            )
        }
        recalculateViscosity50()
    }

    fun selectViscosimetro80(id: String) {
        if (id.isEmpty()) {
            _uiState.update {
                it.copy(
                    selectedVisc80Id = "",
                    factor80_1 = 0.0,
                    factor80_2 = 0.0
                )
            }
            recalculateViscosity80()
            return
        }
        val visc = HydrocarbonData.findViscosimetro(id) ?: return
        _uiState.update {
            it.copy(
                selectedVisc80Id = id,
                selectedVisc80Series = visc.serie,
                factor80_1 = visc.getFactor1(it.selectedTempBath2),
                factor80_2 = visc.getFactor2(it.selectedTempBath2)
            )
        }
        recalculateViscosity80()
    }

    fun selectTempBath1(temp: Double) {
        val visc = HydrocarbonData.findViscosimetro(_uiState.value.selectedVisc50Id)
        _uiState.update {
            it.copy(
                selectedTempBath1 = temp,
                factor50_1 = visc?.getFactor1(temp) ?: 0.0,
                factor50_2 = visc?.getFactor2(temp) ?: 0.0
            )
        }
        recalculateViscosity50()
    }

    fun selectTempBath2(temp: Double) {
        val visc = HydrocarbonData.findViscosimetro(_uiState.value.selectedVisc80Id)
        _uiState.update {
            it.copy(
                selectedTempBath2 = temp,
                factor80_1 = visc?.getFactor1(temp) ?: 0.0,
                factor80_2 = visc?.getFactor2(temp) ?: 0.0
            )
        }
        recalculateViscosity80()
    }

    fun updateT1_50(input: String) {
        _uiState.update { it.copy(t1_50Text = input) }
        recalculateViscosity50()
    }

    fun updateT2_50(input: String) {
        _uiState.update { it.copy(t2_50Text = input) }
        recalculateViscosity50()
    }

    fun updateT1_80(input: String) {
        _uiState.update { it.copy(t1_80Text = input) }
        recalculateViscosity80()
    }

    fun updateT2_80(input: String) {
        _uiState.update { it.copy(t2_80Text = input) }
        recalculateViscosity80()
    }

    private fun recalculateAll() {
        recalculateDensity()
        recalculateViscosity50()
        recalculateViscosity80()
    }

    private fun String.toDoubleSafe(): Double? {
        val clean = this.replace(',', '.').trim()
        return clean.toDoubleOrNull()
    }

    private fun getZWalther(v: Double): Double {
        return if (v >= 2.0) {
            v + 0.7
        } else {
            v + 0.7 + kotlin.math.exp(-1.47 - 1.84 * v - 0.51 * v * v)
        }
    }

    private fun recalculateDensity() {
        val state = _uiState.value
        val tempC = state.tempCObsText.toDoubleSafe()
        val apiObs = state.apiObsText.toDoubleSafe()

        if (tempC == null || apiObs == null || tempC < -100.0 || apiObs < 0.0) {
            _uiState.update {
                it.copy(
                    calculatedTempFStr = "---",
                    calculatedApi60FStr = "---",
                    calculatedSpecGravityStr = "---",
                    calculatedDensity15CStr = "---",
                    densityErrorStr = "Ingrese valores numéricos válidos en la Sección 1"
                )
            }
            return
        }

        val result = HydrocarbonData.calculateApiCorrection(tempC, apiObs)
        if (result != null) {
            _uiState.update {
                it.copy(
                    calculatedTempFStr = result.tempF.toString(),
                    calculatedApi60FStr = String.format(Locale.US, "%.1f", result.apiCorregido),
                    calculatedSpecGravityStr = String.format(Locale.US, "%.4f", result.gravedadEspecifica),
                    calculatedDensity15CStr = String.format(Locale.US, "%.4f", result.densidad15C),
                    densityErrorStr = if (result.clamped) "Aviso: Mapeado al límite de rango de tabla" else ""
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    calculatedTempFStr = "---",
                    calculatedApi60FStr = "---",
                    calculatedSpecGravityStr = "---",
                    calculatedDensity15CStr = "---",
                    densityErrorStr = "Mapeo fallido: Verifique datos ingresados"
                )
            }
        }
    }

    private fun recalculateViscosity50() {
        val state = _uiState.value
        val t1 = state.t1_50Text.toDoubleSafe()
        val t2 = state.t2_50Text.toDoubleSafe()

        if (t1 == null || t2 == null || t1 <= 0.0 || t2 <= 0.0) {
            _uiState.update {
                it.copy(
                    v1_50Str = "---",
                    v2_50Str = "---",
                    prom50Str = "---",
                    prom50Val = null
                )
            }
            recalculateHeatingTemperatures()
            return
        }

        val v1 = t1 * state.factor50_1
        val v2 = t2 * state.factor50_2
        val prom = (v1 + v2) / 2.0

        _uiState.update {
            it.copy(
                v1_50Str = String.format(Locale.US, "%.2f", v1),
                v2_50Str = String.format(Locale.US, "%.2f", v2),
                prom50Str = String.format(Locale.US, "%.2f", prom),
                prom50Val = prom
            )
        }
        recalculateHeatingTemperatures()
    }

    private fun recalculateViscosity80() {
        val state = _uiState.value
        val t1 = state.t1_80Text.toDoubleSafe()
        val t2 = state.t2_80Text.toDoubleSafe()

        if (t1 == null || t2 == null || t1 <= 0.0 || t2 <= 0.0) {
            _uiState.update {
                it.copy(
                    v1_80Str = "---",
                    v2_80Str = "---",
                    prom80Str = "---",
                    prom80Val = null
                )
            }
            recalculateHeatingTemperatures()
            return
        }

        val v1 = t1 * state.factor80_1
        val v2 = t2 * state.factor80_2
        val prom = (v1 + v2) / 2.0

        _uiState.update {
            it.copy(
                v1_80Str = String.format(Locale.US, "%.2f", v1),
                v2_80Str = String.format(Locale.US, "%.2f", v2),
                prom80Str = String.format(Locale.US, "%.2f", prom),
                prom80Val = prom
            )
        }
        recalculateHeatingTemperatures()
    }

    private fun recalculateHeatingTemperatures() {
        val state = _uiState.value
        val t1_50 = state.t1_50Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
        val t2_50 = state.t2_50Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
        val t1_80 = state.t1_80Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
        val t2_80 = state.t2_80Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0

        // If any of the inputs are missing, we cannot calculate, so clear values and return.
        if (t1_50 <= 0.0 || t2_50 <= 0.0 || t1_80 <= 0.0 || t2_80 <= 0.0) {
            _uiState.update {
                it.copy(
                    reqTemp2_5EStr = "---",
                    reqTemp4_0EStr = "---",
                    isViscosityError = false,
                    viscosityWarningMessage = "",
                    validationErrorCode = null,
                    bWaltherVal = 0.0
                )
            }
            return
        }

        // 1. Conversion to kinematic viscosity
        val v50_1 = t1_50 * state.factor50_1
        val v50_2 = t2_50 * state.factor50_2
        val v50_promedio = (v50_1 + v50_2) / 2.0

        val v80_1 = t1_80 * state.factor80_1
        val v80_2 = t2_80 * state.factor80_2
        val v80_promedio = (v80_1 + v80_2) / 2.0

        // Check repeatability (ASTM D445 3.0%)
        val failBath1 = kotlin.math.abs(v50_1 - v50_2) > 0.030 * v50_promedio
        val failBath2 = kotlin.math.abs(v80_1 - v80_2) > 0.030 * v80_promedio

        var errorCode = 0
        var warningMsg = ""

        if (failBath1 && failBath2) {
            errorCode = 103
            warningMsg = "La dispersión entre los tiempos medidos en ambos baños excede el 3.0% (ASTM D445). Se calculan temperaturas de calentamiento estimadas como referencia operativa basadas en los promedios."
        } else if (failBath1) {
            errorCode = 101
            warningMsg = "La diferencia entre los tiempos medidos a ${state.selectedTempBath1.toInt()} °C excede el límite operativo del 3.0% (ASTM D445). Las temperaturas calculadas se proporcionan como referencia operativa."
        } else if (failBath2) {
            errorCode = 102
            warningMsg = "La diferencia entre los tiempos medidos a ${state.selectedTempBath2.toInt()} °C excede el límite operativo del 3.0% (ASTM D445). Las temperaturas calculadas se proporcionan como referencia operativa."
        }

        // Capa 2: Consistencia de Viscosidades para Ecuación de Walther (Norma ASTM D341)
        if (v50_promedio <= 0.3 || v80_promedio <= 0.3) {
            _uiState.update {
                it.copy(
                    reqTemp2_5EStr = "---",
                    reqTemp4_0EStr = "---",
                    isViscosityError = true,
                    viscosityWarningMessage = "Error matemático: Viscosidades fuera de los límites de Walther (deben ser superiores a 0.3 mm²/s² para evitar logaritmos indefinidos).",
                    validationErrorCode = 201,
                    bWaltherVal = 0.0
                )
            }
            return
        }

        if (v50_promedio <= v80_promedio) {
            _uiState.update {
                it.copy(
                    reqTemp2_5EStr = "---",
                    reqTemp4_0EStr = "---",
                    isViscosityError = true,
                    viscosityWarningMessage = "Error físico: La viscosidad a ${state.selectedTempBath1.toInt()} °C (${String.format(Locale.US, "%.2f", v50_promedio)} mm²/s²) es menor o igual que a ${state.selectedTempBath2.toInt()} °C (${String.format(Locale.US, "%.2f", v80_promedio)} mm²/s²). Verifique los datos ingresados.",
                    validationErrorCode = 202,
                    bWaltherVal = 0.0
                )
            }
            return
        }

        val z50 = getZWalther(v50_promedio)
        val z80 = getZWalther(v80_promedio)

        val logLog50 = log10(log10(z50))
        val logLog80 = log10(log10(z80))
        val t1K = state.selectedTempBath1 + 273.15
        val t2K = state.selectedTempBath2 + 273.15
        val divisor = log10(t2K) - log10(t1K)
        val B_Walther = if (kotlin.math.abs(divisor) > 1e-6) (logLog50 - logLog80) / divisor else 0.0

        if (B_Walther <= 0.0 || B_Walther.isNaN() || B_Walther.isInfinite()) {
            _uiState.update {
                it.copy(
                    reqTemp2_5EStr = "---",
                    reqTemp4_0EStr = "---",
                    isViscosityError = true,
                    viscosityWarningMessage = "Error matemático en el cálculo de la pendiente Walther.",
                    validationErrorCode = 202,
                    bWaltherVal = 0.0
                )
            }
            return
        }

        try {
            // Success: proceed to calculate temperatures
            val A_Walther = logLog50 + B_Walther * log10(t1K)
            val T_inj_K = 10.0.pow((A_Walther - 0.093616) / B_Walther)
            val t_inj_C = T_inj_K - 273.15

            val T_bomb_K = 10.0.pow((A_Walther - 0.170258) / B_Walther)
            val t_bomb_C = T_bomb_K - 273.15

            if (t_inj_C.isNaN() || t_bomb_C.isNaN() || t_inj_C.isInfinite() || t_bomb_C.isInfinite()) {
                _uiState.update {
                    it.copy(
                        reqTemp2_5EStr = "---",
                        reqTemp4_0EStr = "---",
                        isViscosityError = true,
                        viscosityWarningMessage = "Error en el cálculo de temperaturas Walther.",
                        validationErrorCode = 202,
                        bWaltherVal = B_Walther
                    )
                }
                return
            }

            val roundedTInj = Math.round(t_inj_C).toInt()
            val roundedTBomb = Math.round(t_bomb_C).toInt()

            val isSlopeOutOfBounds = (B_Walther < 2.70 || B_Walther > 4.30)
            if (errorCode == 0 && isSlopeOutOfBounds) {
                errorCode = 201
                warningMsg = "La pendiente de susceptibilidad térmica de la muestra (B = ${String.format(Locale.US, "%.3f", B_Walther)}) está fuera del rango de estabilidad industrial [2.70 - 4.30]. Los resultados de calentamiento se muestran como referencia operativa."
            }

            _uiState.update {
                it.copy(
                    reqTemp2_5EStr = roundedTInj.toString(),
                    reqTemp4_0EStr = roundedTBomb.toString(),
                    isViscosityError = (errorCode != 0),
                    viscosityWarningMessage = warningMsg,
                    validationErrorCode = errorCode,
                    bWaltherVal = B_Walther
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    reqTemp2_5EStr = "---",
                    reqTemp4_0EStr = "---",
                    isViscosityError = true,
                    viscosityWarningMessage = "Error matemático en el cálculo Walther: ${e.message}",
                    validationErrorCode = null,
                    bWaltherVal = 0.0
                )
            }
        }
    }

    fun selectScreen(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
        if (screen == AppScreen.CALCULATOR) {
            applyDailyDefaults()
        } else if (screen == AppScreen.DECENAL) {
            applyDecenalDefaults()
        }
    }

    fun findViscosimetroByFactors(tempBath: Double, f1: Double, f2: Double): com.example.data.Viscosimetro? {
        if (f1 == 0.0 || f2 == 0.0) return null
        val standard = com.example.data.HydrocarbonData.viscosimetros.find {
            Math.abs(it.getFactor1(tempBath) - f1) < 1e-4 &&
            Math.abs(it.getFactor2(tempBath) - f2) < 1e-4
        }
        if (standard != null) return standard
        return _uiState.value.customViscosimetros.find {
            Math.abs(it.getFactor1(tempBath) - f1) < 1e-4 &&
            Math.abs(it.getFactor2(tempBath) - f2) < 1e-4
        }
    }

    fun getViscosimetro(id: String): com.example.data.Viscosimetro? {
        val standard = com.example.data.HydrocarbonData.findViscosimetro(id)
        if (standard != null) return standard
        return _uiState.value.customViscosimetros.find { it.id.equals(id, ignoreCase = true) }
    }

    fun applyDailyDefaults(context: Context? = null) {
        val state = _uiState.value
        val count = state.uniqueDailyDaysCount
        val decenalesEmpty = state.decenalComparisonReports.isEmpty()

        var newVisc50Series = "450"
        var newVisc50Id = ""
        var newVisc80Series = "400"
        var newVisc80Id = ""

        var preselectedFromCloud = false
        if (context != null) {
            val savedV50 = com.example.data.CloudSyncManager.getLastUsedV50Id(context)
            val savedV80 = com.example.data.CloudSyncManager.getLastUsedV80Id(context)
            if (savedV50 != null || savedV80 != null) {
                if (savedV50 != null) {
                    val v50Obj = getViscosimetro(savedV50)
                    if (v50Obj != null) {
                        newVisc50Id = v50Obj.id
                        newVisc50Series = v50Obj.serie
                        preselectedFromCloud = true
                    }
                }
                if (savedV80 != null) {
                    val v80Obj = getViscosimetro(savedV80)
                    if (v80Obj != null) {
                        newVisc80Id = v80Obj.id
                        newVisc80Series = v80Obj.serie
                        preselectedFromCloud = true
                    }
                }
            }
        }

        if (!preselectedFromCloud) {
            if (count == 0) {
                if (decenalesEmpty) {
                    newVisc50Id = ""
                    newVisc80Id = ""
                } else {
                    val lastReport = state.decenalComparisonReports.lastOrNull()
                    if (lastReport != null) {
                        val matchingDaily = state.dailyRecords.find { it.fecha == lastReport.fecha }
                        if (matchingDaily != null) {
                            val v50 = findViscosimetroByFactors(50.0, matchingDaily.t1Factor50, matchingDaily.t2Factor50)
                            val v80 = findViscosimetroByFactors(80.0, matchingDaily.t1Factor80, matchingDaily.t2Factor80)
                            if (v50 != null) {
                                newVisc50Id = v50.id
                                newVisc50Series = v50.serie
                            }
                            if (v80 != null) {
                                newVisc80Id = v80.id
                                newVisc80Series = v80.serie
                            }
                        }
                    }
                }
            } else {
                val lastDaily = state.dailyRecords.lastOrNull()
                if (lastDaily != null) {
                    val v50 = findViscosimetroByFactors(50.0, lastDaily.t1Factor50, lastDaily.t2Factor50)
                    val v80 = findViscosimetroByFactors(80.0, lastDaily.t1Factor80, lastDaily.t2Factor80)
                    if (v50 != null) {
                        newVisc50Id = v50.id
                        newVisc50Series = v50.serie
                    }
                    if (v80 != null) {
                        newVisc80Id = v80.id
                        newVisc80Series = v80.serie
                    }
                }
            }
        }

        val visc50 = getViscosimetro(newVisc50Id)
        val visc80 = getViscosimetro(newVisc80Id)

        val f50_1 = visc50?.getFactor1(state.selectedTempBath1) ?: 0.0
        val f50_2 = visc50?.getFactor2(state.selectedTempBath1) ?: 0.0
        val f80_1 = visc80?.getFactor1(state.selectedTempBath2) ?: 0.0
        val f80_2 = visc80?.getFactor2(state.selectedTempBath2) ?: 0.0

        _uiState.update {
            it.copy(
                selectedVisc50Series = newVisc50Series,
                selectedVisc50Id = newVisc50Id,
                factor50_1 = f50_1,
                factor50_2 = f50_2,
                selectedVisc80Series = newVisc80Series,
                selectedVisc80Id = newVisc80Id,
                factor80_1 = f80_1,
                factor80_2 = f80_2
            )
        }
        recalculateViscosity50()
        recalculateViscosity80()
    }

    fun applyDecenalDefaults() {
        val state = _uiState.value

        var dailyVisc50Series = "450"
        var dailyVisc50Id = ""
        var dailyVisc80Series = "400"
        var dailyVisc80Id = ""

        var decVisc50Series = "450"
        var decVisc50Id = ""
        var decVisc80Series = "400"
        var decVisc80Id = ""

        val lastDaily = state.dailyRecords.lastOrNull()
        if (lastDaily != null) {
            val v50 = findViscosimetroByFactors(50.0, lastDaily.t1Factor50, lastDaily.t2Factor50)
            val v80 = findViscosimetroByFactors(80.0, lastDaily.t1Factor80, lastDaily.t2Factor80)
            if (v50 != null) {
                decVisc50Id = v50.id
                decVisc50Series = v50.serie
            }
            if (v80 != null) {
                decVisc80Id = v80.id
                decVisc80Series = v80.serie
            }
        }

        val dailyVisc50 = com.example.data.HydrocarbonData.findViscosimetro(dailyVisc50Id)
        val dailyVisc80 = com.example.data.HydrocarbonData.findViscosimetro(dailyVisc80Id)
        val decVisc50 = com.example.data.HydrocarbonData.findViscosimetro(decVisc50Id)
        val decVisc80 = com.example.data.HydrocarbonData.findViscosimetro(decVisc80Id)

        val df50_1 = dailyVisc50?.getFactor1(state.selectedTempBath1) ?: 0.0
        val df50_2 = dailyVisc50?.getFactor2(state.selectedTempBath1) ?: 0.0
        val df80_1 = dailyVisc80?.getFactor1(state.selectedTempBath2) ?: 0.0
        val df80_2 = dailyVisc80?.getFactor2(state.selectedTempBath2) ?: 0.0

        val decf50_1 = decVisc50?.getFactor1(state.decSelectedTempBath1) ?: 0.0
        val decf50_2 = decVisc50?.getFactor2(state.decSelectedTempBath1) ?: 0.0
        val decf80_1 = decVisc80?.getFactor1(state.decSelectedTempBath2) ?: 0.0
        val decf80_2 = decVisc80?.getFactor2(state.decSelectedTempBath2) ?: 0.0

        _uiState.update {
            it.copy(
                selectedVisc50Series = dailyVisc50Series,
                selectedVisc50Id = dailyVisc50Id,
                factor50_1 = df50_1,
                factor50_2 = df50_2,
                selectedVisc80Series = dailyVisc80Series,
                selectedVisc80Id = dailyVisc80Id,
                factor80_1 = df80_1,
                factor80_2 = df80_2,
                decSelectedVisc50Series = decVisc50Series,
                decSelectedVisc50Id = decVisc50Id,
                decFactor50_1 = decf50_1,
                decFactor50_2 = decf50_2,
                decSelectedVisc80Series = decVisc80Series,
                decSelectedVisc80Id = decVisc80Id,
                decFactor80_1 = decf80_1,
                decFactor80_2 = decf80_2
            )
        }
        recalculateViscosity50()
        recalculateViscosity80()
        recalculateDecViscosity50()
        recalculateDecViscosity80()
    }

    fun loadDailyRecords(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            val list = db.getAllRecords()
            _uiState.update { it.copy(dailyRecords = list) }
            applyDailyDefaults(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteRecord(context: Context, recordId: Long) {
        moveToTrash(context, recordId, "diaria")
    }

    fun saveCurrentRecord(
        context: Context,
        tk: String,
        jPta: String,
        op: String,
        hora: String,
        horaAmPm: String,
        analista: String,
        customFecha: String? = null
    ): Boolean {
        try {
            val db = AppDatabaseHelper(context)
            val state = _uiState.value
            
            val todayDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val recordFecha = if (!customFecha.isNullOrBlank()) customFecha else todayDate
            
            val record = DailyExperimentRecord(
                fecha = recordFecha,
                tk = tk,
                tempCObs = state.tempCObsText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                apiObs = state.apiObsText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                api60f = state.calculatedApi60FStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                ge60f = state.calculatedSpecGravityStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                densidad15c = state.calculatedDensity15CStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                
                t1Time50 = state.t1_50Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t1Factor50 = state.factor50_1,
                t1Result50 = state.v1_50Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Time50 = state.t2_50Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Factor50 = state.factor50_2,
                t2Result50 = state.v2_50Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                prom50c = state.prom50Val ?: 0.0,

                t1Time80 = state.t1_80Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t1Factor80 = state.factor80_1,
                t1Result80 = state.v1_80Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Time80 = state.t2_80Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Factor80 = state.factor80_2,
                t2Result80 = state.v2_80Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                prom80c = state.prom80Val ?: 0.0,

                reqTemp2_5E = state.reqTemp2_5EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                reqTemp4_0E = state.reqTemp4_0EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,

                jPta = jPta,
                op = op,
                hora = hora,
                horaAmPm = horaAmPm,
                analista = analista
            )

            val newId = db.insertRecord(record)
            if (newId != -1L) {
                loadDailyRecords(context)
                return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    fun loadDecenalRecords(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            val list = db.getAllDecenalRecords()
            _uiState.update { it.copy(decenalRecords = list) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteDecenalRecord(context: Context, recordId: Long) {
        moveToTrash(context, recordId, "decenal")
    }

    fun loadDecenalComparisonReports(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            val list = db.getAllDecenalComparisonReports()
            _uiState.update { it.copy(decenalComparisonReports = list) }
            applyDailyDefaults()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteDecenalComparisonReport(context: Context, reportId: Long) {
        moveToTrash(context, reportId, "reporte")
    }

    fun loadCustomViscosimetros(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            val list = db.getAllCustomViscosimetros()
            HydrocarbonData.customViscosimetros = list
            _uiState.update { it.copy(customViscosimetros = list) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addCustomViscosimetro(
        context: Context,
        id: String,
        serie: String,
        tempA: Double,
        factorA1: Double,
        factorA2: Double,
        tempB: Double,
        factorB1: Double,
        factorB2: Double
    ): Boolean {
        try {
            val db = AppDatabaseHelper(context)
            val newVisc = com.example.data.createViscosimetro(id, serie, tempA, factorA1, factorA2, tempB, factorB1, factorB2)
            val result = db.insertCustomViscosimetro(newVisc)
            loadCustomViscosimetros(context)
            return result != -1L
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    fun deleteCustomViscosimetro(context: Context, id: String) {
        try {
            val db = AppDatabaseHelper(context)
            db.deleteCustomViscosimetro(id)
            loadCustomViscosimetros(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDecTempCObs(input: String) {
        _uiState.update { it.copy(decTempCObsText = input) }
        recalculateDecDensity()
    }

    fun updateDecApiObs(input: String) {
        _uiState.update { it.copy(decApiObsText = input) }
        recalculateDecDensity()
    }

    fun selectDecVisc50Series(series: String) {
        val list = HydrocarbonData.viscosimetros.filter { it.serie.equals(series, ignoreCase = true) }
        val firstVisc = list.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                decSelectedVisc50Series = series,
                decSelectedVisc50Id = firstVisc.id,
                decFactor50_1 = firstVisc.getFactor1(it.decSelectedTempBath1),
                decFactor50_2 = firstVisc.getFactor2(it.decSelectedTempBath1)
            )
        }
        recalculateDecViscosity50()
    }

    fun selectDecVisc80Series(series: String) {
        val list = HydrocarbonData.viscosimetros.filter { it.serie.equals(series, ignoreCase = true) }
        val firstVisc = list.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                decSelectedVisc80Series = series,
                decSelectedVisc80Id = firstVisc.id,
                decFactor80_1 = firstVisc.getFactor1(it.decSelectedTempBath2),
                decFactor80_2 = firstVisc.getFactor2(it.decSelectedTempBath2)
            )
        }
        recalculateDecViscosity80()
    }

    fun selectDecViscosimetro50(id: String) {
        if (id.isEmpty()) {
            _uiState.update {
                it.copy(
                    decSelectedVisc50Id = "",
                    decFactor50_1 = 0.0,
                    decFactor50_2 = 0.0
                )
            }
            recalculateDecViscosity50()
            return
        }
        val visc = HydrocarbonData.findViscosimetro(id) ?: return
        _uiState.update {
            it.copy(
                decSelectedVisc50Id = id,
                decSelectedVisc50Series = visc.serie,
                decFactor50_1 = visc.getFactor1(it.decSelectedTempBath1),
                decFactor50_2 = visc.getFactor2(it.decSelectedTempBath1)
            )
        }
        recalculateDecViscosity50()
    }

    fun selectDecViscosimetro80(id: String) {
        if (id.isEmpty()) {
            _uiState.update {
                it.copy(
                    decSelectedVisc80Id = "",
                    decFactor80_1 = 0.0,
                    decFactor80_2 = 0.0
                )
            }
            recalculateDecViscosity80()
            return
        }
        val visc = HydrocarbonData.findViscosimetro(id) ?: return
        _uiState.update {
            it.copy(
                decSelectedVisc80Id = id,
                decSelectedVisc80Series = visc.serie,
                decFactor80_1 = visc.getFactor1(it.decSelectedTempBath2),
                decFactor80_2 = visc.getFactor2(it.decSelectedTempBath2)
            )
        }
        recalculateDecViscosity80()
    }

    fun selectDecTempBath1(temp: Double) {
        val visc = HydrocarbonData.findViscosimetro(_uiState.value.decSelectedVisc50Id)
        _uiState.update {
            it.copy(
                decSelectedTempBath1 = temp,
                decFactor50_1 = visc?.getFactor1(temp) ?: 0.0,
                decFactor50_2 = visc?.getFactor2(temp) ?: 0.0
            )
        }
        recalculateDecViscosity50()
    }

    fun selectDecTempBath2(temp: Double) {
        val visc = HydrocarbonData.findViscosimetro(_uiState.value.decSelectedVisc80Id)
        _uiState.update {
            it.copy(
                decSelectedTempBath2 = temp,
                decFactor80_1 = visc?.getFactor1(temp) ?: 0.0,
                decFactor80_2 = visc?.getFactor2(temp) ?: 0.0
            )
        }
        recalculateDecViscosity80()
    }

    fun updateDecT1_50(input: String) {
        _uiState.update { it.copy(decT1_50Text = input) }
        recalculateDecViscosity50()
    }

    fun updateDecT2_50(input: String) {
        _uiState.update { it.copy(decT2_50Text = input) }
        recalculateDecViscosity50()
    }

    fun updateDecT1_80(input: String) {
        _uiState.update { it.copy(decT1_80Text = input) }
        recalculateDecViscosity80()
    }

    fun updateDecT2_80(input: String) {
        _uiState.update { it.copy(decT2_80Text = input) }
        recalculateDecViscosity80()
    }

    private fun recalculateDecenalAll() {
        recalculateDecDensity()
        recalculateDecViscosity50()
        recalculateDecViscosity80()
    }

    private fun recalculateDecDensity() {
        val state = _uiState.value
        val tempC = state.decTempCObsText.toDoubleSafe()
        val apiObs = state.decApiObsText.toDoubleSafe()

        if (tempC == null || apiObs == null || tempC < -100.0 || apiObs < 0.0) {
            _uiState.update {
                it.copy(
                    decCalculatedTempFStr = "---",
                    decCalculatedApi60FStr = "---",
                    decCalculatedSpecGravityStr = "---",
                    decCalculatedDensity15CStr = "---",
                    decDensityErrorStr = "Ingrese valores numéricos válidos"
                )
            }
            return
        }

        val result = HydrocarbonData.calculateApiCorrection(tempC, apiObs)
        if (result != null) {
            _uiState.update {
                it.copy(
                    decCalculatedTempFStr = result.tempF.toString(),
                    decCalculatedApi60FStr = String.format(Locale.US, "%.1f", result.apiCorregido),
                    decCalculatedSpecGravityStr = String.format(Locale.US, "%.4f", result.gravedadEspecifica),
                    decCalculatedDensity15CStr = String.format(Locale.US, "%.4f", result.densidad15C),
                    decDensityErrorStr = if (result.clamped) "Aviso: Mapeado al límite de rango" else ""
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    decCalculatedTempFStr = "---",
                    decCalculatedApi60FStr = "---",
                    decCalculatedSpecGravityStr = "---",
                    decCalculatedDensity15CStr = "---",
                    decDensityErrorStr = "Mapeo fallido: Verifique datos"
                )
            }
        }
    }

    private fun recalculateDecViscosity50() {
        val state = _uiState.value
        val t1 = state.decT1_50Text.toDoubleSafe()
        val t2 = state.decT2_50Text.toDoubleSafe()

        if (t1 == null || t2 == null || t1 <= 0.0 || t2 <= 0.0) {
            _uiState.update {
                it.copy(
                    decV1_50Str = "---",
                    decV2_50Str = "---",
                    decProm50Str = "---",
                    decProm50Val = null
                )
            }
            recalculateDecHeatingTemperatures()
            return
        }

        val v1 = t1 * state.decFactor50_1
        val v2 = t2 * state.decFactor50_2
        val prom = (v1 + v2) / 2.0

        _uiState.update {
            it.copy(
                decV1_50Str = String.format(Locale.US, "%.2f", v1),
                decV2_50Str = String.format(Locale.US, "%.2f", v2),
                decProm50Str = String.format(Locale.US, "%.2f", prom),
                decProm50Val = prom
            )
        }
        recalculateDecHeatingTemperatures()
    }

    private fun recalculateDecViscosity80() {
        val state = _uiState.value
        val t1 = state.decT1_80Text.toDoubleSafe()
        val t2 = state.decT2_80Text.toDoubleSafe()

        if (t1 == null || t2 == null || t1 <= 0.0 || t2 <= 0.0) {
            _uiState.update {
                it.copy(
                    decV1_80Str = "---",
                    decV2_80Str = "---",
                    decProm80Str = "---",
                    decProm80Val = null
                )
            }
            recalculateDecHeatingTemperatures()
            return
        }

        val v1 = t1 * state.decFactor80_1
        val v2 = t2 * state.decFactor80_2
        val prom = (v1 + v2) / 2.0

        _uiState.update {
            it.copy(
                decV1_80Str = String.format(Locale.US, "%.2f", v1),
                decV2_80Str = String.format(Locale.US, "%.2f", v2),
                decProm80Str = String.format(Locale.US, "%.2f", prom),
                decProm80Val = prom
            )
        }
        recalculateDecHeatingTemperatures()
    }

    private fun recalculateDecHeatingTemperatures() {
        val state = _uiState.value
        val t1_50 = state.decT1_50Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
        val t2_50 = state.decT2_50Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
        val t1_80 = state.decT1_80Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
        val t2_80 = state.decT2_80Text.replace(',', '.').trim().toDoubleOrNull() ?: 0.0

        if (t1_50 <= 0.0 || t2_50 <= 0.0 || t1_80 <= 0.0 || t2_80 <= 0.0) {
            _uiState.update {
                it.copy(
                    decReqTemp2_5EStr = "---",
                    decReqTemp4_0EStr = "---",
                    decIsViscosityError = false,
                    decViscosityWarningMessage = "",
                    decValidationErrorCode = null,
                    decBWaltherVal = 0.0
                )
            }
            return
        }

        val v50_1 = t1_50 * state.decFactor50_1
        val v50_2 = t2_50 * state.decFactor50_2
        val v50_promedio = (v50_1 + v50_2) / 2.0

        val v80_1 = t1_80 * state.decFactor80_1
        val v80_2 = t2_80 * state.decFactor80_2
        val v80_promedio = (v80_1 + v80_2) / 2.0

        // Check repeatability (ASTM D445 3.0%)
        val failBath1 = kotlin.math.abs(v50_1 - v50_2) > 0.030 * v50_promedio
        val failBath2 = kotlin.math.abs(v80_1 - v80_2) > 0.030 * v80_promedio

        var errorCode = 0
        var warningMsg = ""

        if (failBath1 && failBath2) {
            errorCode = 103
            warningMsg = "La dispersión entre los tiempos medidos en ambos baños excede el 3.0% (ASTM D445). Se calculan temperaturas de calentamiento estimadas como referencia operativa basadas en los promedios."
        } else if (failBath1) {
            errorCode = 101
            warningMsg = "La diferencia entre los tiempos medidos a ${state.decSelectedTempBath1.toInt()} °C excede el límite operativo del 3.0% (ASTM D445). Las temperaturas calculadas se proporcionan como referencia operativa."
        } else if (failBath2) {
            errorCode = 102
            warningMsg = "La diferencia entre los tiempos medidos a ${state.decSelectedTempBath2.toInt()} °C excede el límite operativo del 3.0% (ASTM D445). Las temperaturas calculadas se proporcionan como referencia operativa."
        }

        if (v50_promedio <= 0.3 || v80_promedio <= 0.3) {
            _uiState.update {
                it.copy(
                    decReqTemp2_5EStr = "---",
                    decReqTemp4_0EStr = "---",
                    decIsViscosityError = true,
                    decViscosityWarningMessage = "Error matemático: Viscosidades fuera de los límites de Walther (deben ser superiores a 0.3 mm²/s² para evitar logaritmos indefinidos).",
                    decValidationErrorCode = 201,
                    decBWaltherVal = 0.0
                )
            }
            return
        }

        if (v50_promedio <= v80_promedio) {
            _uiState.update {
                it.copy(
                    decReqTemp2_5EStr = "---",
                    decReqTemp4_0EStr = "---",
                    decIsViscosityError = true,
                    decViscosityWarningMessage = "Error físico: La viscosidad a ${state.decSelectedTempBath1.toInt()} °C (${String.format(Locale.US, "%.2f", v50_promedio)} mm²/s²) es menor o igual que a ${state.decSelectedTempBath2.toInt()} °C (${String.format(Locale.US, "%.2f", v80_promedio)} mm²/s²). Verifique los datos ingresados.",
                    decValidationErrorCode = 202,
                    decBWaltherVal = 0.0
                )
            }
            return
        }

        val z50 = getZWalther(v50_promedio)
        val z80 = getZWalther(v80_promedio)

        val logLog50 = log10(log10(z50))
        val logLog80 = log10(log10(z80))
        val t1K = state.decSelectedTempBath1 + 273.15
        val t2K = state.decSelectedTempBath2 + 273.15
        val divisor = log10(t2K) - log10(t1K)
        val B_Walther = if (kotlin.math.abs(divisor) > 1e-6) (logLog50 - logLog80) / divisor else 0.0

        if (B_Walther <= 0.0 || B_Walther.isNaN() || B_Walther.isInfinite()) {
            _uiState.update {
                it.copy(
                    decReqTemp2_5EStr = "---",
                    decReqTemp4_0EStr = "---",
                    decIsViscosityError = true,
                    decViscosityWarningMessage = "Error matemático en el cálculo de la pendiente Walther.",
                    decValidationErrorCode = 202,
                    decBWaltherVal = 0.0
                )
            }
            return
        }

        try {
            val A_Walther = logLog50 + B_Walther * log10(t1K)
            val T_inj_K = 10.0.pow((A_Walther - 0.093616) / B_Walther)
            val t_inj_C = T_inj_K - 273.15

            val T_bomb_K = 10.0.pow((A_Walther - 0.170258) / B_Walther)
            val t_bomb_C = T_bomb_K - 273.15

            if (t_inj_C.isNaN() || t_bomb_C.isNaN() || t_inj_C.isInfinite() || t_bomb_C.isInfinite()) {
                _uiState.update {
                    it.copy(
                        decReqTemp2_5EStr = "---",
                        decReqTemp4_0EStr = "---",
                        decIsViscosityError = true,
                        decViscosityWarningMessage = "Error en el cálculo de temperaturas Walther.",
                        decValidationErrorCode = 202,
                        decBWaltherVal = B_Walther
                    )
                }
                return
            }

            val roundedTInj = Math.round(t_inj_C).toInt()
            val roundedTBomb = Math.round(t_bomb_C).toInt()

            val isSlopeOutOfBounds = (B_Walther < 2.70 || B_Walther > 4.30)
            if (errorCode == 0 && isSlopeOutOfBounds) {
                errorCode = 201
                warningMsg = "La pendiente de susceptibilidad térmica de la muestra (B = ${String.format(Locale.US, "%.3f", B_Walther)}) está fuera del rango de estabilidad industrial [2.70 - 4.30]. Los resultados de calentamiento se muestran como referencia operativa."
            }

            _uiState.update {
                it.copy(
                    decReqTemp2_5EStr = roundedTInj.toString(),
                    decReqTemp4_0EStr = roundedTBomb.toString(),
                    decIsViscosityError = (errorCode != 0),
                    decViscosityWarningMessage = warningMsg,
                    decValidationErrorCode = errorCode,
                    decBWaltherVal = B_Walther
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    decReqTemp2_5EStr = "---",
                    decReqTemp4_0EStr = "---",
                    decIsViscosityError = true,
                    decViscosityWarningMessage = "Error matemático: ${e.message}",
                    decValidationErrorCode = null,
                    decBWaltherVal = 0.0
                )
            }
        }
    }

    fun saveDecenalParallelExperiment(
        context: Context,
        tk: String,
        jPta: String,
        op: String,
        hora: String,
        horaAmPm: String,
        analista: String,
        customFecha: String? = null
    ): Boolean {
        try {
            val db = AppDatabaseHelper(context)
            val state = _uiState.value
            val todayDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val recordFecha = if (!customFecha.isNullOrBlank()) customFecha else todayDate

            val dailyRecord = DailyExperimentRecord(
                fecha = recordFecha,
                tk = tk,
                tempCObs = state.tempCObsText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                apiObs = state.apiObsText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                api60f = state.calculatedApi60FStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                ge60f = state.calculatedSpecGravityStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                densidad15c = state.calculatedDensity15CStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                
                t1Time50 = state.t1_50Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t1Factor50 = state.factor50_1,
                t1Result50 = state.v1_50Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Time50 = state.t2_50Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Factor50 = state.factor50_2,
                t2Result50 = state.v2_50Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                prom50c = state.prom50Val ?: 0.0,

                t1Time80 = state.t1_80Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t1Factor80 = state.factor80_1,
                t1Result80 = state.v1_80Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Time80 = state.t2_80Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Factor80 = state.factor80_2,
                t2Result80 = state.v2_80Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                prom80c = state.prom80Val ?: 0.0,

                reqTemp2_5E = state.reqTemp2_5EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                reqTemp4_0E = state.reqTemp4_0EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,

                jPta = jPta,
                op = op,
                hora = hora,
                horaAmPm = horaAmPm,
                analista = analista
            )
            db.insertRecord(dailyRecord)

            val decenalRecord = DailyExperimentRecord(
                fecha = recordFecha,
                tk = tk,
                tempCObs = state.decTempCObsText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                apiObs = state.decApiObsText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                api60f = state.decCalculatedApi60FStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                ge60f = state.decCalculatedSpecGravityStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                densidad15c = state.decCalculatedDensity15CStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                
                t1Time50 = state.decT1_50Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t1Factor50 = state.decFactor50_1,
                t1Result50 = state.decV1_50Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Time50 = state.decT2_50Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Factor50 = state.decFactor50_2,
                t2Result50 = state.decV2_50Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                prom50c = state.decProm50Val ?: 0.0,

                t1Time80 = state.decT1_80Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t1Factor80 = state.decFactor80_1,
                t1Result80 = state.decV1_80Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Time80 = state.decT2_80Text.replace(',', '.').toDoubleOrNull() ?: 0.0,
                t2Factor80 = state.decFactor80_2,
                t2Result80 = state.decV2_80Str.replace(',', '.').toDoubleOrNull() ?: 0.0,
                prom80c = state.decProm80Val ?: 0.0,

                reqTemp2_5E = state.decReqTemp2_5EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                reqTemp4_0E = state.decReqTemp4_0EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,

                jPta = jPta,
                op = op,
                hora = hora,
                horaAmPm = horaAmPm,
                analista = analista
            )
            val newDecId = db.insertDecenalRecord(decenalRecord)
            if (newDecId != -1L) {
                // Sincronizar reporte comparativo decenal consolidado
                val comparisonReport = com.example.data.DecenalComparisonReport(
                    fecha = recordFecha,
                    tk = tk,
                    jPta = jPta,
                    op = op,
                    hora = hora,
                    horaAmPm = horaAmPm,
                    analista = analista,
                    
                    // Muestra Diaria
                    dApi60f = state.calculatedApi60FStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    dDens15c = state.calculatedDensity15CStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    dProm50c = state.prom50Val ?: 0.0,
                    dProm80c = state.prom80Val ?: 0.0,
                    dReqTemp2_5 = state.reqTemp2_5EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    dReqTemp4_0 = state.reqTemp4_0EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    
                    // Muestra Decenal
                    decApi60f = state.decCalculatedApi60FStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    decDens15c = state.decCalculatedDensity15CStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    decProm50c = state.decProm50Val ?: 0.0,
                    decProm80c = state.decProm80Val ?: 0.0,
                    decReqTemp2_5 = state.decReqTemp2_5EStr.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    decReqTemp4_0 = state.decReqTemp4_0EStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                )
                db.insertDecenalComparisonReport(comparisonReport)

                loadDailyRecords(context)
                loadDecenalRecords(context)
                loadDecenalComparisonReports(context)
                return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    private fun getDatabaseDateSuffix(dates: List<String>): String {
        if (dates.isEmpty()) {
            return java.text.SimpleDateFormat("dd_MM_yyyy", java.util.Locale.US).format(java.util.Date())
        }
        val sdfSource = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US)
        val sdfTarget = java.text.SimpleDateFormat("dd_MM_yyyy", java.util.Locale.US)
        val parsedDates = dates.mapNotNull {
            try {
                sdfSource.parse(it)
            } catch (e: Exception) {
                null
            }
        }.sorted()

        if (parsedDates.isEmpty()) {
            return java.text.SimpleDateFormat("dd_MM_yyyy", java.util.Locale.US).format(java.util.Date())
        }

        val first = sdfTarget.format(parsedDates.first())
        val last = sdfTarget.format(parsedDates.last())
        return if (first == last) {
            first
        } else {
            "desde_${first}_hasta_${last}"
        }
    }

    private fun zipFiles(context: Context, files: List<java.io.File>, zipFileName: String): java.io.File? {
        try {
            val zipFile = java.io.File(context.cacheDir, zipFileName)
            val zipOut = java.util.zip.ZipOutputStream(java.io.FileOutputStream(zipFile))
            val buffer = ByteArray(1024)
            for (file in files) {
                val fileIn = java.io.FileInputStream(file)
                zipOut.putNextEntry(java.util.zip.ZipEntry(file.name))
                var len: Int
                while (fileIn.read(buffer).also { len = it } > 0) {
                    zipOut.write(buffer, 0, len)
                }
                fileIn.close()
                zipOut.closeEntry()
                file.delete()
            }
            zipOut.close()
            return zipFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun ensureDayMonthYearFormat(dateStr: String): String {
        val formats = listOf(
            "dd/MM/yyyy",
            "MM/dd/yyyy",
            "yyyy-MM-dd",
            "d/M/yyyy",
            "M/d/yyyy"
        )
        for (format in formats) {
            try {
                val sdf = java.text.SimpleDateFormat(format, java.util.Locale.US)
                sdf.isLenient = false
                val parsedDate = sdf.parse(dateStr)
                if (parsedDate != null) {
                    return java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US).format(parsedDate)
                }
            } catch (e: Exception) {
                // Ignore and try next format
            }
        }
        return dateStr
    }

    private fun writeDailyCSVRecord(writer: java.io.FileWriter, r: DailyExperimentRecord, identifier: String) {
        val cleanDate = ensureDayMonthYearFormat(r.fecha)
        writer.write("\"Muestra Diaria$identifier\",,,\n")
        writer.write("Fecha,\"$cleanDate\",TK,\"${r.tk}\"\n")
        writer.write(",,,\n")
        writer.write("T observ.,${r.tempCObs},°C,\n")
        writer.write("API observ.,${r.apiObs},,\n")
        writer.write("API a 60F,${r.api60f},,\n")
        writer.write(",,,\n")
        writer.write("GE,${r.ge60f},,\n")
        writer.write("densidad 15C,${r.densidad15c},kg/L,\n")
        writer.write(",,,\n")
        writer.write(",,,\n")
        writer.write("Viscocidad Cinematica,,,\n")
        writer.write("T1,${r.t1Time50},${r.t1Factor50},${r.t1Result50}\n")
        writer.write("T2,${r.t2Time50},${r.t2Factor50},${r.t2Result50}\n")
        writer.write("Prom.50C,${r.prom50c},mm²/s²,\n")
        writer.write(",,,\n")
        writer.write("T1,${r.t1Time80},${r.t1Factor80},${r.t1Result80}\n")
        writer.write("T2,${r.t2Time80},${r.t2Factor80},${r.t2Result80}\n")
        writer.write("Prom.80C,${r.prom80c},mm²/s²,\n")
        writer.write(",,,\n")
        writer.write("2.5E,${r.reqTemp2_5E},°C,\n")
        writer.write("4.0E,${r.reqTemp4_0E},°C,\n")
        writer.write(",,,\n")
        writer.write("J'Pta,\"${r.jPta.replace("\"", "\"\"")}\",,\n")
        writer.write("OP,\"${r.op.replace("\"", "\"\"")}\",,\n")
        writer.write("Hora,\"${r.hora} ${r.horaAmPm}\",,\n")
        writer.write(",,,\n")
        writer.write("Analista,\"${r.analista.replace("\"", "\"\"")}\",,\n")
        writer.write(",,,\n")
        writer.write(",,,\n")
    }

    private fun writeDecenalCSVRecord(writer: java.io.FileWriter, r: DailyExperimentRecord, identifier: String) {
        val cleanDate = ensureDayMonthYearFormat(r.fecha)
        writer.write("\"Muestra Decenal$identifier\",,,\n")
        writer.write("Fecha,\"$cleanDate\",,\n")
        writer.write(",,,\n")
        writer.write("T observ.,${r.tempCObs},°C,\n")
        writer.write("API observ.,${r.apiObs},,\n")
        writer.write("API a 60F,${r.api60f},,\n")
        writer.write(",,,\n")
        writer.write("GE,${r.ge60f},,\n")
        writer.write("densidad 15C,${r.densidad15c},kg/L,\n")
        writer.write(",,,\n")
        writer.write(",,,\n")
        writer.write("Viscocidad Cinematica,,,\n")
        writer.write("T1,${r.t1Time50},${r.t1Factor50},${r.t1Result50}\n")
        writer.write("T2,${r.t2Time50},${r.t2Factor50},${r.t2Result50}\n")
        writer.write("Prom.50C,${r.prom50c},mm²/s²,\n")
        writer.write(",,,\n")
        writer.write("T1,${r.t1Time80},${r.t1Factor80},${r.t1Result80}\n")
        writer.write("T2,${r.t2Time80},${r.t2Factor80},${r.t2Result80}\n")
        writer.write("Prom.80C,${r.prom80c},mm²/s²,\n")
        writer.write(",,,\n")
        writer.write("2.5E,${r.reqTemp2_5E},°C,\n")
        writer.write("4.0E,${r.reqTemp4_0E},°C,\n")
        writer.write(",,,\n")
        writer.write("J'Pta,\"${r.jPta.replace("\"", "\"\"")}\",,\n")
        writer.write("OP,\"${r.op.replace("\"", "\"\"")}\",,\n")
        writer.write("Hora,\"${r.hora} ${r.horaAmPm}\",,\n")
        writer.write(",,,\n")
        writer.write("Analista,\"${r.analista.replace("\"", "\"\"")}\",,\n")
        writer.write(",,,\n")
        writer.write(",,,\n")
    }

    private fun writeComparisonReportCSVRecord(writer: java.io.FileWriter, r: com.example.data.DecenalComparisonReport, identifier: String) {
        val cleanDate = ensureDayMonthYearFormat(r.fecha)
        writer.write("\"Reporte Comparativo Decenal$identifier\",,,,\n")
        writer.write("Fecha,\"$cleanDate\",,,,\n")
        writer.write(",,,,\n")
        writer.write(",Diario,Decenal,,\n")
        writer.write("API,,,,\n")
        writer.write("API a 60 °F,${r.dApi60f},${r.decApi60f},,\n")
        writer.write(",,,,\n")
        val dGe = 141.5 / (r.dApi60f + 131.5)
        val decGe = 141.5 / (r.decApi60f + 131.5)
        writer.write("GE,${String.format(Locale.US, "%.5f", dGe)},${String.format(Locale.US, "%.5f", decGe)},,\n")
        writer.write("densidad 15C,${r.dDens15c},${r.decDens15c},kg/L,\n")
        writer.write(",,,,\n")
        writer.write(",,,,\n")
        writer.write("Viscocidad Cinematica,,,,\n")
        writer.write("Prom.50C,${r.dProm50c},${r.decProm50c},mm²/s²,\n")
        writer.write(",,,,\n")
        writer.write("Prom.80C,${r.dProm80c},${r.decProm80c},mm²/s²,\n")
        writer.write(",,,,\n")
        writer.write("2.5E,${r.dReqTemp2_5},${r.decReqTemp2_5},°C,\n")
        writer.write("4.0E,${r.dReqTemp4_0},${r.decReqTemp4_0},°C,\n")
        writer.write(",,,,\n")
        writer.write("J'Pta,\"${r.jPta.replace("\"", "\"\"")}\",,,,\n")
        writer.write("OP,\"${r.op.replace("\"", "\"\"")}\",,,,\n")
        writer.write("Hora,\"${r.hora} ${r.horaAmPm}\",,,,\n")
        writer.write(",,,,\n")
        writer.write("Analista,\"${r.analista.replace("\"", "\"\"")}\",,,,\n")
        writer.write(",,,,\n")
        writer.write(",,,,\n")
    }

    fun exportDailyDatabaseToCSV(context: Context, specificDates: Set<String>? = null): java.io.File? {
        try {
            val db = AppDatabaseHelper(context)
            val fullList = db.getAllRecords()
            val list = if (specificDates != null) fullList.filter { it.fecha in specificDates } else fullList
            if (list.isEmpty()) return null

            val dateGroups = list.groupBy { it.fecha }

            if (list.size == 1) {
                val r = list.first()
                val file = java.io.File(context.cacheDir, "base_de_datos_diaria_${r.fecha.replace("/", "_")}_id_${r.id}.csv")
                val writer = java.io.FileWriter(file)
                writer.write("sep=,\n")
                
                val dateGroup = dateGroups[r.fecha] ?: emptyList()
                val identifier = if (dateGroup.size > 1) {
                    val sorted = dateGroup.sortedBy { it.id }
                    val index = sorted.indexOfFirst { it.id == r.id } + 1
                    " (#$index)"
                } else ""
                
                writeDailyCSVRecord(writer, r, identifier)
                writer.flush()
                writer.close()
                return file
            } else {
                val tempFiles = mutableListOf<java.io.File>()
                for (r in list) {
                    val file = java.io.File(context.cacheDir, "base_de_datos_diaria_${r.fecha.replace("/", "_")}_id_${r.id}.csv")
                    val writer = java.io.FileWriter(file)
                    writer.write("sep=,\n")
                    
                    val dateGroup = dateGroups[r.fecha] ?: emptyList()
                    val identifier = if (dateGroup.size > 1) {
                        val sorted = dateGroup.sortedBy { it.id }
                        val index = sorted.indexOfFirst { it.id == r.id } + 1
                        " (#$index)"
                    } else ""
                    
                    writeDailyCSVRecord(writer, r, identifier)
                    writer.flush()
                    writer.close()
                    tempFiles.add(file)
                }
                
                val suffix = getDatabaseDateSuffix(list.map { it.fecha })
                val zipFileName = "base_de_datos_diarias_${suffix}.zip"
                return zipFiles(context, tempFiles, zipFileName)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun exportDecenalDatabaseToCSV(context: Context, specificDates: Set<String>? = null): java.io.File? {
        try {
            val db = AppDatabaseHelper(context)
            val fullList = db.getAllDecenalRecords()
            val list = if (specificDates != null) fullList.filter { it.fecha in specificDates } else fullList
            if (list.isEmpty()) return null

            val dateGroups = list.groupBy { it.fecha }

            if (list.size == 1) {
                val r = list.first()
                val file = java.io.File(context.cacheDir, "base_de_datos_decenal_${r.fecha.replace("/", "_")}_id_${r.id}.csv")
                val writer = java.io.FileWriter(file)
                writer.write("sep=,\n")
                
                val dateGroup = dateGroups[r.fecha] ?: emptyList()
                val identifier = if (dateGroup.size > 1) {
                    val sorted = dateGroup.sortedBy { it.id }
                    val index = sorted.indexOfFirst { it.id == r.id } + 1
                    " (#$index)"
                } else ""
                
                writeDecenalCSVRecord(writer, r, identifier)
                writer.flush()
                writer.close()
                return file
            } else {
                val tempFiles = mutableListOf<java.io.File>()
                for (r in list) {
                    val file = java.io.File(context.cacheDir, "base_de_datos_decenal_${r.fecha.replace("/", "_")}_id_${r.id}.csv")
                    val writer = java.io.FileWriter(file)
                    writer.write("sep=,\n")
                    
                    val dateGroup = dateGroups[r.fecha] ?: emptyList()
                    val identifier = if (dateGroup.size > 1) {
                        val sorted = dateGroup.sortedBy { it.id }
                        val index = sorted.indexOfFirst { it.id == r.id } + 1
                        " (#$index)"
                    } else ""
                    
                    writeDecenalCSVRecord(writer, r, identifier)
                    writer.flush()
                    writer.close()
                    tempFiles.add(file)
                }
                
                val suffix = getDatabaseDateSuffix(list.map { it.fecha })
                val zipFileName = "base_de_datos_decenales_${suffix}.zip"
                return zipFiles(context, tempFiles, zipFileName)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun exportDecenalReportsToCSV(context: Context, specificDates: Set<String>? = null): java.io.File? {
        try {
            val db = AppDatabaseHelper(context)
            val fullList = db.getAllDecenalComparisonReports()
            val list = if (specificDates != null) fullList.filter { it.fecha in specificDates } else fullList
            if (list.isEmpty()) return null

            val dateGroups = list.groupBy { it.fecha }

            if (list.size == 1) {
                val r = list.first()
                val file = java.io.File(context.cacheDir, "reporte_comparativo_decenal_${r.fecha.replace("/", "_")}_id_${r.id}.csv")
                val writer = java.io.FileWriter(file)
                writer.write("sep=,\n")
                
                val dateGroup = dateGroups[r.fecha] ?: emptyList()
                val identifier = if (dateGroup.size > 1) {
                    val sorted = dateGroup.sortedBy { it.id }
                    val index = sorted.indexOfFirst { it.id == r.id } + 1
                    " (#$index)"
                } else ""
                
                writeComparisonReportCSVRecord(writer, r, identifier)
                writer.flush()
                writer.close()
                return file
            } else {
                val tempFiles = mutableListOf<java.io.File>()
                for (r in list) {
                    val file = java.io.File(context.cacheDir, "reporte_comparativo_decenal_${r.fecha.replace("/", "_")}_id_${r.id}.csv")
                    val writer = java.io.FileWriter(file)
                    writer.write("sep=,\n")
                    
                    val dateGroup = dateGroups[r.fecha] ?: emptyList()
                    val identifier = if (dateGroup.size > 1) {
                        val sorted = dateGroup.sortedBy { it.id }
                        val index = sorted.indexOfFirst { it.id == r.id } + 1
                        " (#$index)"
                    } else ""
                    
                    writeComparisonReportCSVRecord(writer, r, identifier)
                    writer.flush()
                    writer.close()
                    tempFiles.add(file)
                }
                
                val suffix = getDatabaseDateSuffix(list.map { it.fecha })
                val zipFileName = "reportes_comparativos_decenales_${suffix}.zip"
                return zipFiles(context, tempFiles, zipFileName)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun generateReportsPdf(context: Context, specificDates: Set<String>? = null): java.io.File? {
        try {
            val db = AppDatabaseHelper(context)
            val fullList = db.getAllDecenalComparisonReports()
            val list = if (specificDates != null) fullList.filter { it.fecha in specificDates } else fullList
            if (list.isEmpty()) return null

            val suffix = getDatabaseDateSuffix(list.map { it.fecha })
            val file = java.io.File(context.cacheDir, "reportes_comparativos_decenales_${suffix}.pdf")
            
            val pdfDocument = android.graphics.pdf.PdfDocument()
            
            for (r in list) {
                val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, pdfDocument.pages.size + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                
                val p = android.graphics.Paint()
                canvas.drawColor(android.graphics.Color.WHITE)
                
                val left = 40f
                val right = 555f
                val width = right - left
                
                // Draw Title Section
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                p.color = android.graphics.Color.parseColor("#1E3A8A")
                p.textSize = 15f
                canvas.drawText("LABORATORIO DE VISCOSIDAD", left, 45f, p)
                
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                p.color = android.graphics.Color.parseColor("#475569")
                p.textSize = 9f
                canvas.drawText("SISTEMA DE ANÁLISIS DE HIDROCARBUROS - REPORTE DE ANÁLISIS PARALELO", left, 58f, p)
                
                p.color = android.graphics.Color.parseColor("#1E3A8A")
                p.strokeWidth = 2f
                canvas.drawLine(left, 65f, right, 65f, p)
                
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                p.color = android.graphics.Color.parseColor("#0F172A")
                p.textSize = 12f
                canvas.drawText("REPORTE COMPARATIVO DECENAL", left, 85f, p)
                
                p.textSize = 9f
                p.color = android.graphics.Color.BLACK
                
                var currentY = 105f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Fecha:", left, currentY, p)
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText(r.fecha, left + 40, currentY, p)
                
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Jefe Planta:", left, currentY + 14, p)
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText(r.jPta.ifEmpty { "N/A" }, left + 65, currentY + 14, p)
                
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Operador:", left, currentY + 28, p)
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText(r.op.ifEmpty { "N/A" }, left + 55, currentY + 28, p)
                
                val col2 = 300f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Tanque:", col2, currentY, p)
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText(r.tk, col2 + 45, currentY, p)
                
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Hora:", col2, currentY + 14, p)
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText("${r.hora} ${r.horaAmPm}", col2 + 35, currentY + 14, p)
                
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Analista:", col2, currentY + 28, p)
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText(r.analista.ifEmpty { "N/A" }, col2 + 50, currentY + 28, p)
                
                currentY += 46f
                p.color = android.graphics.Color.parseColor("#E2E8F0")
                p.strokeWidth = 1f
                canvas.drawLine(left, currentY, right, currentY, p)
                
                currentY += 15f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                p.color = android.graphics.Color.parseColor("#1E3A8A")
                p.textSize = 10f
                canvas.drawText("TABLA DE COMPARACIÓN PARALELA", left, currentY, p)
                
                currentY += 10f
                val headY = currentY
                p.color = android.graphics.Color.parseColor("#F1F5F9")
                p.style = android.graphics.Paint.Style.FILL
                canvas.drawRect(left, headY, right, headY + 20, p)
                
                p.color = android.graphics.Color.BLACK
                p.style = android.graphics.Paint.Style.STROKE
                p.strokeWidth = 1f
                canvas.drawRect(left, headY, right, headY + 20, p)
                
                p.style = android.graphics.Paint.Style.FILL
                p.color = android.graphics.Color.parseColor("#0F172A")
                p.textSize = 9f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Propiedad", left + 10, headY + 13, p)
                canvas.drawText("Diaria", left + 200, headY + 13, p)
                canvas.drawText("Decenal", left + 310, headY + 13, p)
                canvas.drawText("Dif.", left + 420, headY + 13, p)
                
                currentY += 20f
                
                val properties = listOf(
                    Pair("Corregido 60°F (°API)", Triple(r.dApi60f, r.decApi60f, "%+1.1f")),
                    Pair("Densidad 15°C (g/cm\u00b3)", Triple(r.dDens15c, r.decDens15c, "%+1.4f")),
                    Pair("Viscosidad 50°C (mm²/s²)", Triple(r.dProm50c, r.decProm50c, "%+1.2f")),
                    Pair("Viscosidad 80°C (mm²/s²)", Triple(r.dProm80c, r.decProm80c, "%+1.2f")),
                    Pair("Temp 2.5 \u00b0E (\u00b0C)", Triple(r.dReqTemp2_5, r.decReqTemp2_5, "%+1.0f")),
                    Pair("Temp 4.0 \u00b0E (\u00b0C)", Triple(r.dReqTemp4_0, r.decReqTemp4_0, "%+1.0f"))
                )
                
                for ((name, triple) in properties) {
                    val rowY = currentY
                    p.style = android.graphics.Paint.Style.FILL
                    p.color = android.graphics.Color.BLACK
                    p.textSize = 9f
                    p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                    
                    canvas.drawText(name, left + 10, rowY + 14, p)
                    
                    val formatStr = if (name.contains("Densidad")) "%.4f" else if (name.contains("API")) "%.1f" else if (name.contains("Temp")) "%.0f" else "%.2f"
                    canvas.drawText(String.format(java.util.Locale.US, formatStr, triple.first), left + 200, rowY + 14, p)
                    canvas.drawText(String.format(java.util.Locale.US, formatStr, triple.second), left + 310, rowY + 14, p)
                    
                    val diff = triple.first - triple.second
                    p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    if (diff != 0.0) {
                        p.color = android.graphics.Color.parseColor("#1D4ED8")
                    }
                    canvas.drawText(String.format(java.util.Locale.US, triple.third, diff), left + 420, rowY + 14, p)
                    
                    p.style = android.graphics.Paint.Style.STROKE
                    p.color = android.graphics.Color.parseColor("#E2E8F0")
                    p.strokeWidth = 1f
                    canvas.drawLine(left, rowY + 20, right, rowY + 20, p)
                    
                    currentY += 20f
                }
                
                p.style = android.graphics.Paint.Style.STROKE
                p.color = android.graphics.Color.parseColor("#0F172A")
                p.strokeWidth = 1f
                canvas.drawRect(left, headY, right, currentY, p)
                
                currentY += 15f
                
                val dLogLog50 = if (r.dProm50c > 0.0) kotlin.math.log10(kotlin.math.log10(r.dProm50c + 0.7)) else 0.0
                val dLogLog80 = if (r.dProm80c > 0.0) kotlin.math.log10(kotlin.math.log10(r.dProm80c + 0.7)) else 0.0
                val dBWalther = if (r.dProm50c > 0.0 && r.dProm80c > 0.0) {
                    (dLogLog50 - dLogLog80) / 0.038548325
                } else 0.0
                val dValid = dBWalther in 2.70..4.30
                
                val decLogLog50 = if (r.decProm50c > 0.0) kotlin.math.log10(kotlin.math.log10(r.decProm50c + 0.7)) else 0.0
                val decLogLog80 = if (r.decProm80c > 0.0) kotlin.math.log10(kotlin.math.log10(r.decProm80c + 0.7)) else 0.0
                val decBWalther = if (r.decProm50c > 0.0 && r.decProm80c > 0.0) {
                    (decLogLog50 - decLogLog80) / 0.038548325
                } else 0.0
                val decValid = decBWalther in 2.70..4.30
                
                p.style = android.graphics.Paint.Style.FILL
                p.color = if (dValid) android.graphics.Color.parseColor("#E8F5E9") else android.graphics.Color.parseColor("#FFEBEE")
                canvas.drawRoundRect(left, currentY, right, currentY + 30, 4f, 4f, p)
                
                p.color = if (dValid) android.graphics.Color.parseColor("#2E7D32") else android.graphics.Color.parseColor("#C62828")
                p.textSize = 8.5f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Muestra Diaria: " + if (dValid) "CONFORME ASTM D341" else "INCONSISTENCIA REOLÓGICA (ASTM D341)", left + 10, currentY + 12, p)
                
                p.color = if (dValid) android.graphics.Color.parseColor("#1B5E20") else android.graphics.Color.parseColor("#B71C1C")
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText("La pendiente de susceptibilidad térmica (B = ${String.format(java.util.Locale.US, "%.3f", dBWalther)}) " +
                               if (dValid) "está dentro del rango de estabilidad industrial [2.70 - 4.30]."
                               else "está fuera del rango de estabilidad industrial [2.70 - 4.30].", left + 10, currentY + 24, p)
                
                currentY += 35f
                
                p.style = android.graphics.Paint.Style.FILL
                p.color = if (decValid) android.graphics.Color.parseColor("#E8F5E9") else android.graphics.Color.parseColor("#FFEBEE")
                canvas.drawRoundRect(left, currentY, right, currentY + 30, 4f, 4f, p)
                
                p.color = if (decValid) android.graphics.Color.parseColor("#2E7D32") else android.graphics.Color.parseColor("#C62828")
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("Muestra Decenal: " + if (decValid) "CONFORME ASTM D341" else "INCONSISTENCIA REOLÓGICA (ASTM D341)", left + 10, currentY + 12, p)
                
                p.color = if (decValid) android.graphics.Color.parseColor("#1B5E20") else android.graphics.Color.parseColor("#B71C1C")
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText("La pendiente de susceptibilidad térmica (B = ${String.format(java.util.Locale.US, "%.3f", decBWalther)}) " +
                               if (decValid) "está dentro del rango de estabilidad industrial [2.70 - 4.30]."
                               else "está fuera del rango de estabilidad industrial [2.70 - 4.30].", left + 10, currentY + 24, p)
                
                currentY += 45f
                
                p.style = android.graphics.Paint.Style.FILL
                p.color = android.graphics.Color.parseColor("#0F172A")
                p.textSize = 10f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                canvas.drawText("RESUMEN EXPLICATIVO DE RESULTADOS", left, currentY, p)
                
                currentY += 8f
                
                val apiChange = r.dApi60f - r.decApi60f
                val explanation = StringBuilder()
                explanation.append("Al comparar la Muestra Diaria y Decenal de fecha ${r.fecha}, observamos una variación de API corregido a 60°F de ${String.format(java.util.Locale.US, "%.1f", apiChange)}° API ")
                if (apiChange > 0.2) {
                    explanation.append("lo cual indica un ligero aumento de fracciones ligeras en la muestra diaria.")
                } else if (apiChange < -0.2) {
                    explanation.append("lo cual sugiere una posible pérdida de compuestos volátiles o acumulación de pesados en la decenal.")
                } else {
                    explanation.append("mostrando una excelente consistencia de pureza y gravedad API.")
                }
                
                explanation.append("\n\nEn cuanto a propiedades térmicas, las temperaturas requeridas para alcanzar las viscosidades de bombeo (2.5 °E y 4.0 °E) cambian en ${String.format(java.util.Locale.US, "%.0f", Math.abs(r.dReqTemp2_5 - r.decReqTemp2_5))} °C. ")
                if (Math.abs(r.dReqTemp2_5 - r.decReqTemp2_5) > 3.0) {
                    explanation.append("Se recomienda coordinar con operación ya que las diferencias térmicas superan los parámetros habituales y exigen alterar temperaturas de bombeo de tanques.")
                } else {
                    explanation.append("La diferencia se encuentra dentro de la tolerancia estándar, indicando un comportamiento fluido-térmico óptimo y estable.")
                }
                
                if (dValid && decValid) {
                    explanation.append("\n\nConsistencia Reológica: Ambas muestras superan las pruebas ASTM D341 de susceptibilidad térmica de forma idónea, certificando la estabilidad de la mezcla frente a cambios de temperatura.")
                } else {
                    explanation.append("\n\nConsistencia Reológica: Se han detectado alertas en la susceptibilidad térmica de una o ambas muestras. Verifique la calibración o posibles residuos de hidrocarburos sólidos.")
                }
                
                p.style = android.graphics.Paint.Style.FILL
                p.color = android.graphics.Color.parseColor("#F8FAFC")
                canvas.drawRoundRect(left, currentY, right, 800f, 6f, 6f, p)
                
                p.style = android.graphics.Paint.Style.STROKE
                p.color = android.graphics.Color.parseColor("#E2E8F0")
                p.strokeWidth = 1f
                canvas.drawRoundRect(left, currentY, right, 800f, 6f, 6f, p)
                
                p.style = android.graphics.Paint.Style.FILL
                p.color = android.graphics.Color.parseColor("#334155")
                p.textSize = 8.5f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                
                val words = explanation.toString().split(" ")
                var textLine = ""
                var textY = currentY + 15
                val maxWidth = width - 20
                for (word in words) {
                    if (word.contains("\n\n")) {
                        val subParts = word.split("\n\n")
                        val testLine = if (textLine.isEmpty()) subParts[0] else "$textLine ${subParts[0]}"
                        canvas.drawText(testLine, left + 10, textY, p)
                        textY += 12
                        textLine = ""
                        for (i in 1 until subParts.size) {
                            if (subParts[i].isNotEmpty()) {
                                textLine = subParts[i]
                            } else {
                                textY += 4
                            }
                        }
                        continue
                    }
                    
                    val testLine = if (textLine.isEmpty()) word else "$textLine $word"
                    val testWidth = p.measureText(testLine)
                    if (testWidth > maxWidth) {
                        canvas.drawText(textLine, left + 10, textY, p)
                        textY += 12
                        textLine = word
                    } else {
                        textLine = testLine
                    }
                }
                if (textLine.isNotEmpty()) {
                    canvas.drawText(textLine, left + 10, textY, p)
                }
                
                p.color = android.graphics.Color.parseColor("#94A3B8")
                p.textSize = 7.5f
                p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                canvas.drawText("Página ${pdfDocument.pages.size + 1} de ${list.size} - Reporte Generado Automáticamente por la Aplicación Viscosidad", left, 825f, p)
                
                pdfDocument.finishPage(page)
            }
            
            val outputStream = java.io.FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.close()
            pdfDocument.close()
            
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun createBackupJson(context: Context): java.io.File? {
        try {
            val db = AppDatabaseHelper(context)
            val daily = db.getAllRecords()
            val decenal = db.getAllDecenalRecords()
            val reports = db.getAllDecenalComparisonReports()
            val custom = db.getAllCustomViscosimetros()

            val backupObj = org.json.JSONObject()

            // 1. Daily
            val dailyArr = org.json.JSONArray()
            for (r in daily) {
                val o = org.json.JSONObject()
                o.put("id", r.id)
                o.put("fecha", r.fecha)
                o.put("tk", r.tk)
                o.put("tempCObs", r.tempCObs)
                o.put("apiObs", r.apiObs)
                o.put("api60f", r.api60f)
                o.put("ge60f", r.ge60f)
                o.put("densidad15c", r.densidad15c)
                o.put("t1Time50", r.t1Time50)
                o.put("t1Factor50", r.t1Factor50)
                o.put("t1Result50", r.t1Result50)
                o.put("t2Time50", r.t2Time50)
                o.put("t2Factor50", r.t2Factor50)
                o.put("t2Result50", r.t2Result50)
                o.put("prom50c", r.prom50c)
                o.put("t1Time80", r.t1Time80)
                o.put("t1Factor80", r.t1Factor80)
                o.put("t1Result80", r.t1Result80)
                o.put("t2Time80", r.t2Time80)
                o.put("t2Factor80", r.t2Factor80)
                o.put("t2Result80", r.t2Result80)
                o.put("prom80c", r.prom80c)
                o.put("reqTemp2_5E", r.reqTemp2_5E)
                o.put("reqTemp4_0E", r.reqTemp4_0E)
                o.put("jPta", r.jPta)
                o.put("op", r.op)
                o.put("hora", r.hora)
                o.put("horaAmPm", r.horaAmPm)
                o.put("analista", r.analista)
                dailyArr.put(o)
            }
            backupObj.put("daily", dailyArr)

            // 2. Decenal
            val decenalArr = org.json.JSONArray()
            for (r in decenal) {
                val o = org.json.JSONObject()
                o.put("id", r.id)
                o.put("fecha", r.fecha)
                o.put("tk", r.tk)
                o.put("tempCObs", r.tempCObs)
                o.put("apiObs", r.apiObs)
                o.put("api60f", r.api60f)
                o.put("ge60f", r.ge60f)
                o.put("densidad15c", r.densidad15c)
                o.put("t1Time50", r.t1Time50)
                o.put("t1Factor50", r.t1Factor50)
                o.put("t1Result50", r.t1Result50)
                o.put("t2Time50", r.t2Time50)
                o.put("t2Factor50", r.t2Factor50)
                o.put("t2Result50", r.t2Result50)
                o.put("prom50c", r.prom50c)
                o.put("t1Time80", r.t1Time80)
                o.put("t1Factor80", r.t1Factor80)
                o.put("t1Result80", r.t1Result80)
                o.put("t2Time80", r.t2Time80)
                o.put("t2Factor80", r.t2Factor80)
                o.put("t2Result80", r.t2Result80)
                o.put("prom80c", r.prom80c)
                o.put("reqTemp2_5E", r.reqTemp2_5E)
                o.put("reqTemp4_0E", r.reqTemp4_0E)
                o.put("jPta", r.jPta)
                o.put("op", r.op)
                o.put("hora", r.hora)
                o.put("horaAmPm", r.horaAmPm)
                o.put("analista", r.analista)
                decenalArr.put(o)
            }
            backupObj.put("decenal", decenalArr)

            // 3. Comparison reports
            val reportsArr = org.json.JSONArray()
            for (r in reports) {
                val o = org.json.JSONObject()
                o.put("id", r.id)
                o.put("fecha", r.fecha)
                o.put("tk", r.tk)
                o.put("jPta", r.jPta)
                o.put("op", r.op)
                o.put("hora", r.hora)
                o.put("horaAmPm", r.horaAmPm)
                o.put("analista", r.analista)
                
                o.put("dApi60f", r.dApi60f)
                o.put("dDens15c", r.dDens15c)
                o.put("dProm50c", r.dProm50c)
                o.put("dProm80c", r.dProm80c)
                o.put("dReqTemp2_5", r.dReqTemp2_5)
                o.put("dReqTemp4_0", r.dReqTemp4_0)
                
                o.put("decApi60f", r.decApi60f)
                o.put("decDens15c", r.decDens15c)
                o.put("decProm50c", r.decProm50c)
                o.put("decProm80c", r.decProm80c)
                o.put("decReqTemp2_5", r.decReqTemp2_5)
                o.put("decReqTemp4_0", r.decReqTemp4_0)
                reportsArr.put(o)
            }
            backupObj.put("reports", reportsArr)

            // 4. Custom viscosímetros
            val customArr = org.json.JSONArray()
            for (v in custom) {
                val o = org.json.JSONObject()
                o.put("id", v.id)
                o.put("serie", v.serie)
                o.put("factor50c1", v.factor50c1)
                o.put("factor50c2", v.factor50c2)
                o.put("factor80c1", v.factor80c1)
                o.put("factor80c2", v.factor80c2)
                customArr.put(o)
            }
            backupObj.put("custom_viscosimetros", customArr)

            val current = java.text.SimpleDateFormat("dd_MM_yyyy_HH_mm", java.util.Locale.US).format(java.util.Date())
            val file = java.io.File(context.cacheDir, "respaldo_viscosidad_creado_${current}.json")
            val writer = java.io.FileWriter(file)
            writer.write(backupObj.toString(4)) // indented style
            writer.flush()
            writer.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun restoreBackupJson(context: Context, jsonString: String, overwrite: Boolean): Boolean {
        try {
            val backupObj = org.json.JSONObject(jsonString)
            val db = AppDatabaseHelper(context)

            if (overwrite) {
                db.clearAllTables()
            }

            // 1. Daily Records
            if (backupObj.has("daily")) {
                val arr = backupObj.getJSONArray("daily")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val rec = DailyExperimentRecord(
                        fecha = o.optString("fecha", ""),
                        tk = o.optString("tk", ""),
                        tempCObs = o.optDouble("tempCObs", 0.0),
                        apiObs = o.optDouble("apiObs", 0.0),
                        api60f = o.optDouble("api60f", 0.0),
                        ge60f = o.optDouble("ge60f", 0.0),
                        densidad15c = o.optDouble("densidad15c", 0.0),
                        t1Time50 = o.optDouble("t1Time50", 0.0),
                        t1Factor50 = o.optDouble("t1Factor50", 0.0),
                        t1Result50 = o.optDouble("t1Result50", 0.0),
                        t2Time50 = o.optDouble("t2Time50", 0.0),
                        t2Factor50 = o.optDouble("t2Factor50", 0.0),
                        t2Result50 = o.optDouble("t2Result50", 0.0),
                        prom50c = o.optDouble("prom50c", 0.0),
                        t1Time80 = o.optDouble("t1Time80", 0.0),
                        t1Factor80 = o.optDouble("t1Factor80", 0.0),
                        t1Result80 = o.optDouble("t1Result80", 0.0),
                        t2Time80 = o.optDouble("t2Time80", 0.0),
                        t2Factor80 = o.optDouble("t2Factor80", 0.0),
                        t2Result80 = o.optDouble("t2Result80", 0.0),
                        prom80c = o.optDouble("prom80c", 0.0),
                        reqTemp2_5E = o.optDouble("reqTemp2_5E", o.optDouble("reqTemp2_5", 0.0)),
                        reqTemp4_0E = o.optDouble("reqTemp4_0E", o.optDouble("reqTemp4_0", 0.0)),
                        jPta = o.optString("jPta", ""),
                        op = o.optString("op", ""),
                        hora = o.optString("hora", ""),
                        horaAmPm = o.optString("horaAmPm", ""),
                        analista = o.optString("analista", "")
                    )
                    db.insertRecord(rec)
                }
            }

            // 2. Decenal Records
            if (backupObj.has("decenal")) {
                val arr = backupObj.getJSONArray("decenal")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val rec = DailyExperimentRecord(
                        fecha = o.optString("fecha", ""),
                        tk = o.optString("tk", ""),
                        tempCObs = o.optDouble("tempCObs", 0.0),
                        apiObs = o.optDouble("apiObs", 0.0),
                        api60f = o.optDouble("api60f", 0.0),
                        ge60f = o.optDouble("ge60f", 0.0),
                        densidad15c = o.optDouble("densidad15c", 0.0),
                        t1Time50 = o.optDouble("t1Time50", 0.0),
                        t1Factor50 = o.optDouble("t1Factor50", 0.0),
                        t1Result50 = o.optDouble("t1Result50", 0.0),
                        t2Time50 = o.optDouble("t2Time50", 0.0),
                        t2Factor50 = o.optDouble("t2Factor50", 0.0),
                        t2Result50 = o.optDouble("t2Result50", 0.0),
                        prom50c = o.optDouble("prom50c", 0.0),
                        t1Time80 = o.optDouble("t1Time80", 0.0),
                        t1Factor80 = o.optDouble("t1Factor80", 0.0),
                        t1Result80 = o.optDouble("t1Result80", 0.0),
                        t2Time80 = o.optDouble("t2Time80", 0.0),
                        t2Factor80 = o.optDouble("t2Factor80", 0.0),
                        t2Result80 = o.optDouble("t2Result80", 0.0),
                        prom80c = o.optDouble("prom80c", 0.0),
                        reqTemp2_5E = o.optDouble("reqTemp2_5E", o.optDouble("reqTemp2_5", 0.0)),
                        reqTemp4_0E = o.optDouble("reqTemp4_0E", o.optDouble("reqTemp4_0", 0.0)),
                        jPta = o.optString("jPta", ""),
                        op = o.optString("op", ""),
                        hora = o.optString("hora", ""),
                        horaAmPm = o.optString("horaAmPm", ""),
                        analista = o.optString("analista", "")
                    )
                    db.insertDecenalRecord(rec)
                }
            }

            // 3. Comparison Reports
            if (backupObj.has("reports")) {
                val arr = backupObj.getJSONArray("reports")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val rep = com.example.data.DecenalComparisonReport(
                        fecha = o.optString("fecha", ""),
                        tk = o.optString("tk", ""),
                        jPta = o.optString("jPta", ""),
                        op = o.optString("op", ""),
                        hora = o.optString("hora", ""),
                        horaAmPm = o.optString("horaAmPm", ""),
                        analista = o.optString("analista", ""),
                        dApi60f = o.optDouble("dApi60f", 0.0),
                        dDens15c = o.optDouble("dDens15c", 0.0),
                        dProm50c = o.optDouble("dProm50c", 0.0),
                        dProm80c = o.optDouble("dProm80c", 0.0),
                        dReqTemp2_5 = o.optDouble("dReqTemp2_5", 0.0),
                        dReqTemp4_0 = o.optDouble("dReqTemp4_0", 0.0),
                        decApi60f = o.optDouble("decApi60f", 0.0),
                        decDens15c = o.optDouble("decDens15c", 0.0),
                        decProm50c = o.optDouble("decProm50c", 0.0),
                        decProm80c = o.optDouble("decProm80c", 0.0),
                        decReqTemp2_5 = o.optDouble("decReqTemp2_5", 0.0),
                        decReqTemp4_0 = o.optDouble("decReqTemp4_0", 0.0)
                    )
                    db.insertDecenalComparisonReport(rep)
                }
            }

            // 4. Custom Viscosímetros
            if (backupObj.has("custom_viscosimetros")) {
                val arr = backupObj.getJSONArray("custom_viscosimetros")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val idVal = o.optString("id", "")
                    val serieVal = o.optString("serie", "")
                    val tA = o.optDouble("temp_a", o.optDouble("tempA", 50.0))
                    val fA1 = o.optDouble("factor_a1", o.optDouble("factorA1", o.optDouble("factor50c1", 0.0)))
                    val fA2 = o.optDouble("factor_a2", o.optDouble("factorA2", o.optDouble("factor50c2", 0.0)))
                    val tB = o.optDouble("temp_b", o.optDouble("tempB", 80.0))
                    val fB1 = o.optDouble("factor_b1", o.optDouble("factorB1", o.optDouble("factor80c1", 0.0)))
                    val fB2 = o.optDouble("factor_b2", o.optDouble("factorB2", o.optDouble("factor80c2", 0.0)))

                    val visc = com.example.data.createViscosimetro(idVal, serieVal, tA, fA1, fA2, tB, fB1, fB2)
                    db.insertCustomViscosimetro(visc)
                }
            }

            loadDailyRecords(context)
            loadDecenalRecords(context)
            loadDecenalComparisonReports(context)
            loadCustomViscosimetros(context)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    fun loadTrashRecords(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            db.purgeOldTrashItems() // automatic 30-day purge
            val list = db.getAllTrashItems()
            _uiState.update { it.copy(trashRecords = list, selectedTrashIds = emptySet()) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun toggleTrashSelection(trashId: Long) {
        _uiState.update { state ->
            val current = state.selectedTrashIds
            val fresh = if (current.contains(trashId)) current - trashId else current + trashId
            state.copy(selectedTrashIds = fresh)
        }
    }

    fun selectAllTrash(select: Boolean) {
        _uiState.update { state ->
            val fresh = if (select) state.trashRecords.map { it.id }.toSet() else emptySet()
            state.copy(selectedTrashIds = fresh)
        }
    }

    fun restoreSelectedTrash(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            val selected = _uiState.value.selectedTrashIds
            selected.forEach { id ->
                db.restoreFromTrash(id)
            }
            loadTrashRecords(context)
            loadDailyRecords(context)
            loadDecenalRecords(context)
            loadDecenalComparisonReports(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteSelectedTrashPermanently(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            val selected = _uiState.value.selectedTrashIds
            selected.forEach { id ->
                db.deleteTrashItemPermanently(id)
            }
            loadTrashRecords(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun emptyTrash(context: Context) {
        try {
            val db = AppDatabaseHelper(context)
            db.emptyTrashBin()
            loadTrashRecords(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun moveToTrash(context: Context, id: Long, tipo: String) {
        try {
            val db = AppDatabaseHelper(context)
            db.moveToTrash(id, tipo)
            loadDailyRecords(context)
            loadDecenalRecords(context)
            loadDecenalComparisonReports(context)
            loadTrashRecords(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun restoreSingleTrashItem(context: Context, trashId: Long) {
        try {
            val db = AppDatabaseHelper(context)
            db.restoreFromTrash(trashId)
            loadTrashRecords(context)
            loadDailyRecords(context)
            loadDecenalRecords(context)
            loadDecenalComparisonReports(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteSingleTrashItemPermanently(context: Context, trashId: Long) {
        try {
            val db = AppDatabaseHelper(context)
            db.deleteTrashItemPermanently(trashId)
            loadTrashRecords(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDailyRecordManualFields(
        context: Context,
        id: Long,
        tk: String,
        hora: String,
        horaAmPm: String,
        jPta: String,
        op: String,
        analista: String
    ) {
        try {
            val db = AppDatabaseHelper(context)
            db.updateDailyRecordManualFields(id, tk, hora, horaAmPm, jPta, op, analista)
            loadDailyRecords(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDecenalRecordManualFields(
        context: Context,
        id: Long,
        tk: String,
        hora: String,
        horaAmPm: String,
        jPta: String,
        op: String,
        analista: String
    ) {
        try {
            val db = AppDatabaseHelper(context)
            db.updateDecenalRecordManualFields(id, tk, hora, horaAmPm, jPta, op, analista)
            loadDecenalRecords(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDecenalComparisonReportManualFields(
        context: Context,
        id: Long,
        tk: String,
        hora: String,
        horaAmPm: String,
        jPta: String,
        op: String,
        analista: String
    ) {
        try {
            val db = AppDatabaseHelper(context)
            db.updateDecenalComparisonReportManualFields(id, tk, hora, horaAmPm, jPta, op, analista)
            loadDecenalComparisonReports(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncWithCloud(context: Context) {
        if (_uiState.value.isCloudSyncing) return
        
        _uiState.update { 
            it.copy(
                isCloudSyncing = true,
                cloudSyncMessage = null,
                cloudSyncSuccess = null
            )
        }
        
        viewModelScope.launch(Dispatchers.IO) {
            val result = com.example.data.CloudSyncManager.syncAll(context)
            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        isCloudSyncing = false,
                        cloudSyncSuccess = result.success,
                        cloudSyncMessage = result.message
                    )
                }
                // Securitize and reload data dynamically to avoid UI blank issues
                loadDailyRecords(context)
                loadDecenalRecords(context)
                loadDecenalComparisonReports(context)
                loadCustomViscosimetros(context)
            }
        }
    }

    fun clearCloudSyncStatus() {
        _uiState.update {
            it.copy(
                cloudSyncMessage = null,
                cloudSyncSuccess = null
            )
        }
    }

    fun setDarkModePreference(context: Context, isDark: Boolean) {
        val prefs = context.getSharedPreferences("CloudSyncPrefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("user_selected_dark_mode", isDark).apply()
        _uiState.update {
            it.copy(userSelectedDarkMode = isDark)
        }
    }

    fun loadDarkModePreference(context: Context) {
        val prefs = context.getSharedPreferences("CloudSyncPrefs", Context.MODE_PRIVATE)
        val savedVal = if (prefs.contains("user_selected_dark_mode")) {
            prefs.getBoolean("user_selected_dark_mode", false)
        } else {
            null
        }
        _uiState.update {
            it.copy(userSelectedDarkMode = savedVal)
        }
    }
}
