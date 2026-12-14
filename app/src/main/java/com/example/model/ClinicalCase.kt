package com.example.model

data class CaseOption(
    val id: Int,
    val text: String,
    val isCorrect: Boolean,
    val rationale: String,
    val counterAdvice: String
)

data class ClinicalCase(
    val id: Int,
    val categoryKey: String,
    val categoryTitle: String,
    val title: String,
    val patientScenario: String,
    val options: List<CaseOption>,
    val reference: String = "BNF / NICE Clinical Knowledge Summaries"
)
