package com.example.plantix.ui

import com.example.plantix.R

internal data class CareGuide(
    val summary: Int,
    val immediateSteps: List<Int>,
    val preventionSteps: List<Int>,
    val followUp: List<Int>
)

internal fun careGuideForDisease(disease: String): CareGuide {
    return when (disease.trim().lowercase()) {
        "early blight" -> CareGuide(
            summary = R.string.care_early_summary,
            immediateSteps = listOf(
                R.string.care_early_step1,
                R.string.care_early_step2,
                R.string.care_early_step3
            ),
            preventionSteps = listOf(
                R.string.care_early_prev1,
                R.string.care_early_prev2,
                R.string.care_early_prev3
            ),
            followUp = listOf(
                R.string.care_early_follow1,
                R.string.care_early_follow2
            )
        )
        "late blight" -> CareGuide(
            summary = R.string.care_late_summary,
            immediateSteps = listOf(
                R.string.care_late_step1,
                R.string.care_late_step2,
                R.string.care_late_step3
            ),
            preventionSteps = listOf(
                R.string.care_late_prev1,
                R.string.care_late_prev2,
                R.string.care_late_prev3
            ),
            followUp = listOf(
                R.string.care_late_follow1,
                R.string.care_late_follow2
            )
        )
        "healthy" -> CareGuide(
            summary = R.string.care_healthy_summary,
            immediateSteps = listOf(
                R.string.care_healthy_step1,
                R.string.care_healthy_step2
            ),
            preventionSteps = listOf(
                R.string.care_healthy_prev1,
                R.string.care_healthy_prev2
            ),
            followUp = listOf(
                R.string.care_healthy_follow1
            )
        )
        else -> CareGuide(
            summary = R.string.care_unknown_summary,
            immediateSteps = listOf(
                R.string.care_unknown_step1
            ),
            preventionSteps = listOf(
                R.string.care_unknown_prev1
            ),
            followUp = listOf(
                R.string.care_unknown_follow1
            )
        )
    }
}

internal fun normalizeLabel(raw: String): String {
    val trimmed = raw.trim()
    val withoutPrefix = if ("___" in trimmed) {
        trimmed.substringAfterLast("___")
    } else {
        trimmed
    }
    return withoutPrefix.replace('_', ' ').replace("  ", " ").trim()
}
