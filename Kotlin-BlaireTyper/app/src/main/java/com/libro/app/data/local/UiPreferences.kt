package com.libro.app.data.local

import android.content.Context

/**
 * Simple preferences helper to persist small UI flags.
 * We use SharedPreferences because it is lightweight and perfect for booleans.
 */
object UiPreferences {
  private const val PREFS_NAME = "ui_prefs"

  private fun prefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  // Keys for header visibility on tabs
  private const val KEY_IMPORTED_HEADER_VISIBLE = "imported_header_visible"
  private const val KEY_OFFLINE_HEADER_VISIBLE = "offline_header_visible"

  fun isImportedHeaderVisible(context: Context): Boolean =
    prefs(context).getBoolean(KEY_IMPORTED_HEADER_VISIBLE, true)

  fun setImportedHeaderVisible(context: Context, visible: Boolean) {
    prefs(context).edit().putBoolean(KEY_IMPORTED_HEADER_VISIBLE, visible).apply()
  }

  fun isOfflineHeaderVisible(context: Context): Boolean =
    prefs(context).getBoolean(KEY_OFFLINE_HEADER_VISIBLE, true)

  fun setOfflineHeaderVisible(context: Context, visible: Boolean) {
    prefs(context).edit().putBoolean(KEY_OFFLINE_HEADER_VISIBLE, visible).apply()
  }
}


