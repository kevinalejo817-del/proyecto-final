package com.boleta.app.ui.grades

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.boleta.app.ui.theme.AmberContainer
import com.boleta.app.ui.theme.AmberWarning
import com.boleta.app.ui.theme.GreenContainer
import com.boleta.app.ui.theme.GreenSuccess
import com.boleta.app.ui.theme.RedContainer
import com.boleta.app.ui.theme.RedError

/**
 * Chip de calificación con color según el valor (>=70 aprobatorio en escala 0-100).
 * Cambia el umbral 'passingGrade' si tu institución usa otra escala.
 */
@Composable
fun GradeChip(grade: Double?, passingGrade: Double = 70.0, modifier: Modifier = Modifier) {
    val (bg, fg, text) = when {
        grade == null -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "Pendiente")
        grade >= passingGrade -> Triple(GreenContainer, GreenSuccess, formatGrade(grade))
        else -> Triple(RedContainer, RedError, formatGrade(grade))
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = fg, style = MaterialTheme.typography.labelLarge)
    }
}

fun formatGrade(grade: Double): String =
    if (grade % 1.0 == 0.0) grade.toInt().toString() else String.format("%.1f", grade)

@Composable
fun AssignmentCard(item: AssignmentWithSubmission, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.assignment.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${item.assignment.type} · vence ${item.assignment.dueDate} · peso ${formatGrade(item.assignment.weight)}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                GradeChip(grade = item.grade)
            }
            if (!item.assignment.description.isNullOrBlank()) {
                Text(
                    text = item.assignment.description,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (!item.feedback.isNullOrBlank()) {
                Text(
                    text = "Comentario: ${item.feedback}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ExamCard(item: ExamWithResult, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.exam.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${item.exam.minutes} min · máx. ${item.exam.maxViolations} incidencias permitidas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                GradeChip(grade = item.result?.score)
            }

            item.result?.let { r ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${r.correctCount} de ${r.total} correctas",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (r.violations > 0 || r.autoSubmitted) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.width(16.dp)
                        )
                        Text(
                            text = buildString {
                                if (r.violations > 0) append("${r.violations} incidencia(s) detectadas")
                                if (r.violations > 0 && r.autoSubmitted) append(" · ")
                                if (r.autoSubmitted) append("Entregado automáticamente")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberWarning,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceRow(status: String, title: String, number: Int, excuseReason: String?, excuseStatus: String?) {
    val statusLower = status.lowercase()
    val isPresent = statusLower.contains("presente") || statusLower.contains("present")
    val (bg, fg, icon) = if (isPresent) {
        Triple(GreenContainer, GreenSuccess, Icons.Filled.CheckCircle)
    } else {
        Triple(RedContainer, RedError, Icons.Filled.Warning)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.width(20.dp))
        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
            Text("Sesión $number · $title", style = MaterialTheme.typography.bodyLarge)
            Text(status, style = MaterialTheme.typography.labelMedium, color = fg)
            if (!excuseReason.isNullOrBlank()) {
                Text(
                    text = "Justificación: $excuseReason (${excuseStatus ?: "en revisión"})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CustomGradeCard(title: String, score: Double, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            GradeChip(grade = score)
        }
    }
}
