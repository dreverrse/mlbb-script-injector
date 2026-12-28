package com.dreverrse.shurascript

import android.content.Context

/**
 * Composition root. The Compose shell in this module is only a reference client: agy's UI should
 * take the activity over and drive [api] directly.
 */
object Shura {
    @Volatile private var api: ShuraApi? = null

    fun get(ctx: Context): ShuraApi = api ?: synchronized(this) {
        api ?: ShuraApi(ctx.applicationContext).also {
            it.init()
            api = it
        }
    }
}
