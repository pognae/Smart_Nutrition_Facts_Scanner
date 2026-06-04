package com.smartnutrition.core.model

enum class AppLanguage {
    Korean,
    English,
    ;

    companion object {
        fun fromLanguageTag(tag: String?): AppLanguage =
            if (tag?.startsWith("ko", ignoreCase = true) == true) Korean else English
    }
}
