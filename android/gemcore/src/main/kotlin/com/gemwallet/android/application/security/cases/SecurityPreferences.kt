package com.gemwallet.android.application.security.cases

import kotlinx.coroutines.flow.Flow

data class ScreenPrivacy(val cover: Boolean, val blockScreenshots: Boolean) {
    val hidePreview: Boolean get() = cover || blockScreenshots
}

interface SecurityPreferences {
    fun authRequired(): Boolean

    fun setAuthRequired(enabled: Boolean)

    fun isLockEnabled(): Boolean

    fun screenPrivacy(): Flow<ScreenPrivacy>

    fun setPrivacyCover(enabled: Boolean)

    fun setBlockScreenshots(enabled: Boolean)

    fun lockInterval(): Int

    fun getLockInterval(): Flow<Int>

    suspend fun setLockInterval(minutes: Int)
}
