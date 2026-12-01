package com.owntt.app.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.owntt.app.data.FeedRepository
import com.owntt.app.ui.theme.PinkAccent

/**
 * Pantalla completa para elegir las categorías (intereses) sobre las que
 * se calcula el feed de recomendaciones. Es una pantalla normal, no un
 * modal: así los chips y el botón responden siempre a los toques sin
 * interferencia de gestos. Solo videos de los intereses elegidos entran
 * al feed; nada trending ni sugerido se incluye nunca.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestsScreen(
    currentInterests: Set<String>,
    onBack: () -> Unit,
    onApply: (Set<String>) -> Unit,
) {
    val allInterests = remember { FeedRepository().allInterests() }
    var selected by remember { mutableStateOf(currentInterests.toMutableSet()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Atrás",
                    tint = Color.White,
                )
            }
            Text(
                text = "Intereses del feed",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        Text(
            text = "Elige las categorías que te interesan. Tu feed mostrará " +
                "solo videos recomendados de estas categorías. Nunca aparecen " +
                "videos trending ni sugerencias de contenido que no te interese.",
            color = Color.White.copy(alpha = 0.75f),
            modifier = Modifier.padding(bottom = 16.dp),
        )

        Text(
            text = "${selected.size} seleccionada(s)",
            style = MaterialTheme.typography.bodySmall,
            color = PinkAccent,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            allInterests.forEach { interest ->
                FilterChip(
                    selected = interest in selected,
                    onClick = {
                        if (interest in selected) selected.remove(interest)
                        else selected.add(interest)
                    },
                    label = { Text(interest) },
                )
            }
        }

        Button(
            onClick = { onApply(selected.toSet()) },
            enabled = selected.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(top = 24.dp),
        ) {
            Text("Aplicar feed")
        }
    }
}
