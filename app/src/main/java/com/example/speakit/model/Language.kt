package com.example.speakit.model

// displayName must match `Languages` and code must match `LanguageCode` in the backend (app/main.py)
enum class Language(val flag: String, val displayName: String, val code: String) {
    ENGLISH("🇬🇧", "English", "en"),
    SPANISH("🇪🇸", "Spanish", "es"),
    ITALIAN("🇮🇹", "Italian", "it"),
    PORTUGUESE("🇵🇹", "Portuguese", "pt"),
    FRENCH("🇫🇷", "French", "fr"),
    GERMAN("🇩🇪", "German", "de"),
    DUTCH("🇳🇱", "Dutch", "nl"),
    SWEDISH("🇸🇪", "Swedish", "sv"),
    JAPANESE("🇯🇵", "Japanese", "ja"),
    KOREAN("🇰🇷", "Korean", "ko"),
    CHINESE_MANDARIN("🇨🇳", "Chinese (Mandarin)", "zh");

    val label: String get() = "$flag $displayName"

    companion object {
        fun fromStored(value: String?): Language? =
            entries.firstOrNull { it.name == value || it.label == value }
    }
}
