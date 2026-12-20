package com.example.data

enum class StudyLevel(
    val code: String,
    val title: String,
    val subtitleId: String,
    val descriptionId: String
) {
    N5("N5", "JLPT N5", "Beginner", "Huruf dasar, kosakata harian, kanji sederhana, dan kalimat pendek."),
    N4("N4", "JLPT N4", "Elementary", "Tata bahasa dasar lanjutan, percakapan beragam, dan wacana singkat."),
    N3("N3", "JLPT N3", "Intermediate", "Struktur menengah, bacaan kontekstual, dan maksud tersirat pembicara."),
    N2("N2", "JLPT N2", "Upper Intermediate", "Teks formal, artikel opini, nuansa bisnis, dan tata bahasa kompleks."),
    N1("N1", "JLPT N1", "Advanced", "Kosakata sastra/akademik, teks abstrak, dan analisis implisit."),
    JFT("JFT", "JFT-Basic", "IRODORI Track", "Kompetensi hidup & kerja di Jepang mengacu kerangka IRODORI / A2.")
}

enum class SkillCategory(val code: String, val labelJp: String, val labelId: String) {
    MOJI("MOJI", "文字", "Moji & Kanji"),
    GOI("GOI", "語彙", "Kosakata"),
    BUNPOU("BUNPOU", "文法", "Tata Bahasa"),
    DOKKAI("DOKKAI", "読解", "Membaca"),
    CHOUKAI("CHOUKAI", "聴解", "Mendengarkan")
}

enum class Difficulty(val code: String, val label: String) {
    EASY("EASY", "Easy"),
    MEDIUM("MEDIUM", "Medium"),
    HARD("HARD", "Hard")
}

data class LessonEntry(
    val termJp: String,
    val reading: String,
    val romaji: String,
    val meaningId: String,
    val formula: String? = null,
    val exampleJp: String,
    val exampleReading: String,
    val exampleId: String
)

data class LessonChapter(
    val id: String,
    val level: StudyLevel,
    val category: SkillCategory,
    val chapterNumber: Int,
    val title: String,
    val summaryId: String,
    val notesId: String,
    val entries: List<LessonEntry>,
    val audioScriptJp: String? = null
)

data class QuizQuestion(
    val id: String,
    val level: StudyLevel,
    val category: SkillCategory,
    val difficulty: Difficulty,
    val chapterTag: String,
    val prompt: String,
    val contextPassage: String? = null,
    val audioScriptJp: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationId: String
)

data class KanjiStroke(
    /** List of normalized (0f..1f) points forming one stroke. */
    val points: List<Pair<Float, Float>>
)

data class KanjiStudyItem(
    val character: String,
    val level: StudyLevel,
    val meaningId: String,
    val onyomi: String,
    val kunyomi: String,
    val strokeCount: Int,
    val exampleWords: List<Triple<String, String, String>>, // Word, Reading, Meaning
    val strokes: List<KanjiStroke>
)

data class DictionaryEntry(
    val id: String,
    val word: String,
    val reading: String,
    val romaji: String,
    val meaningId: String,
    val partOfSpeech: String,
    val level: StudyLevel,
    val onyomi: String? = null,
    val kunyomi: String? = null,
    val exampleJp: String,
    val exampleId: String
)

data class ReadingVocabNote(
    val word: String,
    val reading: String,
    val meaningId: String,
    val keyPoint: Boolean = false
)

data class ReadingArticle(
    val id: String,
    val level: StudyLevel,
    val titleJp: String,
    val titleId: String,
    val linesJp: List<String>,
    val linesFurigana: List<String>,
    val translationId: String,
    val grammarNotes: List<Pair<String, String>>,
    val vocabNotes: List<ReadingVocabNote>,
    val question: QuizQuestion
)

data class CareerDialogLine(
    val speaker: String,
    val japanese: String,
    val reading: String,
    val meaningId: String
)

data class CareerModule(
    val id: String,
    val sectorId: String,
    val sectorJp: String,
    val summaryId: String,
    val vocab: List<Triple<String, String, String>>, // JP, Reading, ID
    val dialogue: List<CareerDialogLine>,
    val simulationTipId: String,
    val practiceQuestion: QuizQuestion
)

data class ShadowingTrack(
    val id: String,
    val level: StudyLevel,
    val title: String,
    val speakerRole: String,
    val lines: List<CareerDialogLine>
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val descriptionId: String,
    val requirementLabel: String
)

data class RoleplayScenario(
    val id: String,
    val title: String,
    val roleLabel: String,
    val levelHint: StudyLevel,
    val descriptionId: String,
    val starterPromptJp: String,
    val starterPromptId: String,
    val systemInstructionAddon: String
)
