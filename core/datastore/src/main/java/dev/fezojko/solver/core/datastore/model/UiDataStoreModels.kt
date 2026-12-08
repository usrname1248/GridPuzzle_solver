package dev.fezojko.solver.core.datastore.model

import androidx.annotation.Keep

@Keep
enum class PreferredUiTheme {
    FollowSystemTheme,
    LightOnly,
    DarkOnly;

    companion object {
        val defaultValue: PreferredUiTheme
            get() = FollowSystemTheme
    }
}

@Keep
enum class PreferredColor {
    AppDefaultColor,
    SystemColor;

    companion object {
        val defaultValue: PreferredColor
            get() = AppDefaultColor
    }
}

