package com.konkuk.artium.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalLikeManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs =
        context.getSharedPreferences("LOCAL_LIKES", Context.MODE_PRIVATE)

    fun isLiked(postId: Int): Boolean {
        return prefs.getBoolean("post_$postId", false)
    }

    fun toggleLike(postId: Int): Boolean {
        val current = isLiked(postId)
        prefs.edit().putBoolean("post_$postId", !current).apply()
        return !current
    }
}