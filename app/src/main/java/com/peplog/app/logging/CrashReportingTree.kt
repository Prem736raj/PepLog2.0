package com.peplog.app.logging

import android.util.Log
import timber.log.Timber

/** Release-only system logging of warning/error exceptions. No remote reporting SDK is used. */
class CrashReportingTree : Timber.Tree() {

    override fun isLoggable(tag: String?, priority: Int): Boolean {
        // Only log WARN, ERROR, and ASSERT in release
        return priority >= Log.WARN
    }

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (t != null) {
            when (priority) {
                Log.ERROR -> Log.e(tag, message, t)
                Log.WARN -> Log.w(tag, message, t)
                else -> Log.w(tag, message, t)
            }
        }
    }

}
