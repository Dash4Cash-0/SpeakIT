package com.example.speakit.model

import androidx.annotation.StringRes
import com.example.speakit.R

// apiName must match `CategoryKey` in the backend (app/models/sentence_model.py)

const val CATEGORY_ALL = "all"
enum class Category(val apiName: String, @StringRes val displayName: Int) {

    GENERAL("general", R.string.category_general),
    GREETINGS("greetings", R.string.category_greetings),
    FOOD("food", R.string.category_food),
    TRAVEL("travel", R.string.category_travel),
    DIRECTIONS("directions", R.string.category_directions),
    SHOPPING("shopping", R.string.category_shopping),
    ACCOMMODATION("accommodation", R.string.category_accommodation),
    HEALTH("health", R.string.category_health),
    SOCIAL("social", R.string.category_social),
    WORK("work", R.string.category_work);

    companion object {

        fun fromStored(value: String?): Category =
            entries.firstOrNull { it.apiName == value } ?: GENERAL
    }
}
