package com.example.model

data class PdfSpecRow(
  val param: String,
  val value: String,
  val note: String = "",
)

data class PdfContentSection(
  val heading: String,
  val paragraphs: List<String> = emptyList(),
  val specs: List<PdfSpecRow> = emptyList(),
  val steps: List<String> = emptyList(),
)

data class PdfFullChapterDocument(
  val lessonId: String,
  val pageRefBadge: String,
  val objectives: List<String>,
  val sections: List<PdfContentSection>,
  val fieldNotes: List<String>,
)

object PdfFullContentRepository {

  private val allChaptersByLessonId: Map<String, PdfFullChapterDocument> by lazy {
    buildList {
      addAll(buildCcppAndGasBookChapters())
      addAll(buildSolarGlossaryAndNotebookChapters())
      addAll(buildSteamAuxHrsgAndGridChapters())
      addAll(buildSteamCtrlAndSteamBookChapters())
    }.associateBy { it.lessonId }
  }

  fun getDocument(
    course: PdfTrainingCourse,
    lesson: PdfLessonSection,
  ): PdfFullChapterDocument =
    allChaptersByLessonId[lesson.id]
      ?: PdfFullChapterDocument(
        lessonId = lesson.id,
        pageRefBadge = course.pageCountBadge,
        objectives = listOf(lesson.summary),
        sections =
          listOf(
            PdfContentSection(
              heading = lesson.title,
              paragraphs = listOf(course.overview, lesson.summary),
              steps = lesson.keyPoints,
            ),
          ),
        fieldNotes = lesson.keyPoints,
      )
}
