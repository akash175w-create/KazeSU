package com.kazesu.manager.ui.component.choosekmidialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kazesu.manager.R
import com.kazesu.manager.ui.component.material.SegmentedColumn
import com.kazesu.manager.ui.component.material.SegmentedRadioItem
import com.kazesu.manager.ui.util.getCurrentKmi
import com.kazesu.manager.ui.util.getSupportedKmis
import kotlin.collections.map

@Composable
fun ChooseKmiDialogMaterial(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSelected: (String?) -> Unit
) {
    if (!show) return

    val supportedKMIs by produceState(initialValue = emptyList()) {
        value = getSupportedKmis()
    }

    val currentKmi by produceState(initialValue = "") {
        value = getCurrentKmi()
    }

    val selectedKmi = rememberSaveable(currentKmi) { mutableStateOf(currentKmi) }
    val isManualKmiValid = selectedKmi.value.matches(Regex("android[0-9]+-[0-9]+\\.[0-9]+"))

    AlertDialog(
        onDismissRequest = {
            onDismissRequest()
            selectedKmi.value = currentKmi
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSelected(selectedKmi.value)
                    onDismissRequest()
                },
                enabled = supportedKMIs.contains(selectedKmi.value) || isManualKmiValid
            ) {
                Text(stringResource(id = R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onDismissRequest()
                selectedKmi.value = currentKmi
            }) {
                Text(stringResource(id = android.R.string.cancel))
            }
        },
        title = {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                text = stringResource(R.string.select_kmi),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = selectedKmi.value,
                    onValueChange = { selectedKmi.value = it.trim() },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    label = { Text(stringResource(R.string.kmi_manual_entry)) },
                    placeholder = { Text(stringResource(R.string.kmi_manual_hint)) },
                    singleLine = true,
                )
                Text(
                    text = stringResource(R.string.kmi_source_summary),
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                if (supportedKMIs.isNotEmpty()) {
                    SegmentedColumn(
                        content = supportedKMIs.map { kmi ->
                            {
                                SegmentedRadioItem(
                                    title = kmi,
                                    summary = if (kmi == currentKmi) stringResource(R.string.current_device_kmi) else null,
                                    selected = selectedKmi.value == kmi,
                                    onClick = { selectedKmi.value = kmi }
                                )
                            }
                        }
                    )
                } else {
                    Text(
                        text = stringResource(R.string.kmi_manual_empty),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    )
}
