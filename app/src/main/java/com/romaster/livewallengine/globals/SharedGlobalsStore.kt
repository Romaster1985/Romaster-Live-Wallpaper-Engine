/*
 * Copyright 2026 Román Ignacio Romero (Romaster)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Nota: Este proyecto incluye ColorPickerView (skydoves) licenciado bajo Apache 2.0.
 */

package com.romaster.livewallengine.globals

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import com.romaster.sharedglobals.SharedGlobalsClient
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Fachada sobre ContentProvider del Launcher.
 * Sin modos de sincronización: ambas apps leen/escriben libremente true/false.
 */
object SharedGlobalsStore {

    const val SOURCE_LIVEWALL = SharedGlobalsClient.OWNER_LIVEWALL

    private const val PREFS = "shared_globals_meta"
    private const val PREFS_FORMULAS = "formulas_json"

    private val mainHandler = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    @Volatile private var appContext: Context? = null
    @Volatile private var observer: ContentObserver? = null
    @Volatile private var cache: Map<String, SharedGlobalsClient.Global> = emptyMap()

    fun init(context: Context) {
        val app = context.applicationContext
        appContext = app
        refreshCache(app)
        ensureObserver(app)
    }

    private fun ensureObserver(context: Context) {
        if (observer != null) return
        try {
            observer = SharedGlobalsClient.observe(context) {
                refreshCache(context)
                notifyListeners()
            }
        } catch (_: Exception) {
            observer = null
        }
    }

    fun addListener(listener: () -> Unit) { listeners.add(listener) }
    fun removeListener(listener: () -> Unit) { listeners.remove(listener) }

    private fun notifyListeners() {
        mainHandler.post {
            listeners.forEach { runCatching { it.invoke() } }
        }
    }

    private fun refreshCache(context: Context) {
        try {
            cache = SharedGlobalsClient.listAll(context).associateBy { it.name }
        } catch (_: Exception) {
        }
    }

    fun syncFromShared() {
        val ctx = appContext ?: return
        refreshCache(ctx)
        ensureObserver(ctx)
    }

    fun reloadFromDisk() = syncFromShared()

    fun snapshot(): Map<String, Boolean> =
        cache.mapValues { it.value.value }.toSortedMap(String.CASE_INSENSITIVE_ORDER)

    fun listGlobals(): List<SharedGlobalsClient.Global> =
        cache.values.sortedBy { it.name.lowercase() }

    fun names(): List<String> = cache.keys.sortedBy { it.lowercase() }

    fun getBool(name: String): Boolean {
        val key = name.trim()
        if (key.isEmpty()) return false
        cache[key]?.let { return it.value }
        val ctx = appContext ?: return false
        return SharedGlobalsClient.get(ctx, key, false)
    }

    fun contains(name: String): Boolean = cache.containsKey(name.trim())

    fun setBool(
        context: Context?,
        name: String,
        value: Boolean,
        source: String = SOURCE_LIVEWALL
    ): Boolean {
        val key = name.trim()
        if (key.isEmpty()) return false
        val ctx = context?.applicationContext ?: appContext ?: return false
        val current = cache[key]
        if (current != null && current.value == value) return false
        val ok = if (current == null) {
            SharedGlobalsClient.create(ctx, key, value)
        } else {
            SharedGlobalsClient.setValue(ctx, key, value)
        }
        if (ok) {
            refreshCache(ctx)
            notifyListeners()
        }
        return ok
    }

    fun ensureVar(context: Context?, name: String, default: Boolean = false): Boolean {
        val key = name.trim()
        if (key.isEmpty()) return false
        if (cache.containsKey(key)) return false
        val ctx = context?.applicationContext ?: appContext ?: return false
        val ok = SharedGlobalsClient.create(ctx, key, default)
        if (ok) {
            refreshCache(ctx)
            notifyListeners()
        }
        return ok
    }

    fun removeVar(context: Context?, name: String) {
        val key = name.trim()
        if (key.isEmpty()) return
        val ctx = context?.applicationContext ?: appContext ?: return
        SharedGlobalsClient.delete(ctx, key)
        clearFormula(ctx, key)
        refreshCache(ctx)
        notifyListeners()
    }

    fun renameVar(context: Context?, oldName: String, newName: String): Boolean {
        val from = oldName.trim()
        val to = newName.trim()
        if (from.isEmpty() || to.isEmpty() || from == to) return false
        val ctx = context?.applicationContext ?: appContext ?: return false
        val g = cache[from] ?: return false
        if (cache.containsKey(to)) return false
        if (!SharedGlobalsClient.create(ctx, to, g.value)) return false
        SharedGlobalsClient.delete(ctx, from)
        val formula = getFormula(ctx, from)
        if (formula != null) {
            setFormula(ctx, to, formula)
            clearFormula(ctx, from)
        }
        refreshCache(ctx)
        notifyListeners()
        return true
    }

    fun getFormula(context: Context?, name: String): String? {
        val ctx = context?.applicationContext ?: appContext ?: return null
        return loadFormulas(ctx)[name.trim()]
    }

    fun setFormula(context: Context?, name: String, formula: String) {
        val ctx = context?.applicationContext ?: appContext ?: return
        val key = name.trim()
        if (key.isEmpty()) return
        val map = loadFormulas(ctx).toMutableMap()
        if (formula.isBlank()) map.remove(key) else map[key] = formula
        saveFormulas(ctx, map)
    }

    fun clearFormula(context: Context?, name: String) {
        val ctx = context?.applicationContext ?: appContext ?: return
        val map = loadFormulas(ctx).toMutableMap()
        map.remove(name.trim())
        saveFormulas(ctx, map)
    }

    fun allFormulas(context: Context?): Map<String, String> {
        val ctx = context?.applicationContext ?: appContext ?: return emptyMap()
        return loadFormulas(ctx)
    }

    fun evaluateAssignmentFormulas(context: Context) {
        val formulas = allFormulas(context)
        if (formulas.isEmpty()) return
        for ((_, formula) in formulas) {
            if (formula.isBlank()) continue
            try {
                com.romaster.livewallengine.formula.FormulaEngine.evaluate(formula, context)
            } catch (_: Exception) {
            }
        }
    }

    private fun loadFormulas(ctx: Context): Map<String, String> {
        return try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(PREFS_FORMULAS, null) ?: return emptyMap()
            val obj = JSONObject(raw)
            val out = linkedMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out[k] = obj.optString(k, "")
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveFormulas(ctx: Context, map: Map<String, String>) {
        try {
            val obj = JSONObject()
            for ((k, v) in map) obj.put(k, v)
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(PREFS_FORMULAS, obj.toString()).apply()
        } catch (_: Exception) {
        }
    }
}
