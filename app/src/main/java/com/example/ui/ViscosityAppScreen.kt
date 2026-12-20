package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.onFocusChanged
import com.example.data.HydrocarbonData
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViscosityAppScreen(
    viewModel: ViscosityViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val isExpired = remember {
        try {
            val expiryCalendar = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.YEAR, 2026)
                set(java.util.Calendar.MONTH, java.util.Calendar.DECEMBER) // DECEMBER is 11 (0-indexed)
                set(java.util.Calendar.DAY_OF_MONTH, 31)
                set(java.util.Calendar.HOUR_OF_DAY, 23)
                set(java.util.Calendar.MINUTE, 59)
                set(java.util.Calendar.SECOND, 59)
                set(java.util.Calendar.MILLISECOND, 999)
            }
            java.util.Date().after(expiryCalendar.time)
        } catch (e: Exception) {
            false
        }
    }

    if (isExpired) {
        AppExpiredScreen(modifier = modifier)
        return
    }

    val viscosimetrosList = HydrocarbonData.viscosimetros
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showNewRecordForm by remember { mutableStateOf(false) }
    var inputTk by remember { mutableStateOf("") }
    var inputJPta by remember { mutableStateOf("") }
    var inputOp by remember { mutableStateOf("") }
    var inputHora by remember { mutableStateOf("") }
    var inputHoraAmPm by remember { mutableStateOf("A.M.") }
    var inputAnalista by remember { mutableStateOf("") }
    var selectedCustomDate by remember {
        mutableStateOf(java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date()))
    }

    // State, and fields for editing a saved record (manual fields only)
    var recordToEdit by remember { mutableStateOf<com.example.data.DailyExperimentRecord?>(null) }
    var reportToEdit by remember { mutableStateOf<com.example.data.DecenalComparisonReport?>(null) }
    var editIsDecenal by remember { mutableStateOf(false) }
    var editTank by remember { mutableStateOf("") }
    var editHour by remember { mutableStateOf("") }
    var editHourAmPm by remember { mutableStateOf("A.M.") }
    var editJPtaField by remember { mutableStateOf("") }
    var editOpField by remember { mutableStateOf("") }
    var editAnalystField by remember { mutableStateOf("") }

    // Load records from local DB on start
    LaunchedEffect(Unit) {
        viewModel.loadDarkModePreference(context)
        // Carga robusta y asíncrona de los archivos JSON locales en hilos Dispatchers.IO
        com.example.data.HydrocarbonData.loadAllAssetsAsync(context)
        viewModel.loadDailyRecords(context)
        viewModel.loadDecenalRecords(context)
        viewModel.loadDecenalComparisonReports(context)
        viewModel.loadCustomViscosimetros(context)
        viewModel.loadTrashRecords(context)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(310.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "PLANTA TERMOELÉCTRICA",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Laboratorio • Control de Calidad",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))

                NavigationDrawerItem(
                    label = { Text("Calculadora de Viscosidad", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.CALCULATOR,
                    onClick = {
                        viewModel.selectScreen(AppScreen.CALCULATOR)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Calculadora") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Análisis Decenal (Paralelo)", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.DECENAL,
                    onClick = {
                        viewModel.selectScreen(AppScreen.DECENAL)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.AddCircle, contentDescription = "Análisis Decenal") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Base de Datos Diaria", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.HISTORY,
                    onClick = {
                        viewModel.selectScreen(AppScreen.HISTORY)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.List, contentDescription = "Historial Diario") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Base de Datos Decenal", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.DECENAL_HISTORY,
                    onClick = {
                        viewModel.selectScreen(AppScreen.DECENAL_HISTORY)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Historial Decenal") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Reportes Decenales (Contraste)", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.DECENAL_REPORTS,
                    onClick = {
                        viewModel.selectScreen(AppScreen.DECENAL_REPORTS)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Share, contentDescription = "Reportes Decenales") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Viscosímetros", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.VISCOSIMETROS,
                    onClick = {
                        viewModel.selectScreen(AppScreen.VISCOSIMETROS)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Viscosímetros") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Exportación y Respaldo", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.EXPORT_BACKUP,
                    onClick = {
                        viewModel.selectScreen(AppScreen.EXPORT_BACKUP)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Share, contentDescription = "Exportación y Respaldo") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Papelera de Reciclaje", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.currentScreen == AppScreen.PAPELERA,
                    onClick = {
                        viewModel.loadTrashRecords(context)
                        viewModel.selectScreen(AppScreen.PAPELERA)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Delete, contentDescription = "Papelera de Reciclaje") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Dark mode control section
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Modo Oscuro",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val isDarkActive = when (uiState.userSelectedDarkMode) {
                            true -> true
                            false -> false
                            null -> isSystemInDarkTheme()
                        }
                        Text(
                            text = if (isDarkActive) "Activado" else "Desactivado",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    val isDarkActive = when (uiState.userSelectedDarkMode) {
                        true -> true
                        false -> false
                        null -> isSystemInDarkTheme()
                    }
                    DarkModeCustomToggle(
                        isDark = isDarkActive,
                        onToggle = { newValue ->
                            viewModel.setDarkModePreference(context, newValue)
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                Text(
                    text = "Versión Local v${com.example.BuildConfig.VERSION_NAME} • Vigencia: 31/12/2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "LABORATORIO TERMOELÉCTRICO",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            )
                            Text(
                                text = when (uiState.currentScreen) {
                                    AppScreen.CALCULATOR -> "Análisis de Hidrocarburos"
                                    AppScreen.DECENAL -> "Prueba Decenal Comparativa"
                                    AppScreen.HISTORY -> "Base de Datos Diaria"
                                    AppScreen.DECENAL_HISTORY -> "Base de Datos Decenal"
                                    AppScreen.DECENAL_REPORTS -> "Reportes Decenales"
                                    AppScreen.VISCOSIMETROS -> "Catálogo de Viscosímetros"
                                    AppScreen.EXPORT_BACKUP -> "Exportación y Respaldo"
                                    AppScreen.PAPELERA -> "Papelera de Reciclaje"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Abrir Menú")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
            modifier = modifier
        ) { innerPadding ->
            when (uiState.currentScreen) {
                AppScreen.CALCULATOR -> {
                    LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // BANNER DE PROGRESO Y ALERTA DECENAL
                    item {
                        DecenalProgressAndAlertBanner(
                            uniqueDaysCount = uiState.uniqueDailyDaysCount,
                            onNavigateToDecenal = {
                                viewModel.selectScreen(AppScreen.DECENAL)
                            }
                        )
                    }

                    // CASILLA EDITABLE SELECCIÓN FECHA PARA MIGRARE ENSAYOS ANTERIORES
                    item {
                        DateSelectorCard(
                            selectedCustomDate = selectedCustomDate,
                            onDateChange = { selectedCustomDate = it }
                        )
                    }

                    // SECCIÓN 1: DENSIDAD Y API A 60 °F
                    item {
                        SectionDensityAndApi(
                            uiState = uiState,
                            onTempCChange = { viewModel.updateTempCObs(it) },
                            onApiObsChange = { viewModel.updateApiObs(it) }
                        )
                    }

                    // SECCIÓN 2: VISCOSIDAD CINEMÁTICA
                    item {
                        SectionKinematicViscosity(
                            uiState = uiState,
                            viscosimetros = viscosimetrosList,
                            onSeries50Selected = { viewModel.selectVisc50Series(it) },
                            onVisc50Selected = { viewModel.selectViscosimetro50(it) },
                            onT1_50Change = { viewModel.updateT1_50(it) },
                            onT2_50Change = { viewModel.updateT2_50(it) },
                            onSeries80Selected = { viewModel.selectVisc80Series(it) },
                            onVisc80Selected = { viewModel.selectViscosimetro80(it) },
                            onT1_80Change = { viewModel.updateT1_80(it) },
                            onT2_80Change = { viewModel.updateT2_80(it) },
                            onTemp50Selected = { viewModel.selectTempBath1(it) },
                            onTemp80Selected = { viewModel.selectTempBath2(it) }
                        )
                    }

                    // SECCIÓN 3: TEMPERATURAS REQUERIDAS DE CALENTAMIENTO
                    item {
                        SectionHeatingTemperatures(uiState = uiState)
                    }

                    // RECORDATORIO PARA EL EXPEDIENTE DIARIO SI LOS CÁLCULOS ESTÁN LISTOS
                    val isCalculationComplete = uiState.reqTemp2_5EStr != "---" && uiState.reqTemp2_5EStr.isNotEmpty() && !uiState.isViscosityError
                    if (isCalculationComplete) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                modifier = Modifier.fillMaxWidth().testTag("database_save_reminder_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddCircle,
                                            contentDescription = "Completar Registro",
                                            tint = MaterialTheme.colorScheme.onSecondary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Análisis Listo para Guardar",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "Las temperaturas estimadas cumplen el gradiente. Complete el expediente guardándolas en el Historial del día.",
                                            style = MaterialTheme.typography.bodySmall,
                                            lineHeight = 16.sp
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            // Reset inputs
                                            inputTk = ""
                                            inputJPta = ""
                                            inputOp = ""
                                            inputHora = ""
                                            inputHoraAmPm = "A.M."
                                            inputAnalista = ""
                                            showNewRecordForm = true
                                            viewModel.selectScreen(AppScreen.HISTORY)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 4.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Registrar",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Footer / Standard Note
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Cálculos conformes con ASTM D1250 (Densidad) y ASTM D341 (Ecuación Walther para Viscosidad). Base de datos local activa y sincronizada.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center,
                                fontStyle = FontStyle.Italic
                            ),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
                }
                AppScreen.DECENAL -> {
                    DecenalScreenContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
                AppScreen.HISTORY -> {
                    HistoryScreenContent(
                        uiState = uiState,
                        showNewRecordForm = showNewRecordForm,
                        onShowFormChange = { showNewRecordForm = it },
                        inputTk = inputTk,
                        onTkChange = { inputTk = it },
                        inputJPta = inputJPta,
                        onJPtaChange = { inputJPta = it },
                        inputOp = inputOp,
                        onOpChange = { inputOp = it },
                        inputHora = inputHora,
                        onHoraChange = { inputHora = it },
                        inputHoraAmPm = inputHoraAmPm,
                        onHoraAmPmChange = { inputHoraAmPm = it },
                        inputAnalista = inputAnalista,
                        onAnalistaChange = { inputAnalista = it },
                        onSaveRecord = {
                            val isSaved = viewModel.saveCurrentRecord(
                                context = context,
                                tk = inputTk,
                                jPta = inputJPta,
                                op = inputOp,
                                hora = inputHora,
                                horaAmPm = inputHoraAmPm,
                                analista = inputAnalista,
                                customFecha = selectedCustomDate
                            )
                            if (isSaved) {
                                showNewRecordForm = false
                                inputTk = ""
                                inputJPta = ""
                                inputOp = ""
                                inputHora = ""
                                inputHoraAmPm = "A.M."
                                inputAnalista = ""
                                selectedCustomDate = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())
                            }
                        },
                        onDeleteRecord = { recordId ->
                            viewModel.deleteRecord(context, recordId)
                        },
                        onEditRecord = { record ->
                            recordToEdit = record
                            editIsDecenal = false
                            editTank = record.tk
                            editHour = record.hora
                            editHourAmPm = record.horaAmPm
                            editJPtaField = record.jPta
                            editOpField = record.op
                            editAnalystField = record.analista
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
                AppScreen.DECENAL_HISTORY -> {
                    DecenalHistoryScreenContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        onEditRecord = { record ->
                            recordToEdit = record
                            editIsDecenal = true
                            editTank = record.tk
                            editHour = record.hora
                            editHourAmPm = record.horaAmPm
                            editJPtaField = record.jPta
                            editOpField = record.op
                            editAnalystField = record.analista
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
                AppScreen.DECENAL_REPORTS -> {
                    DecenalComparisonReportsScreenContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
                AppScreen.VISCOSIMETROS -> {
                    ViscosimetrosScreenContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
                AppScreen.EXPORT_BACKUP -> {
                    ExportBackupScreenContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
                AppScreen.PAPELERA -> {
                    TrashScreenContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }

    if (recordToEdit != null) {
        AlertDialog(
            onDismissRequest = { recordToEdit = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Editar Registro Manual",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Edite únicamente los campos ingresados manualmente para esta muestra.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = editTank,
                        onValueChange = { editTank = it },
                        label = { Text("Tanque / T.K.") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_field_tank")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editHour,
                            onValueChange = { editHour = formatHourInput(it, editHour) },
                            label = { Text("Hora (HH:MM)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("edit_field_hour")
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        if (editHour.isEmpty()) {
                                            editHour = ":"
                                        }
                                    } else {
                                        if (editHour == ":") {
                                            editHour = ""
                                        }
                                    }
                                }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Formato", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilterChip(
                                    selected = editHourAmPm == "A.M.",
                                    onClick = { editHourAmPm = "A.M." },
                                    label = { Text("AM", fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f).testTag("edit_chip_am")
                                )
                                FilterChip(
                                    selected = editHourAmPm == "P.M.",
                                    onClick = { editHourAmPm = "P.M." },
                                    label = { Text("PM", fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f).testTag("edit_chip_pm")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editJPtaField,
                        onValueChange = { editJPtaField = it },
                        label = { Text("Jefe de Planta (J'Pta)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_field_jpta")
                    )
                    OutlinedTextField(
                        value = editOpField,
                        onValueChange = { editOpField = it },
                        label = { Text("Operador (OP)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_field_op")
                    )
                    OutlinedTextField(
                        value = editAnalystField,
                        onValueChange = { editAnalystField = it },
                        label = { Text("Analista") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_field_analyst")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rec = recordToEdit
                        if (rec != null) {
                            if (editIsDecenal) {
                                viewModel.updateDecenalRecordManualFields(
                                    context = context,
                                    id = rec.id,
                                    tk = editTank,
                                    hora = editHour,
                                    horaAmPm = editHourAmPm,
                                    jPta = editJPtaField,
                                    op = editOpField,
                                    analista = editAnalystField
                                )
                            } else {
                                viewModel.updateDailyRecordManualFields(
                                    context = context,
                                    id = rec.id,
                                    tk = editTank,
                                    hora = editHour,
                                    horaAmPm = editHourAmPm,
                                    jPta = editJPtaField,
                                    op = editOpField,
                                    analista = editAnalystField
                                )
                            }
                        }
                        recordToEdit = null
                    },
                    modifier = Modifier.testTag("edit_dialog_confirm")
                ) {
                    Text("Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { recordToEdit = null },
                    modifier = Modifier.testTag("edit_dialog_cancel")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (reportToEdit != null) {
        AlertDialog(
            onDismissRequest = { reportToEdit = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Editar Reporte Decenal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Edite únicamente los campos ingresados manualmente para este reporte decenal de contraste.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = editTank,
                        onValueChange = { editTank = it },
                        label = { Text("Tanque / T.K.") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_report_tank")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editHour,
                            onValueChange = { editHour = formatHourInput(it, editHour) },
                            label = { Text("Hora (HH:MM)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("edit_report_hour")
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        if (editHour.isEmpty()) {
                                            editHour = ":"
                                        }
                                    } else {
                                        if (editHour == ":") {
                                            editHour = ""
                                        }
                                    }
                                }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Formato", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilterChip(
                                    selected = editHourAmPm == "A.M.",
                                    onClick = { editHourAmPm = "A.M." },
                                    label = { Text("AM", fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f).testTag("edit_report_chip_am")
                                )
                                FilterChip(
                                    selected = editHourAmPm == "P.M.",
                                    onClick = { editHourAmPm = "P.M." },
                                    label = { Text("PM", fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f).testTag("edit_report_chip_pm")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editJPtaField,
                        onValueChange = { editJPtaField = it },
                        label = { Text("Jefe de Planta (J'Pta)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_report_jpta")
                    )
                    OutlinedTextField(
                        value = editOpField,
                        onValueChange = { editOpField = it },
                        label = { Text("Operador (OP)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_report_op")
                    )
                    OutlinedTextField(
                        value = editAnalystField,
                        onValueChange = { editAnalystField = it },
                        label = { Text("Analista") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_report_analyst")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rep = reportToEdit
                        if (rep != null) {
                            viewModel.updateDecenalComparisonReportManualFields(
                                context = context,
                                id = rep.id,
                                tk = editTank,
                                hora = editHour,
                                horaAmPm = editHourAmPm,
                                jPta = editJPtaField,
                                op = editOpField,
                                analista = editAnalystField
                            )
                        }
                        reportToEdit = null
                    },
                    modifier = Modifier.testTag("edit_report_confirm")
                ) {
                    Text("Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { reportToEdit = null },
                    modifier = Modifier.testTag("edit_report_cancel")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun PlantInfoCard() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00C853)) // Stable chemical-green indicator
            )

            Text(
                text = "Área de Química de Combustibles • Planta Termoeléctrica",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun SectionDensityAndApi(
    uiState: ViscosityUiState,
    onTempCChange: (String) -> Unit,
    onApiObsChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = " ρ ",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Densidad y API a 60 °F",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Form inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.tempCObsText,
                    onValueChange = onTempCChange,
                    label = { Text("Temp. Observada (°C)") },
                    placeholder = { Text("Ej. 25.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("txt_temp_c")
                )

                OutlinedTextField(
                    value = uiState.apiObsText,
                    onValueChange = onApiObsChange,
                    label = { Text("API Observado") },
                    placeholder = { Text("Ej. 15.3") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("txt_api_obs")
                )
            }

            // Error notice under inputs if any
            if (uiState.densityErrorStr.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Rango",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = uiState.densityErrorStr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Grid results display of Read-Only / Locked fields
            ResultGrid(
                items = listOf(
                    GridItemSpec(
                        label = "Temp. Fahrenheit",
                        value = uiState.calculatedTempFStr + " °F",
                        tag = "lbl_temp_f"
                    ),
                    GridItemSpec(
                        label = "API Corregido 60°F",
                        value = uiState.calculatedApi60FStr,
                        tag = "lbl_api_60f"
                    ),
                    GridItemSpec(
                        label = "Gravedad Específica",
                        value = uiState.calculatedSpecGravityStr,
                        tag = "lbl_g_esp"
                    ),
                    GridItemSpec(
                        label = "Densidad a 15 °C",
                        value = uiState.calculatedDensity15CStr + " kg/L",
                        tag = "lbl_dens_15c"
                    )
                )
            )
        }
    }
}

@Composable
fun SectionKinematicViscosity(
    uiState: ViscosityUiState,
    viscosimetros: List<com.example.data.Viscosimetro>,
    onSeries50Selected: (String) -> Unit,
    onVisc50Selected: (String) -> Unit,
    onT1_50Change: (String) -> Unit,
    onT2_50Change: (String) -> Unit,
    onSeries80Selected: (String) -> Unit,
    onVisc80Selected: (String) -> Unit,
    onT1_80Change: (String) -> Unit,
    onT2_80Change: (String) -> Unit,
    onTemp50Selected: (Double) -> Unit,
    onTemp80Selected: (Double) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = " ν ",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Viscosidad Cinemática",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sub-sección 50 °C
            ViscosityBathBlock(
                title = "Baño de Calibración a 50 °C",
                dropdownTag = "dd_visc_50",
                selectedSeries = uiState.selectedVisc50Series,
                onSeriesSelected = onSeries50Selected,
                selectedViscId = uiState.selectedVisc50Id,
                viscosimetros =  viscosimetros.filter { it.serie.equals(uiState.selectedVisc50Series, ignoreCase = true) },
                onViscosimetroSelected = onVisc50Selected,
                factor1Label = "Factor_1",
                factor1Value = String.format(Locale.US, "%.5f", uiState.factor50_1),
                factor2Label = "Factor_2",
                factor2Value = String.format(Locale.US, "%.5f", uiState.factor50_2),
                t1Value = uiState.t1_50Text,
                onT1Change = onT1_50Change,
                t1Tag = "txt_t1_50",
                t2Value = uiState.t2_50Text,
                onT2Change = onT2_50Change,
                t2Tag = "txt_t2_50",
                v1Value = uiState.v1_50Str,
                v1Tag = "lbl_v1_50",
                v2Value = uiState.v2_50Str,
                v2Tag = "lbl_v2_50",
                averageValue = uiState.prom50Str,
                averageTag = "lbl_prom_50",
                selectedTemp = uiState.selectedTempBath1,
                onTempSelected = onTemp50Selected
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            // Sub-sección 80 °C
            ViscosityBathBlock(
                title = "Baño de Calibración a 80 °C",
                dropdownTag = "dd_visc_80",
                selectedSeries = uiState.selectedVisc80Series,
                onSeriesSelected = onSeries80Selected,
                selectedViscId = uiState.selectedVisc80Id,
                viscosimetros = viscosimetros.filter { it.serie.equals(uiState.selectedVisc80Series, ignoreCase = true) },
                onViscosimetroSelected = onVisc80Selected,
                factor1Label = "Factor_1",
                factor1Value = String.format(Locale.US, "%.5f", uiState.factor80_1),
                factor2Label = "Factor_2",
                factor2Value = String.format(Locale.US, "%.5f", uiState.factor80_2),
                t1Value = uiState.t1_80Text,
                onT1Change = onT1_80Change,
                t1Tag = "txt_t1_80",
                t2Value = uiState.t2_80Text,
                onT2Change = onT2_80Change,
                t2Tag = "txt_t2_80",
                v1Value = uiState.v1_80Str,
                v1Tag = "lbl_v1_80",
                v2Value = uiState.v2_80Str,
                v2Tag = "lbl_v2_80",
                averageValue = uiState.prom80Str,
                averageTag = "lbl_prom_80",
                selectedTemp = uiState.selectedTempBath2,
                onTempSelected = onTemp80Selected
            )
        }
    }
}

@Composable
fun ViscosityBathBlock(
    title: String,
    dropdownTag: String,
    selectedSeries: String,
    onSeriesSelected: (String) -> Unit,
    selectedViscId: String,
    viscosimetros: List<com.example.data.Viscosimetro>,
    onViscosimetroSelected: (String) -> Unit,
    factor1Label: String,
    factor1Value: String,
    factor2Label: String,
    factor2Value: String,
    t1Value: String,
    onT1Change: (String) -> Unit,
    t1Tag: String,
    t2Value: String,
    onT2Change: (String) -> Unit,
    t2Tag: String,
    v1Value: String,
    v1Tag: String,
    v2Value: String,
    v2Tag: String,
    averageValue: String,
    averageTag: String,
    selectedTemp: Double,
    onTempSelected: (Double) -> Unit
) {
    Column {
        val displayTitle = title.replace("50 °C", "${selectedTemp.toInt()} °C").replace("80 °C", "${selectedTemp.toInt()} °C")
        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Row of Temperature Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Temperatura:",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(0.32f)
            )

            var tempMenuExpanded by remember { mutableStateOf(false) }
            val tempOptions = listOf(30.0, 40.0, 50.0, 60.0, 70.0, 80.0, 90.0, 100.0)

            Box(
                modifier = Modifier
                    .weight(0.68f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .clickable { tempMenuExpanded = true }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag(dropdownTag + "_temp")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedTemp.toInt()} °C",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "▼",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = tempMenuExpanded,
                    onDismissRequest = { tempMenuExpanded = false },
                    modifier = Modifier.width(180.dp)
                ) {
                    tempOptions.forEach { tempOpt ->
                        DropdownMenuItem(
                            text = { Text(text = "${tempOpt.toInt()} °C") },
                            onClick = {
                                onTempSelected(tempOpt)
                                tempMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 1: Dual selectors - Series first, then ID corresponding to selected series
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Viscosímetro:",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(0.32f)
            )

            // Series Selector Dropdown Menu
            var seriesMenuExpanded by remember { mutableStateOf(false) }
            val seriesOptions = listOf("400", "450")

            Box(
                modifier = Modifier
                    .weight(0.34f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .clickable { seriesMenuExpanded = true }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag(dropdownTag + "_series")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Serie $selectedSeries",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "▼",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = seriesMenuExpanded,
                    onDismissRequest = { seriesMenuExpanded = false },
                    modifier = Modifier.width(130.dp)
                ) {
                    seriesOptions.forEach { seriesOption ->
                        DropdownMenuItem(
                            text = { Text(text = "Serie $seriesOption") },
                            onClick = {
                                onSeriesSelected(seriesOption)
                                seriesMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Capillary ID Dropdown Menu
            var idMenuExpanded by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .weight(0.34f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .clickable { idMenuExpanded = true }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag(dropdownTag)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedViscId.ifEmpty { "Seleccionar" },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "▼",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = idMenuExpanded,
                    onDismissRequest = { idMenuExpanded = false },
                    modifier = Modifier.width(150.dp)
                ) {
                    viscosimetros.forEach { visc ->
                        DropdownMenuItem(
                            text = { Text(text = "${visc.id} (S-${visc.serie})") },
                            onClick = {
                                onViscosimetroSelected(visc.id)
                                idMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 2: Locked Calibration Factors
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = factor1Label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = factor1Value, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = factor2Label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = factor2Value, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 3: Editable Flow Times (Tiempo 1 and Tiempo 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = t1Value,
                onValueChange = onT1Change,
                label = { Text("Tiempo 1 (seg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .weight(1f)
                    .testTag(t1Tag)
            )

            OutlinedTextField(
                value = t2Value,
                onValueChange = onT2Change,
                label = { Text("Tiempo 2 (seg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .weight(1f)
                    .testTag(t2Tag)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Row 4: Calculated Viscosities (Viscosidad 1, Viscosidad 2 and Promedio)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Visc. Calc 1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = v1Value + if (v1Value != "---") " mm²/s²" else "",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.testTag(v1Tag)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Visc. Calc 2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = v2Value + if (v2Value != "---") " mm²/s²" else "",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.testTag(v2Tag)
                )
            }

            // Highlighting Average box
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1.3f)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MEDIDA PROMEDIO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                    Text(
                        text = averageValue + if (averageValue != "---") " mm²/s²" else "",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.testTag(averageTag)
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeatingTemperatures(
    uiState: ViscosityUiState
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = " T ",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Calentamiento Requerido",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // New Hybrid Validation QC Alert Banner
            val errCode = uiState.validationErrorCode
            if (errCode != null) {
                val cardBgColor: Color
                val cardBorderColor: Color
                val cardTitle: String
                val cardText: String
                val cardIcon = if (errCode == 0) Icons.Default.CheckCircle else Icons.Default.Warning
                val cardIconTint: Color
                val cardTextColor: Color

                when (errCode) {
                    101 -> {
                        cardBgColor = Color(0xFFFFF8E1) // fondo ámbar claro
                        cardBorderColor = Color(0xFFFFA000) // borde ámbar oscuro
                        cardTextColor = Color(0xFFE65100)
                        cardTitle = "ADVERTENCIA: DISPERSIÓN DE TIEMPO A 50 °C"
                        cardText = "La diferencia entre los tiempos medidos excede el límite operativo del 3.0% (ASTM D445). Las temperaturas de calentamiento se calculan y muestran como REFERENCIA OPERATIVA basadas en los promedios."
                        cardIconTint = Color(0xFFFFA000)
                    }
                    102 -> {
                        cardBgColor = Color(0xFFFFF8E1) // fondo ámbar claro
                        cardBorderColor = Color(0xFFFFA000) // borde ámbar oscuro
                        cardTextColor = Color(0xFFE65100)
                        cardTitle = "ADVERTENCIA: DISPERSIÓN DE TIEMPO A 80 °C"
                        cardText = "La diferencia entre los tiempos medidos excede el límite operativo del 3.0% (ASTM D445). Las temperaturas de calentamiento se calculan y muestran como REFERENCIA OPERATIVA basadas en los promedios."
                        cardIconTint = Color(0xFFFFA000)
                    }
                    103 -> {
                        cardBgColor = Color(0xFFFFF8E1) // fondo ámbar claro
                        cardBorderColor = Color(0xFFFFA000) // borde ámbar oscuro
                        cardTextColor = Color(0xFFE65100)
                        cardTitle = "ADVERTENCIA: DISPERSIÓN DE TIEMPOS EN AMBOS BAÑOS"
                        cardText = "La dispersión de tiempos en ambos baños excede el 3.0% (ASTM D445). Las temperaturas de calentamiento se calculan y muestran como REFERENCIA OPERATIVA basadas en los promedios."
                        cardIconTint = Color(0xFFFFA000)
                    }
                    201 -> {
                        cardBgColor = Color(0xFFFFFDE7) // fondo amarillo claro
                        cardBorderColor = Color(0xFFEF6C00) // borde naranja grueso
                        cardTextColor = Color(0xFFEF6C00)
                        cardTitle = "ADVERTENCIA: INCONSISTENCIA REOLÓGICA"
                        cardText = "La pendiente de susceptibilidad térmica de la muestra (B = ${String.format(Locale.US, "%.3f", uiState.bWaltherVal)}) está fuera del rango de estabilidad industrial [2.70 - 4.30]. Los resultados de calentamiento se muestran como REFERENCIA OPERATIVA."
                        cardIconTint = Color(0xFFEF6C00)
                    }
                    202 -> {
                        cardBgColor = Color(0xFFFFEBEE) // fondo rosa claro
                        cardBorderColor = Color(0xFFD32F2F) // borde rojo grueso
                        cardTextColor = Color(0xFFC62828)
                        cardTitle = "ERROR: INVERSIÓN O DISCREPANCIA TÉRMICA"
                        cardText = uiState.viscosityWarningMessage.ifEmpty { "La viscosidad no disminuye con la temperatura o presenta datos incompatibles con la curva Walther." }
                        cardIconTint = Color(0xFFD32F2F)
                    }
                    else -> { // Success (Code 0)
                        cardBgColor = Color(0xFFE8F5E9) // fondo verde claro
                        cardBorderColor = Color(0xFF2E7D32) // borde verde grueso
                        cardTextColor = Color(0xFF2E7D32)
                        cardTitle = "CONTROL DE CALIDAD APROBADO"
                        cardText = "Datos consistentes conforme a normas ASTM D445 y D341. Temperaturas calculadas con alta precisión."
                        cardIconTint = Color(0xFF2E7D32)
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("qc_result_card"),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(2.dp, cardBorderColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = cardIcon,
                            contentDescription = "QC Icon",
                            tint = cardIconTint,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = cardTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = cardTextColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = cardText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                ),
                                color = cardTextColor.copy(alpha = 0.95f)
                            )
                        }
                    }
                }
            }

            // Results Display block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeatingTargetCard(
                    title = "Viscosidad Objetivo 2.5 °E",
                    targetDesc = "Ideal para inyección (16.7 mm²/s²)",
                    valueText = uiState.reqTemp2_5EStr + if (uiState.reqTemp2_5EStr != "---") " °C" else "",
                    tag = "lbl_temp_2_5_e",
                    modifier = Modifier.weight(1f)
                )

                HeatingTargetCard(
                    title = "Viscosidad Objetivo 4.0 °E",
                    targetDesc = "Ideal para bombeo (29.5 mm²/s²)",
                    valueText = uiState.reqTemp4_0EStr + if (uiState.reqTemp4_0EStr != "---") " °C" else "",
                    tag = "lbl_temp_4_0_e",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun HeatingTargetCard(
    title: String,
    targetDesc: String,
    valueText: String,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = targetDesc,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = valueText,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Monospace
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

// Result Grid Specs Helper
data class GridItemSpec(
    val label: String,
    val value: String,
    val tag: String
)

@Composable
fun ResultGrid(items: List<GridItemSpec>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Break down into 2 rows of 2 columns each
        for (i in 0 until items.size step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (j in 0..1) {
                    val index = i + j
                    if (index < items.size) {
                        val item = items[index]
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.value,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreenContent(
    uiState: ViscosityUiState,
    showNewRecordForm: Boolean,
    onShowFormChange: (Boolean) -> Unit,
    inputTk: String,
    onTkChange: (String) -> Unit,
    inputJPta: String,
    onJPtaChange: (String) -> Unit,
    inputOp: String,
    onOpChange: (String) -> Unit,
    inputHora: String,
    onHoraChange: (String) -> Unit,
    inputHoraAmPm: String,
    onHoraAmPmChange: (String) -> Unit,
    inputAnalista: String,
    onAnalistaChange: (String) -> Unit,
    onSaveRecord: () -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onEditRecord: (com.example.data.DailyExperimentRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val calendar = java.util.Calendar.getInstance()
    val dMonth = calendar.get(java.util.Calendar.MONTH) + 1
    val dYear = calendar.get(java.util.Calendar.YEAR)

    var selectedMonth by remember { mutableStateOf<Int?>(dMonth) }
    var selectedYear by remember { mutableStateOf<Int?>(dYear) }
    
    var monthExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }

    val monthsList = listOf(
        Pair(1, "Enero"),
        Pair(2, "Febrero"),
        Pair(3, "Marzo"),
        Pair(4, "Abril"),
        Pair(5, "Mayo"),
        Pair(6, "Junio"),
        Pair(7, "Julio"),
        Pair(8, "Agosto"),
        Pair(9, "Septiembre"),
        Pair(10, "Octubre"),
        Pair(11, "Noviembre"),
        Pair(12, "Diciembre")
    )
    val selectedMonthName = monthsList.firstOrNull { it.first == selectedMonth }?.second ?: "Todos"
    
    val dYearsArray = uiState.dailyRecords.map { parseMonthYear(it.fecha).year }.filter { it > 0 }.distinct()
    val yearsList = (dYearsArray + dYear).distinct().sortedDescending()

    val filteredRecords = uiState.dailyRecords.filter { r ->
        val parsed = parseMonthYear(r.fecha)
        val monthMatches = selectedMonth == null || parsed.month == selectedMonth
        val yearMatches = selectedYear == null || parsed.year == selectedYear
        monthMatches && yearMatches
    }.sortedByDescending { parseFullDate(it.fecha) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showNewRecordForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("new_record_form_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Nuevo registro",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Completar Registro Diario",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        // Summary pre-filled read-only fields
                        Text(
                            text = "VALORES OBTENIDOS DE LOS CÁLCULOS (Auto-llenado):",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("API Observado / 60°F:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${uiState.apiObsText} / ${uiState.calculatedApi60FStr}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GE / Densidad @ 15°C:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${uiState.calculatedSpecGravityStr} / ${uiState.calculatedDensity15CStr} kg/L", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Promedio Viscosidad (50°C):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${uiState.prom50Str} mm²/s²", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Promedio Viscosidad (80°C):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${uiState.prom80Str} mm²/s²", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("T. Calentamiento (2.5°E / 4.0°E):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${uiState.reqTemp2_5EStr} °C / ${uiState.reqTemp4_0EStr} °C", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Text(
                            text = "DATOS DEL EXPERIMENTO (Llenado Manual):",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        )

                        // Input fields
                        OutlinedTextField(
                            value = inputTk,
                            onValueChange = onTkChange,
                            label = { Text("T.K. (Tanque)") },
                            placeholder = { Text("Ej. TK-102") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("txt_input_tk")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = inputJPta,
                                onValueChange = onJPtaChange,
                                label = { Text("J'PTA") },
                                placeholder = { Text("Ej. JP-1") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.weight(1f).testTag("txt_input_jpta")
                            )

                            OutlinedTextField(
                                value = inputOp,
                                onValueChange = onOpChange,
                                label = { Text("O.P.") },
                                placeholder = { Text("Ej. Operador 1") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.weight(1f).testTag("txt_input_op")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = inputHora,
                                onValueChange = { onHoraChange(formatHourInput(it, inputHora)) },
                                label = { Text("Hora") },
                                placeholder = { Text("Ej. 08:30") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("txt_input_hora")
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            if (inputHora.isEmpty()) {
                                                onHoraChange(":")
                                            }
                                        } else {
                                            if (inputHora == ":") {
                                                onHoraChange("")
                                            }
                                        }
                                    }
                            )

                            // AM/PM Selector
                            Row(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf("A.M.", "P.M.").forEach { label ->
                                    val isSelected = inputHoraAmPm == label
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onHoraAmPmChange(label) }
                                            .padding(vertical = 10.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            textAlign = TextAlign.Center,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = inputAnalista,
                            onValueChange = onAnalistaChange,
                            label = { Text("Analista") },
                            placeholder = { Text("Ej. Ing. Perez") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("txt_input_analista")
                        )

                        val isFormValid = inputTk.isNotBlank() && inputJPta.isNotBlank() && inputOp.isNotBlank() && inputHora.isNotBlank() && inputAnalista.isNotBlank()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onShowFormChange(false) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancelar")
                            }

                            Button(
                                onClick = onSaveRecord,
                                enabled = isFormValid,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    disabledContainerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.weight(1f).testTag("btn_save_record")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Guardar")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Guardar")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Expedientes del Día",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "Bitácora de Control Técnico",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                if (!showNewRecordForm) {
                    Button(
                        onClick = { onShowFormChange(true) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 6.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("btn_nuevo_registro")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Agregar nuevo",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Nuevo Registro",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        if (uiState.dailyRecords.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("filter_card_daily"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "Filtro de Historial (Búsqueda por Mes y Año)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                )
                            }
                            
                            // Reset button to current month/year
                            TextButton(
                                onClick = {
                                    selectedMonth = dMonth
                                    selectedYear = dYear
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(32.dp).testTag("btn_reset_filter_daily")
                            ) {
                                Text("Fecha Actual", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Month selector
                            Box(modifier = Modifier.weight(1.3f)) {
                                OutlinedCard(
                                    onClick = { monthExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedMonthName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = monthExpanded,
                                    onDismissRequest = { monthExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Todos los meses", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            selectedMonth = null
                                            monthExpanded = false
                                        }
                                    )
                                    monthsList.forEach { (num, name) ->
                                        DropdownMenuItem(
                                            text = { Text(name, style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedMonth = num
                                                monthExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            // Year selector
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedCard(
                                    onClick = { yearExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedYear?.toString() ?: "Todos",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = yearExpanded,
                                    onDismissRequest = { yearExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Todos los años", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            selectedYear = null
                                            yearExpanded = false
                                        }
                                    )
                                    yearsList.forEach { yr ->
                                        DropdownMenuItem(
                                            text = { Text(yr.toString(), style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedYear = yr
                                                yearExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.dailyRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Base de datos vacía",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No hay registros guardados",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Garantice valores consistentes en la Calculadora, verifique resultados y complete el expediente del día presionando 'Registrar'.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        } else if (filteredRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Sin resultados",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No se encontraron registros",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "No se encontraron análisis correspondientes a ${selectedMonthName} de ${selectedYear?.toString() ?: "todos los años"}.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Button(
                            onClick = {
                                selectedMonth = null
                                selectedYear = null
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Ver Todos los Registros")
                        }
                    }
                }
            }
        } else {
            val sortedGroups = filteredRecords.groupBy { parseMonthYear(it.fecha) }.toSortedMap()
            sortedGroups.forEach { (monthYear, records) ->
                item(key = "hdr_${monthYear.year}_${monthYear.month}") {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = monthYear.toString(),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                items(records, key = { it.id }) { record ->
                    val sameDayRecords = records.filter { it.fecha == record.fecha }
                    val identifier = if (sameDayRecords.size > 1) {
                        val sorted = sameDayRecords.sortedBy { it.id }
                        val idx = sorted.indexOfFirst { it.id == record.id } + 1
                        " (#$idx)"
                    } else ""
                    HistoryRecordCard(
                        record = record,
                        sameDayIdentifier = identifier,
                        onDelete = { onDeleteRecord(record.id) },
                        onEdit = { onEditRecord(record) }
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryRecordCard(
    record: com.example.data.DailyExperimentRecord,
    sameDayIdentifier: String = "",
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val outlineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val labelColor = MaterialTheme.colorScheme.primary
    val sectionHeaderBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_record_card_${record.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, outlineColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            
            // 1. CABECERA DE LA HOJA (Título oficial del boletín con botón de eliminar discreto)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "MUESTRA DIARIA$sameDayIdentifier",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(28.dp).testTag("edit_record_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar registro",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp).testTag("delete_record_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Borrar registro",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. SECCIÓN: DATOS GENERALES (Cuadrícula del libro de laboratorio)
            // Fila 1: Fecha | Tanque (TK) | J'Pta
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(8.dp)
                ) {
                    Text("FECHA / REGISTRO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.fecha, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("TANQUE / T.K.", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.tk, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("J'PTA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.jPta, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }

            // Fila 2: Operador | Hora | Analista
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(8.dp)
                ) {
                    Text("OPERADOR (O.P.)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.op, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("HORA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("${record.hora} ${record.horaAmPm}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("ANALISTA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.analista, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
                }
            }

            // 3. SECCIÓN: PROPIEDADES FÍSICAS DEL CRUDO
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sectionHeaderBg)
                    .border(0.5.dp, outlineColor)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "PROPIEDADES FÍSICAS DEL HIDROCARBURO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            // Fila 3: Temp. Observada, API Observado & API @ 60°F
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("TEMP. OBSERVADA (°C)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f °C".format(record.tempCObs), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("API OBSERVADO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f".format(record.apiObs), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("API A 60 °F", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f".format(record.api60f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Fila 4: Gravedad Específica (GE) & Densidad @ 15°C
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("GRAVEDAD ESPECÍFICA (GE)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.4f".format(record.ge60f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("DENSIDAD A 15 °C", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.4f kg/L".format(record.densidad15c), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            // 4. SECCIÓN: PRUEBA DE VISCOSIDAD CINEMÁTICA (ASTM D445)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sectionHeaderBg)
                    .border(0.5.dp, outlineColor)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "PRUEBAS DE VISCOSIDAD CINEMÁTICA (ASTM D445)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            // Encabezados de Spreadsheet de Viscosidad con divisiones verticales
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("BAÑO", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("PRUEBA", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("TIEMPO (s)", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("FACTOR", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("RESULTADO (mm²/s²)", modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
            }

            // Baño de 50 °C - Fila T1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("50 °C", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T1", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t1Time50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t1Factor50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t1Result50), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Baño de 50 °C - Fila T2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T2", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t2Time50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t2Factor50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t2Result50), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Promedio a 50 °C con divisiones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Promedio de Viscosidad a 50 °C", modifier = Modifier.weight(4f).padding(horizontal = 8.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.prom50c), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            }

            // Baño de 80 °C - Fila T1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("80 °C", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T1", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t1Time80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t1Factor80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t1Result80), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Baño de 80 °C - Fila T2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T2", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t2Time80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t2Factor80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t2Result80), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Promedio a 80 °C con divisiones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Promedio de Viscosidad a 80 °C", modifier = Modifier.weight(4f).padding(horizontal = 8.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.prom80c), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            }

            // 5. SECCIÓN: TEMPERATURAS ESTIMADAS WALTHER (ASTM D341)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sectionHeaderBg)
                    .border(0.5.dp, outlineColor)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "TEMPERATURAS DE CALENTAMIENTO REQUERIDAS (WALTHER)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LÍMITE A 2.5 °E (16.7 mm²/s²)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f °C".format(record.reqTemp2_5E), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                }
                Box(modifier = Modifier.width(0.5.dp).height(54.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LÍMITE A 4.0 °E (29.5 mm²/s²)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f °C".format(record.reqTemp4_0E), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun DecenalScreenContent(
    viewModel: ViscosityViewModel,
    uiState: ViscosityUiState,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tk by remember { mutableStateOf("") }
    var jPta by remember { mutableStateOf("") }
    var op by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var horaAmPm by remember { mutableStateOf("A.M.") }
    var analista by remember { mutableStateOf("") }
    var selectedCustomDate by remember {
        mutableStateOf(java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date()))
    }

    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // Explicación
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Análisis Simultáneo de Pruebas Decenales",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cada 10 días se realiza la comparación de la Muestra Diaria y la Muestra Decenal Acumulada. Ingrese los datos de ambas en paralelo a continuación.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // SELECCIÓN DE FECHA EDITABLE EN PRUEBA DECENAL
        item {
            DateSelectorCard(
                selectedCustomDate = selectedCustomDate,
                onDateChange = { selectedCustomDate = it }
            )
        }

        // Datos Generales de la Prueba (Común)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Datos Generales Comunes",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = tk,
                            onValueChange = { tk = it },
                            label = { Text("T.K.") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = jPta,
                            onValueChange = { jPta = it },
                            label = { Text("J'Pta") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = op,
                            onValueChange = { op = it },
                            label = { Text("O.P.") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = analista,
                            onValueChange = { analista = it },
                            label = { Text("Analista") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = hora,
                            onValueChange = { hora = formatHourInput(it, hora) },
                            label = { Text("Hora (ej. 10:30)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1.5f)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        if (hora.isEmpty()) {
                                            hora = ":"
                                        }
                                    } else {
                                        if (hora == ":") {
                                            hora = ""
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(12.dp)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        ) {
                            listOf("AM", "PM").forEach { label ->
                                val activeStr = if (label == "AM") "A.M." else "P.M."
                                val isSelected = horaAmPm == activeStr
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { horaAmPm = activeStr },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECCIÓN DIARIA
        item {
            Column {
                Text(
                    text = "MUESTRA DIARIA DE HOY",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                SectionDensityAndApi(
                    uiState = uiState,
                    onTempCChange = { viewModel.updateTempCObs(it) },
                    onApiObsChange = { viewModel.updateApiObs(it) }
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                SectionKinematicViscosity(
                    uiState = uiState,
                    viscosimetros = HydrocarbonData.viscosimetros,
                    onSeries50Selected = { viewModel.selectVisc50Series(it) },
                    onVisc50Selected = { viewModel.selectViscosimetro50(it) },
                    onT1_50Change = { viewModel.updateT1_50(it) },
                    onT2_50Change = { viewModel.updateT2_50(it) },
                    onSeries80Selected = { viewModel.selectVisc80Series(it) },
                    onVisc80Selected = { viewModel.selectViscosimetro80(it) },
                    onT1_80Change = { viewModel.updateT1_80(it) },
                    onT2_80Change = { viewModel.updateT2_80(it) },
                    onTemp50Selected = { viewModel.selectTempBath1(it) },
                    onTemp80Selected = { viewModel.selectTempBath2(it) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                SectionHeatingTemperatures(uiState = uiState)
            }
        }

        // SECCIÓN DECENAL
        item {
            Column {
                Text(
                    text = "Muestra decenal conservada",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                DecenalDensityAndApiCard(uiState = uiState, viewModel = viewModel)

                Spacer(modifier = Modifier.height(12.dp))

                DecenalKinematicViscosityCard(uiState = uiState, viewModel = viewModel)

                Spacer(modifier = Modifier.height(12.dp))

                DecenalHeatingTemperaturesCard(uiState = uiState)
            }
        }

        // TABLA COMPARATIVA DIRECTA
        item {
            DecenalComparisonReportCard(uiState = uiState)
        }

        // ACCIÓN FINAL: GUARDAR PARALELO
        item {
            Button(
                onClick = {
                    if (tk.isBlank() || analista.isBlank()) {
                        android.widget.Toast.makeText(context, "Por favor complete T.K. y Analista", android.widget.Toast.LENGTH_LONG).show()
                    } else {
                        val success = viewModel.saveDecenalParallelExperiment(
                            context = context,
                            tk = tk,
                            jPta = jPta,
                            op = op,
                            hora = hora,
                            horaAmPm = horaAmPm,
                            analista = analista,
                            customFecha = selectedCustomDate
                        )
                        if (success) {
                            android.widget.Toast.makeText(context, "Prueba simultánea guardada exitosamente en sus respectivas bases de datos.", android.widget.Toast.LENGTH_LONG).show()
                            tk = ""
                            jPta = ""
                            op = ""
                            hora = ""
                            analista = ""
                            selectedCustomDate = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())
                            viewModel.selectScreen(AppScreen.DECENAL_HISTORY)
                        } else {
                            android.widget.Toast.makeText(context, "Error al guardar el análisis", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar Ambos Análisis Simultáneamente", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun DecenalDensityAndApiCard(
    uiState: ViscosityUiState,
    viewModel: ViscosityViewModel
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = " ρ ",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Densidad y API a 60 °F (Decenal)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.decTempCObsText,
                    onValueChange = { viewModel.updateDecTempCObs(it) },
                    label = { Text("Temp. Observada (°C)") },
                    placeholder = { Text("Ej. 25.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = uiState.decApiObsText,
                    onValueChange = { viewModel.updateDecApiObs(it) },
                    label = { Text("API Observado") },
                    placeholder = { Text("Ej. 15.3") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.decDensityErrorStr.isNotEmpty()) {
                Text(
                    text = uiState.decDensityErrorStr,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            ResultGrid(
                items = listOf(
                    GridItemSpec(
                        label = "Temp. Fahrenheit",
                        value = uiState.decCalculatedTempFStr + " °F",
                        tag = "dec_lbl_temp_f"
                    ),
                    GridItemSpec(
                        label = "API Corregido 60°F",
                        value = uiState.decCalculatedApi60FStr,
                        tag = "dec_lbl_api_60f"
                    ),
                    GridItemSpec(
                        label = "Gravedad Específica",
                        value = uiState.decCalculatedSpecGravityStr,
                        tag = "dec_lbl_g_esp"
                    ),
                    GridItemSpec(
                        label = "Densidad a 15 °C",
                        value = uiState.decCalculatedDensity15CStr + " kg/L",
                        tag = "dec_lbl_dens_15c"
                    )
                )
            )
        }
    }
}

@Composable
fun DecenalKinematicViscosityCard(
    uiState: ViscosityUiState,
    viewModel: ViscosityViewModel
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = " ν ",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Viscosidad Cinemática (Decenal)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            ViscosityBathBlock(
                title = "Baño de Calibración a 50 °C (Decenal)",
                dropdownTag = "dec_dd_visc_50",
                selectedSeries = uiState.decSelectedVisc50Series,
                onSeriesSelected = { viewModel.selectDecVisc50Series(it) },
                selectedViscId = uiState.decSelectedVisc50Id,
                viscosimetros = HydrocarbonData.viscosimetros.filter { it.serie.equals(uiState.decSelectedVisc50Series, ignoreCase = true) },
                onViscosimetroSelected = { viewModel.selectDecViscosimetro50(it) },
                factor1Label = "Factor_1",
                factor1Value = String.format(Locale.US, "%.5f", uiState.decFactor50_1),
                factor2Label = "Factor_2",
                factor2Value = String.format(Locale.US, "%.5f", uiState.decFactor50_2),
                t1Value = uiState.decT1_50Text,
                onT1Change = { viewModel.updateDecT1_50(it) },
                t1Tag = "dec_txt_t1_50",
                t2Value = uiState.decT2_50Text,
                onT2Change = { viewModel.updateDecT2_50(it) },
                t2Tag = "dec_txt_t2_50",
                v1Value = uiState.decV1_50Str,
                v1Tag = "dec_lbl_v1_50",
                v2Value = uiState.decV2_50Str,
                v2Tag = "dec_lbl_v2_50",
                averageValue = uiState.decProm50Str,
                averageTag = "dec_lbl_prom_50",
                selectedTemp = uiState.decSelectedTempBath1,
                onTempSelected = { viewModel.selectDecTempBath1(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            ViscosityBathBlock(
                title = "Baño de Calibración a 80 °C (Decenal)",
                dropdownTag = "dec_dd_visc_80",
                selectedSeries = uiState.decSelectedVisc80Series,
                onSeriesSelected = { viewModel.selectDecVisc80Series(it) },
                selectedViscId = uiState.decSelectedVisc80Id,
                viscosimetros = HydrocarbonData.viscosimetros.filter { it.serie.equals(uiState.decSelectedVisc80Series, ignoreCase = true) },
                onViscosimetroSelected = { viewModel.selectDecViscosimetro80(it) },
                factor1Label = "Factor_1",
                factor1Value = String.format(Locale.US, "%.5f", uiState.decFactor80_1),
                factor2Label = "Factor_2",
                factor2Value = String.format(Locale.US, "%.5f", uiState.decFactor80_2),
                t1Value = uiState.decT1_80Text,
                onT1Change = { viewModel.updateDecT1_80(it) },
                t1Tag = "dec_txt_t1_80",
                t2Value = uiState.decT2_80Text,
                onT2Change = { viewModel.updateDecT2_80(it) },
                t2Tag = "dec_txt_t2_80",
                v1Value = uiState.decV1_80Str,
                v1Tag = "dec_lbl_v1_80",
                v2Value = uiState.decV2_80Str,
                v2Tag = "dec_lbl_v2_80",
                averageValue = uiState.decProm80Str,
                averageTag = "dec_lbl_prom_80",
                selectedTemp = uiState.decSelectedTempBath2,
                onTempSelected = { viewModel.selectDecTempBath2(it) }
            )
        }
    }
}

@Composable
fun DecenalHeatingTemperaturesCard(uiState: ViscosityUiState) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Temperaturas de Calentamiento (Decenal)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // New Hybrid Validation QC Alert Banner (Decenal)
            val errCode = uiState.decValidationErrorCode
            if (errCode != null) {
                val cardBgColor: Color
                val cardBorderColor: Color
                val cardTitle: String
                val cardText: String
                val cardIcon = if (errCode == 0) Icons.Default.CheckCircle else Icons.Default.Warning
                val cardIconTint: Color
                val cardTextColor: Color

                when (errCode) {
                    101 -> {
                        cardBgColor = Color(0xFFFFEBEE) // fondo rosa claro
                        cardBorderColor = Color(0xFFD32F2F) // borde rojo grueso
                        cardTextColor = Color(0xFFC62828)
                        cardTitle = "ERROR: INESTABILIDAD DE FLUJO A 50 °C"
                        cardText = "La diferencia entre los tiempos medidos excede el límite operativo de repetibilidad industrial del 3.0%. Verifique obstrucciones físicas en el capilar de flujo o errores en la toma de tiempo y repita la prueba."
                        cardIconTint = Color(0xFFD32F2F)
                    }
                    102 -> {
                        cardBgColor = Color(0xFFFFEBEE) // fondo rosa claro
                        cardBorderColor = Color(0xFFD32F2F) // borde rojo grueso
                        cardTextColor = Color(0xFFC62828)
                        cardTitle = "ERROR: INESTABILIDAD DE FLUJO A 80 °C"
                        cardText = "La diferencia entre los tiempos medidos excede el límite operativo de repetibilidad industrial del 3.0%. Verifique obstrucciones físicas en el capilar de flujo o errores en la toma de tiempo y repita la prueba."
                        cardIconTint = Color(0xFFD32F2F)
                    }
                    201 -> {
                        cardBgColor = Color(0xFFFFFDE7) // fondo amarillo claro
                        cardBorderColor = Color(0xFFEF6C00) // borde naranja grueso
                        cardTextColor = Color(0xFFEF6C00)
                        cardTitle = "ADVERTENCIA: INCONSISTENCIA REOLÓGICA"
                        cardText = "La pendiente de susceptibilidad térmica de la muestra (B = ${String.format(Locale.US, "%.3f", uiState.decBWaltherVal)}) está fuera del rango de estabilidad industrial [2.70 - 4.30]. Revise que los factores de calibración de los bulbos seleccionados correspondan al capilar en uso."
                        cardIconTint = Color(0xFFEF6C00)
                    }
                    else -> { // Success (Code 0)
                        cardBgColor = Color(0xFFE8F5E9) // fondo verde claro
                        cardBorderColor = Color(0xFF2E7D32) // borde verde grueso
                        cardTextColor = Color(0xFF2E7D32)
                        cardTitle = "CONTROL DE CALIDAD APROBADO"
                        cardText = "Datos consistentes conforme a normas ASTM D445 y D341. Temperaturas calculadas con alta precisión."
                        cardIconTint = Color(0xFF2E7D32)
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("dec_qc_result_card"),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(2.dp, cardBorderColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = cardIcon,
                            contentDescription = "QC Icon",
                            tint = cardIconTint,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = cardTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = cardTextColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = cardText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                ),
                                color = cardTextColor.copy(alpha = 0.95f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "LÍMITE A 2.5 °E (16.7 mm²/s²)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (uiState.decReqTemp2_5EStr == "---") "---" else "${uiState.decReqTemp2_5EStr} °C",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "LÍMITE A 4.0 °E (29.5 mm²/s²)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (uiState.decReqTemp4_0EStr == "---") "---" else "${uiState.decReqTemp4_0EStr} °C",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DecenalComparisonReportCard(uiState: ViscosityUiState) {
    val apiDaily = uiState.calculatedApi60FStr.toDoubleSafe() ?: 0.0
    val apiDecenal = uiState.decCalculatedApi60FStr.toDoubleSafe() ?: 0.0
    val diffApi = apiDaily - apiDecenal

    val densityDaily = uiState.calculatedDensity15CStr.toDoubleSafe() ?: 0.0
    val densityDecenal = uiState.decCalculatedDensity15CStr.toDoubleSafe() ?: 0.0
    val diffDensity = densityDaily - densityDecenal

    val visc50Daily = uiState.prom50Val ?: 0.0
    val visc50Decenal = uiState.decProm50Val ?: 0.0
    val diffVisc50 = visc50Daily - visc50Decenal

    val visc80Daily = uiState.prom80Val ?: 0.0
    val visc80Decenal = uiState.decProm80Val ?: 0.0
    val diffVisc80 = visc80Daily - visc80Decenal

    val temp25Daily = uiState.reqTemp2_5EStr.toDoubleSafe() ?: 0.0
    val temp25Decenal = uiState.decReqTemp2_5EStr.toDoubleSafe() ?: 0.0
    val diffTemp25 = temp25Daily - temp25Decenal

    val temp40Daily = uiState.reqTemp4_0EStr.toDoubleSafe() ?: 0.0
    val temp40Decenal = uiState.decReqTemp4_0EStr.toDoubleSafe() ?: 0.0
    val diffTemp40 = temp40Daily - temp40Decenal

    // Análisis de Corrección
    val dailyValid = uiState.validationErrorCode == 0
    val decenalValid = uiState.decValidationErrorCode == 0

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Reporte de Contraste Físico-Químico (Muestra Diaria vs. Decenal)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(8.dp)) {
                Text("Propiedad", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                Text("Diaria (Hoy)", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                Text("Decenal (10d)", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                Text("Diferencia", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Corregido a 60°F (°API)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall)
                Text(uiState.calculatedApi60FStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(uiState.decCalculatedApi60FStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(String.format(Locale.US, "%+.1f", diffApi), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = if (diffApi == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Densidad 15°C (g/cm³)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall)
                Text(uiState.calculatedDensity15CStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(uiState.decCalculatedDensity15CStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(String.format(Locale.US, "%+.4f", diffDensity), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = if (diffDensity == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Viscosidad 50°C (mm²/s²)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall)
                Text(uiState.prom50Str, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(uiState.decProm50Str, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(String.format(Locale.US, "%+.2f", diffVisc50), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = if (diffVisc50 == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Viscosidad 80°C (mm²/s²)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall)
                Text(uiState.prom80Str, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(uiState.decProm80Str, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(String.format(Locale.US, "%+.2f", diffVisc80), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = if (diffVisc80 == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Temp. Calentamiento 2.5 °E (°C)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall)
                Text(uiState.reqTemp2_5EStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(uiState.decReqTemp2_5EStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(String.format(Locale.US, "%+.0f", diffTemp25), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = if (diffTemp25 == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Temp. Calentamiento 4.0 °E (°C)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall)
                Text(uiState.reqTemp4_0EStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(uiState.decReqTemp4_0EStr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text(String.format(Locale.US, "%+.0f", diffTemp40), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = if (diffTemp40 == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Análisis de Corrección (Consistencia de Viscosidades):",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Cartel de la consulta diaria
            Surface(
                color = if (dailyValid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Muestra Diaria: " + if (dailyValid) {
                            "CONTROL DE CALIDAD APROBADO"
                        } else {
                            "CONTROL DE CALIDAD RECHAZADO"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = if (dailyValid) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Text(
                        text = if (dailyValid) {
                            "Datos consistentes conforme a normas ASTM D445 y D341 (B = ${String.format(Locale.US, "%.3f", uiState.bWaltherVal)})."
                        } else {
                            val err = uiState.validationErrorCode
                            if (err != null) {
                                when (err) {
                                    101 -> "Aviso 101: Dispersión a 50 °C > 3.0% (ASTM D445). Temp. de referencia operativa."
                                    102 -> "Aviso 102: Dispersión a 80 °C > 3.0% (ASTM D445). Temp. de referencia operativa."
                                    103 -> "Aviso 103: Dispersión en ambos baños > 3.0% (ASTM D445). Temp. de referencia operativa."
                                    201 -> "Aviso 201: Inconsistencia reológica (B = ${String.format(Locale.US, "%.3f", uiState.bWaltherVal)} fuera del rango [2.70 - 4.30] según ASTM D341). Temp. de referencia operativa."
                                    202 -> "Error 202: Inversión de viscosidad o datos incompatibles con Walther."
                                    else -> "Datos con observaciones."
                                }
                            } else {
                                "Datos incompletos o erróneos."
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (dailyValid) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Cartel de la consulta decenal
            Surface(
                color = if (decenalValid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Muestra Decenal: " + if (decenalValid) {
                            "CONTROL DE CALIDAD APROBADO"
                        } else {
                            "CONTROL DE CALIDAD RECHAZADO"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = if (decenalValid) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Text(
                        text = if (decenalValid) {
                            "Datos consistentes conforme a normas ASTM D445 y D341 (B = ${String.format(Locale.US, "%.3f", uiState.decBWaltherVal)})."
                        } else {
                            val err = uiState.decValidationErrorCode
                            if (err != null) {
                                when (err) {
                                    101 -> "Aviso 101: Dispersión a 50 °C > 3.0% (ASTM D445). Temp. de referencia operativa."
                                    102 -> "Aviso 102: Dispersión a 80 °C > 3.0% (ASTM D445). Temp. de referencia operativa."
                                    103 -> "Aviso 103: Dispersión en ambos baños > 3.0% (ASTM D445). Temp. de referencia operativa."
                                    201 -> "Aviso 201: Inconsistencia reológica (B = ${String.format(Locale.US, "%.3f", uiState.decBWaltherVal)} fuera del rango [2.70 - 4.30] según ASTM D341). Temp. de referencia operativa."
                                    202 -> "Error 202: Inversión de viscosidad o datos incompatibles con Walther."
                                    else -> "Datos con observaciones."
                                }
                            } else {
                                "Datos incompletos o erróneos."
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (decenalValid) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                    )
                }
            }
        }
    }
}

@Composable
fun DecenalHistoryScreenContent(
    viewModel: ViscosityViewModel,
    uiState: ViscosityUiState,
    onEditRecord: (com.example.data.DailyExperimentRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val calendar = java.util.Calendar.getInstance()
    val dMonth = calendar.get(java.util.Calendar.MONTH) + 1
    val dYear = calendar.get(java.util.Calendar.YEAR)

    var selectedMonth by remember { mutableStateOf<Int?>(dMonth) }
    var selectedYear by remember { mutableStateOf<Int?>(dYear) }
    
    var monthExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }

    val monthsList = listOf(
        Pair(1, "Enero"),
        Pair(2, "Febrero"),
        Pair(3, "Marzo"),
        Pair(4, "Abril"),
        Pair(5, "Mayo"),
        Pair(6, "Junio"),
        Pair(7, "Julio"),
        Pair(8, "Agosto"),
        Pair(9, "Septiembre"),
        Pair(10, "Octubre"),
        Pair(11, "Noviembre"),
        Pair(12, "Diciembre")
    )
    val selectedMonthName = monthsList.firstOrNull { it.first == selectedMonth }?.second ?: "Todos"
    
    val dYearsArray = uiState.decenalRecords.map { parseMonthYear(it.fecha).year }.filter { it > 0 }.distinct()
    val yearsList = (dYearsArray + dYear).distinct().sortedDescending()

    val filteredRecords = uiState.decenalRecords.filter { r ->
        val parsed = parseMonthYear(r.fecha)
        val monthMatches = selectedMonth == null || parsed.month == selectedMonth
        val yearMatches = selectedYear == null || parsed.year == selectedYear
        monthMatches && yearMatches
    }.sortedByDescending { parseFullDate(it.fecha) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Base de Datos de Pruebas Decenales (Combustible)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Lista oficial de análisis decenales de comparación de combustible de 10 días conservados en la planta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (uiState.decenalRecords.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("filter_card_decenal"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "Filtro de Historial (Búsqueda por Mes y Año)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                )
                            }
                            
                            // Reset button to current month/year
                            TextButton(
                                onClick = {
                                    selectedMonth = dMonth
                                    selectedYear = dYear
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(32.dp).testTag("btn_reset_filter_decenal")
                            ) {
                                Text("Fecha Actual", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Month selector
                            Box(modifier = Modifier.weight(1.3f)) {
                                OutlinedCard(
                                    onClick = { monthExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedMonthName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = monthExpanded,
                                    onDismissRequest = { monthExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Todos los meses", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            selectedMonth = null
                                            monthExpanded = false
                                        }
                                    )
                                    monthsList.forEach { (num, name) ->
                                        DropdownMenuItem(
                                            text = { Text(name, style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedMonth = num
                                                monthExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            // Year selector
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedCard(
                                    onClick = { yearExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedYear?.toString() ?: "Todos",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = yearExpanded,
                                    onDismissRequest = { yearExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Todos los años", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            selectedYear = null
                                            yearExpanded = false
                                        }
                                    )
                                    yearsList.forEach { yr ->
                                        DropdownMenuItem(
                                            text = { Text(yr.toString(), style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedYear = yr
                                                yearExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.decenalRecords.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay expedientes decenales guardados",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        } else if (filteredRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Sin resultados",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No se encontraron registros",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "No se encontraron análisis correspondientes a ${selectedMonthName} de ${selectedYear?.toString() ?: "todos los años"}.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Button(
                            onClick = {
                                selectedMonth = null
                                selectedYear = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Ver Todos los Registros")
                        }
                    }
                }
            }
        } else {
            val sortedGroups = filteredRecords.groupBy { parseMonthYear(it.fecha) }.toSortedMap()
            sortedGroups.forEach { (monthYear, records) ->
                item(key = "dec_hdr_${monthYear.year}_${monthYear.month}") {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = monthYear.toString(),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
                items(records, key = { "dec_${it.id}" }) { record ->
                    val sameDayRecords = records.filter { it.fecha == record.fecha }
                    val identifier = if (sameDayRecords.size > 1) {
                        val sorted = sameDayRecords.sortedBy { it.id }
                        val idx = sorted.indexOfFirst { it.id == record.id } + 1
                        " (#$idx)"
                    } else ""
                    DecenalHistoryRecordCard(
                        record = record,
                        sameDayIdentifier = identifier,
                        onDelete = { viewModel.deleteDecenalRecord(context, record.id) },
                        onEdit = { onEditRecord(record) }
                    )
                }
            }
        }
    }
}

@Composable
fun DecenalHistoryRecordCard(
    record: com.example.data.DailyExperimentRecord,
    sameDayIdentifier: String = "",
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val outlineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val labelColor = MaterialTheme.colorScheme.secondary
    val sectionHeaderBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("decenal_record_card_${record.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, outlineColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            
            // 1. CABECERA DE LA HOJA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "MUESTRA DECENAL$sameDayIdentifier",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(28.dp).testTag("edit_dec_record_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar registro decenal",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp).testTag("delete_dec_record_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Borrar registro decenal",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. SECCIÓN: DATOS GENERALES
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(8.dp)
                ) {
                    Text("FECHA / REGISTRO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.fecha, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("J'PTA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.jPta, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(8.dp)
                ) {
                    Text("OPERADOR (O.P.)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.op, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("HORA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("${record.hora} ${record.horaAmPm}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("ANALISTA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(record.analista, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
                }
            }

            // 3. SECCIÓN: PROPIEDADES FÍSICAS DEL HIDROCARBURO
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sectionHeaderBg)
                    .border(0.5.dp, outlineColor)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "PROPIEDADES FÍSICAS DEL HIDROCARBURO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("TEMP. OBSERVADA (°C)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f °C".format(record.tempCObs), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("API OBSERVADO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f".format(record.apiObs), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("API A 60 °F", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f".format(record.api60f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("GRAVEDAD ESPECÍFICA (GE)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.4f".format(record.ge60f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(0.5.dp).height(46.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    Text("DENSIDAD A 15 °C", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.4f kg/L".format(record.densidad15c), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
            }

            // 4. SECCIÓN: PRUEBA DE VISCOSIDAD CINEMÁTICA (ASTM D445)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sectionHeaderBg)
                    .border(0.5.dp, outlineColor)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "PRUEBAS DE VISCOSIDAD CINEMÁTICA (ASTM D445) - MUESTRA DECENAL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            // Encabezados con divisiones verticales
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("BAÑO", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("PRUEBA", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("TIEMPO (s)", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("FACTOR", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("RESULTADO (mm²/s²)", modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = TextAlign.Center)
            }

            // Baño de 50 °C - Fila T1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("50 °C", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T1", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t1Time50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t1Factor50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t1Result50), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Baño de 50 °C - Fila T2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T2", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t2Time50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t2Factor50), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t2Result50), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Promedio a 50 °C con divisiones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f))
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Promedio de Viscosidad a 50 °C", modifier = Modifier.weight(4f).padding(horizontal = 8.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.prom50c), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
            }

            // Baño de 80 °C - Fila T1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("80 °C", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T1", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t1Time80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t1Factor80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t1Result80), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Baño de 80 °C - Fila T2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("T2", modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.1f s".format(record.t2Time80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.6f".format(record.t2Factor80), modifier = Modifier.weight(1f).padding(6.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.t2Result80), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            // Promedio a 80 °C con divisiones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f))
                    .border(0.5.dp, outlineColor),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Promedio de Viscosidad a 80 °C", modifier = Modifier.weight(4f).padding(horizontal = 8.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(outlineColor))
                Text("%.2f mm²/s²".format(record.prom80c), modifier = Modifier.weight(1.3f).padding(6.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
            }

            // 5. SECCIÓN: TEMPERATURAS ESTIMADAS WALTHER (ASTM D341)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sectionHeaderBg)
                    .border(0.5.dp, outlineColor)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "TEMPERATURAS DE CALENTAMIENTO REQUERIDAS (WALTHER)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, outlineColor)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LÍMITE A 2.5 °E (16.7 mm²/s²)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f °C".format(record.reqTemp2_5E), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                }
                Box(modifier = Modifier.width(0.5.dp).height(54.dp).background(outlineColor))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LÍMITE A 4.0 °E (29.5 mm²/s²)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = labelColor, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("%.1f °C".format(record.reqTemp4_0E), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun DecenalComparisonReportsScreenContent(
    viewModel: ViscosityViewModel,
    uiState: ViscosityUiState,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedReport by remember { mutableStateOf<com.example.data.DecenalComparisonReport?>(null) }

    val calendar = java.util.Calendar.getInstance()
    val dMonth = calendar.get(java.util.Calendar.MONTH) + 1
    val dYear = calendar.get(java.util.Calendar.YEAR)

    var selectedMonth by remember { mutableStateOf<Int?>(dMonth) }
    var selectedYear by remember { mutableStateOf<Int?>(dYear) }
    
    var monthExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }

    val monthsList = listOf(
        Pair(1, "Enero"),
        Pair(2, "Febrero"),
        Pair(3, "Marzo"),
        Pair(4, "Abril"),
        Pair(5, "Mayo"),
        Pair(6, "Junio"),
        Pair(7, "Julio"),
        Pair(8, "Agosto"),
        Pair(9, "Septiembre"),
        Pair(10, "Octubre"),
        Pair(11, "Noviembre"),
        Pair(12, "Diciembre")
    )
    val selectedMonthName = monthsList.firstOrNull { it.first == selectedMonth }?.second ?: "Todos"
    
    val dYearsArray = uiState.decenalComparisonReports.map { parseMonthYear(it.fecha).year }.filter { it > 0 }.distinct()
    val yearsList = (dYearsArray + dYear).distinct().sortedDescending()

    val filteredRecords = uiState.decenalComparisonReports.filter { r ->
        val parsed = parseMonthYear(r.fecha)
        val monthMatches = selectedMonth == null || parsed.month == selectedMonth
        val yearMatches = selectedYear == null || parsed.year == selectedYear
        monthMatches && yearMatches
    }.sortedByDescending { parseFullDate(it.fecha) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Reportes Decenales de Contraste Guardados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Historial consolidado de pruebas comparativas físicas y térmicas de combustibles. Muestra Diaria vs. Muestra Decenal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (uiState.decenalComparisonReports.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("filter_card_reports"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "Filtro de Historial (Búsqueda por Mes y Año)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                )
                            }
                            
                            // Reset button to current month/year
                            TextButton(
                                onClick = {
                                    selectedMonth = dMonth
                                    selectedYear = dYear
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(32.dp).testTag("btn_reset_filter_reports")
                            ) {
                                Text("Fecha Actual", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Month selector
                            Box(modifier = Modifier.weight(1.3f)) {
                                OutlinedCard(
                                    onClick = { monthExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedMonthName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = monthExpanded,
                                    onDismissRequest = { monthExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Todos los meses", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            selectedMonth = null
                                            monthExpanded = false
                                        }
                                    )
                                    monthsList.forEach { (num, name) ->
                                        DropdownMenuItem(
                                            text = { Text(name, style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedMonth = num
                                                monthExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            // Year selector
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedCard(
                                    onClick = { yearExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedYear?.toString() ?: "Todos",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = yearExpanded,
                                    onDismissRequest = { yearExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Todos los años", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            selectedYear = null
                                            yearExpanded = false
                                        }
                                    )
                                    yearsList.forEach { yr ->
                                        DropdownMenuItem(
                                            text = { Text(yr.toString(), style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedYear = yr
                                                yearExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.decenalComparisonReports.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No hay reportes decenales guardados",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        } else if (filteredRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Sin resultados",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No se encontraron reportes",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "No se encontraron análisis correspondientes a ${selectedMonthName} de ${selectedYear?.toString() ?: "todos los años"}.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Button(
                            onClick = {
                                selectedMonth = null
                                selectedYear = null
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Ver Todos los Registros")
                        }
                    }
                }
            }
        } else {
            val sortedGroups = filteredRecords.groupBy { parseMonthYear(it.fecha) }.toSortedMap()
            sortedGroups.forEach { (monthYear, reports) ->
                item(key = "rep_hdr_${monthYear.year}_${monthYear.month}") {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reportes de " + monthYear.toString(),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                items(reports, key = { "rep_${it.id}" }) { report ->
                    Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reporte Decenal - ${report.fecha}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.deleteDecenalComparisonReport(context, report.id) },
                                    modifier = Modifier.size(24.dp).testTag("delete_report_btn_${report.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Borrar Reporte",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Jefe de Planta", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(report.jPta.ifEmpty { "N/A" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text("Operador", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(report.op.ifEmpty { "N/A" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${report.hora} ${report.horaAmPm}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { selectedReport = report },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Ver Contraste", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    if (selectedReport != null) {
        val rep = selectedReport!!
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { selectedReport = null }
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Detalle de Contraste Físico-Químico",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { selectedReport = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "METADATOS DEL ANÁLISIS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("Fecha: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(90.dp))
                                Text(rep.fecha, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("Jefe Planta: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(90.dp))
                                Text(rep.jPta.ifEmpty { "N/A" }, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("Operador: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(90.dp))
                                Text(rep.op.ifEmpty { "N/A" }, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("Analista: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(90.dp))
                                Text(rep.analista.ifEmpty { "N/A" }, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TABLA DE COMPARACIÓN PARALELA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(6.dp)) {
                            Text("Propiedad", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                            Text("Diaria", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                            Text("Decenal", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                            Text("Dif.", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        }

                        val properties = listOf(
                            Pair("Corregido 60°F (°API)", Triple(rep.dApi60f, rep.decApi60f, "%+1.1f")),
                            Pair("Densidad 15°C (g/cm³)", Triple(rep.dDens15c, rep.decDens15c, "%+1.4f")),
                            Pair("Viscosidad 50°C (mm²/s²)", Triple(rep.dProm50c, rep.decProm50c, "%+1.2f")),
                            Pair("Viscosidad 80°C (mm²/s²)", Triple(rep.dProm80c, rep.decProm80c, "%+1.2f")),
                            Pair("Temp 2.5 °E (°C)", Triple(rep.dReqTemp2_5, rep.decReqTemp2_5, "%+1.0f")),
                            Pair("Temp 4.0 °E (°C)", Triple(rep.dReqTemp4_0, rep.decReqTemp4_0, "%+1.0f"))
                        )

                        properties.forEach { (name, values) ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(name, modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall)
                                Text(String.format(Locale.US, if (name.contains("Densidad")) "%.4f" else if (name.contains("API")) "%.1f" else if (name.contains("Temp")) "%.0f" else "%.2f", values.first), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                                Text(String.format(Locale.US, if (name.contains("Densidad")) "%.4f" else if (name.contains("API")) "%.1f" else if (name.contains("Temp")) "%.0f" else "%.2f", values.second), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                                val diff = values.first - values.second
                                Text(
                                    text = String.format(Locale.US, values.third, diff),
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold,
                                    color = if (diff == 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "ANÁLISIS DE CORRECCIÓN (INFORME)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Evaluación Diaria
                    val dLogLog50 = if (rep.dProm50c > 0.0) kotlin.math.log10(kotlin.math.log10(rep.dProm50c + 0.7)) else 0.0
                    val dLogLog80 = if (rep.dProm80c > 0.0) kotlin.math.log10(kotlin.math.log10(rep.dProm80c + 0.7)) else 0.0
                    val dBWalther = if (rep.dProm50c > 0.0 && rep.dProm80c > 0.0) {
                        (dLogLog50 - dLogLog80) / 0.038548325
                    } else 0.0
                    val dValid = dBWalther in 2.70..4.30

                    Surface(
                        color = if (dValid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                "Muestra Diaria: " + if (dValid) {
                                    "CONFORME ASTM D341"
                                } else {
                                    "INCONSISTENCIA REOLÓGICA (ASTM D341)"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = if (dValid) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Text(
                                "La pendiente de susceptibilidad térmica (B = ${String.format(Locale.US, "%.3f", dBWalther)}) " +
                                if (dValid) "está dentro del rango de estabilidad industrial [2.70 - 4.30]."
                                else "está fuera del rango de estabilidad industrial [2.70 - 4.30].",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (dValid) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Evaluación Decenal
                    val decLogLog50 = if (rep.decProm50c > 0.0) kotlin.math.log10(kotlin.math.log10(rep.decProm50c + 0.7)) else 0.0
                    val decLogLog80 = if (rep.decProm80c > 0.0) kotlin.math.log10(kotlin.math.log10(rep.decProm80c + 0.7)) else 0.0
                    val decBWalther = if (rep.decProm50c > 0.0 && rep.decProm80c > 0.0) {
                        (decLogLog50 - decLogLog80) / 0.038548325
                    } else 0.0
                    val decValid = decBWalther in 2.70..4.30

                    Surface(
                        color = if (decValid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                "Muestra Decenal: " + if (decValid) {
                                    "CONFORME ASTM D341"
                                } else {
                                    "INCONSISTENCIA REOLÓGICA (ASTM D341)"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = if (decValid) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Text(
                                "La pendiente de susceptibilidad térmica (B = ${String.format(Locale.US, "%.3f", decBWalther)}) " +
                                if (decValid) "está dentro del rango de estabilidad industrial [2.70 - 4.30]."
                                else "está fuera del rango de estabilidad industrial [2.70 - 4.30].",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (decValid) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "RESUMEN EXPLICATIVO DE RESULTADOS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            val apiChange = rep.dApi60f - rep.decApi60f
                            val densChange = rep.dDens15c - rep.decDens15c
                            val visc50Change = rep.dProm50c - rep.decProm50c
                            
                            val explanation = StringBuilder()
                            explanation.append("Al comparar la Muestra Diaria y Decenal de fecha ${rep.fecha}, observamos una variación de API corregido a 60°F de ${String.format(Locale.US, "%.1f", apiChange)}° API ")
                            if (apiChange > 0.2) {
                                explanation.append("lo cual indica un ligero aumento de fracciones ligeras en la muestra diaria.")
                            } else if (apiChange < -0.2) {
                                explanation.append("lo cual sugiere una posible pérdida de compuestos volátiles o acumulación de pesados en la decenal.")
                            } else {
                                explanation.append("mostrando una excelente consistencia de pureza y gravedad API.")
                            }
                            
                            explanation.append("\n\nEn cuanto a propiedades térmicas, las temperaturas requeridas para alcanzar las viscosidades de bombeo (2.5 °E y 4.0 °E) cambian en ${String.format(Locale.US, "%.0f", Math.abs(rep.dReqTemp2_5 - rep.decReqTemp2_5))} °C. ")
                            if (Math.abs(rep.dReqTemp2_5 - rep.decReqTemp2_5) > 3.0) {
                                explanation.append("Se recomienda coordinar con operación ya que las diferencias térmicas superan los parámetros habituales y exigen alterar temperaturas de bombeo de tanques.")
                            } else {
                                explanation.append("La diferencia se encuentra dentro de la tolerancia estándar, indicando un comportamiento fluido-térmico óptimo y estable.")
                            }
                            
                            if (dValid && decValid) {
                                explanation.append("\n\nConsistencia Reológica: Ambas muestras superan las pruebas ASTM D341 de susceptibilidad térmica de forma idónea, certificando la estabilidad de la mezcla frente a cambios de temperatura.")
                            } else {
                                explanation.append("\n\nConsistencia Reológica: Se han detectado alertas en la susceptibilidad térmica de una o ambas muestras. Verifique la calibración o posibles residuos de hidrocarburos sólidos.")
                            }
                            
                            Text(
                                text = explanation.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = { selectedReport = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cerrar Detalle")
                    }
                }
            }
        }
    }
}

@Composable
fun ViscosimetrosScreenContent(
    viewModel: ViscosityViewModel,
    uiState: ViscosityUiState,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showForm by remember { mutableStateOf(false) }

    // Form states
    var id by remember { mutableStateOf("") }
    var serie by remember { mutableStateOf("") }
    var tempAStr by remember { mutableStateOf("50.0") }
    var factor50c1 by remember { mutableStateOf("") }
    var factor50c2 by remember { mutableStateOf("") }
    var tempBStr by remember { mutableStateOf("80.0") }
    var factor80c1 by remember { mutableStateOf("") }
    var factor80c2 by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Catálogo de Viscosímetros",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Consulte los viscosímetros preinstalados o configure nuevos instrumentos ingresando sus series y factores.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showForm = !showForm }
                        ) {
                            Icon(
                                imageVector = if (showForm) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = if (showForm) "Cerrar formulario" else "Agregar viscosímetro",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (!showForm) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showForm = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Añadir Nuevo Viscosímetro", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (showForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Configurar Nuevo Viscosímetro",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        errorMessage?.let {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                                }
                            }
                        }

                        successMessage?.let {
                            Surface(
                                color = Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFF1B5E20))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = id,
                            onValueChange = { id = it.take(20) },
                            label = { Text("ID / Identificación (ej, V-6)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
                        )

                        OutlinedTextField(
                            value = serie,
                            onValueChange = { serie = it.take(25) },
                            label = { Text("Número de Serie (ej, 1028-A)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.List, contentDescription = null) }
                        )

                        Text(
                            text = "Factores de Calibración A",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = tempAStr,
                                onValueChange = { tempAStr = it.replace(',', '.') },
                                label = { Text("Temp A (°C)") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                )
                            )
                            OutlinedTextField(
                                value = factor50c1,
                                onValueChange = { factor50c1 = it.replace(',', '.') },
                                label = { Text("Factor A1") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                )
                            )
                            OutlinedTextField(
                                value = factor50c2,
                                onValueChange = { factor50c2 = it.replace(',', '.') },
                                label = { Text("Factor A2") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                )
                            )
                        }

                        Text(
                            text = "Factores de Calibración B",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = tempBStr,
                                onValueChange = { tempBStr = it.replace(',', '.') },
                                label = { Text("Temp B (°C)") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                )
                            )
                            OutlinedTextField(
                                value = factor80c1,
                                onValueChange = { factor80c1 = it.replace(',', '.') },
                                label = { Text("Factor B1") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                )
                            )
                            OutlinedTextField(
                                value = factor80c2,
                                onValueChange = { factor80c2 = it.replace(',', '.') },
                                label = { Text("Factor B2") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showForm = false
                                    errorMessage = null
                                    successMessage = null
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar")
                            }

                            Button(
                                onClick = {
                                    errorMessage = null
                                    successMessage = null
                                    val cleanId = id.trim()
                                    val cleanSerie = serie.trim()
                                    val tA = tempAStr.toDoubleSafe()
                                    val fA1 = factor50c1.toDoubleSafe()
                                    val fA2 = factor50c2.toDoubleSafe()
                                    val tB = tempBStr.toDoubleSafe()
                                    val fB1 = factor80c1.toDoubleSafe()
                                    val fB2 = factor80c2.toDoubleSafe()

                                    if (cleanId.isEmpty()) {
                                        errorMessage = "Ingrese una identificación válida para el viscosímetro."
                                        return@Button
                                    }
                                    if (cleanSerie.isEmpty()) {
                                        errorMessage = "Ingrese el número de serie de calibración."
                                        return@Button
                                    }
                                    if (tA == null || fA1 == null || fA2 == null || tB == null || fB1 == null || fB2 == null) {
                                        errorMessage = "Asegúrese de ingresar valores numéricos válidos para temperaturas y factores."
                                        return@Button
                                    }

                                    // Check unique id
                                    val idExists = com.example.data.HydrocarbonData.viscosimetros.any { it.id.equals(cleanId, ignoreCase = true) }
                                    if (idExists) {
                                        errorMessage = "Ya existe un viscosímetro registrado bajo la identificación '$cleanId'."
                                        return@Button
                                    }

                                    val ok = viewModel.addCustomViscosimetro(
                                        context,
                                        cleanId,
                                        cleanSerie,
                                        tA,
                                        fA1,
                                        fA2,
                                        tB,
                                        fB1,
                                        fB2
                                    )
                                    if (ok) {
                                        successMessage = "¡Viscosímetro '$cleanId' registrado exitosamente e integrado al sistema!"
                                        id = ""
                                        serie = ""
                                        tempAStr = "50.0"
                                        factor50c1 = ""
                                        factor50c2 = ""
                                        tempBStr = "80.0"
                                        factor80c1 = ""
                                        factor80c2 = ""
                                    } else {
                                        errorMessage = "Error de persistencia de datos al guardar en el almacenamiento local."
                                    }
                                },
                                modifier = Modifier.weight(1.5f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Registrar Instrumento")
                            }
                        }
                    }
                }
            }
        }

        // Show ALL instruments!
        val allInstruments = com.example.data.HydrocarbonData.viscosimetros
        if (allInstruments.isEmpty()) {
            item {
                Text(
                    text = "No se encontraron viscosímetros disponibles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(allInstruments, key = { "visc_${it.id}" }) { v ->
                val isCustom = uiState.customViscosimetros.any { it.id == v.id }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCustom) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = if (isCustom) Icons.Default.Edit else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isCustom) MaterialTheme.colorScheme.primary else Color(0xFF2E7D32),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Viscosímetro ${v.id}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Serie: ${v.serie} • " + if (isCustom) "Instrumento Personalizado" else "Calibración Preinstalada",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isCustom) {
                                IconButton(
                                    onClick = { viewModel.deleteCustomViscosimetro(context, v.id) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar instrumento",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Factores a 50 °C", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("F1: ${v.factor50c1}", style = MaterialTheme.typography.bodySmall)
                                Text("F2: ${v.factor50c2}", style = MaterialTheme.typography.bodySmall)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Factores a 80 °C", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("F1: ${v.factor80c1}", style = MaterialTheme.typography.bodySmall)
                                Text("F2: ${v.factor80c2}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun String.toDoubleSafe(): Double? {
    val clean = this.replace(',', '.').trim()
    return clean.toDoubleOrNull()
}

data class MonthYear(val year: Int, val month: Int) : Comparable<MonthYear> {
    override fun compareTo(other: MonthYear): Int {
        val yearCompare = other.year.compareTo(this.year)
        if (yearCompare != 0) return yearCompare
        return other.month.compareTo(this.month)
    }

    override fun toString(): String {
        val monthName = when (month) {
            1 -> "Enero"
            2 -> "Febrero"
            3 -> "Marzo"
            4 -> "Abril"
            5 -> "Mayo"
            6 -> "Junio"
            7 -> "Julio"
            8 -> "Agosto"
            9 -> "Septiembre"
            10 -> "Octubre"
            11 -> "Noviembre"
            12 -> "Diciembre"
            else -> "Otros"
        }
        return "$monthName $year"
    }
}

fun parseMonthYear(dateStr: String): MonthYear {
    val parts = dateStr.split("/")
    if (parts.size == 3) {
        val month = parts[1].toIntOrNull() ?: 0
        val year = parts[2].toIntOrNull() ?: 0
        return MonthYear(year, month)
    }
    return MonthYear(0, 0)
}

fun parseFullDate(dateStr: String): java.util.Date {
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US)
    return try {
        sdf.parse(dateStr) ?: java.util.Date(0)
    } catch (e: Exception) {
        java.util.Date(0)
    }
}

@Composable
fun ExportBackupScreenContent(
    viewModel: ViscosityViewModel,
    uiState: ViscosityUiState,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    var exportTotal by remember { mutableStateOf(true) }
    var selectedFilterDate by remember { mutableStateOf("") }
    var selectedExportDates by remember { mutableStateOf<Set<String>>(emptySet()) }

    val saveJsonLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val backupFile = viewModel.createBackupJson(context)
                if (backupFile != null) {
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        backupFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    statusMessage = "Copia de seguridad guardada localmente de forma exitosa."
                    isErrorStatus = false
                } else {
                    statusMessage = "Error al intentar crear el archivo de respaldo."
                    isErrorStatus = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                statusMessage = "Error al guardar la copia de seguridad: ${e.message}"
                isErrorStatus = true
            }
        }
    }

    val savePdfLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            try {
                val targetDates = if (exportTotal) null else selectedExportDates.ifEmpty { null }
                val pdfFile = viewModel.generateReportsPdf(context, targetDates)
                if (pdfFile != null) {
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        pdfFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    statusMessage = "Reportes comparativos en PDF guardados exitosamente."
                    isErrorStatus = false
                } else {
                    statusMessage = "Error al intentar generar el archivo PDF de reportes."
                    isErrorStatus = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                statusMessage = "Error al guardar los reportes en PDF: ${e.message}"
                isErrorStatus = true
            }
        }
    }

    // Loaded backup info for preview
    var loadedBackupJson by remember { mutableStateOf<String?>(null) }
    var loadedDailyCount by remember { mutableStateOf(0) }
    var loadedDecenalCount by remember { mutableStateOf(0) }
    var loadedReportsCount by remember { mutableStateOf(0) }
    var loadedCustomCount by remember { mutableStateOf(0) }

    // Confirmation dialogues
    var showMergeConfirmation by remember { mutableStateOf(false) }
    var showOverwriteConfirmation by remember { mutableStateOf(false) }

    val filePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val jsonText = inputStream?.bufferedReader()?.use { it.readText() }
                if (jsonText != null) {
                    // Try parsing to validate it before load
                    val obj = org.json.JSONObject(jsonText)
                    loadedBackupJson = jsonText
                    loadedDailyCount = if (obj.has("daily")) obj.getJSONArray("daily").length() else 0
                    loadedDecenalCount = if (obj.has("decenal")) obj.getJSONArray("decenal").length() else 0
                    loadedReportsCount = if (obj.has("reports")) obj.getJSONArray("reports").length() else 0
                    loadedCustomCount = if (obj.has("custom_viscosimetros")) obj.getJSONArray("custom_viscosimetros").length() else 0

                    statusMessage = "Copia de seguridad leída correctamente. Revise la vista previa de datos a continuación antes de proceder."
                    isErrorStatus = false
                } else {
                    statusMessage = "El archivo seleccionado está vacío o no contiene texto legible."
                    isErrorStatus = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                statusMessage = "Error al analizar el archivo JSON de respaldo: ${e.message}"
                isErrorStatus = true
            }
        }
    }

    fun handleShare(file: java.io.File, type: String) {
        try {
            val authority = "${context.packageName}.fileprovider"
            val uri = androidx.core.content.FileProvider.getUriForFile(context, authority, file)
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                this.type = if (type == "application/json") "text/plain" else type
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                this.clipData = android.content.ClipData.newRawUri("", uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = android.content.Intent.createChooser(intent, "Compartir archivo").apply {
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            statusMessage = "Error al intentar compartir el archivo: ${e.message}"
            isErrorStatus = true
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status indicator
        statusMessage?.let { msg ->
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isErrorStatus) MaterialTheme.colorScheme.errorContainer else Color(0xFFE8F5E9)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isErrorStatus) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isErrorStatus) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isErrorStatus) "Error en la operación" else "Operación Exitosa",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isErrorStatus) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF1B5E20)
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isErrorStatus) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF1B5E20)
                            )
                        }
                    }
                }
            }
        }

        // Section 1: Excel Exports
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Exportaciones para Excel (Computadoras y Celulares)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Formatos estructurados .csv legibles de inmediato en Excel.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Rango de Exportación:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { exportTotal = true }
                        ) {
                            RadioButton(
                                selected = exportTotal,
                                onClick = { exportTotal = true }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Total", style = MaterialTheme.typography.bodyMedium)
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { exportTotal = false }
                        ) {
                            RadioButton(
                                selected = !exportTotal,
                                onClick = { exportTotal = false }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Fecha específica", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    
                    if (!exportTotal) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val allDates = remember(uiState.dailyRecords, uiState.decenalRecords, uiState.decenalComparisonReports) {
                            (uiState.dailyRecords.map { it.fecha } +
                             uiState.decenalRecords.map { it.fecha } +
                             uiState.decenalComparisonReports.map { it.fecha })
                            .distinct()
                            .sortedWith { d1, d2 ->
                                try {
                                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", Locale.US)
                                    val date1 = sdf.parse(d1)
                                    val date2 = sdf.parse(d2)
                                    date2.compareTo(date1)
                                } catch(e: Exception) {
                                    d2.compareTo(d1)
                                }
                            }
                        }

                        if (allDates.isEmpty()) {
                            Text(
                                text = "No se encontraron registros de pruebas con fecha en el sistema.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Seleccione la(s) fecha(s) a exportar:",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (selectedExportDates.size == allDates.size) {
                                            selectedExportDates = emptySet()
                                        } else {
                                            selectedExportDates = allDates.toSet()
                                        }
                                    },
                                    modifier = Modifier.wrapContentSize(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (selectedExportDates.size == allDates.size) "Deseleccionar todas" else "Seleccionar todas",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                                    .padding(8.dp)
                            ) {
                                val scrollState = rememberScrollState()
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(scrollState),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    allDates.forEach { date ->
                                        val isSelected = selectedExportDates.contains(date)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedExportDates = if (isSelected) {
                                                        selectedExportDates - date
                                                    } else {
                                                        selectedExportDates + date
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    selectedExportDates = if (checked == true) {
                                                        selectedExportDates + date
                                                    } else {
                                                        selectedExportDates - date
                                                    }
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = date,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Seleccione la base de datos que desea exportar:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Daily export button
                    Button(
                        onClick = {
                            val targetDates = if (exportTotal) null else selectedExportDates.ifEmpty { null }
                            if (!exportTotal && targetDates == null) {
                                statusMessage = "Por favor, seleccione al menos una fecha antes de proceder para exportar por fecha."
                                isErrorStatus = true
                            } else {
                                val file = viewModel.exportDailyDatabaseToCSV(context, targetDates)
                                if (file != null) {
                                    val isZip = file.name.endsWith(".zip")
                                    handleShare(file, if (isZip) "application/zip" else "text/csv")
                                    statusMessage = if (isZip) {
                                        "Múltiples bases de datos diarias encontradas. Se ha generado exitosamente el ZIP comprimido ${file.name} listo para su almacenamiento."
                                    } else {
                                        "Base de datos diaria exportada como CSV exitosamente."
                                    }
                                    isErrorStatus = false
                                } else {
                                    statusMessage = if (targetDates != null) {
                                        "No se encontraron registros de muestras diarias para la(s) fecha(s) seleccionada(s)."
                                    } else {
                                        "No se pudo realizar la exportación de la base de datos diaria."
                                    }
                                    isErrorStatus = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Exportar Base de Datos Diaria (CSV)")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Decenal export button
                    Button(
                        onClick = {
                            val targetDates = if (exportTotal) null else selectedExportDates.ifEmpty { null }
                            if (!exportTotal && targetDates == null) {
                                statusMessage = "Por favor, seleccione al menos una fecha antes de proceder para exportar por fecha."
                                isErrorStatus = true
                            } else {
                                val file = viewModel.exportDecenalDatabaseToCSV(context, targetDates)
                                if (file != null) {
                                    val isZip = file.name.endsWith(".zip")
                                    handleShare(file, if (isZip) "application/zip" else "text/csv")
                                    statusMessage = if (isZip) {
                                        "Múltiples bases de datos decenales encontradas. Se ha generado exitosamente el ZIP comprimido ${file.name} listo para su almacenamiento."
                                    } else {
                                        "Base de datos decenal exportada como CSV exitosamente."
                                    }
                                    isErrorStatus = false
                                } else {
                                    statusMessage = if (targetDates != null) {
                                        "No se encontraron registros de muestras decenales para la(s) fecha(s) seleccionada(s)."
                                    } else {
                                        "No se pudo realizar la exportación de la base de datos decenal."
                                    }
                                    isErrorStatus = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Exportar Base de Datos Decenal (CSV)")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Reports export button
                    Button(
                        onClick = {
                            val targetDates = if (exportTotal) null else selectedExportDates.ifEmpty { null }
                            if (!exportTotal && targetDates == null) {
                                statusMessage = "Por favor, seleccione al menos una fecha antes de proceder para exportar por fecha."
                                isErrorStatus = true
                            } else {
                                val file = viewModel.exportDecenalReportsToCSV(context, targetDates)
                                if (file != null) {
                                    val isZip = file.name.endsWith(".zip")
                                    handleShare(file, if (isZip) "application/zip" else "text/csv")
                                    statusMessage = if (isZip) {
                                        "Múltiples reportes comparativos decenales encontrados. Se ha generado exitosamente el ZIP comprimido ${file.name} listo para su almacenamiento."
                                    } else {
                                        "Reportes comparativos decenales exportados como CSV exitosamente."
                                    }
                                    isErrorStatus = false
                                } else {
                                    statusMessage = if (targetDates != null) {
                                        "No se encontraron reportes comparativos decenales para la(s) fecha(s) seleccionada(s)."
                                    } else {
                                        "No se pudo realizar la exportación de los reportes comparativos."
                                    }
                                    isErrorStatus = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Exportar Reportes Comparativos (CSV)")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Exportación de Reportes a PDF:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // PDF Save locally button
                    Button(
                        onClick = {
                            val targetDates = if (exportTotal) null else selectedExportDates.ifEmpty { null }
                            if (!exportTotal && targetDates == null) {
                                statusMessage = "Por favor, seleccione al menos una fecha antes de proceder para exportar por fecha."
                                isErrorStatus = true
                            } else {
                                savePdfLauncher.launch("reportes_comparativos_decenales_${System.currentTimeMillis()}.pdf")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar Reportes en PDF en el Dispositivo")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // PDF Share button
                    Button(
                        onClick = {
                            val targetDates = if (exportTotal) null else selectedExportDates.ifEmpty { null }
                            if (!exportTotal && targetDates == null) {
                                statusMessage = "Por favor, seleccione al menos una fecha antes de proceder para exportar por fecha."
                                isErrorStatus = true
                            } else {
                                val file = viewModel.generateReportsPdf(context, targetDates)
                                if (file != null) {
                                    handleShare(file, "application/pdf")
                                    statusMessage = "Archivo PDF de reportes generado y compartido correctamente."
                                    isErrorStatus = false
                                } else {
                                    statusMessage = "No se encontraron reportes comparativos decenales configurados para exportar."
                                    isErrorStatus = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compartir Reportes en PDF")
                    }
                }
            }
        }

        // Section 2: Backup Generation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Crear Copia de Seguridad",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Respalda toda la información y configuraciones en un único archivo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Este archivo de respaldo incluye sus calibraciones de viscosímetros personalizados y todo el historial registrado. Úselo para migrar de teléfono o tener un respaldo seguro fuera del móvil:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Local save JSON button
                    Button(
                        onClick = {
                            saveJsonLauncher.launch("copia_seguridad_viscosidad_${System.currentTimeMillis()}.json")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar Copia de Seguridad en el Dispositivo (JSON)", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Share JSON button
                    Button(
                        onClick = {
                            val file = viewModel.createBackupJson(context)
                            if (file != null) {
                                handleShare(file, "application/json")
                                statusMessage = "Copia de seguridad consolidada (JSON) lista para transferir."
                                isErrorStatus = false
                            } else {
                                statusMessage = "Error al intentar empaquetar la copia de seguridad."
                                isErrorStatus = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compartir Copia de Seguridad completa (JSON)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section 3: Restore Backup
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Restaurar Copia de Seguridad",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Importar datos desde un archivo JSON transferido desde otro móvil.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Cargue un archivo .json de respaldo válido para recuperar sus pruebas y configuraciones:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            filePickerLauncher.launch("application/json")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Seleccionar Archivo de Respaldo (.json)")
                    }

                    loadedBackupJson?.let { backupStr ->
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Vista Previa del Respaldo:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("• Pruebas de Viscosidad Diarias: $loadedDailyCount", style = MaterialTheme.typography.bodyMedium)
                                Text("• Pruebas Paralelas Decenales: $loadedDecenalCount", style = MaterialTheme.typography.bodyMedium)
                                Text("• Reportes de Contraste Guardados: $loadedReportsCount", style = MaterialTheme.typography.bodyMedium)
                                Text("• Viscosímetros Personalizados: $loadedCustomCount", style = MaterialTheme.typography.bodyMedium)

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Merge button
                                    Button(
                                        onClick = { showMergeConfirmation = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                    ) {
                                        Text("Combinar Datos", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                    }

                                    // Replace button
                                    Button(
                                        onClick = { showOverwriteConfirmation = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Reemplazar Todo", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 4: Cloud Sync (Nube Privada)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("cloud_sync_card"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Refresh, 
                                    contentDescription = null, 
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Nube Privada o Firebase (REST API)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Sincronice y unifique datos en Cuba sin bloqueos usando cualquier servidor propio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Description Paragraph
                    Text(
                        text = "Sincronización en la Nube: Guarde y actualice de forma segura sus registros en el servidor. Presione el botón a continuación para consolidar las mediciones de viscosidad de la planta en la base de datos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sync Status Container - Showing only the last successful sync
                    val lastSyncTime = remember(uiState.isCloudSyncing) { 
                        com.example.data.CloudSyncManager.getLastSyncTime(context) 
                    }
                    if (lastSyncTime > 0L) {
                        Surface(
                            color = Color(0xFFE8F5E9), // Light green container
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32), // Dark green icon
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Sincronización Exitosa",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                    val formattedTime = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(lastSyncTime))
                                    Text(
                                        "Última sincronización realizada con éxito: $formattedTime",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF388E3C)
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Sin Sincronizar",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Aún no se ha realizado ninguna sincronización con la nube.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sync button with loading state
                    Button(
                        onClick = {
                            viewModel.syncWithCloud(context)
                        },
                        enabled = !uiState.isCloudSyncing,
                        modifier = Modifier.fillMaxWidth().testTag("cloud_sync_now_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (uiState.isCloudSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Sincronizando...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sincronizar ahora con la Nube", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Cloud Sync Results Message (Success/Error banner)
                    uiState.cloudSyncMessage?.let { cloudMsg ->
                        Spacer(modifier = Modifier.height(12.dp))
                        val isSuccess = uiState.cloudSyncSuccess == true
                        Surface(
                            color = if (isSuccess) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (isSuccess) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = cloudMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSuccess) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { viewModel.clearCloudSyncStatus() }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cerrar",
                                        tint = if (isSuccess) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Merge Confirmation Dialog
    if (showMergeConfirmation) {
        AlertDialog(
            onDismissRequest = { showMergeConfirmation = false },
            title = { Text("¿Combinar Datos de Respaldo?") },
            text = { Text("Se importarán todos los registros del archivo sin perder lo que tiene guardado actualmente en este celular.") },
            confirmButton = {
                Button(
                    onClick = {
                        showMergeConfirmation = false
                        loadedBackupJson?.let {
                            val ok = viewModel.restoreBackupJson(context, it, overwrite = false)
                            if (ok) {
                                statusMessage = "¡Datos combinados exitosamente! Se agregaron todos los registros al sistema."
                                isErrorStatus = false
                                loadedBackupJson = null
                            } else {
                                statusMessage = "Ocurrió un error al procesar y guardar la información."
                                isErrorStatus = true
                            }
                        }
                    }
                ) {
                    Text("Confirmar Combinación")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showMergeConfirmation = false }) { Text("Cancelar") }
            }
        )
    }

    // Overwrite Confirmation Dialog
    if (showOverwriteConfirmation) {
        AlertDialog(
            onDismissRequest = { showOverwriteConfirmation = false },
            title = { Text("¿REEMPLAZAR TODO y Sobrescribir?") },
            text = { Text("PELIGRO: Se borrarán EN SU TOTALIDAD todos los datos actuales de este dispositivo para ser reemplazados por una copia exacta de los datos del archivo de respaldo. Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        showOverwriteConfirmation = false
                        loadedBackupJson?.let {
                            val ok = viewModel.restoreBackupJson(context, it, overwrite = true)
                            if (ok) {
                                statusMessage = "¡Base de datos restaurada por completo exitosamente! Copia exacta del respaldo activa."
                                isErrorStatus = false
                                loadedBackupJson = null
                            } else {
                                statusMessage = "Ocurrió un error al restaurar la copia de seguridad."
                                isErrorStatus = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("BORRAR Y RESTAURAR", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showOverwriteConfirmation = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun TrashScreenContent(
    viewModel: ViscosityViewModel,
    uiState: ViscosityUiState,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val records = uiState.trashRecords
    val selectedIds = uiState.selectedTrashIds

    var showEmptyConfirm by remember { mutableStateOf(false) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    var itemToDeletePermanently by remember { mutableStateOf<com.example.data.TrashItem?>(null) }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Banner Informativo
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = "Papelera de Reciclaje",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Respaldo temporal antes de eliminación definitiva. Las muestras y reportes borrados permanecerán aquí durante 30 días antes de ser eliminados de forma automática.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    )
                    Text(
                        text = "La Papelera está vacía",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "No hay registros ni reportes en espera de eliminación.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Panel de Control de Selección y Acciones Grupales
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = selectedIds.size == records.size && records.isNotEmpty(),
                        onCheckedChange = { checked ->
                            viewModel.selectAllTrash(checked)
                        },
                        modifier = Modifier.testTag("trash_select_all")
                    )
                    Text(
                        text = if (selectedIds.isEmpty()) "Seleccionar todo" else "${selectedIds.size} seleccionados",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedIds.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.restoreSelectedTrash(context) },
                            modifier = Modifier.testTag("trash_bulk_restore")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restaurar seleccionados",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { showBulkDeleteConfirm = true },
                            modifier = Modifier.testTag("trash_bulk_delete")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar permanentemente los seleccionados",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Button(
                            onClick = { showEmptyConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp).testTag("trash_empty_btn")
                        ) {
                            Text("Vaciar Papelera", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(records, key = { "trash_${it.id}" }) { item ->
                    val isChecked = selectedIds.contains(item.id)
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                    val fechaBorradoStr = sdf.format(java.util.Date(item.fechaBorrado))

                    val rawDaysLeft = 30 - ((System.currentTimeMillis() - item.fechaBorrado) / (24 * 60 * 60 * 1000L))
                    val daysLeft = if (rawDaysLeft < 0) 0 else if (rawDaysLeft > 30) 30 else rawDaysLeft

                    // Extraer metadatos basicos de payload
                    var fecha = "N/A"
                    var tk = ""
                    var hora = "N/A"
                    var horaAmPm = ""
                    var jPta = ""
                    var op = ""
                    var analista = ""
                    try {
                        val json = org.json.JSONObject(item.payload)
                        fecha = json.optString("fecha", "N/A")
                        tk = json.optString("tk", "")
                        hora = json.optString("hora", "N/A")
                        horaAmPm = json.optString("horaAmPm", "")
                        jPta = json.optString("jPta", "")
                        op = json.optString("op", "")
                        analista = json.optString("analista", "")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    val tipoLabel = when (item.tipo) {
                        "diaria" -> "Ensayos Diarios"
                        "decenal" -> "Muestra Decenal"
                        "reporte" -> "Reporte Comparativo"
                        else -> "Registro"
                    }

                    val tagColor = when (item.tipo) {
                        "diaria" -> MaterialTheme.colorScheme.primaryContainer
                        "decenal" -> MaterialTheme.colorScheme.secondaryContainer
                        "reporte" -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    val onTagColor = when (item.tipo) {
                        "diaria" -> MaterialTheme.colorScheme.onPrimaryContainer
                        "decenal" -> MaterialTheme.colorScheme.onSecondaryContainer
                        "reporte" -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trash_item_card_${item.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { viewModel.toggleTrashSelection(item.id) },
                                modifier = Modifier.testTag("trash_checkbox_${item.id}")
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = tagColor,
                                        contentColor = onTagColor,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = tipoLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (tk.isNotEmpty()) {
                                        Text(
                                            text = "T.K.: $tk",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = "Muestra del $fecha ($hora $horaAmPm)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                if (jPta.isNotEmpty() || op.isNotEmpty() || analista.isNotEmpty()) {
                                    Text(
                                        text = listOfNotNull(
                                            if (jPta.isNotEmpty()) "J'Pta: $jPta" else null,
                                            if (op.isNotEmpty()) "OP: $op" else null,
                                            if (analista.isNotEmpty()) "Analt: $analista" else null
                                        ).joinToString(" | "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Borrador el: $fechaBorradoStr",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "Faltan $daysLeft días",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.padding(start = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.restoreSingleTrashItem(context, item.id) },
                                    modifier = Modifier.size(36.dp).testTag("trash_restore_item_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Restaurar registro",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { itemToDeletePermanently = item },
                                    modifier = Modifier.size(36.dp).testTag("trash_delete_item_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar permanentemente",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation dialogues
    if (showEmptyConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyConfirm = false },
            title = { Text("¿Vaciar Papelera?") },
            text = { Text("Esta acción eliminará de forma permanente e irreversible TODOS los elementos en la papelera de reciclaje.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.emptyTrash(context)
                        showEmptyConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("trash_confirm_empty")
                ) {
                    Text("Eliminar Todo", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showEmptyConfirm = false },
                    modifier = Modifier.testTag("trash_cancel_empty")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showBulkDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            title = { Text("¿Eliminar Permanentemente?") },
            text = { Text("Se eliminarán permanentemente los ${selectedIds.size} elementos seleccionados de forma irreversible.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSelectedTrashPermanently(context)
                        showBulkDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("trash_confirm_bulk")
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showBulkDeleteConfirm = false },
                    modifier = Modifier.testTag("trash_cancel_bulk")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (itemToDeletePermanently != null) {
        AlertDialog(
            onDismissRequest = { itemToDeletePermanently = null },
            title = { Text("¿Eliminar Definitivamente?") },
            text = { Text("¿Está seguro que desea eliminar este registro de forma permanente? No podrá recuperarlo después.") },
            confirmButton = {
                Button(
                    onClick = {
                        itemToDeletePermanently?.let {
                            viewModel.deleteSingleTrashItemPermanently(context, it.id)
                        }
                        itemToDeletePermanently = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("trash_confirm_single")
                ) {
                    Text("Eliminar Permanentemente", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { itemToDeletePermanently = null },
                    modifier = Modifier.testTag("trash_cancel_single")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun DateSelectorCard(
    selectedCustomDate: String,
    onDateChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())

    val showDatePicker = {
        val calendar = java.util.Calendar.getInstance()
        try {
            val date = sdf.parse(selectedCustomDate)
            if (date != null) calendar.time = date
        } catch (_: Exception) {}

        val picker = android.app.DatePickerDialog(
            context,
            { _, y, m, d ->
                val formatted = String.format("%02d/%02d/%04d", d, m + 1, y)
                onDateChange(formatted)
            },
            calendar.get(java.util.Calendar.YEAR),
            calendar.get(java.util.Calendar.MONTH),
            calendar.get(java.util.Calendar.DAY_OF_MONTH)
        )
        // Restricción para habilitar el registro histórico de ensayos (hasta la fecha actual):
        picker.datePicker.maxDate = System.currentTimeMillis()
        picker.show()
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .clickable { showDatePicker() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Fecha del Ensayo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fecha del Experimento / Ensayo",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Haga clic para editar si desea migrar ensayos anteriores.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("date_display_badge")
            ) {
                Text(
                    text = selectedCustomDate,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun DecenalProgressAndAlertBanner(
    uniqueDaysCount: Int,
    onNavigateToDecenal: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uniqueDaysCount >= 9) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.95f)),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = modifier.fillMaxWidth().testTag("decenal_alert_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onErrorContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alerta de alta prioridad",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "¡Alerta de Prueba Decenal!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Lleva $uniqueDaysCount días con ensayos diarios guardados (1 por día) desde el último decenal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                        )
                    }
                }
                Text(
                    text = "Dado que hoy va a realizar el décimo experimento, se le sugiere formalmente realizar la Muestra Decenal Comparativa hoy para cumplir con el protocolo de control de calidad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                    lineHeight = 16.sp
                )
                Button(
                    onClick = onNavigateToDecenal,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.End).testTag("btn_go_to_decenal")
                ) {
                    Text("Ir a Prueba Decenal Comparativa", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    } else {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = modifier.fillMaxWidth().testTag("decenal_progress_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Progreso Decenal: $uniqueDaysCount/9 muestras (Faltan ${9 - uniqueDaysCount})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                val progress = uniqueDaysCount / 9f
                LinearProgressIndicator(
                    progress = { progress },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    modifier = Modifier
                        .width(70.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }
}

@Composable
fun AppExpiredScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Aplicación Experimental Caducada",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = "Actualización Requerida",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "La fecha límite de uso de esta versión finalizó el 31 de diciembre del 2026.\n\nPara continuar utilizando las funciones de cálculo y registro, es necesario actualizar la aplicación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        // Acción de actualización (informativa o link si aplicara)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Buscar Actualización",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Text(
                    text = "Versión experimental caducada • Lab Planta Termoeléctrica",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

fun formatHourInput(input: String, previous: String): String {
    // 1. Check if backspacing/deleting
    if (input.length < previous.length) {
        // If we were backspacing the colon character specifically:
        // previous ended with ":" (like "12:" or "08:"), and input deleted it (like "12" or "08").
        if (previous.endsWith(":") && !input.endsWith(":")) {
            val digitsOnly = previous.filter { it.isDigit() }
            if (digitsOnly.isNotEmpty()) {
                val h = digitsOnly.dropLast(1)
                return h // Return raw digits without colon so they can backspace further
            }
        }
    }

    // 2. Extract digits only
    val digits = input.filter { it.isDigit() }
    val length = digits.length

    if (length > 4) {
        return previous
    }

    return when (length) {
        0 -> ":"
        1 -> {
            val d = digits[0]
            if (d == '0' || d == '1') {
                if (input.contains(':')) {
                    "0$digits:"
                } else {
                    digits
                }
            } else {
                // '2'..'9' automatically become "0d:"
                "0$digits:"
            }
        }
        2 -> {
            val hourVal = digits.toIntOrNull() ?: 0
            if (hourVal <= 12) {
                "$digits:"
            } else {
                // If typed e.g. "13" -> becomes "01:3"
                val d1 = digits[0]
                val d2 = digits[1]
                "0$d1:$d2"
            }
        }
        3 -> {
            val hourStr = digits.substring(0, 2)
            val minStr = digits.substring(2)
            val hourVal = hourStr.toIntOrNull() ?: 0
            if (hourVal <= 12) {
                // Check if minute digit is 6..9, then prepend '0'
                val m = minStr[0]
                if (m in '6'..'9') {
                    "$hourStr:0$m"
                } else {
                    "$hourStr:$minStr"
                }
            } else {
                // Fallback / clamp hour if somehow > 12
                "12:$minStr"
            }
        }
        4 -> {
            val hourStr = digits.substring(0, 2)
            val minStr = digits.substring(2)
            val hourVal = hourStr.toIntOrNull() ?: 0
            val minVal = minStr.toIntOrNull() ?: 0
            val validHourStr = if (hourVal <= 12) hourStr else "12"
            if (minVal <= 59) {
                "$validHourStr:$minStr"
            } else {
                // If minute is invalid (> 59), ignore the last typed character
                previous
            }
        }
        else -> ":"
    }
}

@Composable
fun DarkModeCustomToggle(
    isDark: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val transitionDuration = 300
    
    // Width is 80.dp. Height is 40.dp. Thumb is 32.dp.
    // Left padding: 4.dp (offset 4.dp). Right padding: 4.dp (offset 80 - 32 - 4 = 44.dp).
    val targetOffset by animateDpAsState(
        targetValue = if (isDark) 44.dp else 4.dp,
        animationSpec = tween(durationMillis = transitionDuration),
        label = "darkModeThumbOffset"
    )
    
    val trackBgColor = MaterialTheme.colorScheme.surfaceVariant
    val thumbBgColor = MaterialTheme.colorScheme.primaryContainer
    val iconActiveColor = MaterialTheme.colorScheme.onPrimaryContainer
    val iconInactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    
    Box(
        modifier = Modifier
            .width(80.dp)
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(trackBgColor)
            .clickable { onToggle(!isDark) }
            .padding(4.dp)
            .testTag("dark_mode_custom_toggle"),
        contentAlignment = Alignment.CenterStart
    ) {
        // Static background icons / slots
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sun slot (left)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onToggle(false) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WbSunny,
                    contentDescription = "Cambiar a Modo Claro",
                    tint = if (isDark) iconInactiveColor else iconActiveColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            // Moon slot (right)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onToggle(true) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NightsStay,
                    contentDescription = "Cambiar a Modo Oscuro",
                    tint = if (isDark) iconActiveColor else iconInactiveColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        // Sliding Circle thumb
        Box(
            modifier = Modifier
                .offset(x = targetOffset)
                .size(32.dp)
                .clip(CircleShape)
                .background(thumbBgColor),
            contentAlignment = Alignment.Center
        ) {
            // Inner icon matching active state
            Icon(
                imageVector = if (isDark) Icons.Default.NightsStay else Icons.Default.WbSunny,
                contentDescription = null,
                tint = iconActiveColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}


