package com.rajmani7584.payloaddumper.ui.screens

import android.content.ClipData
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rajmani7584.payloaddumper.MainActivity
import com.rajmani7584.payloaddumper.R
import com.rajmani7584.payloaddumper.engine.chromeos_update_engine.UpdateMetadata
import com.rajmani7584.payloaddumper.model.DataModel
import com.rajmani7584.payloaddumper.model.PayloadState
import com.rajmani7584.payloaddumper.model.Utils
import com.rajmani7584.payloaddumper.ui.components.LocalColors
import com.rajmani7584.payloaddumper.ui.components.components.Accordion
import com.rajmani7584.payloaddumper.ui.components.components.Badge
import com.rajmani7584.payloaddumper.ui.components.components.IconButton
import com.rajmani7584.payloaddumper.ui.components.components.IconButtonVariant
import com.rajmani7584.payloaddumper.ui.components.components.Scaffold
import com.rajmani7584.payloaddumper.ui.components.components.card.OutlinedCard
import com.rajmani7584.payloaddumper.ui.components.components.rememberAccordionState
import com.rajmani7584.payloaddumper.ui.customviews.ScreenTopBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@Composable
fun AnalyzeScreen() {
    val dataModel: DataModel = viewModel(LocalActivity.current as MainActivity)
    val payloadState by dataModel.payload.collectAsStateWithLifecycle()
    val signatures by dataModel.signatures.collectAsStateWithLifecycle()

    val clipManager = LocalClipboard.current


    Scaffold(topBar = { ScreenTopBar(title = stringResource(R.string.nav_bar_analyze)) }) { innerPadding ->
        Column(Modifier
            .padding(top = innerPadding.calculateTopPadding())
            .fillMaxSize()) {
            when (payloadState) {
                is PayloadState.Ready -> {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            OverviewCard(payloadState as PayloadState.Ready)
                        }
                        item {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.fillMaxWidth()) {
                                    Text("Metadata Signature")
                                }
                                var expanded by remember { mutableStateOf(false) }
                                Box(Modifier.background(LocalColors.current.surface.copy(alpha = .6f), RoundedCornerShape(12.dp)).padding(16.dp).combinedClickable(onClick = {}, onLongClick = { expanded = true })) {
                                    Text(signatures, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.Center))
                                    DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                                        DropdownMenuItem(text = { Text("Copy") }, onClick = {
                                            expanded = false
                                            CoroutineScope(Dispatchers.IO).launch {
                                                clipManager.setClipEntry(
                                                    ClipEntry(
                                                        ClipData.newPlainText(
                                                            "hash",
                                                            AnnotatedString(signatures)
                                                        )
                                                    )
                                                )
                                            }
                                        })
                                    }
                                }
                            }
                        }
                        if ((payloadState as PayloadState.Ready).manifest.hasDynamicPartitionMetadata()) {
                            item {
                                DynamicPartitionOverview((payloadState as PayloadState.Ready).manifest.dynamicPartitionMetadata)
                            }
                        }
                        item {
                            PartitionOverview((payloadState as PayloadState.Ready).manifest.partitionsList)
                        }
                    }
                }

                else -> Text("Open a valid OTA to analyze here")
            }
        }
    }
}
@Composable
fun DynamicPartitionOverview(dynamicPartitionMetadata: UpdateMetadata.DynamicPartitionMetadata) {
    Text("Dynamic Partitions", style = MaterialTheme.typography.headlineSmall)
    Column(Modifier.padding(12.dp)) {
        dynamicPartitionMetadata.groupsList.forEachIndexed { index, group ->
            Text("${index+1}. ${group.name} - ${Utils.parseSize(group.size)}", style = MaterialTheme.typography.titleLarge)
            Column(Modifier.padding(12.dp)) {
                group.partitionNamesList.forEach {
                    Row (verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(4.dp).background(LocalColors.current.onBackground, CircleShape))
                        Text(it, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
fun PartitionOverview(partitionsList: List<UpdateMetadata.PartitionUpdate>) {
    Column(Modifier.padding(16.dp)) {
        Text("Partitions", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        partitionsList.forEachIndexed { _, p ->
            val accState = rememberAccordionState()
            Accordion(
                state = accState,
                modifier = Modifier.padding(vertical = 12.dp).clip(RoundedCornerShape(12.dp)),
                headerContent = {
                    Row(Modifier.background(LocalColors.current.surface).padding(8.dp)) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Album, contentDescription = null)
                                Column {
                                    Text(p.partitionName ?: "NA", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(2.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(Utils.parseSize(p.newPartitionInfo.size), style = MaterialTheme.typography.titleSmall)
                                        Box(
                                            Modifier.size(5.dp).background(
                                                LocalColors.current.onBackground,
                                                CircleShape
                                            )
                                        )
                                        Text("${p.operationsCount} Operations", style = MaterialTheme.typography.titleSmall)
                                    }
                                }
                            }
                            if (p.hasOldPartitionInfo())
                                Badge(contentColor = LocalColors.current.error) {
                                    Text(
                                        "Incremental",
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    )
                                }
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(variant = IconButtonVariant.Ghost, onClick = { accState.toggle() }) {
                            Icon(Icons.Default.ExpandMore, contentDescription = null)
                        }
                    }
                },
                bodyContent = {
                    Column(Modifier.padding(8.dp)) {
                        Text(
                            "Partition Information",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (p.hasOldPartitionInfo()) {
                                Text("Old Size: ${Utils.parseSize(p.oldPartitionInfo.size)}")
                                Text("Old partition hash: ")
                                HashView(p.oldPartitionInfo.hash.decodeToString())
                            }
                            Text("New Size: ${Utils.parseSize(p.newPartitionInfo.size)}")
                            Text("Version: ${if (p.hasVersion()) p.version else "NA"}")
                            Text("Post install: ${p.runPostinstall}")
                            Text("New partition hash: ")
                            HashView(p.newPartitionInfo.hash.decodeToString())

                            HorizontalDivider()

                            Spacer(Modifier.height(12.dp))

                            Text("Operations")

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                                Row {
                                    Column {
                                        Text(
                                            "${p.operationsCount}",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text("Total operations")
                                    }
                                    Spacer(Modifier.width(32.dp))
                                    Column {
                                        Text(
                                            Utils.parseSize(p.operationsList.sumOf { if (it.hasDataLength()) it.dataLength else 0L }),
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text("blob data")
                                    }
                                }
                                HorizontalDivider()
                                Spacer(Modifier.height(12.dp))

                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Operation")
                                    Text("Count")
                                }

                                (p.operationsList.groupBy { it.type }).forEach { (type, operations) ->
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(type.name, fontFamily = FontFamily.Monospace)
                                        Text("${operations.size}")
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }

                    }
                }
            )
        }
    }
}
@Composable
fun OverviewCard(payloadState: PayloadState.Ready) {
    val manifest = payloadState.manifest
    Column(Modifier.background(LocalColors.current.surface.copy(alpha = .3f), RoundedCornerShape(8.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${if (manifest.minorVersion == 0) "Full" else "Delta"} OTA",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            HorizontalDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val name = payloadState.name
                val path = payloadState.payloadType.getPathString()
                Overview(name, path, modifier = Modifier.weight(1f), ref = listOf(("Copy name" to name), ("Copy path" to path)))
                Overview(
                    "${manifest.partitionsCount}",
                    "Partitions",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Overview(
                    Utils.parseSize(manifest.partitionsList.sumOf { p -> p.operationsList.sumOf { if (it.hasDataLength()) it.dataLength else 0L } }),
                    "Blob data",
                    modifier = Modifier.weight(1f)
                )
                Overview(
                    if (manifest.hasSecurityPatchLevel()) manifest.securityPatchLevel else "NA",
                    "Security patch",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Overview(
                    if (manifest.hasMaxTimestamp()) manifest.maxTimestamp.formatEpoch() else "NA",
                    "Max timestamp",
                    modifier = Modifier.weight(1f)
                )
                Overview(
                    if (manifest.partialUpdate) "Yes" else "No",
                    "Partial update",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Overview(
                    if (manifest.hasDynamicPartitionMetadata()) "Yes" else "No",
                    "Dynamic partitions",
                    modifier = Modifier.weight(1f)
                )
                Overview(
                    if (manifest.partitionsList.any { it.hasOldPartitionInfo() }) "Yes" else "No",
                    "Incremental update",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (manifest.hasDynamicPartitionMetadata()) {
            Column(
                Modifier.fillMaxWidth().background(LocalColors.current.surface.copy(alpha = .7f),
                    RoundedCornerShape(8.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text("Dynamic Partition info")
                val dynMetadata = manifest.dynamicPartitionMetadata
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Overview(
                        if (dynMetadata.snapshotEnabled) "Yes" else "No",
                        "Snapshot Enabled",
                        modifier = Modifier.weight(1f)
                    )
                    Overview(
                        if (dynMetadata.vabcEnabled) "Yes" else "No",
                        "VABC Enabled",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Overview(
                        dynMetadata.vabcCompressionParam.ifBlank { "Unknown" },
                        "Compression",
                        modifier = Modifier.weight(1f)
                    )
                    Overview(
                        if (dynMetadata.hasCowVersion()) dynMetadata.cowVersion.toString() else "NA",
                        "COW version",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

fun Long.formatEpoch(format: String = "yyyy MMM dd hh:mm a"): String =
    Instant.ofEpochSecond(this).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern(format))

@Composable
fun Overview(title: String, subtitle: String, modifier: Modifier = Modifier, ref: List<Pair<String, String>> = listOf("Copy" to title)) {
    val clipManager = LocalClipboard.current
    var expanded by remember { mutableStateOf(false) }
    OutlinedCard (modifier.height(120.dp).combinedClickable(onLongClick = { expanded = true}, onClick = {})) {
        Column(verticalArrangement = Arrangement.Bottom, modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    initialDelayMillis = 1500,
                    velocity = 40.dp
                )
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 1500, velocity = 40.dp)
            )
            DropdownMenu(expanded, onDismissRequest = { expanded = false}) {
                ref.forEach {
                    DropdownMenuItem(text = {Text(it.first)}, onClick = {
                        expanded = false
                        CoroutineScope(Dispatchers.IO).launch {
                            clipManager.setClipEntry(
                                ClipEntry(
                                    ClipData.newPlainText(
                                        "hash",
                                        AnnotatedString(it.second)
                                    )
                                )
                            )
                        }
                    })
                }
            }
        }
    }
}

@Preview
@Composable
fun Analyze() {
    AnalyzeScreen()
}