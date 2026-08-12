package com.boleta.app.data.remote.dto

/**
 * Modelos que reflejan EXACTAMENTE el contrato de GET /api/v1/grades.
 */

data class GradesResponse(
    val assignments: List<AssignmentDto> = emptyList(),
    val submissions: List<SubmissionDto> = emptyList(),
    val exams: List<ExamDto> = emptyList(),
    val examResults: List<ExamResultDto> = emptyList(),
    val attendances: List<AttendanceDto> = emptyList(),
    val lessons: List<LessonDto> = emptyList(),
    val customGrades: List<CustomGradeDto> = emptyList()
)

data class AssignmentDto(
    val id: String,
    val title: String,
    val description: String?,
    val dueDate: String,
    val type: String,
    val weight: Double
)

data class SubmissionDto(
    val assignmentId: String,
    val grade: Double?,
    val feedback: String?,
    val assignment: AssignmentSummaryDto
)

data class AssignmentSummaryDto(
    val id: String,
    val title: String,
    val type: String
)

data class ExamDto(
    val id: String,
    val title: String,
    val minutes: Int,
    val maxViolations: Int
)

data class ExamResultDto(
    val id: String,
    val examId: String,
    val score: Double,
    val correctCount: Int,
    val total: Int,
    val violations: Int,
    val autoSubmitted: Boolean,
    val createdAt: String,
    val exam: ExamSummaryDto
)

data class ExamSummaryDto(
    val id: String,
    val title: String
)

data class AttendanceDto(
    val id: String,
    val lessonId: String,
    val status: String,
    val excuseReason: String?,
    val excuseStatus: String?,
    val lesson: LessonSummaryDto
)

data class LessonSummaryDto(
    val id: String,
    val number: Int,
    val title: String,
    val unit: String
)

data class LessonDto(
    val id: String,
    val number: Int,
    val title: String
)

data class CustomGradeDto(
    val id: String,
    val title: String,
    val score: Double
)
