package com.example.data

object QuestionBank {
    val allQuestions: List<QuizQuestion> by lazy {
        (QuestionBankN5N4.questions + QuestionBankN3N2N1Jft.questions +
            DictionaryAndReadingData.articles.map { it.question } +
            CareerData.modules.map { it.practiceQuestion })
            .distinctBy { it.id }
    }

    fun countByLevel(level: StudyLevel): Int = allQuestions.count { it.level == level }

    fun countByCategory(category: SkillCategory): Int = allQuestions.count { it.category == category }

    fun filterQuestions(
        level: StudyLevel? = null,
        category: SkillCategory? = null,
        difficulty: Difficulty? = null,
        chapterTag: String? = null,
        onlyIds: Set<String>? = null
    ): List<QuizQuestion> = allQuestions.filter { q ->
        (level == null || q.level == level) &&
            (category == null || q.category == category) &&
            (difficulty == null || q.difficulty == difficulty) &&
            (chapterTag == null || q.chapterTag.equals(chapterTag, ignoreCase = true)) &&
            (onlyIds == null || q.id in onlyIds)
    }

    val allChaptersTagList: List<String> by lazy {
        allQuestions.map { it.chapterTag }.distinct().sorted()
    }
}
