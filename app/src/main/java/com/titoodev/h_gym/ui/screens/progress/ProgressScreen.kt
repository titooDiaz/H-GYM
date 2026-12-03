package com.titoodev.h_gym.ui.screens.progress

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.titoodev.h_gym.data.local.entities.BodyMeasurementEntity
import com.titoodev.h_gym.ui.components.DuolingoCard
import com.titoodev.h_gym.ui.components.rememberHGymHaptics
import com.titoodev.h_gym.util.ImageUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BodyMeasurementChartCard(
    title: String,
    unit: String,
    measurements: List<BodyMeasurementEntity>,
    selector: (BodyMeasurementEntity) -> Float?
) {
    val sorted = remember(measurements) { measurements.sortedBy { it.timestamp } }
    val dataPoints = remember(sorted) {
        sorted.mapNotNull { m ->
            val v = selector(m)
            if (v != null && v > 0f) Pair(m.timestamp, v) else null
        }
    }

    if (dataPoints.isEmpty()) return

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            val latest = dataPoints.last().second
            val first = dataPoints.first().second
            val diff = latest - first
            val pctDelta = if (first > 0f) (diff / first * 100f) else 0f
            val diffStr = if (diff >= 0) "+${String.format(Locale.getDefault(), "%.1f", diff)} $unit (+${String.format(Locale.getDefault(), "%.1f", pctDelta)}%)"
            else "${String.format(Locale.getDefault(), "%.1f", diff)} $unit (${String.format(Locale.getDefault(), "%.1f", pctDelta)}%)"
            val prev = if (dataPoints.size >= 2) dataPoints[dataPoints.size - 2].second else null

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "${String.format(Locale.getDefault(), "%.1f", latest)} $unit", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryColor)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Variación: $diffStr", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                if (prev != null) {
                    Text(text = "Anterior: ${String.format(Locale.getDefault(), "%.1f", prev)} $unit", fontSize = 12.sp, color = primaryColor, fontWeight = FontWeight.SemiBold)
                }
            }

            if (dataPoints.size >= 2) {
                Spacer(modifier = Modifier.height(14.dp))
                val values = dataPoints.map { it.second }
                val minV = values.minOrNull() ?: 0f
                val maxV = values.maxOrNull() ?: 100f
                val range = if (maxV - minV == 0f) 1f else maxV - minV

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(vertical = 4.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val points = values.mapIndexed { idx, v ->
                            val x = (idx.toFloat() / (values.size - 1).coerceAtLeast(1)) * width
                            val y = height - (((v - minV) / range) * (height - 20.dp.toPx()) + 10.dp.toPx())
                            Offset(x, y)
                        }

                        val path = Path().apply {
                            points.forEachIndexed { i, pt ->
                                if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                        }

                        drawPath(
                            path = path,
                            color = primaryColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        points.forEach { pt ->
                            drawCircle(
                                color = primaryColor,
                                radius = 4.dp.toPx(),
                                center = pt
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = viewModel()
) {
    val haptics = rememberHGymHaptics()
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val filteredMeasurements by viewModel.filteredMeasurementsState.collectAsState()
    val allMeasurements by viewModel.allMeasurementsState.collectAsState()
    val latestMeasurement by viewModel.latestMeasurementState.collectAsState()
    val evolutionPhotos by viewModel.evolutionPhotosState.collectAsState()
    val exercise1RMList by viewModel.exercise1RMListState.collectAsState()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()

    var showAddMeasurementDialog by remember { mutableStateOf(false) }

    var weightInput by remember { mutableStateOf("") }
    var chestInput by remember { mutableStateOf("") }
    var waistInput by remember { mutableStateOf("") }
    var hipsInput by remember { mutableStateOf("") }
    var armInput by remember { mutableStateOf("") }
    var forearmInput by remember { mutableStateOf("") }
    var thighInput by remember { mutableStateOf("") }
    var calfInput by remember { mutableStateOf("") }
    var fatInput by remember { mutableStateOf("") }

    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPhotoUri = uri
            viewModel.saveEvolutionPhoto(uri, "Foto de progreso corporal")
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && tempCameraUri != null) {
            selectedPhotoUri = tempCameraUri
            viewModel.saveEvolutionPhoto(tempCameraUri!!, "Foto de progreso corporal")
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SecondaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    haptics.performClick()
                    selectedTab = 0
                },
                text = { Text("Mapa de Constancia", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    haptics.performClick()
                    selectedTab = 1
                },
                text = { Text("Evolución y Medidas", fontWeight = FontWeight.Bold) }
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            if (selectedTab == 0) {
                ComplianceHeatmapScreen(viewModel = viewModel)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Time Period Selector Chips
                    item {
                        Text("Período de Análisis Temporal", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(TimePeriod.values()) { period ->
                                FilterChip(
                                    selected = selectedPeriod == period,
                                    onClick = {
                                        haptics.performClick()
                                        viewModel.setSelectedPeriod(period)
                                    },
                                    label = { Text(period.label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }

                    // Private Evolution Photo Album Card
                    item {
                        DuolingoCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("🔒 Álbum Privado de Fotos de Evolución", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Las fotografías corporales se guardan exclusivamente en el almacenamiento interno privado de tu teléfono.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            haptics.performClick()
                                            val pair = ImageUtils.createTempCameraUri(context)
                                            if (pair != null) {
                                                tempCameraUri = pair.second
                                                cameraLauncher.launch(pair.second)
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Cámara", fontSize = 12.sp)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            haptics.performClick()
                                            galleryLauncher.launch("image/*")
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Galería", fontSize = 12.sp)
                                    }
                                }

                                if (evolutionPhotos.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(evolutionPhotos) { photo ->
                                            Image(
                                                painter = rememberAsyncImagePainter(File(photo.localPhotoPath)),
                                                contentDescription = "Foto Evolución",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Body Weight Chart Card
                    item {
                        BodyMeasurementChartCard(
                            title = "Tendencia de Peso Corporal",
                            unit = "kg",
                            measurements = filteredMeasurements,
                            selector = { it.weight }
                        )
                    }

                    // Body Measurements Evolution Charts
                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de Pecho",
                            unit = "cm",
                            measurements = filteredMeasurements,
                            selector = { it.chest }
                        )
                    }

                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de Cintura",
                            unit = "cm",
                            measurements = filteredMeasurements,
                            selector = { it.waist }
                        )
                    }

                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de Cadera",
                            unit = "cm",
                            measurements = filteredMeasurements,
                            selector = { it.hips }
                        )
                    }

                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de Brazo",
                            unit = "cm",
                            measurements = filteredMeasurements,
                            selector = { it.arm }
                        )
                    }

                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de Antebrazo",
                            unit = "cm",
                            measurements = filteredMeasurements,
                            selector = { it.forearm }
                        )
                    }

                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de Muslo",
                            unit = "cm",
                            measurements = filteredMeasurements,
                            selector = { it.thigh }
                        )
                    }

                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de Pantorrilla",
                            unit = "cm",
                            measurements = filteredMeasurements,
                            selector = { it.calf }
                        )
                    }

                    item {
                        BodyMeasurementChartCard(
                            title = "Evolución de % Grasa Corporal",
                            unit = "%",
                            measurements = filteredMeasurements,
                            selector = { it.bodyFatPercentage }
                        )
                    }

                    // Estimated 1RM List Card
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Récords de Fuerza Reales (1RM Estimado)",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Fórmula Epley: 1RM = Peso × (1 + Reps/30) calculado de tus entrenamientos en Room.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                if (exercise1RMList.isEmpty()) {
                                    Text(
                                        text = "Completa tus primeros entrenamientos para calcular automáticamente tus récords 1RM.",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                } else {
                                    exercise1RMList.forEach { info ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(text = info.exerciseName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text(text = "Mejor serie: ${info.maxWeight} kg × ${info.maxReps} reps", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "${info.estimated1RM.toInt()} kg 1RM",
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = primaryColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 1) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    FloatingActionButton(
                        onClick = {
                            haptics.performSuccess()
                            weightInput = latestMeasurement?.weight?.toString() ?: ""
                            chestInput = latestMeasurement?.chest?.toString() ?: ""
                            waistInput = latestMeasurement?.waist?.toString() ?: ""
                            hipsInput = latestMeasurement?.hips?.toString() ?: ""
                            armInput = latestMeasurement?.arm?.toString() ?: ""
                            forearmInput = latestMeasurement?.forearm?.toString() ?: ""
                            thighInput = latestMeasurement?.thigh?.toString() ?: ""
                            calfInput = latestMeasurement?.calf?.toString() ?: ""
                            fatInput = latestMeasurement?.bodyFatPercentage?.toString() ?: ""
                            showAddMeasurementDialog = true
                        },
                        containerColor = com.titoodev.h_gym.ui.components.DuolingoGreen,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Registrar Medidas")
                    }
                }
            }
        }

        // Add Measurement Dialog
        if (showAddMeasurementDialog) {
            AlertDialog(
                onDismissRequest = { showAddMeasurementDialog = false },
                title = { Text("Registrar Nuevo Peso y Medidas", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.heightIn(max = 400.dp)
                    ) {
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            label = { Text("Peso corporal (kg) *") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = chestInput, onValueChange = { chestInput = it }, label = { Text("Pecho (cm)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                            OutlinedTextField(value = waistInput, onValueChange = { waistInput = it }, label = { Text("Cintura (cm)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = hipsInput, onValueChange = { hipsInput = it }, label = { Text("Cadera (cm)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                            OutlinedTextField(value = armInput, onValueChange = { armInput = it }, label = { Text("Brazo (cm)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = forearmInput, onValueChange = { forearmInput = it }, label = { Text("Antebrazo (cm)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                            OutlinedTextField(value = thighInput, onValueChange = { thighInput = it }, label = { Text("Muslo (cm)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = calfInput, onValueChange = { calfInput = it }, label = { Text("Pantorrilla (cm)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                            OutlinedTextField(value = fatInput, onValueChange = { fatInput = it }, label = { Text("% Grasa") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val w = weightInput.toFloatOrNull() ?: 0f
                        if (w > 0) {
                            haptics.performSuccess()
                            viewModel.addMeasurement(
                                weight = w,
                                chest = chestInput.toFloatOrNull(),
                                waist = waistInput.toFloatOrNull(),
                                hips = hipsInput.toFloatOrNull(),
                                arm = armInput.toFloatOrNull(),
                                forearm = forearmInput.toFloatOrNull(),
                                thigh = thighInput.toFloatOrNull(),
                                calf = calfInput.toFloatOrNull(),
                                bodyFatPercentage = fatInput.toFloatOrNull()
                            )
                            showAddMeasurementDialog = false
                        }
                    }) {
                        Text("Guardar en Historial")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddMeasurementDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
