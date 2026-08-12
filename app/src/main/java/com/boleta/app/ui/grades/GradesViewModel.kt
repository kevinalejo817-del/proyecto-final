package com.boleta.app.ui.grades

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boleta.app.data.remote.dto.AssignmentDto
import com.boleta.app.data.remote.dto.AttendanceDto
import com.boleta.app.data.remote.dto.CustomGradeDto
import com.boleta.app.data.remote.dto.ExamDto
import com.boleta.app.data.remote.dto.ExamResultDto
import com.boleta.app.data.repository.ApiResult
import com.boleta.app.data.repository.GradesRepository
import kotlinx.coroutines.launch

/** Combina una tarea con su entrega (si el estudiante ya la envió/calificaron). */
data class AssignmentWithSubmission(
    val assignment: AssignmentDto,
    val grade: Double?,
    val feedback: String?,
    val isGraded: Boolean
)

/** Combina un examen con su resultado (si el estudiante ya lo presentó). */
data class ExamWithResult(
    val exam: ExamDto,
    val result: ExamResultDto?
)

/** Asistencia agrupada por unidad para presentarla en secciones. */
data class AttendanceGroup(
    val unit: String,
    val items: List<AttendanceDto>
)

sealed class GradesUiState {
    object Loading : GradesUiState()
    data class Error(val message: String, val isUnauthorized: Boolean = false) : GradesUiState()
    data class Content(
        val assignments: List<AssignmentWithSubmission>,
        val exams: List<ExamWithResult>,
        val attendanceGroups: List<AttendanceGroup>,
        val customGrades: List<CustomGradeDto>,
        val finalAverage: Double?
    ) : GradesUiState()
}

class GradesViewModel(private val repository: GradesRepository) : ViewModel() {

    var uiState by mutableStateOf<GradesUiState>(GradesUiState.Loading)
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            uiState = GradesUiState.Loading
            when (val result = repository.getGrades()) {
                is ApiResult.Success -> {
                    val data = result.data

                    val submissionsByAssignment = data.submissions.associateBy { it.assignmentId }
                    val assignments = data.assignments.map { assignment ->
                        val submission = submissionsByAssignment[assignment.id]
                        AssignmentWithSubmission(
                            assignment = assignment,
                            grade = submission?.grade,
                            feedback = submission?.feedback,
                            isGraded = submission?.grade != null
                        )
                    }

                    val resultsByExam = data.examResults.associateBy { it.examId }
                    val exams = data.exams.map { exam ->
                        ExamWithResult(exam = exam, result = resultsByExam[exam.id])
                    }

                    val attendanceGroups = data.attendances
                        .groupBy { it.lesson.unit }
                        .map { (unit, items) -> AttendanceGroup(unit = unit, items = items) }
                        .sortedBy { it.unit }

                    val average = computeAverage(assignments, exams, data.customGrades)

                    uiState = GradesUiState.Content(
                        assignments = assignments.sortedBy { it.assignment.dueDate },
                        exams = exams,
                        attendanceGroups = attendanceGroups,
                        customGrades = data.customGrades,
                        finalAverage = average
                    )
                }
                ApiResult.Unauthorized -> {
                    uiState = GradesUiState.Error(
                        message = "Tu sesión expiró. Vuelve a iniciar sesión.",
                        isUnauthorized = true
                    )
                }
                ApiResult.Forbidden -> {
                    uiState = GradesUiState.Error("Esta cuenta no tiene un perfil de estudiante.")
                }
                is ApiResult.Error -> {
                    uiState = GradesUiState.Error(result.message)
                }
            }
        }
    }

    /**
     * Promedio simple y transparente para mostrar en el encabezado de la boleta:
     * promedia todas las calificaciones numéricas disponibles (tareas ponderadas
     * por su "weight", exámenes por su score y notas personalizadas).
     * Ajusta esta fórmula si tu institución usa una ponderación distinta.
     */
    private fun computeAverage(
        assignments: List<AssignmentWithSubmission>,
        exams: List<ExamWithResult>,
        customGrades: List<CustomGradeDto>
    ): Double? {
        var weightedSum = 0.0
        var weightTotal = 0.0

        assignments.forEach { item ->
            if (item.grade != null) {
                weightedSum += item.grade * item.assignment.weight
                weightTotal += item.assignment.weight
            }
        }

        exams.forEach { item ->
            item.result?.let { r ->
                weightedSum += r.score
                weightTotal += 1.0
            }
        }

        customGrades.forEach { cg ->
            weightedSum += cg.score
            weightTotal += 1.0
        }

        return if (weightTotal > 0) weightedSum / weightTotal else null
    }
}
