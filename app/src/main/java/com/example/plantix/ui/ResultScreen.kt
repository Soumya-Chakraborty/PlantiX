package com.example.plantix.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.plantix.R
import com.example.plantix.ml.Prediction
import com.example.plantix.ui.components.ConfidenceBar
import com.example.plantix.ui.components.ConfidenceBarChart
import com.example.plantix.ui.components.PlantiXBackground

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ResultScreen(
    uiState: PlantixUiState,
    onBack: () -> Unit,
    onOpenCareGuide: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenGovernmentHelp: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.result_title)) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.btn_back))
                    }
                },
                actions = {
                    if (uiState.predictions.isNotEmpty() && !uiState.isLoading) {
                        IconButton(
                            onClick = {
                                val topPrediction = uiState.predictions.first()
                                shareResult(context, topPrediction)
                            }
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = stringResource(R.string.btn_share)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        PlantiXBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Image Card with animation
            AnimatedVisibility(
                visible = uiState.image != null,
                enter = fadeIn() + scaleIn(initialScale = 0.9f)
            ) {
                uiState.image?.let { bitmap ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_leaf_image),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Loading State
            AnimatedVisibility(
                visible = uiState.isLoading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    Text(
                        stringResource(R.string.analyzing_leaf),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Error State
            AnimatedVisibility(
                visible = uiState.error != null && !uiState.isLoading,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                uiState.error?.let { errorMessage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.error_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Results
            AnimatedVisibility(
                visible = uiState.predictions.isNotEmpty() && !uiState.isLoading,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val topPrediction = uiState.predictions.firstOrNull()
                    topPrediction?.let { prediction ->
                        val displayLabel = normalizeLabel(prediction.label)
                        val isHealthy = displayLabel.equals("Healthy", ignoreCase = true)
                        val statusColor = if (isHealthy)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error

                        Text(
                            text = displayLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            color = statusColor
                        )
                        Text(
                            text = stringResource(R.string.confidence_format, prediction.confidence * 100),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        ResultHighlights(
                            confidence = prediction.confidence,
                            isHealthy = isHealthy,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (uiState.predictions.size > 1) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(R.string.result_chart_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    ConfidenceBarChart(
                                        predictions = uiState.predictions,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(R.string.all_predictions),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    uiState.predictions.forEach { pred ->
                                        ConfidenceBar(
                                            label = normalizeLabel(pred.label),
                                            confidence = pred.confidence,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.disease_details),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                val descriptionRes = descriptionResForDisease(displayLabel)
                                if (descriptionRes != null) {
                                    Text(
                                        text = context.getString(descriptionRes),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = stringResource(R.string.no_details_available),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = stringResource(R.string.recommended_action),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                val treatmentRes = treatmentResForDisease(displayLabel)
                                if (treatmentRes != null) {
                                    Text(
                                        text = context.getString(treatmentRes),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = stringResource(R.string.no_details_available),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Spacer(modifier = Modifier.height(16.dp))

                        ResultActions(
                            onOpenCareGuide = onOpenCareGuide,
                            onOpenDiagnostics = onOpenDiagnostics,
                            onOpenGovernmentHelp = onOpenGovernmentHelp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.btn_analyze_another))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.copyright_line),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        }
    }
}

private fun shareResult(context: Context, prediction: Prediction) {
    val displayLabel = normalizeLabel(prediction.label)
    val descriptionRes = descriptionResForDisease(displayLabel)
    val description = if (descriptionRes != null) {
        context.getString(descriptionRes)
    } else {
        context.getString(R.string.no_details_available)
    }
    val shareText = context.getString(
        R.string.share_text,
        displayLabel,
        prediction.confidence * 100,
        description
    )
    
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_title))
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_title)))
}

private fun descriptionResForDisease(disease: String): Int? {
    return when (disease.trim().lowercase()) {
        "early blight" -> R.string.desc_early_blight
        "late blight" -> R.string.desc_late_blight
        "healthy" -> R.string.desc_healthy
        else -> null
    }
}

private fun treatmentResForDisease(disease: String): Int? {
    return when (disease.trim().lowercase()) {
        "early blight" -> R.string.treatment_early_blight
        "late blight" -> R.string.treatment_late_blight
        "healthy" -> R.string.treatment_healthy
        else -> null
    }
}

@Composable
private fun ResultHighlights(
    confidence: Float,
    isHealthy: Boolean,
    modifier: Modifier = Modifier
) {
    val status = if (isHealthy) {
        stringResource(R.string.disease_healthy)
    } else {
        stringResource(R.string.recommended_action)
    }
    val confidenceLabel = "${(confidence * 100).toInt()}%"

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AssistChip(
                onClick = {},
                label = { Text(status) }
            )
            AssistChip(
                onClick = {},
                label = { Text("Confidence $confidenceLabel") }
            )
        }
    }
}

@Composable
private fun ResultActions(
    onOpenCareGuide: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenGovernmentHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.result_explore_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onOpenCareGuide,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.recommended_action))
            }
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onOpenDiagnostics,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.diagnostics_title))
            }
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onOpenGovernmentHelp,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.gov_help_title))
            }
        }
    }
}
