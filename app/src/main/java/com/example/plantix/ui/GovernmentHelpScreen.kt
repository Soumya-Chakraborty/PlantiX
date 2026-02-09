package com.example.plantix.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.plantix.R
import com.example.plantix.ui.components.PlantiXBackground

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun GovernmentHelpScreen(
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.gov_help_title)) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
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
                    .verticalScroll(rememberScrollState())
            ) {
                GovernmentHelpSection(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                GovernmentHelpActions(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.copyright_line),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GovernmentHelpSection(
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
                text = stringResource(R.string.gov_help_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.gov_help_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            GovernmentHelpItem(
                title = stringResource(R.string.gov_help_kcc_title),
                description = stringResource(R.string.gov_help_kcc_desc)
            )
            GovernmentHelpItem(
                title = stringResource(R.string.gov_help_pmkisan_title),
                description = stringResource(R.string.gov_help_pmkisan_desc)
            )
            GovernmentHelpItem(
                title = stringResource(R.string.gov_help_pmfby_title),
                description = stringResource(R.string.gov_help_pmfby_desc)
            )
            GovernmentHelpItem(
                title = stringResource(R.string.gov_help_enam_title),
                description = stringResource(R.string.gov_help_enam_desc)
            )
            GovernmentHelpItem(
                title = stringResource(R.string.gov_help_suvidha_title),
                description = stringResource(R.string.gov_help_suvidha_desc)
            )
        }
    }
}

@Composable
private fun GovernmentHelpActions(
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
                text = stringResource(R.string.gov_help_actions_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.gov_help_actions_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GovernmentHelpItem(
    title: String,
    description: String
) {
    Column(modifier = Modifier.padding(bottom = 10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
