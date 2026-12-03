package com.example.speakit.model

enum class Language(val flag: String, val displayName: String) {
    ENGLISH("🇬🇧", "English"),
    SPANISH("🇪🇸", "Spanish"),
    ITALIAN("🇮🇹", "Italian"),
    PORTUGUESE("🇵🇹", "Portuguese"),
    FRENCH("🇫🇷", "French"),
    GERMAN("🇩🇪", "German"),
    DUTCH("🇳🇱", "Dutch"),
    SWEDISH("🇸🇪", "Swedish"),
    JAPANESE("🇯🇵", "Japanese"),
    KOREAN("🇰🇷", "Korean"),
    CHINESE_MANDARIN("🇨🇳", "Chinese (Mandarin)");

    val label: String get() = "$flag $displayName"

    companion object {
        fun fromStored(value: String?): Language? =
            entries.firstOrNull { it.name == value || it.label == value }
    }
}
