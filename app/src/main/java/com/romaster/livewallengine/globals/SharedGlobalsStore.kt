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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import org.json.JSONObject
import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.FileLock
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Globales bool compartidas con Romaster Launcher (contrato v2 + shards Android 11+).
 *
 * Escritura (LiveWall):
 *   Documents/Romaster/SharedGlobals/globals.livewall.json
 * Lectura (merge por meta.updatedAt por clave):
 *   globals.livewall.json + globals.launcher.json + globals.json (legacy)
 *   + cualquier globals*.tmp residual
 *
 * No intenta sobrescribir globals.json si lo creó otra app (falla rename en API 30+).
 * Broadcast y modos SHARED / WRITE / LISTEN se mantienen.
 */
object SharedGlobalsStore {

    const val ACTION_CHANGED = "com.romaster.SHARED_GLOBAL_BOOL_CHANGED"
    const val EXTRA_NAME = "name"
    const val EXTRA_VALUE = "value"
    const val EXTRA_SOURCE = "source"
    const val SOURCE_LIVEWALL = "livewall"
    const val SOURCE_LAUNCHER = "launcher"
    const val OWNER_SHARED = "shared"
    const val LAUNCHER_PACKAGE = "com.romaster.launcher"

    private const val FILE_LIVEWALL = "globals.livewall.json"
    private const val FILE_LAUNCHER = "globals.launcher.json"
    private const val FILE_LEGACY = "globals.json"
    private const val LOCK_NAME = "globals.livewall.lock"

    enum class SyncMode {
        SHARED,
        WRITE,
        LISTEN;

        companion object {
            fun fromStorage(s: String?): SyncMode = when (s?.lowercase()) {
                "write", "solo_escribe", "solo escribe" -> WRITE
                "listen", "solo_escucha", "solo escucha" -> LISTEN
                else -> SHARED
            }
        }
    }

    data class EntryMeta(
        var owner: String = OWNER_SHARED,
        var updatedAt: Long = 0L
    )

    private data class DiskState(
        val bools: LinkedHashMap<String, Boolean>,
        val meta: LinkedHashMap<String, EntryMeta>,
        val fileUpdatedAt: Long,
        val source: String
    )

    private const val PREFS = "shared_globals_meta"
    private const val PREFS_FORMULAS = "formulas_json"
    private const val PREFS_MODES = "sync_modes_json"

    private val cache = linkedMapOf<String, Boolean>()
    private val metaCache = linkedMapOf<String, EntryMeta>()
    /** Claves que LiveWall publica en su shard (las que empujamos). */
    private val livewallPublished = linkedSetOf<String>()
    private val lock = Any()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArrayList<() -> Unit>()
    private val receiverRegistered = AtomicBoolean(false)

    @Volatile
    private var appContext: Context? = null

    private val changeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != ACTION_CHANGED) return
            val source = intent.getStringExtra(EXTRA_SOURCE) ?: return
            if (source == SOURCE_LIVEWALL) return
            syncFromShared()
        }
    }

    fun init(context: Context) {
        val app = context.applicationContext
        appContext = app
        ensureReceiver(app)
        syncFromShared()
    }

    fun ensureReceiver(context: Context) {
        if (receiverRegistered.getAndSet(true)) return
        val filter = IntentFilter(ACTION_CHANGED)
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                context.applicationContext.registerReceiver(
                    changeReceiver, filter, Context.RECEIVER_EXPORTED
                )
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.applicationContext.registerReceiver(changeReceiver, filter)
            }
        } catch (_: Exception) {
            receiverRegistered.set(false)
        }
    }

    fun addListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        mainHandler.post {
            listeners.forEach { runCatching { it.invoke() } }
        }
    }

    fun sharedDir(): File =
        File("/storage/emulated/0/Documents/Romaster/SharedGlobals").apply {
            runCatching { mkdirs() }
        }

    /** Shard propio de LiveWall (única ruta de escritura garantizada). */
    fun livewallShardFile(): File = File(sharedDir(), FILE_LIVEWALL)

    fun launcherShardFile(): File = File(sharedDir(), FILE_LAUNCHER)

    /** Legacy — solo lectura / best-effort write. */
    fun globalsFile(): File = File(sharedDir(), FILE_LEGACY)

    fun snapshot(): Map<String, Boolean> = synchronized(lock) { LinkedHashMap(cache) }

    fun names(): List<String> = synchronized(lock) { cache.keys.toList() }

    fun getBool(name: String): Boolean {
        val key = name.trim()
        if (key.isEmpty()) return false
        synchronized(lock) { return cache[key] ?: false }
    }

    fun getMeta(name: String): EntryMeta {
        val key = name.trim()
        synchronized(lock) {
            return metaCache[key]?.copy() ?: EntryMeta()
        }
    }

    fun getSyncMode(context: Context?, name: String): SyncMode {
        val ctx = context?.applicationContext ?: appContext ?: return SyncMode.SHARED
        val key = name.trim()
        if (key.isEmpty()) return SyncMode.SHARED
        return SyncMode.fromStorage(loadModes(ctx)[key])
    }

    fun setSyncMode(context: Context?, name: String, mode: SyncMode) {
        val ctx = context?.applicationContext ?: appContext ?: return
        val key = name.trim()
        if (key.isEmpty()) return
        val map = loadModes(ctx).toMutableMap()
        map[key] = mode.name.lowercase()
        saveModes(ctx, map)
        when (mode) {
            SyncMode.WRITE -> {
                synchronized(lock) {
                    val m = metaCache.getOrPut(key) { EntryMeta() }
                    m.owner = SOURCE_LIVEWALL
                    m.updatedAt = System.currentTimeMillis()
                    livewallPublished.add(key)
                }
                writeLivewallShard(ctx)
            }
            SyncMode.LISTEN -> {
                synchronized(lock) {
                    livewallPublished.remove(key)
                    // No forzar owner=launcher: lo define el remoto al sincronizar
                }
                writeLivewallShard(ctx) // reescribe shard sin esta clave
            }
            SyncMode.SHARED -> {
                synchronized(lock) {
                    val m = metaCache.getOrPut(key) { EntryMeta() }
                    if (m.owner != SOURCE_LAUNCHER) {
                        m.owner = OWNER_SHARED
                        livewallPublished.add(key)
                    } else {
                        // Clave del launcher: no publicarla desde LiveWall
                        livewallPublished.remove(key)
                    }
                }
                writeLivewallShard(ctx)
            }
        }
        notifyListeners()
    }

    fun contains(name: String): Boolean {
        val key = name.trim()
        if (key.isEmpty()) return false
        synchronized(lock) { return cache.containsKey(key) }
    }

    fun setBool(
        context: Context?,
        name: String,
        value: Boolean,
        source: String = SOURCE_LIVEWALL
    ): Boolean {
        val key = name.trim()
        if (key.isEmpty()) return false
        val ctx = context?.applicationContext ?: appContext ?: return false

        val mode = getSyncMode(ctx, key)
        if (mode == SyncMode.LISTEN && source == SOURCE_LIVEWALL) return false

        // SHARED + owner remoto launcher → no empujar (escuchar)
        if (source == SOURCE_LIVEWALL && mode == SyncMode.SHARED) {
            val remoteOwner = synchronized(lock) { metaCache[key]?.owner }
            if (remoteOwner == SOURCE_LAUNCHER) return false
        }

        val now = System.currentTimeMillis()
        val changed: Boolean
        synchronized(lock) {
            val prev = cache[key]
            changed = prev == null || prev != value
            cache[key] = value
            val m = metaCache.getOrPut(key) { EntryMeta() }
            m.updatedAt = now
            when (mode) {
                SyncMode.WRITE -> {
                    m.owner = SOURCE_LIVEWALL
                    livewallPublished.add(key)
                }
                SyncMode.SHARED -> {
                    if (m.owner != SOURCE_LAUNCHER) {
                        m.owner = SOURCE_LIVEWALL
                        livewallPublished.add(key)
                    }
                }
                SyncMode.LISTEN -> { }
            }
        }
        if (!changed && source == SOURCE_LIVEWALL) return false

        if (source == SOURCE_LIVEWALL && mode != SyncMode.LISTEN) {
            writeLivewallShard(ctx)
            // Best-effort legacy (no falla si no se puede)
            tryWriteLegacyBestEffort(ctx)
            sendBroadcast(ctx, key, value)
        }
        notifyListeners()
        return true
    }

    fun ensureVar(context: Context?, name: String, default: Boolean = false): Boolean {
        val key = name.trim()
        if (key.isEmpty()) return false
        val ctx = context?.applicationContext ?: appContext
        synchronized(lock) {
            if (cache.containsKey(key)) return false
            cache[key] = default
            metaCache[key] = EntryMeta(
                owner = SOURCE_LIVEWALL,
                updatedAt = System.currentTimeMillis()
            )
            livewallPublished.add(key)
        }
        if (ctx != null) {
            // Nueva global creada en LiveWall → WRITE por defecto
            val modes = loadModes(ctx).toMutableMap()
            modes[key] = SyncMode.WRITE.name.lowercase()
            saveModes(ctx, modes)
            writeLivewallShard(ctx)
            // NUNCA escribir globals.launcher.json; legacy solo best-effort
            tryWriteLegacyBestEffort(ctx)
            sendBroadcast(ctx, key, default)
        }
        notifyListeners()
        return true
    }

    fun removeVar(context: Context?, name: String) {
        val key = name.trim()
        if (key.isEmpty()) return
        val ctx = context?.applicationContext ?: appContext
        val mode = getSyncMode(ctx, key)
        if (mode == SyncMode.LISTEN) {
            clearFormula(ctx, key)
            ctx?.let {
                val modes = loadModes(it).toMutableMap()
                modes.remove(key)
                saveModes(it, modes)
            }
            notifyListeners()
            return
        }
        synchronized(lock) {
            cache.remove(key)
            metaCache.remove(key)
            livewallPublished.remove(key)
        }
        if (ctx != null) {
            writeLivewallShard(ctx)
            clearFormula(ctx, key)
            val modes = loadModes(ctx).toMutableMap()
            modes.remove(key)
            saveModes(ctx, modes)
        }
        notifyListeners()
    }

    fun renameVar(context: Context?, oldName: String, newName: String): Boolean {
        val from = oldName.trim()
        val to = newName.trim()
        if (from.isEmpty() || to.isEmpty() || from == to) return false
        val ctx = context?.applicationContext ?: appContext
        val mode = getSyncMode(ctx, from)
        if (mode == SyncMode.LISTEN) return false

        val value: Boolean
        synchronized(lock) {
            if (!cache.containsKey(from) || cache.containsKey(to)) return false
            value = cache.remove(from) ?: false
            val meta = metaCache.remove(from) ?: EntryMeta()
            meta.updatedAt = System.currentTimeMillis()
            meta.owner = SOURCE_LIVEWALL
            cache[to] = value
            metaCache[to] = meta
            livewallPublished.remove(from)
            livewallPublished.add(to)
        }
        if (ctx != null) {
            val formula = getFormula(ctx, from)
            if (formula != null) {
                setFormula(ctx, to, formula)
                clearFormula(ctx, from)
            }
            val modes = loadModes(ctx).toMutableMap()
            modes[to] = modes.remove(from) ?: mode.name.lowercase()
            saveModes(ctx, modes)
            writeLivewallShard(ctx)
            sendBroadcast(ctx, to, value)
        }
        notifyListeners()
        return true
    }

    fun reloadFromDisk() = syncFromShared()

    /**
     * Merge de todos los shards + legacy + *.tmp residuales.
     * Por clave gana el meta.updatedAt más alto.
     * Luego aplica reglas de SyncMode locales.
     */
    fun syncFromShared() {
        val merged = mergeAllShards()
        val ctx = appContext
        var changed = false
        val modesToSave = mutableMapOf<String, String>()

        synchronized(lock) {
            // Restaurar published desde nuestro shard primero
            val ours = readJsonFile(livewallShardFile())
            livewallPublished.clear()
            if (ours != null) {
                livewallPublished.addAll(ours.bools.keys)
            }

            for ((k, diskVal) in merged.bools) {
                val diskMeta = merged.meta[k] ?: EntryMeta()
                val hadLocal = cache.containsKey(k)
                val localVal = cache[k]
                val localMeta = metaCache[k]

                // Auto-modo al descubrir clave nueva (sin preferencia guardada)
                val storedMode = ctx?.let { loadModes(it)[k] }
                val mode: SyncMode
                if (storedMode == null) {
                    val auto = when (diskMeta.owner) {
                        SOURCE_LAUNCHER -> SyncMode.LISTEN
                        SOURCE_LIVEWALL -> SyncMode.WRITE
                        else -> SyncMode.SHARED
                    }
                    modesToSave[k] = auto.name.lowercase()
                    mode = auto
                } else {
                    mode = SyncMode.fromStorage(storedMode)
                }

                when (mode) {
                    SyncMode.LISTEN -> {
                        // Siempre tomar valor remoto
                        if (!hadLocal || localVal != diskVal ||
                            localMeta?.updatedAt != diskMeta.updatedAt ||
                            localMeta?.owner != diskMeta.owner
                        ) {
                            cache[k] = diskVal
                            metaCache[k] = diskMeta.copy()
                            changed = true
                        }
                        livewallPublished.remove(k)
                    }
                    SyncMode.WRITE -> {
                        if (!hadLocal) {
                            // Primera vez: si el remoto es nuestro o no existe conflicto
                            if (diskMeta.owner == SOURCE_LIVEWALL || diskMeta.owner == OWNER_SHARED) {
                                cache[k] = diskVal
                                metaCache[k] = EntryMeta(
                                    owner = SOURCE_LIVEWALL,
                                    updatedAt = diskMeta.updatedAt
                                )
                                livewallPublished.add(k)
                                changed = true
                            } else {
                                // Vino del launcher: adoptar valor pero en LISTEN de facto
                                // (no reclamamos ownership)
                                cache[k] = diskVal
                                metaCache[k] = diskMeta.copy()
                                // forzar modo listen en prefs
                                modesToSave[k] = SyncMode.LISTEN.name.lowercase()
                                livewallPublished.remove(k)
                                changed = true
                            }
                        }
                        // Si ya era local WRITE: no ceder al remoto
                    }
                    SyncMode.SHARED -> {
                        val localTs = localMeta?.updatedAt ?: 0L
                        val remoteTs = diskMeta.updatedAt
                        if (!hadLocal || remoteTs > localTs) {
                            cache[k] = diskVal
                            metaCache[k] = diskMeta.copy()
                            changed = true
                        } else if (remoteTs == localTs && hadLocal && localVal != diskVal) {
                            if (diskMeta.owner != SOURCE_LIVEWALL) {
                                cache[k] = diskVal
                                metaCache[k] = diskMeta.copy()
                                changed = true
                            }
                        }
                        // No publicar claves del launcher
                        if (diskMeta.owner == SOURCE_LAUNCHER) {
                            livewallPublished.remove(k)
                        }
                    }
                }
            }

            // Asegurar que TODAS las claves del merge estén en cache
            // (unión completa, incluso si el when anterior no las tocó por WRITE local)
            for ((k, diskVal) in merged.bools) {
                if (!cache.containsKey(k)) {
                    val diskMeta = merged.meta[k] ?: EntryMeta()
                    cache[k] = diskVal
                    metaCache[k] = diskMeta.copy()
                    changed = true
                    if (diskMeta.owner == SOURCE_LAUNCHER) {
                        modesToSave.putIfAbsent(k, SyncMode.LISTEN.name.lowercase())
                        livewallPublished.remove(k)
                    }
                }
            }
        }

        // Persistir modos auto-asignados fuera del lock de cache
        if (ctx != null && modesToSave.isNotEmpty()) {
            val map = loadModes(ctx).toMutableMap()
            var modesChanged = false
            for ((k, v) in modesToSave) {
                if (map[k] != v) {
                    map[k] = v
                    modesChanged = true
                }
            }
            if (modesChanged) saveModes(ctx, map)
        }

        if (changed) notifyListeners()
        // Incluso sin cambio de valor, si hay claves nuevas en modos, refrescar UI
        else if (modesToSave.isNotEmpty()) notifyListeners()
    }

    // ── Lectura multi-shard ────────────────────────────────────────────────

    private fun mergeAllShards(): DiskState {
        val dir = sharedDir()
        val files = mutableListOf<File>()
        files += livewallShardFile()
        files += launcherShardFile()
        files += globalsFile()
        // Residuos .tmp (pueden tener la última versión si un rename falló)
        runCatching {
            dir.listFiles()?.forEach { f ->
                if (f.isFile && f.name.startsWith("globals") &&
                    (f.name.endsWith(".tmp") || f.name.endsWith(".json.tmp"))
                ) {
                    files += f
                }
            }
        }

        val outBools = linkedMapOf<String, Boolean>()
        val outMeta = linkedMapOf<String, EntryMeta>()
        var maxFileTs = 0L
        var lastSource = ""

        for (f in files) {
            val state = readJsonFile(f) ?: continue
            if (state.fileUpdatedAt > maxFileTs) {
                maxFileTs = state.fileUpdatedAt
                lastSource = state.source
            }
            for ((k, v) in state.bools) {
                val m = state.meta[k] ?: EntryMeta(updatedAt = state.fileUpdatedAt)
                val existing = outMeta[k]
                if (existing == null || m.updatedAt > existing.updatedAt) {
                    outBools[k] = v
                    outMeta[k] = m.copy()
                } else if (m.updatedAt == existing.updatedAt) {
                    // Empate: preferir valor del archivo más específico (livewall/launcher > legacy)
                    val preferNew = when {
                        f.name == FILE_LIVEWALL || f.name == FILE_LAUNCHER -> true
                        existing.owner == OWNER_SHARED && m.owner != OWNER_SHARED -> true
                        else -> false
                    }
                    if (preferNew) {
                        outBools[k] = v
                        outMeta[k] = m.copy()
                    }
                }
            }
        }
        return DiskState(outBools, outMeta, maxFileTs, lastSource)
    }

    private fun readJsonFile(file: File): DiskState? {
        if (!file.exists() || file.length() == 0L) return null
        return try {
            parseJson(file.readText())
        } catch (_: Exception) {
            null
        }
    }

    private fun parseJson(text: String): DiskState {
        val root = JSONObject(text)
        val boolsObj = root.optJSONObject("bools") ?: JSONObject()
        val metaObj = root.optJSONObject("meta")
        val bools = linkedMapOf<String, Boolean>()
        val meta = linkedMapOf<String, EntryMeta>()
        val fileTs = root.optLong("updatedAt", 0L)
        val keys = boolsObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            bools[k] = boolsObj.optBoolean(k, false)
            if (metaObj != null && metaObj.has(k)) {
                val m = metaObj.optJSONObject(k)
                meta[k] = EntryMeta(
                    owner = m?.optString("owner", OWNER_SHARED) ?: OWNER_SHARED,
                    updatedAt = m?.optLong("updatedAt", fileTs) ?: fileTs
                )
            } else {
                meta[k] = EntryMeta(owner = OWNER_SHARED, updatedAt = fileTs)
            }
        }
        return DiskState(
            bools = bools,
            meta = meta,
            fileUpdatedAt = fileTs,
            source = root.optString("source", "")
        )
    }

    // ── Escritura solo en shard livewall ───────────────────────────────────

    /**
     * Escribe únicamente las claves publicadas por LiveWall en globals.livewall.json.
     * Usa temp único + rename sobre NUESTRO archivo (siempre canWrite).
     */
    private fun writeLivewallShard(context: Context) {
        withLivewallLock {
            try {
                val dir = sharedDir()
                if (!dir.exists()) dir.mkdirs()
                val target = livewallShardFile()

                val boolsToWrite: LinkedHashMap<String, Boolean>
                val metaToWrite: LinkedHashMap<String, EntryMeta>
                synchronized(lock) {
                    boolsToWrite = linkedMapOf()
                    metaToWrite = linkedMapOf()
                    for (k in livewallPublished) {
                        val v = cache[k] ?: continue
                        val m = metaCache[k] ?: EntryMeta(
                            owner = SOURCE_LIVEWALL,
                            updatedAt = System.currentTimeMillis()
                        )
                        // Forzar owner livewall en lo que publicamos
                        boolsToWrite[k] = v
                        metaToWrite[k] = EntryMeta(
                            owner = SOURCE_LIVEWALL,
                            updatedAt = m.updatedAt
                        )
                    }
                    // SHARED keys that we currently hold and own
                    for ((k, v) in cache) {
                        if (livewallPublished.contains(k)) continue
                        val mode = getSyncMode(context, k)
                        if (mode == SyncMode.LISTEN) continue
                        val m = metaCache[k] ?: continue
                        if (m.owner == SOURCE_LIVEWALL ||
                            (mode == SyncMode.SHARED && m.owner != SOURCE_LAUNCHER)
                        ) {
                            boolsToWrite[k] = v
                            metaToWrite[k] = EntryMeta(
                                owner = SOURCE_LIVEWALL,
                                updatedAt = m.updatedAt
                            )
                            livewallPublished.add(k)
                        }
                    }
                }

                val now = System.currentTimeMillis()
                val boolsObj = JSONObject()
                val metaObj = JSONObject()
                for ((k, v) in boolsToWrite) {
                    boolsObj.put(k, v)
                    val m = metaToWrite[k] ?: EntryMeta(owner = SOURCE_LIVEWALL, updatedAt = now)
                    metaObj.put(
                        k,
                        JSONObject()
                            .put("owner", SOURCE_LIVEWALL)
                            .put("updatedAt", m.updatedAt)
                    )
                }
                val root = JSONObject()
                    .put("v", 2)
                    .put("bools", boolsObj)
                    .put("meta", metaObj)
                    .put("updatedAt", now)
                    .put("source", SOURCE_LIVEWALL)

                val tmp = File(dir, "globals.livewall.${Process.myPid()}.tmp")
                tmp.writeText(root.toString())
                val ok = try {
                    if (target.exists()) {
                        // delete + rename suele funcionar en nuestro propio archivo
                        target.delete()
                    }
                    tmp.renameTo(target)
                } catch (_: Exception) {
                    false
                }
                if (!ok) {
                    try {
                        target.writeText(tmp.readText())
                    } catch (_: Exception) {
                    }
                    runCatching { tmp.delete() }
                }
                cleanupOurTmpFiles(dir)
            } catch (_: Exception) {
            }
        }
    }

    /**
     * Intento best-effort de actualizar globals.json legado.
     * Si canWrite() es false (creado por otra app en Android 11+), se ignora en silencio.
     */
    private fun tryWriteLegacyBestEffort(context: Context) {
        val legacy = globalsFile()
        try {
            if (legacy.exists() && !legacy.canWrite()) return
            // No crear legacy nuevo si no existe: shards son la fuente de verdad
            if (!legacy.exists()) return
            // Solo actualizar si podemos — merge actual + nuestras claves
            val disk = readJsonFile(legacy) ?: DiskState(linkedMapOf(), linkedMapOf(), 0L, "")
            val outBools = LinkedHashMap(disk.bools)
            val outMeta = LinkedHashMap(disk.meta)
            val now = System.currentTimeMillis()
            synchronized(lock) {
                for (k in livewallPublished) {
                    val v = cache[k] ?: continue
                    val m = metaCache[k] ?: EntryMeta(owner = SOURCE_LIVEWALL, updatedAt = now)
                    outBools[k] = v
                    outMeta[k] = EntryMeta(owner = SOURCE_LIVEWALL, updatedAt = m.updatedAt)
                }
            }
            val boolsObj = JSONObject()
            val metaObj = JSONObject()
            for ((k, v) in outBools) {
                boolsObj.put(k, v)
                val m = outMeta[k] ?: EntryMeta()
                metaObj.put(
                    k,
                    JSONObject().put("owner", m.owner).put("updatedAt", m.updatedAt)
                )
            }
            val root = JSONObject()
                .put("v", 2)
                .put("bools", boolsObj)
                .put("meta", metaObj)
                .put("updatedAt", now)
                .put("source", SOURCE_LIVEWALL)
            legacy.writeText(root.toString())
        } catch (_: Exception) {
            // Android 11+ ownership: ignorar
        }
    }

    private fun cleanupOurTmpFiles(dir: File) {
        try {
            dir.listFiles()?.forEach { f ->
                if (f.isFile && f.name.startsWith("globals.livewall") && f.name.endsWith(".tmp")) {
                    runCatching { f.delete() }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun <T> withLivewallLock(block: () -> T): T? {
        val dir = sharedDir()
        runCatching { dir.mkdirs() }
        val lockFile = File(dir, LOCK_NAME)
        var raf: RandomAccessFile? = null
        var fileLock: FileLock? = null
        return try {
            raf = RandomAccessFile(lockFile, "rw")
            val channel = raf.channel
            var attempts = 0
            while (attempts < 25) {
                fileLock = try {
                    channel.tryLock()
                } catch (_: Exception) {
                    null
                }
                if (fileLock != null) break
                attempts++
                try {
                    Thread.sleep(20L)
                } catch (_: InterruptedException) {
                    break
                }
            }
            block()
        } catch (_: Exception) {
            try {
                block()
            } catch (_: Exception) {
                null
            }
        } finally {
            runCatching { fileLock?.release() }
            runCatching { raf?.close() }
        }
    }

    private fun sendBroadcast(context: Context, name: String, value: Boolean) {
        try {
            val intent = Intent(ACTION_CHANGED).apply {
                putExtra(EXTRA_NAME, name)
                putExtra(EXTRA_VALUE, value)
                putExtra(EXTRA_SOURCE, SOURCE_LIVEWALL)
                setPackage(LAUNCHER_PACKAGE)
            }
            context.sendBroadcast(intent)
        } catch (_: Exception) {
        }
    }

    // ── Fórmulas / modos locales ───────────────────────────────────────────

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
        for ((name, formula) in formulas) {
            if (formula.isBlank()) continue
            if (getSyncMode(context, name) == SyncMode.LISTEN) continue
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

    private fun loadModes(ctx: Context): Map<String, String> {
        return try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(PREFS_MODES, null) ?: return emptyMap()
            val obj = JSONObject(raw)
            val out = linkedMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out[k] = obj.optString(k, "shared")
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveModes(ctx: Context, map: Map<String, String>) {
        try {
            val obj = JSONObject()
            for ((k, v) in map) obj.put(k, v)
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(PREFS_MODES, obj.toString()).apply()
        } catch (_: Exception) {
        }
    }
}
