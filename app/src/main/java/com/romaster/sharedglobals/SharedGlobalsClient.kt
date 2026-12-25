package com.romaster.sharedglobals

import android.content.ContentValues
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper

/**
 * LiveWall client for Launcher SharedGlobalsProvider.
 * No listen/write modes — both apps freely toggle true/false.
 *
 * Manifest:
 *   <uses-permission android:name="com.romaster.permission.SHARED_GLOBALS" />
 *   <queries><package android:name="com.romaster.launcher" /></queries>
 */
object SharedGlobalsClient {

    const val AUTHORITY = "com.romaster.launcher.sharedglobals"
    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/bools")
    const val COL_NAME = "name"
    const val COL_VALUE = "value"
    const val COL_OWNER = "owner"
    const val COL_UPDATED_AT = "updated_at"
    const val OWNER_LIVEWALL = "livewall"

    data class Global(
        val name: String,
        val value: Boolean,
        val updatedAt: Long = 0L,
    )

    fun itemUri(name: String): Uri = CONTENT_URI.buildUpon().appendPath(name).build()

    fun listAll(context: Context): List<Global> {
        val out = mutableListOf<Global>()
        try {
            context.contentResolver.query(CONTENT_URI, null, null, null, null)?.use { c ->
                val iN = c.getColumnIndex(COL_NAME)
                val iV = c.getColumnIndex(COL_VALUE)
                val iT = c.getColumnIndex(COL_UPDATED_AT)
                while (c.moveToNext()) {
                    val name = c.getString(iN)?.trim().orEmpty()
                    if (name.isEmpty()) continue
                    out += Global(
                        name = name,
                        value = c.getInt(iV) != 0,
                        updatedAt = if (iT >= 0) c.getLong(iT) else 0L,
                    )
                }
            }
        } catch (_: Exception) {}
        return out.sortedBy { it.name.lowercase() }
    }

    fun get(context: Context, name: String, default: Boolean = false): Boolean {
        try {
            context.contentResolver.query(itemUri(name), null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    return c.getInt(c.getColumnIndex(COL_VALUE)) != 0
                }
            }
        } catch (_: Exception) {}
        return default
    }

    fun create(context: Context, name: String, initial: Boolean = false): Boolean {
        val values = ContentValues().apply {
            put(COL_NAME, name.trim())
            put(COL_VALUE, if (initial) 1 else 0)
            put(COL_OWNER, OWNER_LIVEWALL)
        }
        return try {
            context.contentResolver.insert(CONTENT_URI, values) != null
        } catch (_: Exception) { false }
    }

    fun setValue(context: Context, name: String, value: Boolean): Boolean {
        val values = ContentValues().apply {
            put(COL_VALUE, if (value) 1 else 0)
        }
        return try {
            context.contentResolver.update(itemUri(name.trim()), values, null, null) > 0
        } catch (_: Exception) { false }
    }

    fun delete(context: Context, name: String): Boolean {
        return try {
            context.contentResolver.delete(itemUri(name.trim()), null, null) > 0
        } catch (_: Exception) { false }
    }

    fun observe(context: Context, onChange: () -> Unit): ContentObserver {
        val obs = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = onChange()
            override fun onChange(selfChange: Boolean, uri: Uri?) = onChange()
        }
        context.contentResolver.registerContentObserver(CONTENT_URI, true, obs)
        return obs
    }

    fun stopObserve(context: Context, observer: ContentObserver) {
        try { context.contentResolver.unregisterContentObserver(observer) } catch (_: Exception) {}
    }
}
