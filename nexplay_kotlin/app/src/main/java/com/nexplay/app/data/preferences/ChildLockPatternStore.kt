package com.nexplay.app.data.preferences

import android.content.Context

internal class ChildLockPatternPreferenceStore(
    context: Context,
) {
    private val preferences =
        context.applicationContext
            .getSharedPreferences(
                PreferencesName,
                Context.MODE_PRIVATE,
            )

    fun hasPattern(): Boolean {
        return loadPattern() != null
    }

    fun save(
        pattern: List<Int>,
    ) {
        require(
            isValidChildLockPattern(
                pattern,
            ),
        )

        preferences
            .edit()
            .putString(
                PatternKey,
                encodeChildLockPattern(
                    pattern,
                ),
            )
            .remove(
                LegacyPinKey,
            )
            .apply()
    }

    fun matches(
        pattern: List<Int>,
    ): Boolean {
        return loadPattern() ==
                pattern
    }

    private fun loadPattern(): List<Int>? {
        return preferences
            .getString(
                PatternKey,
                null,
            )
            ?.let(
                ::decodeChildLockPattern,
            )
    }

    private companion object {
        const val PreferencesName =
            "nexplay_child_lock_preferences"

        const val PatternKey =
            "child_lock_pattern"

        const val LegacyPinKey =
            "child_lock_pin"
    }
}

internal fun isValidChildLockPattern(
    pattern: List<Int>,
): Boolean {
    return pattern.size >=
            MinimumPatternNodeCount &&
            pattern.distinct().size ==
            pattern.size &&
            pattern.all {
                it in 0 until
                        PatternNodeCount
            }
}

internal fun encodeChildLockPattern(
    pattern: List<Int>,
): String {
    require(
        isValidChildLockPattern(
            pattern,
        ),
    )

    return pattern.joinToString(
        separator = ",",
    )
}

internal fun decodeChildLockPattern(
    encodedPattern: String,
): List<Int>? {
    val parts =
        encodedPattern.split(',')

    val pattern =
        parts.map { part ->
            part.toIntOrNull()
                ?: return null
        }

    return pattern.takeIf(
        ::isValidChildLockPattern,
    )
}


internal const val PatternNodeCount = 9
internal const val MinimumPatternNodeCount = 4
