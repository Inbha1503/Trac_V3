package com.example.ui.util

import com.example.ui.components.DatePreset

object Localization {

    fun getWorkTypeLabel(workType: String, isTamil: Boolean): String {
        if (!isTamil) return workType
        val trimmed = workType.trim()
        return when {
            trimmed.contains("Rotavator", ignoreCase = true) || trimmed.contains("ரோட்டாவேட்டர்") -> "ரோட்டாவேட்டர்"
            trimmed.contains("5 Claw", ignoreCase = true) || trimmed.contains("5 கலப்பை") -> "5 கலப்பை"
            trimmed.contains("9 Claw", ignoreCase = true) || trimmed.contains("9 கலப்பை") -> "9 கலப்பை"
            trimmed.contains("Loader", ignoreCase = true) || trimmed.contains("லோடர்") -> "லோடர்"
            trimmed.contains("Harvester", ignoreCase = true) || trimmed.contains("அறுவடை") -> "அறுவடை இயந்திரம்"
            trimmed.contains("Ploughing", ignoreCase = true) || trimmed.contains("உழவு") -> "உழவு"
            trimmed.contains("Cultivator", ignoreCase = true) -> "உழவு கலப்பை"
            trimmed.contains("Leveler", ignoreCase = true) -> "நில சமன்படுத்தி"
            trimmed.contains("Trailer", ignoreCase = true) || trimmed.contains("Haulage", ignoreCase = true) -> "டிரெய்லர் / ஏற்றிச் செல்லுதல்"
            trimmed.contains("Payment", ignoreCase = true) -> "தொகை வரவு"
            trimmed.contains("Other", ignoreCase = true) || trimmed.contains("Custom", ignoreCase = true) -> "இதர வேலை"
            else -> workType
        }
    }

    fun getExpenseTypeLabel(expenseType: String, isTamil: Boolean): String {
        if (!isTamil) return expenseType
        val trimmed = expenseType.trim()
        return when {
            trimmed.equals("Diesel", ignoreCase = true) -> "டீசல்"
            trimmed.equals("Petrol", ignoreCase = true) -> "பெட்ரோல்"
            trimmed.equals("Repair", ignoreCase = true) -> "பழுதுபார்ப்பு"
            trimmed.equals("Puncture", ignoreCase = true) -> "பஞ்சர்"
            trimmed.equals("Oil Change", ignoreCase = true) -> "ஆயில் மாற்றம்"
            trimmed.equals("Driver Bata", ignoreCase = true) -> "ஓட்டுநர் படி (பாட்டா)"
            trimmed.equals("Spare Parts", ignoreCase = true) -> "உதிரி பாகங்கள்"
            trimmed.equals("Other", ignoreCase = true) -> "இதர செலவுகள்"
            else -> expenseType
        }
    }

    fun getWithdrawalCategoryLabel(category: String, isTamil: Boolean): String {
        if (!isTamil) return category
        val trimmed = category.trim()
        return when {
            trimmed.equals("Personal Use", ignoreCase = true) -> "சொந்த உபயோகம்"
            trimmed.equals("Fuel Advance", ignoreCase = true) -> "எரிபொருள் முன்பணம்"
            trimmed.equals("Salary", ignoreCase = true) -> "சம்பளம்"
            trimmed.equals("Profit Share", ignoreCase = true) -> "லாபப் பங்கு"
            trimmed.equals("Emergency", ignoreCase = true) -> "அவசர தேவை"
            trimmed.equals("Other", ignoreCase = true) -> "இதர செலவு"
            else -> category
        }
    }

    fun getDatePresetLabel(preset: DatePreset, isTamil: Boolean): String {
        if (!isTamil) return preset.label
        return when (preset) {
            DatePreset.ALL_TIME -> "முழுவதும்"
            DatePreset.TODAY -> "இன்று"
            DatePreset.YESTERDAY -> "நேற்று"
            DatePreset.THIS_WEEK -> "இந்த வாரம்"
            DatePreset.THIS_MONTH -> "இந்த மாதம்"
            DatePreset.CUSTOM -> "குறிப்பிட்ட காலம்"
        }
    }

    fun getNavLabel(tabName: String, isTamil: Boolean): String {
        if (!isTamil) return tabName
        return when (tabName) {
            "Home" -> "முகப்பு"
            "Report" -> "அறிக்கைகள்"
            "New Entry" -> "புதிய பதிவு"
            "Account" -> "கணக்கு"
            else -> tabName
        }
    }
}
