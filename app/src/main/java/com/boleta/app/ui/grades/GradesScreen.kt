package com.boleta.app.ui.grades

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.boleta.app.ui.common.FullScreenError
import com.boleta.app.ui.common.FullScreenLoading
import com.boleta.app.ui.common.ViewModelFactory

private val tabTitles = listOf("Tareas", "Exámenes", "Asistencia", "Notas")

@Composable
fun GradesScreen(
    factory: ViewModelFactory,
    onSessionExpired: () -> Unit
) {
    val viewModel: GradesViewModel = viewModel(factory = factory)
    val state = viewModel.uiState
    var selectedTab by remember { mutableIntStateOf(0) }

    when (val s = state) {
        is GradesUiState.Loading -> FullScreenLoading()

        is GradesUiState.Error -> {
            if (s.isUnauthorized) {
                onSessionExpired()
            }
            FullScreenError(message = s.message, onRetry = { viewModel.load() })
        }

        is GradesUiState.Content -> {
            Scaffold { padding ->
                Column(modifier = Modifier.padding(padding)) {
                    GradesHeader(average = s.finalAverage)

                    TabRow(selectedTabIndex = selectedTab) {
                        tabTitles.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(title) }
                            )
                        }
                    }

                    when (selectedTab) {
                        0 -> AssignmentsTab(s)
                        1 -> ExamsTab(s)
                        2 -> AttendanceTab(s)
                        3 -> CustomGradesTab(s)
                    }
                }
            }
        }
    }
}

@Composable
private fun GradesHeader(average: Double?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Promedio general",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = average?.let { formatGrade(it) } ?: "—",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun AssignmentsTab(state: GradesUiState.Content) {
    if (state.assignments.isEmpty()) {
        EmptyTabMessage("Aún no hay tareas registradas.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(state.assignments) { item -> AssignmentCard(item) }
    }
}

@Composable
private fun ExamsTab(state: GradesUiState.Content) {
    if (state.exams.isEmpty()) {
        EmptyTabMessage("Aún no hay exámenes registrados.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(state.exams) { item -> ExamCard(item) }
    }
}

@Composable
private fun AttendanceTab(state: GradesUiState.Content) {
    if (state.attendanceGroups.isEmpty()) {
        EmptyTabMessage("Aún no hay registros de asistencia.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        state.attendanceGroups.forEach { group ->
            item {
                Text(
                    text = group.unit,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
            items(group.items) { att ->
                AttendanceRow(
                    status = att.status,
                    title = att.lesson.title,
                    number = att.lesson.number,
                    excuseReason = att.excuseReason,
                    excuseStatus = att.excuseStatus
                )
            }
        }
    }
}

@Composable
private fun CustomGradesTab(state: GradesUiState.Content) {
    if (state.customGrades.isEmpty()) {
        EmptyTabMessage("No hay notas adicionales registradas.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(state.customGrades) { cg -> CustomGradeCard(title = cg.title, score = cg.score) }
    }
}

@Composable
private fun EmptyTabMessage(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}
