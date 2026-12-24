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

package com.romaster.livewallengine

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.net.Uri
import android.content.Context
import android.os.Bundle
import android.os.Build
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.AutoCompleteTextView
import android.widget.Toast
import android.widget.ImageView
import android.widget.LinearLayout
import android.util.DisplayMetrics
import android.graphics.Color
import android.graphics.Bitmap
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20

import java.util.Locale

import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

import com.google.android.material.card.MaterialCardView
import com.google.android.material.slider.Slider
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText


import com.romaster.livewallengine.editor.MainEditorController
import com.romaster.livewallengine.font.FontPicker
import com.romaster.livewallengine.font.FontStorage
import com.romaster.livewallengine.model.PositionCoords
import com.romaster.livewallengine.model.DateFormat
import com.romaster.livewallengine.model.TextAlignment
import com.romaster.livewallengine.model.VerticalAlignment
import com.romaster.livewallengine.model.TimeFormat
import com.romaster.livewallengine.model.ClockSettings
import com.romaster.livewallengine.model.OverlaySettings
import com.romaster.livewallengine.model.OverlayAspectMode
import com.romaster.livewallengine.model.VideoLayer
import com.romaster.livewallengine.model.VideoFitMode
import com.romaster.livewallengine.model.VideoAspectMode
import com.romaster.livewallengine.model.CueMode
import com.romaster.livewallengine.project.ProjectManager
import com.romaster.livewallengine.project.DefaultProject
import com.romaster.livewallengine.ui.WallpaperPreviewView
import com.romaster.livewallengine.ui.SimpleSeekListener
import com.romaster.livewallengine.video.VideoPicker
import com.romaster.livewallengine.video.GifToMp4Converter
import com.romaster.livewallengine.video.VideoTranscoder
import com.romaster.livewallengine.model.ImageLayer
import com.romaster.livewallengine.model.WidgetLayer
import com.romaster.livewallengine.model.ProgressColorMode
import com.romaster.livewallengine.model.ProgressShape
import com.romaster.livewallengine.model.ProgressFillMode
import com.romaster.livewallengine.model.WidgetType
import com.romaster.livewallengine.model.AnimationLayer
import com.romaster.livewallengine.model.EffectLayer
import com.romaster.livewallengine.model.EffectReaction
import com.romaster.livewallengine.model.EffectType
import com.romaster.livewallengine.animation.AnimationEngine
import com.romaster.livewallengine.model.AnimationReaction
import com.romaster.livewallengine.model.AnimationAction
import com.romaster.livewallengine.model.ClockHand
import com.romaster.livewallengine.model.ClockHandMotion
import com.romaster.livewallengine.formula.FormulaEngine
import com.romaster.livewallengine.globals.SharedGlobalsStore
import com.romaster.livewallengine.formula.FormulaEditorDialog
import com.romaster.livewallengine.media.MusicInfoProvider
import com.romaster.livewallengine.image.FormulaImageCache
import com.romaster.livewallengine.weather.WeatherProvider
import com.romaster.livewallengine.model.LayerStack
import com.romaster.livewallengine.image.ImageStorage
import com.romaster.livewallengine.image.MaskStorage
import com.romaster.livewallengine.video.VideoStorage
import com.romaster.livewallengine.video.VideoPlayer
import com.romaster.livewallengine.video.OverlayVideoPlayer
import com.romaster.livewallengine.audio.AudioPicker
import com.romaster.livewallengine.audio.AudioStorage
import com.romaster.livewallengine.ui.dialog.ColorPickerDialog
import com.romaster.livewallengine.dialog.ChromaColorPickerDialog
import com.romaster.livewallengine.storage.FilePicker
import com.romaster.livewallengine.storage.ProjectExporter
import com.romaster.livewallengine.storage.ProjectImporter
import com.romaster.livewallengine.storage.StorageManager
import com.romaster.livewallengine.debug.FileLogger
import com.romaster.livewallengine.video.ReverseVideoProcessor
import android.widget.ProgressBar
import java.io.File
import com.romaster.livewallengine.gallery.ProjectGalleryActivity

class MainActivity : AppCompatActivity() {

    private lateinit var editor:
        MainEditorController
    
    private var loadingUI = false
    
    private lateinit var tabLayout: TabLayout

    private lateinit var panelVideo: View
    
    private lateinit var panelOverlay: View
    
    private lateinit var panelPlayback: View
    
    private lateinit var panelPics: View
    private lateinit var panelWidgets: View
    private lateinit var panelAnimations: View
    private lateinit var panelEffects: View
    private lateinit var panelGlobals: View
    private lateinit var panelClock: View
    
    private lateinit var panelProject: View
    private lateinit var panelSettings: View
    
    private var exportPreviewBitmap: Bitmap? = null
    private var pendingImageLayerId: String? = null
    private val REQUEST_IMAGE_LAYER = 4711
    private val REQUEST_EFFECT_MASK = 4715
    private var pendingEffectMaskId: String? = null
    private val PREF_PENDING_EFFECT_MASK = "pending_effect_mask_id"
    private val REQUEST_CLOCK_CRYSTAL_TEXTURE = 4712
    private val REQUEST_WIDGET_ICON_TTF = 4713
    private val REQUEST_WIDGET_ICON_JSON = 4714
    
    private var clockColorHex =
        "#FFFFFF"
    
    private var clockBorderColorHex =
        "#000000"

    private var dateBorderColorHex =
        "#000000"

    private var dateColorHex =
        "#FFFFFF"

    private var minutesColorHex =
        "#FFFFFF"

    private var colonColorHex =
        "#FFFFFF"

    private var secondsColorHex =
        "#FFFFFF"

    private var amPmColorHex =
        "#FFFFFF"
    
    private var dateSpacingValue = 20f
    
    var durationMs: Long = 0L

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        try {
            LocaleHelper.applyStoredLocale(this)
            super.onCreate(savedInstanceState)

            // UI shell lo antes posible (evita ANR con proyectos pesados)
            setContentView(R.layout.activity_main)
            setupPreviewSize()
            editor = MainEditorController(this)

            // Logger a disco en background
            lifecycleScope.launch(Dispatchers.IO) {
                runCatching {
                    FileLogger.startNewSession(this@MainActivity)
                    FileLogger.writeDeviceInfo(this@MainActivity)
                    FileLogger.log(this@MainActivity, "MainActivity.onCreate()")
                }
            }

            // Listeners / controles (ligeros). El proyecto aún puede estar vacío.
            setupTabs()
            setupVideoTab()
            setupOverlayTab()
            setupPlaybackTab()
            setupClockTab()
            setupPicsTab()
            setupWidgetsTab()
            setupAnimationsTab()
            setupEffectsTab()
            setupGlobalsTab()
            setupProjectTab()
            setupSettingsTab()
            setupColorButtons()
            setupMaterialSliders()
            setupMaterialDropdowns()
            setupMaterialTextFields()
            setupFontDropdowns()
            setupChromaKey()

            // Carga pesada diferida: JSON del proyecto + cards + probe EGL
            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    runCatching { editor.load() }
                }
                // Cedemos el hilo principal para que Android dibuje el 1er frame
                yield()
                WeatherProvider.ensureFresh(this@MainActivity)
                reloadProjectUIAsync()
                yield()
                // Info de dispositivo (incluye crear contexto EGL temporal)
                runCatching { loadDeviceInformation() }
            }

        } catch (e: Exception) {

            FileLogger.logException(
                this,
                "MainActivity.onCreate",
                e
            )

            throw e
        }
    }
    
    private fun setupTabs() {

        tabLayout = findViewById(R.id.tabLayout)
    
        panelVideo = findViewById(R.id.panelVideo)
    
        panelOverlay = findViewById(R.id.panelOverlay)
        
        panelPlayback = findViewById(R.id.panelPlayback)
        
        panelClock = findViewById(R.id.panelClock)
        panelPics = findViewById(R.id.panelPics)
        panelWidgets = findViewById(R.id.panelWidgets)
        panelAnimations = findViewById(R.id.panelAnimations)
        panelEffects = findViewById(R.id.panelEffects)
        panelGlobals = findViewById(R.id.panelGlobals)
    
        panelProject = findViewById(R.id.panelProject)
        panelSettings = findViewById(R.id.panelSettings)
    
        tabLayout.removeAllTabs()
    
        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_video_bg))
        )
    
        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_video_ol))
        )
        
        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_playback))
        )
    
        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_clock_ol))
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_pics_ol))
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_widgets_ol))
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_animations))
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_effects))
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_globals))
        )
    
        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_project))
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setText(getString(R.string.tab_settings))
        )
    
        // Una línea + scroll horizontal (no comprimir ni partir texto)
        tabLayout.tabMode = TabLayout.MODE_SCROLLABLE
        tabLayout.tabGravity = TabLayout.GRAVITY_START
        tabLayout.isInlineLabel = true

        panelVideo.visibility = View.VISIBLE
        panelOverlay.visibility = View.GONE
        panelPlayback.visibility = View.GONE
        panelClock.visibility = View.GONE
        panelPics.visibility = View.GONE
        panelWidgets.visibility = View.GONE
        panelAnimations.visibility = View.GONE
        panelEffects.visibility = View.GONE
        panelGlobals.visibility = View.GONE
        panelProject.visibility = View.GONE
        panelSettings.visibility = View.GONE
    
        tabLayout.addOnTabSelectedListener(
    
            object : TabLayout.OnTabSelectedListener {
    
                override fun onTabSelected(
                    tab: TabLayout.Tab
                ) {
    
                    panelVideo.visibility = View.GONE
                    panelOverlay.visibility = View.GONE
                    panelPlayback.visibility = View.GONE
                    panelClock.visibility = View.GONE
                    panelPics.visibility = View.GONE
                    panelWidgets.visibility = View.GONE
                    panelAnimations.visibility = View.GONE
                    panelEffects.visibility = View.GONE
                    panelGlobals.visibility = View.GONE
                    panelProject.visibility = View.GONE
                    panelSettings.visibility = View.GONE
    
                    when (tab.position) {
                        0 -> panelVideo.visibility = View.VISIBLE
                        1 -> panelOverlay.visibility = View.VISIBLE
                        2 -> panelPlayback.visibility = View.VISIBLE
                        3 -> panelClock.visibility = View.VISIBLE
                        4 -> panelPics.visibility = View.VISIBLE
                        5 -> panelWidgets.visibility = View.VISIBLE
                        6 -> panelAnimations.visibility = View.VISIBLE
                        7 -> panelEffects.visibility = View.VISIBLE
                        8 -> panelGlobals.visibility = View.VISIBLE
                        9 -> panelProject.visibility = View.VISIBLE
                        10 -> panelSettings.visibility = View.VISIBLE
                    }
                }
    
                override fun onTabUnselected(
                    tab: TabLayout.Tab
                ) {
                }
    
                override fun onTabReselected(
                    tab: TabLayout.Tab
                ) {
                }
            }
        )
    }
    
    private fun setupVideoTab() {

        findViewById<MaterialButton>(
            R.id.buttonSelectVideo
        ).setOnClickListener {
    
            VideoPicker.open(
                this,
                VideoPicker.REQUEST_WALLPAPER
            )
        }

        findViewById<MaterialButton>(
            R.id.buttonImportGifWallpaper
        ).setOnClickListener {
            VideoPicker.openGif(
                this,
                VideoPicker.REQUEST_WALLPAPER_GIF
            )
        }

        findViewById<MaterialButton>(R.id.buttonBlackScreenWallpaper).setOnClickListener {
            loadBlackScreenVideo(isOverlay = false)
        }
        findViewById<MaterialButton>(R.id.buttonResetWallpaperVideo).setOnClickListener {
            resetVideoSlot(isOverlay = false)
        }
        
        findViewById<MaterialButtonToggleGroup>(
            R.id.toggleVideoMode
        ).addOnButtonCheckedListener { _, checkedId, isChecked ->
        
            FileLogger.log(
                this,
                "Toggle -> id=$checkedId isChecked=$isChecked"
            )
        
            if (!isChecked || loadingUI) return@addOnButtonCheckedListener
        
            updateVideoModeUI()

            FileLogger.log(
                this,
                "ANTES updatePreviewProject()"
            )
            
            updatePreviewProject()
            
            FileLogger.log(
                this,
                "DESPUÉS updatePreviewProject()"
            )
            
        }
        
        findViewById<RadioGroup>(
            R.id.radioAspectRatio
        ).setOnCheckedChangeListener { _, checkedId ->
        
            if (loadingUI) return@setOnCheckedChangeListener
        
            FileLogger.log(
                this,
                "Aspect cambiado -> id=$checkedId"
            )
        
            updatePreviewProject()
        }
        
        setupBgSoundControls()
    }
    
    private fun setupOverlayTab() {

        findViewById<MaterialButton>(
            R.id.buttonLoadOverlay
        ).setOnClickListener {
            
            VideoPicker.open(
                this,
                VideoPicker.REQUEST_OVERLAY
            )
        }

        findViewById<MaterialButton>(
            R.id.buttonImportGifOverlay
        ).setOnClickListener {
            VideoPicker.openGif(
                this,
                VideoPicker.REQUEST_OVERLAY_GIF
            )
        }

        findViewById<MaterialButton>(R.id.buttonBlackScreenOverlay).setOnClickListener {
            loadBlackScreenVideo(isOverlay = true)
        }
        findViewById<MaterialButton>(R.id.buttonResetOverlayVideo).setOnClickListener {
            resetVideoSlot(isOverlay = true)
        }
        
        findViewById<MaterialCheckBox>(
            R.id.checkOverlayChroma
        ).setOnCheckedChangeListener { _, _ ->
    
            if (loadingUI)
                return@setOnCheckedChangeListener
    
            updatePreviewProject()
        }

        findViewById<MaterialCheckBox>(
            R.id.checkOverlayDisableOnLock
        ).setOnCheckedChangeListener { _, _ ->
            if (loadingUI) return@setOnCheckedChangeListener
            updatePreviewProject()
        }

        findViewById<MaterialCheckBox>(
            R.id.checkOverlayDisableOnLauncher
        ).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            findViewById<MaterialCheckBox>(
                R.id.checkOverlayEnableLauncherFadeOut
            ).visibility = if (checked) View.VISIBLE else View.GONE
            updatePreviewProject()
        }

        findViewById<MaterialCheckBox>(
            R.id.checkOverlayEnableLauncherFadeOut
        ).setOnCheckedChangeListener { _, _ ->
            if (loadingUI) return@setOnCheckedChangeListener
            updatePreviewProject()
        }

        findViewById<MaterialCheckBox>(
            R.id.checkVideoBgEnabled
        ).setOnCheckedChangeListener { _, _ ->
            if (loadingUI) return@setOnCheckedChangeListener
            updatePreviewProject()
        }

        findViewById<MaterialCheckBox>(
            R.id.checkVideoOlEnabled
        ).setOnCheckedChangeListener { _, _ ->
            if (loadingUI) return@setOnCheckedChangeListener
            updatePreviewProject()
        }
        
        findViewById<RadioGroup>(
            R.id.radioGroupOverlayAspect
        ).setOnCheckedChangeListener { _, _ ->
        
            if (loadingUI)
                return@setOnCheckedChangeListener
        
            updatePreviewProject()
        }
        
        setupOverlaySoundControls()
        setupUnlockSoundControls()
        
    }
    
    private fun setupChromaKey() {

        val button =
    
            findViewById<View>(
                R.id.buttonChromaColor
            )
    
        val preview =
    
            findViewById<View>(
                R.id.viewChromaColor
            )
    
        val textHex =
    
            findViewById<TextView>(
                R.id.textChromaHex
            )
    
        button.setOnClickListener {
    
            ChromaColorPickerDialog(this)
    
                .show(
    
                    ProjectManager
                        .getProject()
                        .overlay
                        .chromaColor
    
                ) { color ->
    
                    ProjectManager
                        .getProject()
                        .overlay
                        .chromaColor = color
    
                    preview.setBackgroundColor(
                        color
                    )
    
                    textHex.text =
    
                        String.format(
    
                            "#%06X",
    
                            0xFFFFFF and color
    
                        )
    
                    updatePreviewProject()
    
                }
    
        }
    
    }
    
    private fun loadChromaSettings() {

        val overlay =
            ProjectManager
                .getProject()
                .overlay
    
        findViewById<MaterialCheckBox>(
            R.id.checkOverlayChroma
        ).isChecked =
            overlay.chromaEnabled
    
        findViewById<View>(
            R.id.viewChromaColor
        ).setBackgroundColor(
            overlay.chromaColor
        )
    
        findViewById<TextView>(
            R.id.textChromaHex
        ).text =
            String.format(
                "#%06X",
                0xFFFFFF and overlay.chromaColor
            )
    
        findViewById<Slider>(
            R.id.sliderChromaThreshold
        ).value =
            overlay.threshold
        
        findViewById<TextView>(
            R.id.textChromaThresholdValue
        ).text =
            overlay.threshold
                .toInt()
                .toString()
        
        findViewById<Slider>(
            R.id.sliderChromaSoftness
        ).value =
            overlay.softness
        
        findViewById<TextView>(
            R.id.textChromaSoftnessValue
        ).text =
            overlay.softness
                .toInt()
                .toString()
    }
    

    private fun invalidatePingPongIfNeeded(locked: Boolean) {
        val checkId = if (locked) R.id.checkCueLockedPingPong
            else R.id.checkCueUnlockedPingPong
        val box = findViewById<CheckBox>(checkId)
        if (box.isChecked) {
            loadingUI = true
            box.isChecked = false
            loadingUI = false
            clearPingPong(locked)
            Toast.makeText(
                this,
                "Ping-pong desactivado: el cue cambió",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun clearPingPong(locked: Boolean) {
        val project = ProjectManager.getProject()
        ReverseVideoProcessor.deleteIfExists(this, locked)
        if (locked) {
            project.cueLockedReverseFile = null
            project.cueLockedPingPong = false
        } else {
            project.cueUnlockedReverseFile = null
            project.cueUnlockedPingPong = false
        }
        ProjectManager.saveProject(project)
        StorageManager.saveProject(this, project)
    }

    private fun startPingPongProcessing(locked: Boolean) {
        val project = ProjectManager.getProject()
        val overlayName = project.overlayVideo
        if (overlayName.isNullOrBlank()) {
            Toast.makeText(
                this,
                "Primero cargá un video overlay",
                Toast.LENGTH_SHORT
            ).show()
            uncheckPingPongSilently(locked)
            return
        }

        val source = VideoStorage.getVideoFile(this, overlayName)
        if (!source.exists()) {
            Toast.makeText(
                this,
                "No se encontró el video overlay",
                Toast.LENGTH_SHORT
            ).show()
            uncheckPingPongSilently(locked)
            return
        }

        val duration = project.overlayDurationMs.toInt().coerceAtLeast(0)
        val fromMs: Int
        val toMs: Int
        if (locked) {
            fromMs = 0
            toMs = project.cueLockedMs.coerceIn(0, duration)
        } else {
            fromMs = project.cueUnlockedMs.coerceIn(0, duration)
            toMs = duration
        }

        val interval = toMs - fromMs
        if (interval < 200) {
            Toast.makeText(
                this,
                "El intervalo es demasiado corto para ping-pong",
                Toast.LENGTH_SHORT
            ).show()
            uncheckPingPongSilently(locked)
            return
        }

        if (interval > ReverseVideoProcessor.MAX_INTERVAL_MS) {
            Toast.makeText(
                this,
                getString(R.string.pingpong_max_interval, ReverseVideoProcessor.MAX_INTERVAL_MS / 1000),
                Toast.LENGTH_LONG
            ).show()
            uncheckPingPongSilently(locked)
            return
        }

        val progressView = layoutInflater.inflate(
            android.R.layout.simple_list_item_1,
            null
        )
        // Diálogo custom simple
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 32, 48, 16)
        }
        val label = TextView(this).apply {
            text = getString(R.string.pingpong_processing)
            textSize = 16f
        }
        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            isIndeterminate = false
            progress = 0
        }
        val detail = TextView(this).apply {
            text = "0 %"
            textSize = 13f
            setPadding(0, 16, 0, 0)
        }
        container.addView(label)
        container.addView(bar)
        container.addView(detail)

        val dialog = AlertDialog.Builder(this)
            .setView(container)
            .setCancelable(false)
            .create()
        dialog.show()

        // Nombres fijos en videos/ (se sobrescriben si ya existían)
        val outName = VideoStorage.reverseFileName(locked)

        lifecycleScope.launch {
            try {
                val outFile = withContext(Dispatchers.IO) {
                    ReverseVideoProcessor.process(
                        context = this@MainActivity,
                        sourceFile = source,
                        fromMs = fromMs,
                        toMs = toMs,
                        locked = locked
                    ) { p ->
                        runOnUiThread {
                            val pct = (p * 100f).toInt().coerceIn(0, 100)
                            bar.progress = pct
                            detail.text = "$pct %"
                        }
                    }
                }

                val proj = ProjectManager.getProject()
                if (locked) {
                    proj.cueLockedReverseFile = outFile.name // overlay_video_reverse_locked.mp4
                    proj.cueLockedPingPong = true
                } else {
                    proj.cueUnlockedReverseFile = outFile.name // overlay_video_reverse_unlocked.mp4
                    proj.cueUnlockedPingPong = true
                }
                ProjectManager.saveProject(proj)
                StorageManager.saveProject(this@MainActivity, proj)

                dialog.dismiss()
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.pingpong_ready),
                    Toast.LENGTH_SHORT
                ).show()
                updatePreviewProject()
            } catch (e: Exception) {
                dialog.dismiss()
                uncheckPingPongSilently(locked)
                clearPingPong(locked)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.pingpong_error, e.message ?: e.javaClass.simpleName),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun uncheckPingPongSilently(locked: Boolean) {
        val checkId = if (locked) R.id.checkCueLockedPingPong
            else R.id.checkCueUnlockedPingPong
        loadingUI = true
        findViewById<CheckBox>(checkId).isChecked = false
        loadingUI = false
    }


    private fun setupPlaybackTab() {

        // =====================================================
        // HABILITAR OVERLAY LOOP
        // =====================================================
    
        findViewById<CheckBox>(
            R.id.checkEnableOverlayLoop
        ).setOnCheckedChangeListener { _, _ ->
    
            if (loadingUI)
                return@setOnCheckedChangeListener
    
            updatePreviewProject()
    
        }

        findViewById<CheckBox>(
            R.id.checkCueLockedPingPong
        ).setOnCheckedChangeListener { button, isChecked ->

            if (loadingUI)
                return@setOnCheckedChangeListener

            if (isChecked) {
                startPingPongProcessing(locked = true)
            } else {
                clearPingPong(locked = true)
                updatePreviewProject()
            }
        }

        findViewById<CheckBox>(
            R.id.checkCueUnlockedPingPong
        ).setOnCheckedChangeListener { button, isChecked ->

            if (loadingUI)
                return@setOnCheckedChangeListener

            if (isChecked) {
                startPingPongProcessing(locked = false)
            } else {
                clearPingPong(locked = false)
                updatePreviewProject()
            }
        }

        findViewById<CheckBox>(
            R.id.checkCueLockedSmoothTransition
        ).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            findViewById<RadioGroup>(R.id.radioGroupCueLockedSmoothMode).visibility =
                if (checked) android.view.View.VISIBLE else android.view.View.GONE
            updatePreviewProject()
        }

        findViewById<CheckBox>(
            R.id.checkCueUnlockedSmoothTransition
        ).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            findViewById<RadioGroup>(R.id.radioGroupCueUnlockedSmoothMode).visibility =
                if (checked) android.view.View.VISIBLE else android.view.View.GONE
            updatePreviewProject()
        }

        findViewById<RadioGroup>(R.id.radioGroupCueLockedSmoothMode)
            .setOnCheckedChangeListener { _, _ ->
                if (loadingUI) return@setOnCheckedChangeListener
                updatePreviewProject()
            }

        findViewById<RadioGroup>(R.id.radioGroupCueUnlockedSmoothMode)
            .setOnCheckedChangeListener { _, _ ->
                if (loadingUI) return@setOnCheckedChangeListener
                updatePreviewProject()
            }

        findViewById<MaterialButton>(R.id.buttonCueLockedCrossfade).setOnClickListener {
            if (loadingUI) return@setOnClickListener
            showCrossfadeTimeDialog(locked = true)
        }
        findViewById<MaterialButton>(R.id.buttonCueUnlockedCrossfade).setOnClickListener {
            if (loadingUI) return@setOnClickListener
            showCrossfadeTimeDialog(locked = false)
        }
    
    
        // =====================================================
        // SIMULACIÓN DE BLOQUEO
        // =====================================================
    
        findViewById<com.google.android.material.materialswitch.MaterialSwitch>(
            R.id.switchPreviewLocked
        ).setOnCheckedChangeListener { _, _ ->
    
            if (loadingUI)
                return@setOnCheckedChangeListener
    
            updatePreviewProject()
    
        }
    
    
        // =====================================================
        // CUE LOCKED
        // =====================================================
    
        findViewById<Slider>(
            R.id.sliderCueLocked
        ).addOnChangeListener { slider, value, fromUser ->
    
            if (!fromUser)
                return@addOnChangeListener
    
            if (loadingUI)
                return@addOnChangeListener
    
            val duration =
                ProjectManager
                    .getProject()
                    .overlayDurationMs
    
            val cueTime =
                (duration * value)
                    .toInt()
    
            findViewById<TextView>(
                R.id.textCueLocked
            ).text =
                formatCueTime(
                    cueTime
                )

            // Mover el cue invalida el ping-pong locked
            invalidatePingPongIfNeeded(locked = true)
    
            updatePreviewProject()
    
        }
    
    
        // =====================================================
        // CUE UNLOCKED
        // =====================================================
    
        findViewById<Slider>(
            R.id.sliderCueUnlocked
        ).addOnChangeListener { slider, value, fromUser ->
    
            if (!fromUser)
                return@addOnChangeListener
    
            if (loadingUI)
                return@addOnChangeListener
    
            val duration =
                ProjectManager
                    .getProject()
                    .overlayDurationMs
    
            val cueTime =
                (duration * value)
                    .toInt()
    
            findViewById<TextView>(
                R.id.textCueUnlocked
            ).text =
                formatCueTime(
                    cueTime
                )

            invalidatePingPongIfNeeded(locked = false)
    
            updatePreviewProject()
    
        }

        run {
            val sliderL = findViewById<Slider>(R.id.sliderCueLocked)
            val textL = findViewById<TextView>(R.id.textCueLocked)
            attachSliderResetButton(sliderL, textL, 0.01f) { v ->
                val duration = ProjectManager.getProject().overlayDurationMs
                textL.text = formatCueTime((duration * v).toInt())
                invalidatePingPongIfNeeded(locked = true)
                if (!loadingUI) updatePreviewProject()
            }
            val sliderU = findViewById<Slider>(R.id.sliderCueUnlocked)
            val textU = findViewById<TextView>(R.id.textCueUnlocked)
            attachSliderResetButton(sliderU, textU, 0.99f) { v ->
                val duration = ProjectManager.getProject().overlayDurationMs
                textU.text = formatCueTime((duration * v).toInt())
                invalidatePingPongIfNeeded(locked = false)
                if (!loadingUI) updatePreviewProject()
            }
        }
        
        findViewById<MaterialButtonToggleGroup>(
            R.id.toggleCueLockedMode
        ).addOnButtonCheckedListener { _, checkedId, isChecked ->
        
            if (!isChecked) return@addOnButtonCheckedListener
            
            if (loadingUI) return@addOnButtonCheckedListener
            
            val project =
                ProjectManager.getProject()
        
            project.cueLockedMode =
                if (checkedId == R.id.buttonCueLockedLoop)
                    CueMode.LOOP
                else
                    CueMode.PAUSE

            // Pausa incompatible con ping-pong: destildar y borrar clip
            if (project.cueLockedMode == CueMode.PAUSE &&
                project.cueLockedPingPong
            ) {
                clearPingPong(locked = true)
                loadingUI = true
                findViewById<CheckBox>(R.id.checkCueLockedPingPong).isChecked = false
                loadingUI = false
                Toast.makeText(
                    this,
                    getString(R.string.pingpong_disabled_pause),
                    Toast.LENGTH_SHORT
                ).show()
            }
        
            ProjectManager.saveProject(project)
        
            updatePreviewProject()
        }
        
        // =====================================================
        // EDITAR CUE LOCKED
        // =====================================================
    
        findViewById<MaterialButton>(
            R.id.buttonCueLocked
        ).setOnClickListener {
    
            showCueTimeDialog(
                locked = true
            )
    
        }
    
    
        // =====================================================
        // EDITAR CUE UNLOCKED
        // =====================================================
    
        findViewById<MaterialButton>(
            R.id.buttonCueUnlocked
        ).setOnClickListener {
    
            showCueTimeDialog(
                locked = false
            )
    
        }
        
        findViewById<MaterialButtonToggleGroup>(
            R.id.toggleCueUnlockedMode
        ).addOnButtonCheckedListener { _, checkedId, isChecked ->
        
            if (!isChecked) return@addOnButtonCheckedListener
            
            if (loadingUI) return@addOnButtonCheckedListener
        
            val project =
                ProjectManager.getProject()
        
            project.cueUnlockedMode =
                if (checkedId == R.id.buttonCueUnlockedLoop)
                    CueMode.LOOP
                else
                    CueMode.PAUSE

            if (project.cueUnlockedMode == CueMode.PAUSE &&
                project.cueUnlockedPingPong
            ) {
                clearPingPong(locked = false)
                loadingUI = true
                findViewById<CheckBox>(R.id.checkCueUnlockedPingPong).isChecked = false
                loadingUI = false
                Toast.makeText(
                    this,
                    getString(R.string.pingpong_disabled_pause),
                    Toast.LENGTH_SHORT
                ).show()
            }
        
            ProjectManager.saveProject(project)
        
            updatePreviewProject()
        }
        
        // =====================================================
        // CONFIGURACIÓN DE SOFT START
        // =====================================================
        
        findViewById<MaterialButton>(
            R.id.buttonVideoFadeDuration
        ).setOnClickListener {
        
            val project =
                ProjectManager.getProject()
        
            showFadeDurationDialog(
                title = getString(R.string.fade_title_video),
                currentValue =
                    project.videoFadeDurationMs,
                target =
                    FadeTarget.VIDEO
            )
        }
        
        findViewById<MaterialButton>(
            R.id.buttonOverlayFadeDuration
        ).setOnClickListener {
        
            val project =
                ProjectManager.getProject()
        
            showFadeDurationDialog(
                title = getString(R.string.fade_title_overlay),
                currentValue =
                    project.overlayFadeDurationMs,
                target =
                    FadeTarget.OVERLAY
            )
        }
        
        findViewById<MaterialButton>(
            R.id.buttonClockFadeDuration
        ).setOnClickListener {
        
            val project =
                ProjectManager.getProject()
        
            showFadeDurationDialog(
                title = getString(R.string.fade_title_clock),
                currentValue =
                    project.clockFadeDurationMs,
                target =
                    FadeTarget.CLOCK
            )
        }

        // =====================================================
        // CONFIGURACIÓN DE DELAY START
        // =====================================================

        findViewById<MaterialButton>(R.id.buttonVideoDelayStart).setOnClickListener {
            val project = ProjectManager.getProject()
            showDelayStartDialog(getString(R.string.delay_title_video), project.videoDelayStartMs, DelayTarget.VIDEO)
        }
        findViewById<MaterialButton>(R.id.buttonOverlayDelayStart).setOnClickListener {
            val project = ProjectManager.getProject()
            showDelayStartDialog(getString(R.string.delay_title_overlay), project.overlayDelayStartMs, DelayTarget.OVERLAY)
        }
        findViewById<MaterialButton>(R.id.buttonClockDelayStart).setOnClickListener {
            val project = ProjectManager.getProject()
            showDelayStartDialog(getString(R.string.delay_title_clock), project.clockDelayStartMs, DelayTarget.CLOCK)
        }
    
    }
    
    private fun loadPlaybackSettings() {

        val project =
            ProjectManager
                .getProject()
    
    
        // =====================================================
        // HABILITAR OVERLAY LOOP
        // =====================================================
    
        findViewById<CheckBox>(
            R.id.checkEnableOverlayLoop
        ).isChecked =
            project.overlayLoopEnabled

        findViewById<CheckBox>(
            R.id.checkCueLockedPingPong
        ).isChecked =
            project.cueLockedPingPong

        findViewById<CheckBox>(
            R.id.checkCueUnlockedPingPong
        ).isChecked =
            project.cueUnlockedPingPong

        findViewById<CheckBox>(
            R.id.checkCueLockedSmoothTransition
        ).isChecked =
            project.cueLockedSmoothTransition

        findViewById<CheckBox>(
            R.id.checkCueUnlockedSmoothTransition
        ).isChecked =
            project.cueUnlockedSmoothTransition

        // Modos Normal / Altern (visibles solo si transición suave activa)
        findViewById<RadioGroup>(R.id.radioGroupCueLockedSmoothMode).visibility =
            if (project.cueLockedSmoothTransition) android.view.View.VISIBLE
            else android.view.View.GONE
        findViewById<RadioGroup>(R.id.radioGroupCueLockedSmoothMode).check(
            if (project.cueLockedSmoothMode == "altern")
                R.id.radioCueLockedSmoothAltern
            else
                R.id.radioCueLockedSmoothNormal
        )

        findViewById<RadioGroup>(R.id.radioGroupCueUnlockedSmoothMode).visibility =
            if (project.cueUnlockedSmoothTransition) android.view.View.VISIBLE
            else android.view.View.GONE
        findViewById<RadioGroup>(R.id.radioGroupCueUnlockedSmoothMode).check(
            if (project.cueUnlockedSmoothMode == "altern")
                R.id.radioCueUnlockedSmoothAltern
            else
                R.id.radioCueUnlockedSmoothNormal
        )

        findViewById<TextView>(R.id.textCueLockedCrossfade).text =
            "${project.cueLockedCrossfadeMs} ms"
        findViewById<TextView>(R.id.textCueUnlockedCrossfade).text =
            "${project.cueUnlockedCrossfadeMs} ms"
    
    
        // =====================================================
        // SIMULACIÓN DE BLOQUEO
        // =====================================================
    
        findViewById<com.google.android.material.materialswitch.MaterialSwitch>(
            R.id.switchPreviewLocked
        ).isChecked =
            project.previewLocked

        // =====================================================
        // SONIDO AL DESBLOQUEAR
        // =====================================================
        val unlockVol = project.unlockSoundVolume * 100f
        findViewById<Slider>(R.id.sliderUnlockSoundVolume).value =
            unlockVol.coerceIn(0f, 100f)
        findViewById<TextView>(R.id.textUnlockSoundVolumeValue).text =
            unlockVol.toInt().toString()
        findViewById<ImageView>(R.id.imageUnlockSoundIcon).setImageResource(
            if (unlockVol == 0f) R.drawable.baseline_volume_off_24
            else R.drawable.baseline_volume_up_24
        )
        findViewById<TextView>(R.id.textUnlockSoundFile).text =
            project.unlockSoundDisplayName ?: getString(R.string.no_sound_selected)
        findViewById<TextView>(R.id.textUnlockSoundDuration).text =
            if (project.unlockSoundDuration > 0L)
                getString(R.string.duration_label, AudioStorage.formatDuration(project.unlockSoundDuration))
            else
                getString(R.string.duration_placeholder)
    
    
        // =====================================================
        // DURACIÓN DEL OVERLAY
        // =====================================================
    
        val duration =
            project.overlayDurationMs
    
    
        if (
            duration <= 0L
        ) {
    
            findViewById<Slider>(
                R.id.sliderCueLocked
            ).value =
                0f
    
            findViewById<TextView>(
                R.id.textCueLocked
            ).text =
                "00:00.000"
    
    
            findViewById<Slider>(
                R.id.sliderCueUnlocked
            ).value =
                0f
    
            findViewById<TextView>(
                R.id.textCueUnlocked
            ).text =
                "00:00.000"
    
    
            return
        }
    
    
        // =====================================================
        // CUE LOCKED
        // =====================================================
    
        val lockedProgress =
            project.cueLockedMs
                .toFloat() /
                duration.toFloat()
    
    
        findViewById<Slider>(
            R.id.sliderCueLocked
        ).value =
            lockedProgress
                .coerceIn(
                    0f,
                    1f
                )
    
    
        findViewById<TextView>(
            R.id.textCueLocked
        ).text =
            formatCueTime(
                project.cueLockedMs
            )
        
        val toggleLocked =
            findViewById<MaterialButtonToggleGroup>(
                R.id.toggleCueLockedMode
            )
        
        toggleLocked.check(
            if (project.cueLockedMode == CueMode.LOOP)
                R.id.buttonCueLockedLoop
            else
                R.id.buttonCueLockedPause
        )
        
        // =====================================================
        // CUE UNLOCKED
        // =====================================================
    
        val unlockedProgress =
            project.cueUnlockedMs
                .toFloat() /
                duration.toFloat()
    
    
        findViewById<Slider>(
            R.id.sliderCueUnlocked
        ).value =
            unlockedProgress
                .coerceIn(
                    0f,
                    1f
                )
    
    
        findViewById<TextView>(
            R.id.textCueUnlocked
        ).text =
            formatCueTime(
                project.cueUnlockedMs
            )
        
        val toggleUnlocked =
            findViewById<MaterialButtonToggleGroup>(
                R.id.toggleCueUnlockedMode
            )
        
        toggleUnlocked.check(
            if (project.cueUnlockedMode == CueMode.LOOP)
                R.id.buttonCueUnlockedLoop
            else
                R.id.buttonCueUnlockedPause
        )
        
        updateSoftStartUI()
    
    }
    
    private fun formatCueTime(
        milliseconds: Int
    ): String {
    
        val minutes =
            milliseconds / 60000
    
        val seconds =
            (milliseconds % 60000) / 1000
    
        val millis =
            milliseconds % 1000
    
        return String.format(
            "%02d:%02d.%03d",
            minutes,
            seconds,
            millis
        )
    }
    
    private fun showCueTimeDialog(
        locked: Boolean
    ) {
    
        val dialogView =
            layoutInflater.inflate(
                R.layout.dialog_cue_time,
                null
            )
    
        val editCueTime =
            dialogView.findViewById<TextInputEditText>(
                R.id.editCueTime
            )
    
        val project =
            ProjectManager
                .getProject()
    
        val currentValue =
            if (locked)
                project.cueLockedMs
            else
                project.cueUnlockedMs
    
        editCueTime.setText(
            formatCueTime(
                currentValue
            )
        )
    
        AlertDialog.Builder(this)
    
            .setTitle(
                if (locked)
                    getString(R.string.edit_cue_locked)
                else
                    getString(R.string.edit_cue_unlocked)
            )
    
            .setView(
                dialogView
            )
    
            .setNegativeButton(
                getString(R.string.cancel),
                null
            )
    
            .setPositiveButton(
                getString(R.string.ok)
            ) { _, _ ->
    
                val milliseconds =
                    parseCueTime(
                        editCueTime
                            .text
                            ?.toString()
                            ?: ""
                    )
    
                if (
                    milliseconds == null
                ) {
    
                    return@setPositiveButton
    
                }
    
                val duration =
                    ProjectManager
                        .getProject()
                        .overlayDurationMs
    
                if (
                    duration <= 0
                ) {
    
                    return@setPositiveButton
    
                }
    
                val sliderValue =
                    milliseconds.toFloat() /
                            duration.toFloat()
    
                if (locked) {

                    findViewById<Slider>(
                        R.id.sliderCueLocked
                    ).value =
                        sliderValue
                
                    findViewById<TextView>(
                        R.id.textCueLocked
                    ).text =
                        formatCueTime(milliseconds)
                
                } else {
                
                    findViewById<Slider>(
                        R.id.sliderCueUnlocked
                    ).value =
                        sliderValue
                
                    findViewById<TextView>(
                        R.id.textCueUnlocked
                    ).text =
                        formatCueTime(milliseconds)
                
                }

                invalidatePingPongIfNeeded(locked)
    
                updatePreviewProject()
    
            }
    
            .show()
    
    }
    
    private fun updateSoftStartUI() {

        val project =
            ProjectManager.getProject()
    
        findViewById<TextView>(
            R.id.textVideoFadeDuration
        ).text =
            "${project.videoFadeDurationMs} ms"
    
        findViewById<TextView>(
            R.id.textOverlayFadeDuration
        ).text =
            "${project.overlayFadeDurationMs} ms"
    
        findViewById<TextView>(
            R.id.textClockFadeDuration
        ).text =
            "${project.clockFadeDurationMs} ms"

        findViewById<TextView>(R.id.textVideoDelayStart)?.text =
            "${project.videoDelayStartMs} ms"
        findViewById<TextView>(R.id.textOverlayDelayStart)?.text =
            "${project.overlayDelayStartMs} ms"
        findViewById<TextView>(R.id.textClockDelayStart)?.text =
            "${project.clockDelayStartMs} ms"
    }
    
    private enum class FadeTarget {
        VIDEO,
        OVERLAY,
        CLOCK
    }

    private enum class DelayTarget {
        VIDEO,
        OVERLAY,
        CLOCK
    }

    private fun showDelayStartDialog(title: String, currentValue: Long, target: DelayTarget) {
        val input = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(currentValue.toString())
            selectAll()
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 0, 48, 0)
            addView(input)
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(getString(R.string.delay_dialog_message))
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                val value = input.text.toString().toLongOrNull()
                if (value == null || value < 0L) {
                    Toast.makeText(this, getString(R.string.invalid_value_toast), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val project = ProjectManager.getProject()
                when (target) {
                    DelayTarget.VIDEO -> project.videoDelayStartMs = value
                    DelayTarget.OVERLAY -> project.overlayDelayStartMs = value
                    DelayTarget.CLOCK -> project.clockDelayStartMs = value
                }
                ProjectManager.saveProject(project)
                updateSoftStartUI()
            }
            .show()
    }
    
    
    /**
     * Edita la duración del crossfade de un cue.
     * Se acota al largo del tramo del loop correspondiente.
     */
    private fun showCrossfadeTimeDialog(locked: Boolean) {
        val project = ProjectManager.getProject()
        val duration = project.overlayDurationMs.coerceAtLeast(0L)
        val maxMs = if (locked) {
            project.cueLockedMs.toLong().coerceAtLeast(50L)
        } else {
            // tramo unlocked: desde cueUnlocked hasta el final
            (duration - project.cueUnlockedMs.toLong()).coerceAtLeast(50L)
        }
        val current = if (locked) project.cueLockedCrossfadeMs
        else project.cueUnlockedCrossfadeMs

        val input = android.widget.EditText(this).apply {
            setText(current.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setSelection(text.length)
        }

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(if (locked) getString(R.string.crossfade_title_locked) else getString(R.string.crossfade_title_unlocked))
            .setMessage(getString(R.string.crossfade_message, maxMs))
            .setView(input)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                val value = input.text.toString().toLongOrNull()
                if (value == null || value < 50L) {
                    Toast.makeText(
                        this,
                        getString(R.string.crossfade_min_toast),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }
                val clamped = value.coerceAtMost(maxMs)
                if (locked) {
                    project.cueLockedCrossfadeMs = clamped
                    findViewById<TextView>(R.id.textCueLockedCrossfade).text =
                        "$clamped ms"
                } else {
                    project.cueUnlockedCrossfadeMs = clamped
                    findViewById<TextView>(R.id.textCueUnlockedCrossfade).text =
                        "$clamped ms"
                }
                if (clamped != value) {
                    Toast.makeText(
                        this,
                        getString(R.string.crossfade_clamped_toast, clamped),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                updatePreviewProject()
            }
            .show()
    }

private fun showFadeDurationDialog(
        title: String,
        currentValue: Long,
        target: FadeTarget
    ) {
    
        val input =
            EditText(this).apply {
    
                inputType =
                    android.text.InputType.TYPE_CLASS_NUMBER
    
                setText(
                    currentValue.toString()
                )
    
                selectAll()
            }
    
        val container =
            LinearLayout(this).apply {
    
                orientation =
                    LinearLayout.VERTICAL
    
                setPadding(
                    48,
                    0,
                    48,
                    0
                )
    
                addView(input)
            }
    
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(
                getString(R.string.fade_dialog_message)
            )
            .setView(container)
            .setNegativeButton(
                getString(R.string.cancel),
                null
            )
            .setPositiveButton(
                getString(R.string.ok)
            ) { _, _ ->
    
                val value =
                    input.text
                        .toString()
                        .toLongOrNull()
    
                if (
                    value == null ||
                    value < 0L
                ) {
    
                    Toast.makeText(
                        this,
                        getString(R.string.invalid_value_toast),
                        Toast.LENGTH_SHORT
                    ).show()
    
                    return@setPositiveButton
                }
    
                val project =
                    ProjectManager.getProject()
    
                when (target) {
    
                    FadeTarget.VIDEO ->
                        project.videoFadeDurationMs =
                            value
    
                    FadeTarget.OVERLAY ->
                        project.overlayFadeDurationMs =
                            value
    
                    FadeTarget.CLOCK ->
                        project.clockFadeDurationMs =
                            value
                }
    
                ProjectManager.saveProject(
                    project
                )
    
                updateSoftStartUI()
            }
            .show()
    }
    
    private fun showDateSpacingDialog() {

        val dialogView =
            layoutInflater.inflate(
                R.layout.dialog_date_spacing,
                null
            )
    
        val editDateSpacing =
            dialogView.findViewById<TextInputEditText>(
                R.id.editDateSpacing
            )
    
        val currentSpacing =
            if (dateSpacingValue % 1f == 0f) {
                dateSpacingValue
                    .toInt()
                    .toString()
            } else {
                dateSpacingValue
                    .toString()
            }
    
        editDateSpacing.setText(
            currentSpacing
        )
    
        AlertDialog.Builder(this)
    
            .setTitle(
                getString(R.string.spacing_dialog_title)
            )
    
            .setView(
                dialogView
            )
    
            .setNegativeButton(
                getString(R.string.cancel),
                null
            )
    
            .setPositiveButton(
                getString(R.string.ok)
            ) { _, _ ->
    
                val value =
                    editDateSpacing
                        .text
                        ?.toString()
                        ?.trim()
                        ?.replace(",", ".")
                        ?.toFloatOrNull()
    
                if (value == null) {
                    return@setPositiveButton
                }
    
                dateSpacingValue =
                    value.coerceAtLeast(0f)
                
                findViewById<TextView>(
                    R.id.textDateSpacingValue
                ).text =
                    formatDateSpacing(
                        dateSpacingValue
                    )
    
                updatePreviewProject()
            }
    
            .show()
    }
    
    private fun formatDateSpacing(
        value: Float
    ): String {
    
        return if (value % 1f == 0f) {
    
            "${value.toInt()} px"
    
        } else {
    
            "$value px"
        }
    }
    
    private fun parseCueTime(
        value: String
    ): Int? {
    
        return try {
    
            val parts =
                value
                    .trim()
                    .split(":")
    
            if (
                parts.size != 2
            ) {
    
                return null
    
            }
    
            val minutes =
                parts[0]
                    .toInt()
    
            val secondParts =
                parts[1]
                    .split(".")
    
            val seconds =
                secondParts[0]
                    .toInt()
    
            val milliseconds =
                if (
                    secondParts.size > 1
                ) {
    
                    secondParts[1]
                        .padEnd(
                            3,
                            '0'
                        )
                        .take(3)
                        .toInt()
    
                } else {
    
                    0
    
                }
    
            (
                minutes * 60000
            ) +
            (
                seconds * 1000
            ) +
            milliseconds
    
        } catch (
            e: Exception
        ) {
    
            null
    
        }
    
    }
    
    private fun readPlaybackSettingsFromUI() {

        val project =
            ProjectManager
                .getProject()
    
        val duration =
            project.overlayDurationMs
    
    
        // =====================================================
        // OVERLAY LOOP
        // =====================================================
    
        project.overlayLoopEnabled =
            findViewById<CheckBox>(
                R.id.checkEnableOverlayLoop
            ).isChecked

        project.cueLockedPingPong =
            findViewById<CheckBox>(
                R.id.checkCueLockedPingPong
            ).isChecked

        project.cueUnlockedPingPong =
            findViewById<CheckBox>(
                R.id.checkCueUnlockedPingPong
            ).isChecked

        project.cueLockedSmoothTransition =
            findViewById<CheckBox>(
                R.id.checkCueLockedSmoothTransition
            ).isChecked

        project.cueUnlockedSmoothTransition =
            findViewById<CheckBox>(
                R.id.checkCueUnlockedSmoothTransition
            ).isChecked

        project.cueLockedSmoothMode =
            if (findViewById<RadioGroup>(R.id.radioGroupCueLockedSmoothMode)
                    .checkedRadioButtonId == R.id.radioCueLockedSmoothAltern)
                "altern" else "normal"

        project.cueUnlockedSmoothMode =
            if (findViewById<RadioGroup>(R.id.radioGroupCueUnlockedSmoothMode)
                    .checkedRadioButtonId == R.id.radioCueUnlockedSmoothAltern)
                "altern" else "normal"
    
    
        // =====================================================
        // SIMULACIÓN DE BLOQUEO
        // =====================================================
    
        project.previewLocked =
            findViewById<com.google.android.material.materialswitch.MaterialSwitch>(
                R.id.switchPreviewLocked
            ).isChecked
    
    
        // =====================================================
        // CUE LOCKED
        // =====================================================
    
        project.cueLockedMs =
            (
                duration *
                findViewById<Slider>(
                    R.id.sliderCueLocked
                ).value
            ).toInt()
    
    
        // =====================================================
        // CUE UNLOCKED
        // =====================================================
    
        project.cueUnlockedMs =
            (
                duration *
                findViewById<Slider>(
                    R.id.sliderCueUnlocked
                ).value
            ).toInt()
    
    }
    
    private fun setupClockTab() {

        findViewById<MaterialButton>(
            R.id.buttonFontGallery
        ).setOnClickListener {
            startActivityForResult(
                Intent(
                    this,
                    com.romaster.livewallengine.gallery.FontGalleryActivity::class.java
                ),
                FilePicker.REQUEST_GALLERY_FONT
            )
        }

        findViewById<MaterialButton>(
            R.id.buttonImportFont
        ).setOnClickListener {
    
            FontPicker.open(this)
        }

        // ---------------------------------
        // ESPACIO ENTRE RELOJ Y FECHA
        // ---------------------------------
    
        findViewById<MaterialButton>(
            R.id.buttonDateSpacing
        ).setOnClickListener {
    
            showDateSpacingDialog()
        }
    }
    


    // =====================================================
    // WIDGETS-OL
    // =====================================================

    private fun setupWidgetsTab() {
        val addBtn = findViewById<View>(R.id.buttonAddWidgetLayer)
        addBtn.isClickable = true
        addBtn.isFocusable = true
        addBtn.setOnClickListener { addWidgetLayer() }
        rebuildWidgetLayerCards()
    }

    private fun addWidgetLayer() {
        val project = ProjectManager.getProject()
        LayerStack.ensure(project)
        val layer = WidgetLayer().apply {
            // Sistema nuevo: centro = 0 (el default del modelo es 0.5 por compat JSON legacy)
            x = 0f
            y = 0f
        }
        project.widgetLayers.add(layer)
        project.layerStack.add(layer.id)
        editor.save()
        rebuildWidgetLayerCards()
        notifyWidgetLayersChanged()
    }

    private fun removeWidgetLayer(layerId: String) {
        val project = ProjectManager.getProject()
        project.widgetLayers.removeAll { it.id == layerId }
        project.layerStack.removeAll { it == layerId }
        LayerStack.ensure(project)
        editor.save()
        rebuildWidgetLayerCards()
        notifyWidgetLayersChanged()
    }

    private fun rebuildWidgetLayerCards() {
        val container = findViewById<LinearLayout>(R.id.containerWidgetLayers)
        container.removeAllViews()
        val project = ProjectManager.getProject()
        LayerStack.ensure(project)
        project.widgetLayers.forEachIndexed { index, layer ->
            container.addView(buildWidgetLayerCard(layer, index + 1))
        }
        rebuildWidgetSoftStartRows()
        rebuildWidgetDelayStartRows()
    }

    private fun notifyWidgetLayersChanged() {
        try {
            findViewById<WallpaperPreviewView>(R.id.previewView).post {
                findViewById<WallpaperPreviewView>(R.id.previewView).reloadWidgetLayers()
            }
        } catch (_: Exception) {
        }
        editor.save()
    }


    private fun buildWidgetLayerCard(layer: WidgetLayer, displayIndex: Int): View {
        val density = resources.displayMetrics.density
        val pad = (12 * density).toInt()
        val layerId = layer.id
        fun live(): WidgetLayer? =
            ProjectManager.getProject().widgetLayers.find { it.id == layerId }

        fun colorToHex(color: Int): String =
            String.format("#%08X", color)

        val card = com.google.android.material.card.MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (8 * density).toInt() }
            radius = 16 * density
            cardElevation = 4 * density
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        val titleTv = TextView(this).apply {
            text = widgetDisplayName(layer, displayIndex)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0x18FFFFFF)
                cornerRadius = 8 * density
                setStroke((1 * density).toInt().coerceAtLeast(1), 0x55FFFFFF)
            }
            setPadding((10 * density).toInt(), (8 * density).toInt(), (10 * density).toInt(), (8 * density).toInt())
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val liveLayer = ProjectManager.getProject().widgetLayers.find { it.id == layerId } ?: return@setOnClickListener
                showRenameLayerDialog(
                    liveLayer.customName,
                    getString(R.string.widget_title, displayIndex)
                ) { name ->
                    liveLayer.customName = name
                    text = widgetDisplayName(liveLayer, displayIndex)
                    editor.save()
                    rebuildAnimationLayerCards()
                    rebuildEffectLayerCards()
                    rebuildWidgetSoftStartRows()
                    rebuildWidgetDelayStartRows()
                }
            }
        }
        root.addView(titleTv)

        // --- Tipo de Widget ---
        val typeLabels = listOf(
            getString(R.string.widget_type_text_icon),
            getString(R.string.widget_type_progress)
        )
        val typeSelected = when (layer.widgetType) {
            WidgetType.PROGRESS -> typeLabels[1]
            else -> typeLabels[0]
        }
        root.addView(
            buildWidgetFontDropdown(
                hint = getString(R.string.widget_type_title),
                items = typeLabels,
                selected = typeSelected
            ) { chosen ->
                val w = live() ?: return@buildWidgetFontDropdown
                w.widgetType = if (chosen == typeLabels[1]) WidgetType.PROGRESS
                else WidgetType.TEXT_ICON
                editor.save()
                rebuildWidgetLayerCards()
                notifyWidgetLayersChanged()
            }
        )

        val isProgress = layer.widgetType == WidgetType.PROGRESS

        fun addSliderRow(
            title: String,
            valueFrom: Float,
            valueTo: Float,
            value: Float,
            defaultValue: Float,
            format: (Float) -> String,
            onChange: (Float) -> Unit
        ) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (10 * density).toInt(), 0, 0)
            }
            row.addView(TextView(this).apply {
                text = title
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            val valueTv = TextView(this).apply { text = format(value) }
            row.addView(valueTv)
            root.addView(row)
            val slider = com.google.android.material.slider.Slider(this).apply {
                this.valueFrom = valueFrom
                this.valueTo = valueTo
                stepSize = 1f
                this.value = value.coerceIn(valueFrom, valueTo)
                addOnChangeListener { _, v, fromUser ->
                    valueTv.text = format(v)
                    if (fromUser && !loadingUI) {
                        onChange(v)
                        notifyWidgetLayersChanged()
                    }
                }
            }
            root.addView(slider)
            attachSliderResetButton(slider, valueTv, defaultValue) { v ->
                valueTv.text = format(v)
                onChange(v)
                notifyWidgetLayersChanged()
            }
        }


        if (isProgress) {
            // ---- UI Progreso ----
            fun evalPreview(formula: String): String = try {
                FormulaEngine.evaluate(formula, this@MainActivity)
            } catch (_: Exception) {
                formula
            }

            /** Divisor sutil, más corto que el ancho de la card. */
            fun addSectionDivider() {
                val div = android.view.View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (1 * density).toInt().coerceAtLeast(1)
                    ).apply {
                        topMargin = (12 * density).toInt()
                        bottomMargin = (12 * density).toInt()
                        marginStart = (20 * density).toInt()
                        marginEnd = (20 * density).toInt()
                    }
                    setBackgroundColor(0x44FFFFFF)
                }
                root.addView(div)
            }

            fun addFormulaLimitRow(
                label: String,
                getFormula: (WidgetLayer) -> String,
                setFormula: (WidgetLayer, String) -> Unit
            ) {
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(0, (6 * density).toInt(), 0, 0)
                }
                row.addView(TextView(this).apply {
                    text = label
                    layoutParams = LinearLayout.LayoutParams(
                        (72 * density).toInt(),
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                })
                val resultTv = TextView(this).apply {
                    text = evalPreview(getFormula(layer))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    setPadding((6 * density).toInt(), 0, (6 * density).toInt(), 0)
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
                row.addView(resultTv)
                row.addView(
                    MaterialButton(
                        this, null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle
                    ).apply {
                        text = "f(x)"
                        isAllCaps = false
                        minimumWidth = 0
                        minWidth = 0
                        setPadding((12 * density).toInt(), 0, (12 * density).toInt(), 0)
                        setOnClickListener {
                            val cur = live() ?: return@setOnClickListener
                            showProgressFormulaDialog(getFormula(cur)) { newFx ->
                                live()?.let { setFormula(it, newFx) }
                                resultTv.text = evalPreview(newFx)
                                editor.save()
                                notifyWidgetLayersChanged()
                            }
                        }
                    }
                )
                root.addView(row)
            }

            root.addView(TextView(this).apply {
                text = getString(R.string.widget_progress_limits)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, (10 * density).toInt(), 0, (4 * density).toInt())
            })
            addFormulaLimitRow(
                getString(R.string.widget_progress_min),
                { it.progressMinFormula },
                { w, v -> w.progressMinFormula = v }
            )
            addFormulaLimitRow(
                getString(R.string.widget_progress_max),
                { it.progressMaxFormula },
                { w, v -> w.progressMaxFormula = v }
            )
            addFormulaLimitRow(
                getString(R.string.widget_progress_level),
                { it.progressLevelFormula },
                { w, v -> w.progressLevelFormula = v }
            )

            addSectionDivider()

            // Modo Plano / Dividido
            val fillLabels = listOf(
                getString(R.string.widget_progress_fill_flat),
                getString(R.string.widget_progress_fill_divided)
            )
            root.addView(
                buildWidgetFontDropdown(
                    hint = getString(R.string.widget_progress_fill_mode),
                    items = fillLabels,
                    selected = if (layer.progressFillMode == ProgressFillMode.DIVIDED)
                        fillLabels[1] else fillLabels[0]
                ) { chosen ->
                    live()?.progressFillMode =
                        if (chosen == fillLabels[1]) ProgressFillMode.DIVIDED
                        else ProgressFillMode.FLAT
                    editor.save()
                    rebuildWidgetLayerCards()
                    notifyWidgetLayersChanged()
                }
            )

            // Secciones (solo dividido, siempre visible pero útil en dividido)
            val secRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (8 * density).toInt(), 0, 0)
            }
            secRow.addView(TextView(this).apply {
                text = getString(R.string.widget_progress_sections)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            val secTv = TextView(this).apply {
                text = layer.progressSections.toString()
                setPadding((8 * density).toInt(), 0, (8 * density).toInt(), 0)
            }
            fun bumpSections(delta: Int) {
                val w = live() ?: return
                w.progressSections = (w.progressSections + delta).coerceIn(2, 100)
                secTv.text = w.progressSections.toString()
                editor.save()
                notifyWidgetLayersChanged()
            }
            secRow.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = "−"
                minimumWidth = 0; minWidth = 0
                setOnClickListener { bumpSections(-1) }
            })
            secRow.addView(secTv)
            secRow.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = "+"
                minimumWidth = 0; minWidth = 0
                setOnClickListener { bumpSections(1) }
            })
            root.addView(secRow)

            // Forma Lineal / Circular
            addSectionDivider()

            val shapeLabels = listOf(
                getString(R.string.widget_progress_shape_linear),
                getString(R.string.widget_progress_shape_circular)
            )
            root.addView(
                buildWidgetFontDropdown(
                    hint = getString(R.string.widget_progress_shape),
                    items = shapeLabels,
                    selected = if (layer.progressShape == ProgressShape.CIRCULAR)
                        shapeLabels[1] else shapeLabels[0]
                ) { chosen ->
                    live()?.progressShape =
                        if (chosen == shapeLabels[1]) ProgressShape.CIRCULAR
                        else ProgressShape.LINEAR
                    editor.save()
                    rebuildWidgetLayerCards()
                    notifyWidgetLayersChanged()
                }
            )

            fun addIntStepper(
                label: String,
                value: Float,
                minV: Float,
                maxV: Float,
                step: Float,
                onChange: (Float) -> Unit
            ) {
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(0, (6 * density).toInt(), 0, 0)
                }
                row.addView(TextView(this).apply {
                    text = label
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
                val valTv = TextView(this).apply {
                    text = value.toInt().toString()
                    setPadding((8 * density).toInt(), 0, (8 * density).toInt(), 0)
                }
                fun bump(d: Float) {
                    val nv = (value + d).coerceIn(minV, maxV) // wrong - need live value
                }
                // use mutable holder
                var curVal = value
                fun applyBump(d: Float) {
                    curVal = (curVal + d).coerceIn(minV, maxV)
                    valTv.text = curVal.toInt().toString()
                    onChange(curVal)
                }
                row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                    text = "−"; minimumWidth = 0; minWidth = 0
                    setOnClickListener { applyBump(-step) }
                })
                row.addView(valTv)
                row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                    text = "+"; minimumWidth = 0; minWidth = 0
                    setOnClickListener { applyBump(step) }
                })
                root.addView(row)
            }
            addIntStepper(
                getString(R.string.widget_progress_size),
                layer.progressSize, 20f, 2000f, 10f
            ) { v -> live()?.progressSize = v; editor.save(); notifyWidgetLayersChanged() }
            addIntStepper(
                getString(R.string.widget_progress_thickness),
                layer.progressThickness, 2f, 500f, 2f
            ) { v -> live()?.progressThickness = v; editor.save(); notifyWidgetLayersChanged() }

            addSectionDivider()

            // Color mode
            val colorModeLabels = listOf(
                getString(R.string.widget_progress_color_flat),
                getString(R.string.widget_progress_color_gradient)
            )
            root.addView(
                buildWidgetFontDropdown(
                    hint = getString(R.string.widget_progress_color_mode),
                    items = colorModeLabels,
                    selected = if (layer.progressColorMode == ProgressColorMode.GRADIENT)
                        colorModeLabels[1] else colorModeLabels[0]
                ) { chosen ->
                    live()?.progressColorMode =
                        if (chosen == colorModeLabels[1]) ProgressColorMode.GRADIENT
                        else ProgressColorMode.FLAT
                    editor.save()
                    rebuildWidgetLayerCards()
                    notifyWidgetLayersChanged()
                }
            )

            fun addColorBtn(label: String, color: Int, setter: (WidgetLayer, Int) -> Unit) {
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(0, (6 * density).toInt(), 0, 0)
                }
                row.addView(TextView(this).apply {
                    text = label
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
                val hexTv = TextView(this).apply {
                    text = colorToHex(color)
                    setPadding(0, 0, (8 * density).toInt(), 0)
                }
                row.addView(hexTv)
                val swatch = android.view.View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        (36 * density).toInt(), (28 * density).toInt()
                    )
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(color)
                        cornerRadius = 6 * density
                        setStroke((1 * density).toInt(), 0x88FFFFFF.toInt())
                    }
                    setOnClickListener {
                        val cur = live() ?: return@setOnClickListener
                        ColorPickerDialog.show(
                            this@MainActivity,
                            colorToHex(color)
                        ) { hex ->
                            val parsed = try {
                                android.graphics.Color.parseColor(hex)
                            } catch (_: Exception) {
                                return@show
                            }
                            setter(cur, parsed)
                            hexTv.text = colorToHex(parsed)
                            (background as? android.graphics.drawable.GradientDrawable)
                                ?.setColor(parsed)
                            // refresh swatch
                            background = android.graphics.drawable.GradientDrawable().apply {
                                setColor(parsed)
                                cornerRadius = 6 * density
                                setStroke((1 * density).toInt(), 0x88FFFFFF.toInt())
                            }
                            editor.save()
                            notifyWidgetLayersChanged()
                        }
                    }
                }
                row.addView(swatch)
                root.addView(row)
            }
            addColorBtn(getString(R.string.widget_progress_fg), layer.progressFgColor) { w, c ->
                w.progressFgColor = c
            }
            if (layer.progressColorMode == ProgressColorMode.GRADIENT) {
                addColorBtn(getString(R.string.widget_progress_gr), layer.progressGrColor) { w, c ->
                    w.progressGrColor = c
                }
            }
            addColorBtn(getString(R.string.widget_progress_bg), layer.progressBgColor) { w, c ->
                w.progressBgColor = c
            }
            addColorBtn(getString(R.string.widget_progress_bd), layer.progressBorderColor) { w, c ->
                w.progressBorderColor = c
            }
            // Grosor del contorno exterior (crece hacia afuera)
            addSliderRow(
                getString(R.string.widget_progress_border_width),
                0f, 50f,
                layer.progressBorderWidth.coerceIn(0f, 50f),
                0f,
                { "${it.toInt()} px" }
            ) { v ->
                live()?.progressBorderWidth = v
                editor.save()
                notifyWidgetLayersChanged()
            }

        } else {
        // ---- UI Texto / Ícono (existente) ----
        val previewTv = TextView(this).apply {
            text = try {
                FormulaEngine.evaluate(layer.formula, this@MainActivity)
            } catch (_: Exception) {
                layer.formula
            }
            textSize = 14f
            setPadding(0, (6 * density).toInt(), 0, (6 * density).toInt())
            setSingleLine(false)
        }
        root.addView(previewTv)

        root.addView(
            MaterialButton(
                this,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = getString(R.string.widget_formula_btn)
                isAllCaps = false
                setOnClickListener {
                    val cur = live() ?: return@setOnClickListener
                    showWidgetFormulaDialog(cur, previewTv)
                }
            }
        )

        root.addView(
            MaterialButton(
                this,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = getString(R.string.widget_import_fonts)
                isAllCaps = false
                setOnClickListener {
                    showImportFontsDialog(layerId)
                }
            }
        )

        // Desplegables estilo Clock-OL
        // Fuente de Íconos != "Ninguna" ⇒ modo íconos; "Ninguna" ⇒ fuente de texto
        root.addView(
            buildWidgetFontDropdown(
                hint = getString(R.string.widget_font_text_hint),
                items = listOf(getString(R.string.widget_font_default)) +
                    FontStorage.getInstalledFonts(this),
                selected = layer.fontName?.takeIf { it.isNotBlank() } ?: getString(R.string.widget_font_default)
            ) { chosen ->
                live()?.fontName =
                    if (chosen == getString(R.string.widget_font_default)) null else chosen
                notifyWidgetLayersChanged()
            }
        )

        val noneLabel = getString(R.string.widget_font_none)
        val iconItems = mutableListOf(noneLabel)
        try {
            iconItems.addAll(
                com.romaster.livewallengine.font.IconFontStorage.listInstalled(this)
            )
        } catch (_: Exception) {
        }
        root.addView(
            buildWidgetFontDropdown(
                hint = getString(R.string.widget_font_icon_hint),
                items = iconItems,
                selected = layer.iconFontName?.takeIf { it.isNotBlank() } ?: noneLabel
            ) { chosen ->
                val w = live()
                if (chosen == noneLabel) {
                    w?.iconFontName = null
                    w?.useIconFont = false
                } else {
                    w?.iconFontName = chosen
                    w?.useIconFont = true
                }
                notifyWidgetLayersChanged()
            }
        )

        // Variaciones de fuente variable (mismo set que Clock-OL)
        val variationContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (layer.enableFontVariations) android.view.View.VISIBLE
            else android.view.View.GONE
        }
        root.addView(com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            text = getString(R.string.widget_enable_variations)
            isChecked = layer.enableFontVariations
            setOnCheckedChangeListener { _, checked ->
                live()?.enableFontVariations = checked
                variationContainer.visibility =
                    if (checked) android.view.View.VISIBLE else android.view.View.GONE
                notifyWidgetLayersChanged()
            }
        })
        fun addVarSlider(
            title: String,
            from: Float,
            to: Float,
            value: Float,
            default: Float,
            setter: (WidgetLayer, Float) -> Unit
        ) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (8 * density).toInt(), 0, 0)
            }
            row.addView(TextView(this).apply {
                text = title
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            val valueTv = TextView(this).apply { text = value.toInt().toString() }
            row.addView(valueTv)
            variationContainer.addView(row)
            val slider = com.google.android.material.slider.Slider(this).apply {
                valueFrom = from
                valueTo = to
                stepSize = 1f
                this.value = value.coerceIn(from, to)
                addOnChangeListener { _, v, fromUser ->
                    valueTv.text = v.toInt().toString()
                    if (fromUser && !loadingUI) {
                        live()?.let { setter(it, v) }
                        notifyWidgetLayersChanged()
                    }
                }
            }
            variationContainer.addView(slider)
            attachSliderResetButton(slider, valueTv, default) { v ->
                valueTv.text = v.toInt().toString()
                live()?.let { setter(it, v) }
                notifyWidgetLayersChanged()
            }
        }
        addVarSlider("Width (wdth)", 25f, 151f, layer.fontWidth, 100f) { w, v -> w.fontWidth = v }
        addVarSlider("Weight (wght)", 100f, 1000f, layer.fontWeight, 400f) { w, v -> w.fontWeight = v }
        addVarSlider("Optical Size (opsz)", 8f, 144f, layer.fontOpticalSize, 28f) { w, v -> w.fontOpticalSize = v }
        addVarSlider("Grade (GRAD)", -200f, 150f, layer.fontGrade, 0f) { w, v -> w.fontGrade = v }
        addVarSlider("Slant (slnt)", -10f, 0f, layer.fontSlant, 0f) { w, v -> w.fontSlant = v }
        addVarSlider("Thick stroke XOPQ", 27f, 175f, layer.fontXopq, 96f) { w, v -> w.fontXopq = v }
        addVarSlider("Thin stroke YOPQ", 25f, 135f, layer.fontYopq, 79f) { w, v -> w.fontYopq = v }
        addVarSlider("Counter width XTRA", 323f, 603f, layer.fontXtra, 468f) { w, v -> w.fontXtra = v }
        addVarSlider("Uppercase YTUC", 528f, 760f, layer.fontYtuc, 712f) { w, v -> w.fontYtuc = v }
        addVarSlider("Lowercase YTLC", 416f, 570f, layer.fontYtlc, 514f) { w, v -> w.fontYtlc = v }
        addVarSlider("Ascender YTAS", 649f, 854f, layer.fontYtas, 750f) { w, v -> w.fontYtas = v }
        addVarSlider("Descender YTDE", -305f, -98f, layer.fontYtde, -203f) { w, v -> w.fontYtde = v }
        addVarSlider("Figure height YTFI", 560f, 788f, layer.fontYtfi, 738f) { w, v -> w.fontYtfi = v }
        root.addView(variationContainer)

        // Colores (texto + borde) — mismo diálogo que Clock-OL
        val colorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, (8 * density).toInt(), 0, 0)
        }
        val btnTextColor = MaterialButton(
            this,
            null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = getString(R.string.widget_color_text)
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = (6 * density).toInt()
            }
            setOnClickListener {
                val cur = live() ?: return@setOnClickListener
                ColorPickerDialog.show(this@MainActivity, colorToHex(cur.textColor)) { hex ->
                    try {
                        live()?.textColor = android.graphics.Color.parseColor(hex)
                        notifyWidgetLayersChanged()
                    } catch (_: Exception) {
                    }
                }
            }
        }
        val btnBorderColor = MaterialButton(
            this,
            null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = getString(R.string.widget_color_border)
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = (6 * density).toInt()
            }
            setOnClickListener {
                val cur = live() ?: return@setOnClickListener
                ColorPickerDialog.show(this@MainActivity, colorToHex(cur.borderColor)) { hex ->
                    try {
                        live()?.borderColor = android.graphics.Color.parseColor(hex)
                        notifyWidgetLayersChanged()
                    } catch (_: Exception) {
                    }
                }
            }
        }
        colorRow.addView(btnTextColor)
        colorRow.addView(btnBorderColor)
        root.addView(colorRow)

        root.addView(
            MaterialButton(
                this,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = getString(R.string.widget_align_fonts)
                isAllCaps = false
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (8 * density).toInt() }
                setOnClickListener {
                    showWidgetAlignmentDialog(layerId)
                }
            }
        )

        addSliderRow(
            getString(R.string.label_text_size),
            0f, 800f,
            layer.textSize.coerceIn(0f, 800f),
            64f,
            { "${it.toInt()} px" }
        ) { live()?.textSize = it }

        addSliderRow(
            getString(R.string.label_border_width),
            0f, 50f,
            layer.borderWidth.coerceIn(0f, 50f),
            0f,
            { "${it.toInt()} px" }
        ) { live()?.borderWidth = it }

        } // end Texto / Ícono

        // ---- Controles comunes (texto y progreso) ----
        addSliderRow(
            getString(R.string.label_transparency),
            0f, 100f,
            (layer.opacity * 100f).coerceIn(0f, 100f),
            100f,
            { "${it.toInt()} %" }
        ) { live()?.opacity = it / 100f }

        addSliderRow(
            getString(R.string.label_pos_x),
            -300f, 300f,
            PositionCoords.forSlider(layer.x),
            0f,
            { it.toInt().toString() }
        ) { live()?.x = it }

        addSliderRow(
            getString(R.string.label_pos_y),
            -300f, 300f,
            PositionCoords.forSlider(layer.y),
            0f,
            { it.toInt().toString() }
        ) { live()?.y = it }

        addSliderRow(
            getString(R.string.label_rotation),
            -180f, 180f,
            layer.rotation.coerceIn(-180f, 180f),
            0f,
            { "${it.toInt()}°" }
        ) { live()?.rotation = it }

        root.addView(com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            text = getString(R.string.disable_on_lockscreen)
            isChecked = layer.disableOnLockScreen
            setOnCheckedChangeListener { _, checked ->
                live()?.disableOnLockScreen = checked
                notifyWidgetLayersChanged()
            }
        })

        root.addView(com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            text = getString(R.string.disable_on_launcher)
            isChecked = layer.disableOnLauncher
            setOnCheckedChangeListener { _, checked ->
                live()?.disableOnLauncher = checked
                notifyWidgetLayersChanged()
            }
        })

        root.addView(MaterialButton(this).apply {
            text = getString(R.string.pics_select_layer_pos)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = pad }
            setOnClickListener { showLayerPositionDialog(layerId) }
        })

        if (!isProgress) {
        root.addView(
            MaterialButton(
                this,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = getString(R.string.widget_reset_icon_map)
                isAllCaps = false
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (8 * density).toInt() }
                setOnClickListener {
                    live()?.iconGlyphMap = emptyMap()
                    ProjectManager.saveProject(ProjectManager.getProject())
                    android.widget.Toast.makeText(
                        this@MainActivity,
                        getString(R.string.widget_reset_icon_map_done),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    notifyWidgetLayersChanged()
                }
            }
        )
        }

        root.addView(MaterialButton(this).apply {
            text = getString(R.string.pics_delete_layer)
            setBackgroundColor(0xFFB00020.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (8 * density).toInt() }
            setOnClickListener { removeWidgetLayer(layerId) }
        })

        card.addView(root)
        return card
    }

    /** Botones de presets de fórmula: esquinas poco redondeadas y texto que no se corta. */
    private fun styleFormulaPresetButton(btn: MaterialButton, density: Float) {
        val r = 6f * density
        btn.shapeAppearanceModel = btn.shapeAppearanceModel.toBuilder()
            .setAllCornerSizes(r)
            .build()
        btn.cornerRadius = r.toInt()
        btn.gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
        btn.textAlignment = View.TEXT_ALIGNMENT_VIEW_START
        val h = (14 * density).toInt()
        val v = (12 * density).toInt()
        btn.setPadding(h, v, h, v)
        btn.minHeight = (52 * density).toInt()
        btn.includeFontPadding = true
    }


    private fun showProgressFormulaDialog(initial: String, onResult: (String) -> Unit) {
        FormulaEditorDialog.show(
            this,
            getString(R.string.widget_progress_formula_title),
            initial,
            onResult
        )
    }

    private fun showWidgetFormulaDialog(layer: WidgetLayer, previewTv: TextView) {
        FormulaEditorDialog.show(
            this,
            getString(R.string.formula_dialog_title),
            layer.formula
        ) { fx ->
            layer.formula = fx
            previewTv.text = try {
                FormulaEngine.evaluate(fx, this)
            } catch (_: Exception) {
                fx
            }
            editor.save()
            notifyWidgetLayersChanged()
        }
    }

    private fun showWidgetIconFontPicker(layerId: String, onPicked: (String?) -> Unit) {
        val installed = try {
            com.romaster.livewallengine.font.IconFontStorage.listInstalled(this)
        } catch (_: Exception) {
            emptyList()
        }
        val labels = mutableListOf("Ninguna", "Galería de íconos 🌎📲…")
        val values = mutableListOf<String?>(null, "__GALLERY__")
        installed.forEach { n ->
            labels.add(n)
            values.add(n)
        }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.icon_font_dialog_title))
            .setItems(labels.toTypedArray()) { _, which ->
                when (val v = values[which]) {
                    "__GALLERY__" -> openIconFontGallery(onPicked)
                    else -> onPicked(v)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }



    /**
     * Menú desplegable Material (ExposedDropdown) como en Clock-OL.
     * Construido en código para las cards de Widgets-OL.
     */
    private fun buildWidgetFontDropdown(
        hint: String,
        items: List<String>,
        selected: String,
        onSelected: (String) -> Unit
    ): com.google.android.material.textfield.TextInputLayout {
        val density = resources.displayMetrics.density
        val til = com.google.android.material.textfield.TextInputLayout(
            this,
            null,
            com.google.android.material.R.attr.textInputOutlinedExposedDropdownMenuStyle
        ).apply {
            this.hint = hint
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (6 * density).toInt()
            }
            endIconMode =
                com.google.android.material.textfield.TextInputLayout.END_ICON_DROPDOWN_MENU
            boxBackgroundMode =
                com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
        }
        val actv = AutoCompleteTextView(til.context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            inputType = android.text.InputType.TYPE_NULL
            keyListener = null
            isFocusable = false
            isClickable = true
            setText(
                if (items.contains(selected)) selected else items.firstOrNull().orEmpty(),
                false
            )
            setAdapter(
                ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_list_item_1,
                    items
                )
            )
            setOnItemClickListener { _, _, position, _ ->
                val value = items.getOrNull(position) ?: return@setOnItemClickListener
                onSelected(value)
            }
        }
        til.addView(actv)
        return til
    }

    /** Bytes y nombre base del TTF pendiente de emparejar con JSON. */
    private var pendingIconTtfBase: String? = null
    private var pendingIconTtfBytes: ByteArray? = null
    private var pendingIconTtfExt: String = "ttf"


    private fun showWidgetAlignmentDialog(layerId: String) {
        val layer = ProjectManager.getProject().widgetLayers.find { it.id == layerId }
            ?: return
        val density = resources.displayMetrics.density

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                (20 * density).toInt(),
                (12 * density).toInt(),
                (20 * density).toInt(),
                (8 * density).toInt()
            )
        }

        // Cabecera columnas: LEFT CENTER RIGHT
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, (8 * density).toInt())
        }
        header.addView(TextView(this).apply {
            // espacio para labels TOP/MIDDLE/BOTTOM
            layoutParams = LinearLayout.LayoutParams((64 * density).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        })
        for (label in listOf("LEFT", "CENTER", "RIGHT")) {
            header.addView(TextView(this).apply {
                text = label
                gravity = android.view.Gravity.CENTER
                textSize = 12f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
        }
        root.addView(header)

        val group = android.widget.RadioGroup(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        data class Cell(val h: TextAlignment, val v: VerticalAlignment, val id: Int)
        val cells = listOf(
            Cell(TextAlignment.LEFT, VerticalAlignment.TOP, 9001),
            Cell(TextAlignment.CENTER, VerticalAlignment.TOP, 9002),
            Cell(TextAlignment.RIGHT, VerticalAlignment.TOP, 9003),
            Cell(TextAlignment.LEFT, VerticalAlignment.MIDDLE, 9004),
            Cell(TextAlignment.CENTER, VerticalAlignment.MIDDLE, 9005),
            Cell(TextAlignment.RIGHT, VerticalAlignment.MIDDLE, 9006),
            Cell(TextAlignment.LEFT, VerticalAlignment.BOTTOM, 9007),
            Cell(TextAlignment.CENTER, VerticalAlignment.BOTTOM, 9008),
            Cell(TextAlignment.RIGHT, VerticalAlignment.BOTTOM, 9009)
        )

        val rowLabels = listOf("TOP", "MIDDLE", "BOTTOM")
        for (row in 0 until 3) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (6 * density).toInt(), 0, (6 * density).toInt())
            }
            rowLayout.addView(TextView(this).apply {
                text = rowLabels[row]
                textSize = 12f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.END
                layoutParams = LinearLayout.LayoutParams(
                    (64 * density).toInt(),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            })
            // RadioGroup no admite filas horizontales anidadas bien con exclusividad,
            // usamos radios sueltos y sincronizamos manualmente.
            for (col in 0 until 3) {
                val cell = cells[row * 3 + col]
                val rb = android.widget.RadioButton(this).apply {
                    id = cell.id
                    isChecked = layer.alignH == cell.h && layer.alignV == cell.v
                    gravity = android.view.Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                rowLayout.addView(rb)
            }
            root.addView(rowLayout)
        }

        // Contenedor con todos los radios para poder desmarcar por id
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.align_fonts_title))
            .setView(root)
            .setPositiveButton("OK", null)
            .create()

        // Re-bind clicks con acceso al root del diálogo para desmarcar
        fun rebind() {
            for (cell in cells) {
                val rb = root.findViewById<android.widget.RadioButton>(cell.id) ?: continue
                rb.setOnClickListener {
                    for (c in cells) {
                        root.findViewById<android.widget.RadioButton>(c.id)?.isChecked =
                            c.id == cell.id
                    }
                    layer.alignH = cell.h
                    layer.alignV = cell.v
                    ProjectManager.saveProject(ProjectManager.getProject())
                    notifyWidgetLayersChanged()
                }
            }
        }
        dialog.setOnShowListener { rebind() }
        dialog.show()
    }

    private fun showImportFontsDialog(layerId: String) {
        val options = arrayOf(
            getString(R.string.import_font_text_local),
            getString(R.string.import_font_gallery),
            getString(R.string.import_icon_font_local),
            getString(R.string.import_icon_gallery)
        )
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.import_fonts_title))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        FontPicker.open(this)
                    }
                    1 -> {
                        startActivityForResult(
                            Intent(
                                this,
                                com.romaster.livewallengine.gallery.FontGalleryActivity::class.java
                            ),
                            FilePicker.REQUEST_GALLERY_FONT
                        )
                    }
                    2 -> {
                        pendingIconTtfBase = null
                        pendingIconTtfBytes = null
                        android.widget.Toast.makeText(
                            this,
                            getString(R.string.toast_load_ttf),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                        openIconFontFilePicker(isJson = false)
                    }
                    3 -> {
                        pendingIconPick = null
                        startActivityForResult(
                            Intent(
                                this,
                                com.romaster.livewallengine.gallery.IconFontGalleryActivity::class.java
                            ).putExtra(
                                com.romaster.livewallengine.gallery.IconFontGalleryActivity.EXTRA_WIDGET_LAYER_ID,
                                layerId
                            ),
                            FilePicker.REQUEST_GALLERY_ICON_FONT
                        )
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openIconFontFilePicker(isJson: Boolean) {
        val intent = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE)
            if (isJson) {
                type = "application/json"
                putExtra(
                    android.content.Intent.EXTRA_MIME_TYPES,
                    arrayOf("application/json", "text/json", "text/plain", "*/*")
                )
            } else {
                type = "*/*"
                putExtra(
                    android.content.Intent.EXTRA_MIME_TYPES,
                    arrayOf(
                        "font/ttf",
                        "font/otf",
                        "application/x-font-ttf",
                        "application/x-font-otf",
                        "application/octet-stream",
                        "*/*"
                    )
                )
            }
        }
        startActivityForResult(
            intent,
            if (isJson) REQUEST_WIDGET_ICON_JSON else REQUEST_WIDGET_ICON_TTF
        )
    }

    private fun displayNameFromUri(uri: android.net.Uri): String {
        var name = "file"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(idx) ?: name
            }
        }
        return name
    }

    private fun handleWidgetIconTtf(uri: android.net.Uri) {
        try {
            val fileName = displayNameFromUri(uri)
            val lower = fileName.lowercase()
            if (!lower.endsWith(".ttf") && !lower.endsWith(".otf")) {
                android.widget.Toast.makeText(
                    this,
                    "Error: seleccioná un archivo .ttf u .otf",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
            val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes == null || bytes.isEmpty()) {
                android.widget.Toast.makeText(
                    this,
                    "Error al leer el TTF",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
            pendingIconTtfBase = fileName.substringBeforeLast('.')
            pendingIconTtfExt = fileName.substringAfterLast('.', "ttf")
            pendingIconTtfBytes = bytes
            android.widget.Toast.makeText(
                this,
                getString(R.string.toast_load_json),
                android.widget.Toast.LENGTH_SHORT
            ).show()
            openIconFontFilePicker(isJson = true)
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                this,
                "Error: ${e.message ?: e.javaClass.simpleName}",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun handleWidgetIconJson(uri: android.net.Uri) {
        try {
            val fileName = displayNameFromUri(uri)
            val lower = fileName.lowercase()
            if (!lower.endsWith(".json")) {
                pendingIconTtfBase = null
                pendingIconTtfBytes = null
                android.widget.Toast.makeText(
                    this,
                    "Error: seleccioná un archivo .json",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
            val jsonBase = fileName.substringBeforeLast('.')
            val ttfBase = pendingIconTtfBase
            val ttfBytes = pendingIconTtfBytes
            pendingIconTtfBase = null
            pendingIconTtfBytes = null
            if (ttfBase == null || ttfBytes == null) {
                android.widget.Toast.makeText(
                    this,
                    "Error: no hay TTF pendiente. Volvé a importar.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
            if (!jsonBase.equals(ttfBase, ignoreCase = true)) {
                android.widget.Toast.makeText(
                    this,
                    getString(R.string.icon_names_mismatch),
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
            val jsonBytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (jsonBytes == null || jsonBytes.isEmpty()) {
                android.widget.Toast.makeText(
                    this,
                    "Error al leer el JSON",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
            // Guardar con el nombre del TTF (base canónica)
            val base = ttfBase
            val ext = pendingIconTtfExt.ifBlank { "ttf" }
            com.romaster.livewallengine.font.IconFontStorage.saveFromBytes(
                this,
                "$base.$ext",
                ttfBytes
            )
            com.romaster.livewallengine.font.IconFontStorage.saveFromBytes(
                this,
                "$base.json",
                jsonBytes
            )
            android.widget.Toast.makeText(
                this,
                getString(R.string.icon_font_loaded),
                android.widget.Toast.LENGTH_SHORT
            ).show()
            rebuildWidgetLayerCards()
        } catch (e: Exception) {
            pendingIconTtfBase = null
            pendingIconTtfBytes = null
            android.widget.Toast.makeText(
                this,
                "Error: ${e.message ?: e.javaClass.simpleName}",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }


    private var pendingIconPick: ((String?) -> Unit)? = null

    private fun openIconFontGallery(onPicked: (String?) -> Unit) {
        pendingIconPick = onPicked
        startActivityForResult(
            Intent(this, com.romaster.livewallengine.gallery.IconFontGalleryActivity::class.java),
            FilePicker.REQUEST_GALLERY_ICON_FONT
        )
    }


    private fun showWidgetFontPicker(layerId: String, onPicked: (String?) -> Unit) {
        val fonts = try {
            com.romaster.livewallengine.font.FontStorage.getInstalledFonts(this)
        } catch (_: Exception) {
            emptyList()
        }
        val labels = mutableListOf("Sistema (default)")
        val values = mutableListOf<String?>(null)
        fonts.forEach { f ->
            labels.add(f)
            values.add(f)
        }
        AlertDialog.Builder(this)
            .setTitle("Fuente del widget")
            .setItems(labels.toTypedArray()) { _, which ->
                onPicked(values[which])
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun setupPicsTab() {
        val addBtn = findViewById<View>(R.id.buttonAddImageLayer)
        addBtn.isClickable = true
        addBtn.isFocusable = true
        addBtn.setOnClickListener {
            addImageLayer()
        }
        rebuildImageLayerCards()
    }

    // =====================================================
    // ANIMACIONES
    // =====================================================


    // ========================= Efectos =========================


    // ========================= Globales compartidas =========================

    private val globalsListener: () -> Unit = {
        runOnUiThread {
            try {
                rebuildGlobalVarCards()
            } catch (_: Exception) {
            }
        }
    }

    private fun setupGlobalsTab() {
        SharedGlobalsStore.init(this)
        SharedGlobalsStore.addListener(globalsListener)
        val addBtn = findViewById<View>(R.id.buttonAddGlobalVar)
        addBtn.isClickable = true
        addBtn.isFocusable = true
        addBtn.setOnClickListener { addGlobalVar() }
        rebuildGlobalVarCards()
    }

    private fun addGlobalVar() {
        val existing = SharedGlobalsStore.names().toSet()
        var n = 1
        var name = "Global$n"
        while (existing.contains(name)) {
            n++
            name = "Global$n"
        }
        SharedGlobalsStore.ensureVar(this, name, false)
        rebuildGlobalVarCards()
    }

    private fun rebuildGlobalVarCards() {
        val container = findViewById<LinearLayout>(R.id.containerGlobalVars) ?: return
        container.removeAllViews()
        // Merge obligatorio de todos los shards antes de listar
        SharedGlobalsStore.syncFromShared()
        val snap = SharedGlobalsStore.snapshot()
        // Unión completa: si el merge trajo claves, deben verse aquí
        for ((name, value) in snap) {
            container.addView(buildGlobalVarCard(name, value))
        }
    }

    private fun buildGlobalVarCard(varName: String, value: Boolean): View {
        val density = resources.displayMetrics.density
        val card = com.google.android.material.card.MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = (10 * density).toInt() }
            radius = 12 * density
            cardElevation = 2 * density
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                (14 * density).toInt(),
                (12 * density).toInt(),
                (14 * density).toInt(),
                (12 * density).toInt()
            )
        }
        card.addView(root)

        val titleTv = TextView(this).apply {
            text = varName
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0x18FFFFFF)
                cornerRadius = 8 * density
            }
            setPadding(
                (10 * density).toInt(),
                (8 * density).toInt(),
                (10 * density).toInt(),
                (8 * density).toInt()
            )
            setOnClickListener {
                val input = android.widget.EditText(this@MainActivity).apply {
                    setText(varName)
                    setSelection(text.length)
                    inputType = android.text.InputType.TYPE_CLASS_TEXT
                }
                com.google.android.material.dialog.MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle(getString(R.string.globals_rename_title))
                    .setView(input)
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        val newName = input.text.toString().trim()
                        if (newName.isNotEmpty() && newName != varName) {
                            if (!SharedGlobalsStore.renameVar(this@MainActivity, varName, newName)) {
                                android.widget.Toast.makeText(
                                    this@MainActivity,
                                    getString(R.string.globals_rename_failed),
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                            rebuildGlobalVarCards()
                        }
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }
        root.addView(titleTv)

        val meta = SharedGlobalsStore.getMeta(varName)
        val mode = SharedGlobalsStore.getSyncMode(this, varName)
        val ownerLabel = when (meta.owner) {
            SharedGlobalsStore.SOURCE_LAUNCHER -> "launcher"
            SharedGlobalsStore.SOURCE_LIVEWALL -> "livewall"
            else -> "shared"
        }
        val previewTv = TextView(this).apply {
            text = getString(
                R.string.globals_value_preview,
                if (value) "1 (true)" else "0 (false)"
            ) + "  ·  owner=" + ownerLabel
            textSize = 14f
            alpha = 0.9f
            setPadding(0, (8 * density).toInt(), 0, (4 * density).toInt())
        }
        root.addView(previewTv)

        // Sync mode: botón + diálogo (Spinner dentro de ScrollView se cierra solo)
        val modeLabel = TextView(this).apply {
            text = getString(R.string.globals_sync_mode)
            textSize = 13f
            setPadding(0, (6 * density).toInt(), 0, (4 * density).toInt())
        }
        root.addView(modeLabel)

        val modeLabels = arrayOf(
            getString(R.string.globals_mode_shared),
            getString(R.string.globals_mode_write),
            getString(R.string.globals_mode_listen)
        )
        val modeValues = arrayOf(
            SharedGlobalsStore.SyncMode.SHARED,
            SharedGlobalsStore.SyncMode.WRITE,
            SharedGlobalsStore.SyncMode.LISTEN
        )
        fun modeIndex(m: SharedGlobalsStore.SyncMode): Int = when (m) {
            SharedGlobalsStore.SyncMode.WRITE -> 1
            SharedGlobalsStore.SyncMode.LISTEN -> 2
            else -> 0
        }
        val modeBtn = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = modeLabels[modeIndex(mode)]
            isAllCaps = false
            setOnClickListener {
                var selected = modeIndex(
                    SharedGlobalsStore.getSyncMode(this@MainActivity, varName)
                )
                com.google.android.material.dialog.MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle(getString(R.string.globals_sync_mode))
                    .setSingleChoiceItems(modeLabels, selected) { _, which ->
                        selected = which
                    }
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        val chosen = modeValues[selected]
                        if (chosen != SharedGlobalsStore.getSyncMode(this@MainActivity, varName)) {
                            SharedGlobalsStore.setSyncMode(this@MainActivity, varName, chosen)
                            rebuildGlobalVarCards()
                        }
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }
        root.addView(modeBtn)

        val formula = SharedGlobalsStore.getFormula(this, varName).orEmpty()
        val formulaPreview = TextView(this).apply {
            text = if (formula.isBlank()) {
                getString(R.string.globals_no_formula)
            } else {
                try {
                    FormulaEngine.evaluate(formula, this@MainActivity)
                } catch (_: Exception) {
                    formula
                }
            }
            textSize = 12f
            alpha = 0.75f
            setPadding(0, (8 * density).toInt(), 0, (6 * density).toInt())
        }
        root.addView(formulaPreview)

        val formulaBtn = com.google.android.material.button.MaterialButton(this).apply {
            text = getString(R.string.globals_formula_button)
            isAllCaps = false
            isEnabled = mode != SharedGlobalsStore.SyncMode.LISTEN
            setOnClickListener {
                FormulaEditorDialog.show(
                    this@MainActivity,
                    getString(R.string.globals_formula_title),
                    SharedGlobalsStore.getFormula(this@MainActivity, varName).orEmpty()
                ) { fx ->
                    SharedGlobalsStore.setFormula(this@MainActivity, varName, fx)
                    try {
                        FormulaEngine.evaluate(fx, this@MainActivity)
                    } catch (_: Exception) {
                    }
                    rebuildGlobalVarCards()
                }
            }
        }
        root.addView(formulaBtn)

        val toggleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        val toggleLabel = TextView(this).apply {
            text = getString(R.string.globals_manual_toggle)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val switch = com.google.android.material.materialswitch.MaterialSwitch(this).apply {
            isChecked = value
            isEnabled = mode != SharedGlobalsStore.SyncMode.LISTEN
            setOnCheckedChangeListener { _, checked ->
                if (mode == SharedGlobalsStore.SyncMode.LISTEN) return@setOnCheckedChangeListener
                SharedGlobalsStore.setBool(
                    this@MainActivity,
                    varName,
                    checked,
                    SharedGlobalsStore.SOURCE_LIVEWALL
                )
                previewTv.text = getString(
                    R.string.globals_value_preview,
                    if (checked) "1 (true)" else "0 (false)"
                )
            }
        }
        toggleRow.addView(toggleLabel)
        toggleRow.addView(switch)
        root.addView(toggleRow)

        val delBtn = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = getString(R.string.globals_delete)
            isAllCaps = false
            setTextColor(0xFFFF5252.toInt())
            setOnClickListener {
                com.google.android.material.dialog.MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle(getString(R.string.globals_delete_title))
                    .setMessage(getString(R.string.globals_delete_message, varName))
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        SharedGlobalsStore.removeVar(this@MainActivity, varName)
                        rebuildGlobalVarCards()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }
        root.addView(delBtn)

        return card
    }


    private fun setupEffectsTab() {
        val addBtn = findViewById<View>(R.id.buttonAddEffectLayer)
        addBtn.isClickable = true
        addBtn.isFocusable = true
        addBtn.setOnClickListener { addEffectLayer() }
        rebuildEffectLayerCards()
    }

    private fun addEffectLayer() {
        val project = ProjectManager.getProject()
        project.effectLayers.add(EffectLayer())
        editor.save()
        rebuildEffectLayerCards()
    }

    private fun removeEffectLayer(layerId: String) {
        val project = ProjectManager.getProject()
        project.effectLayers.find { it.id == layerId }?.let { fx ->
            MaskStorage.deleteMask(this, fx.maskFileName)
        }
        project.effectLayers.removeAll { it.id == layerId }
        editor.save()
        rebuildEffectLayerCards()
    }

    private fun rebuildEffectLayerCards() {
        val container = findViewById<LinearLayout>(R.id.containerEffectLayers)
        container.removeAllViews()
        val project = ProjectManager.getProject()
        project.effectLayers.forEachIndexed { index, layer ->
            container.addView(buildEffectLayerCard(layer, index + 1))
        }
    }

    private fun effectDisplayName(layer: EffectLayer, index1Based: Int): String {
        val custom = layer.customName.trim()
        return if (custom.isNotEmpty()) custom
        else getString(R.string.effect_card_title, index1Based)
    }

    private fun effectTypeLabel(t: EffectType): String = when (t) {
        EffectType.SATURATION -> getString(R.string.effect_type_saturation)
        EffectType.INVERT -> getString(R.string.effect_type_invert)
        EffectType.SOLARIZE -> getString(R.string.effect_type_solarize)
        EffectType.TINT -> getString(R.string.effect_type_tint)
        EffectType.HUE -> getString(R.string.effect_type_hue)
        EffectType.CLIP_MASK -> getString(R.string.effect_type_clip_mask)
    }

    private fun buildEffectLayerCard(layer: EffectLayer, number: Int): View {
        val density = resources.displayMetrics.density
        val card = com.google.android.material.card.MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = (10 * density).toInt() }
            radius = 12 * density
            cardElevation = 2 * density
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
        }
        card.addView(root)

        fun live(): EffectLayer? =
            ProjectManager.getProject().effectLayers.find { it.id == layer.id }

        // Título (tocar para renombrar) — mismo estilo que Pics-OL / Widgets-OL
        val titleTv = TextView(this).apply {
            text = effectDisplayName(layer, number)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0x18FFFFFF)
                cornerRadius = 8 * density
                setStroke((1 * density).toInt().coerceAtLeast(1), 0x55FFFFFF)
            }
            setPadding((10 * density).toInt(), (8 * density).toInt(), (10 * density).toInt(), (8 * density).toInt())
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val liveLayer = live() ?: return@setOnClickListener
                showRenameLayerDialog(
                    liveLayer.customName,
                    getString(R.string.effect_card_title, number)
                ) { name ->
                    liveLayer.customName = name
                    text = effectDisplayName(liveLayer, number)
                    editor.save()
                }
            }
        }
        root.addView(titleTv)

        // Target
        val targets = animationTargetOptions()
        val targetLabels = targets.map { it.second }
        var targetIdx = targets.indexOfFirst { it.first == layer.targetKey }.coerceAtLeast(0)
        root.addView(TextView(this).apply {
            text = getString(R.string.effect_label_target)
            setPadding(0, (6 * density).toInt(), 0, (2 * density).toInt())
        })
        val targetAuto = android.widget.AutoCompleteTextView(this).apply {
            setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, targetLabels))
            setText(targetLabels.getOrElse(targetIdx) { targetLabels.firstOrNull() ?: "" }, false)
            isFocusable = false
            setOnClickListener { showDropDown() }
            setOnItemClickListener { _, _, pos, _ ->
                if (loadingUI) return@setOnItemClickListener
                live()?.targetKey = targets[pos].first
                editor.save()
            }
        }
        root.addView(targetAuto)

        // --- Reacción (habilita el efecto de forma instantánea) ---
        val effectReactions = EffectReaction.entries
        fun effectReactionLabel(r: EffectReaction): String = when (r) {
            EffectReaction.ALWAYS -> getString(R.string.effect_reaction_always)
            EffectReaction.UNLOCK -> getString(R.string.anim_reaction_unlock)
            EffectReaction.HOME_SCROLL -> getString(R.string.anim_reaction_home_scroll)
            EffectReaction.FORMULA -> getString(R.string.anim_reaction_formula)
        }
        val reactionLabels = effectReactions.map { effectReactionLabel(it) }
        var reactionIdx = effectReactions.indexOf(layer.reaction).coerceAtLeast(0)
        root.addView(TextView(this).apply {
            text = getString(R.string.anim_label_reaction)
            setPadding(0, (10 * density).toInt(), 0, (2 * density).toInt())
        })
        val reactionExtra = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        fun refreshEffectReactionExtra() {
            reactionExtra.removeAllViews()
            val cur = live() ?: return
            when (cur.reaction) {
                EffectReaction.ALWAYS, EffectReaction.UNLOCK -> {
                    reactionExtra.visibility = View.GONE
                }
                EffectReaction.HOME_SCROLL -> {
                    reactionExtra.visibility = View.VISIBLE
                    val row = LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        setPadding(0, (8 * density).toInt(), 0, 0)
                    }
                    val screenTv = TextView(this@MainActivity).apply {
                        text = getString(R.string.anim_home_screen, cur.homeScreenIndex)
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    }
                    row.addView(screenTv)
                    row.addView(com.google.android.material.button.MaterialButton(this@MainActivity).apply {
                        text = "−"
                        setOnClickListener {
                            if (loadingUI) return@setOnClickListener
                            val n = (live()?.homeScreenIndex ?: 0) - 1
                            live()?.homeScreenIndex = n
                            screenTv.text = getString(R.string.anim_home_screen, n)
                            editor.save()
                        }
                    })
                    row.addView(com.google.android.material.button.MaterialButton(this@MainActivity).apply {
                        text = "+"
                        setOnClickListener {
                            if (loadingUI) return@setOnClickListener
                            val n = (live()?.homeScreenIndex ?: 0) + 1
                            live()?.homeScreenIndex = n
                            screenTv.text = getString(R.string.anim_home_screen, n)
                            editor.save()
                        }
                    })
                    reactionExtra.addView(row)
                }
                EffectReaction.FORMULA -> {
                    reactionExtra.visibility = View.VISIBLE
                    reactionExtra.addView(com.google.android.material.button.MaterialButton(this@MainActivity).apply {
                        text = getString(R.string.anim_edit_formula)
                        setOnClickListener {
                            val l = live() ?: return@setOnClickListener
                            FormulaEditorDialog.show(
                                this@MainActivity,
                                getString(R.string.anim_edit_formula),
                                l.formula
                            ) { fx ->
                                live()?.formula = fx
                                editor.save()
                            }
                        }
                    })
                }
            }
        }
        val reactionAuto = android.widget.AutoCompleteTextView(this).apply {
            setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, reactionLabels))
            setText(reactionLabels.getOrElse(reactionIdx) { reactionLabels.first() }, false)
            isFocusable = false
            setOnClickListener { showDropDown() }
            setOnItemClickListener { _, _, pos, _ ->
                if (loadingUI) return@setOnItemClickListener
                live()?.reaction = effectReactions[pos]
                editor.save()
                refreshEffectReactionExtra()
            }
        }
        root.addView(reactionAuto)
        root.addView(reactionExtra)
        refreshEffectReactionExtra()

        // Type
        val types = EffectType.entries
        val typeLabels = types.map { effectTypeLabel(it) }
        var typeIdx = types.indexOf(layer.type).coerceAtLeast(0)
        root.addView(TextView(this).apply {
            text = getString(R.string.effect_label_type)
            setPadding(0, (10 * density).toInt(), 0, (2 * density).toInt())
        })
        val typeExtra = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        fun refreshTypeExtra() {
            typeExtra.removeAllViews()
            val cur = live() ?: return
            fun addFxSlider(
                title: String,
                from: Float,
                to: Float,
                value: Float,
                default: Float,
                step: Float = 1f,
                format: (Float) -> String = { v -> v.toInt().toString() },
                onChange: (Float) -> Unit
            ) {
                val row = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(0, (8 * density).toInt(), 0, 0)
                }
                row.addView(TextView(this@MainActivity).apply {
                    text = title
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
                val valueTv = TextView(this@MainActivity).apply { text = format(value) }
                row.addView(valueTv)
                typeExtra.addView(row)
                val slider = com.google.android.material.slider.Slider(this@MainActivity).apply {
                    valueFrom = from
                    valueTo = to
                    stepSize = step
                    this.value = value.coerceIn(from, to)
                    addOnChangeListener { _, v, fromUser ->
                        valueTv.text = format(v)
                        if (fromUser && !loadingUI) {
                            onChange(v)
                            editor.save()
                        }
                    }
                }
                typeExtra.addView(slider)
                attachSliderResetButton(slider, valueTv, default) { v ->
                    valueTv.text = format(v)
                    onChange(v)
                    editor.save()
                }
            }

            when (cur.type) {
                EffectType.SATURATION -> {
                    addFxSlider(
                        getString(R.string.effect_saturation),
                        0f, 200f, cur.saturation, 100f
                    ) { v -> live()?.saturation = v }
                }
                EffectType.INVERT -> {
                    val cb = com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                        text = getString(R.string.effect_invert_luma)
                        isChecked = cur.invertLumaPreserve
                        setOnCheckedChangeListener { _, checked ->
                            if (loadingUI) return@setOnCheckedChangeListener
                            live()?.invertLumaPreserve = checked
                            editor.save()
                        }
                    }
                    typeExtra.addView(cb)
                }
                EffectType.SOLARIZE -> {
                    addFxSlider(
                        getString(R.string.effect_solarize_threshold),
                        0f, 100f, cur.solarizeThreshold, 50f
                    ) { v -> live()?.solarizeThreshold = v }
                }
                EffectType.TINT -> {
                    val colorBtn = com.google.android.material.button.MaterialButton(
                        this@MainActivity,
                        null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle
                    ).apply {
                        text = getString(R.string.effect_tint_color)
                        setBackgroundColor(cur.tintColor)
                        setOnClickListener {
                            val c = live() ?: return@setOnClickListener
                            ColorPickerDialog.show(
                                this@MainActivity,
                                String.format("#%08X", c.tintColor)
                            ) { hex ->
                                val parsed = android.graphics.Color.parseColor(hex)
                                live()?.tintColor = parsed
                                setBackgroundColor(parsed)
                                editor.save()
                            }
                        }
                    }
                    typeExtra.addView(colorBtn)
                    addFxSlider(
                        getString(R.string.effect_tint_strength),
                        0f, 100f, cur.tintStrength, 50f
                    ) { v -> live()?.tintStrength = v }
                    val modes = listOf(
                        getString(R.string.effect_tint_mode_mix),
                        getString(R.string.effect_tint_mode_multiply)
                    )
                    typeExtra.addView(TextView(this@MainActivity).apply {
                        text = getString(R.string.effect_tint_mode)
                        setPadding(0, (8 * density).toInt(), 0, (2 * density).toInt())
                    })
                    val modeAuto = android.widget.AutoCompleteTextView(this@MainActivity).apply {
                        setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, modes))
                        setText(modes[cur.tintMode.coerceIn(0, 1)], false)
                        isFocusable = false
                        setOnClickListener { showDropDown() }
                        setOnItemClickListener { _, _, pos, _ ->
                            if (loadingUI) return@setOnItemClickListener
                            live()?.tintMode = pos
                            editor.save()
                        }
                    }
                    typeExtra.addView(modeAuto)
                }
                EffectType.HUE -> {
                    val autoCb = com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                        text = getString(R.string.effect_hue_auto)
                        isChecked = cur.hueAuto
                        setOnCheckedChangeListener { _, checked ->
                            if (loadingUI) return@setOnCheckedChangeListener
                            live()?.hueAuto = checked
                            editor.save()
                            refreshTypeExtra()
                        }
                    }
                    typeExtra.addView(autoCb)
                    if (cur.hueAuto) {
                        addFxSlider(
                            getString(R.string.effect_hue_auto_speed),
                            1f, 100f, cur.hueAutoSpeed.coerceIn(1f, 100f), 25f
                        ) { v -> live()?.hueAutoSpeed = v }
                    } else {
                        addFxSlider(
                            getString(R.string.effect_hue_shift),
                            -180f, 180f, cur.hueShift, 0f
                        ) { v -> live()?.hueShift = v }
                    }
                }
                EffectType.CLIP_MASK -> {
                    val fileTv = TextView(this@MainActivity).apply {
                        text = if (cur.maskFileName.isNullOrBlank())
                            getString(R.string.effect_mask_none)
                        else
                            getString(R.string.effect_mask_file, cur.maskFileName)
                        setPadding(0, (6 * density).toInt(), 0, (4 * density).toInt())
                    }
                    typeExtra.addView(fileTv)
                    val loadBtn = com.google.android.material.button.MaterialButton(this@MainActivity).apply {
                        text = getString(R.string.effect_mask_load)
                        setOnClickListener {
                            val eid = live()?.id
                            if (eid.isNullOrBlank()) {
                                android.widget.Toast.makeText(
                                    this@MainActivity,
                                    getString(R.string.image_load_error, "effect id"),
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                                return@setOnClickListener
                            }
                            pendingEffectMaskId = eid
                            getSharedPreferences("rlwe_ui", MODE_PRIVATE)
                                .edit()
                                .putString(PREF_PENDING_EFFECT_MASK, eid)
                                .apply()
                            val intent = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).apply {
                                addCategory(android.content.Intent.CATEGORY_OPENABLE)
                                type = "image/*"
                                putExtra(android.content.Intent.EXTRA_MIME_TYPES, arrayOf(
                                    "image/png", "image/jpeg", "image/jpg", "image/webp", "image/*"
                                ))
                            }
                            startActivityForResult(
                                android.content.Intent.createChooser(intent, getString(R.string.effect_mask_load)),
                                REQUEST_EFFECT_MASK
                            )
                        }
                    }
                    typeExtra.addView(loadBtn)
                    val clearBtn = com.google.android.material.button.MaterialButton(
                        this@MainActivity,
                        null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle
                    ).apply {
                        text = getString(R.string.effect_mask_clear)
                        setOnClickListener {
                            val curLive = live()
                            MaskStorage.deleteMask(this@MainActivity, curLive?.maskFileName)
                            curLive?.maskFileName = null
                            fileTv.text = getString(R.string.effect_mask_none)
                            editor.save()
                        }
                    }
                    typeExtra.addView(clearBtn)
                    addFxSlider(
                        getString(R.string.effect_mask_scale),
                        10f, 300f, cur.maskScale, 100f
                    ) { v -> live()?.maskScale = v }
                    addFxSlider(
                        getString(R.string.effect_mask_x),
                        -200f, 200f, cur.maskX, 0f
                    ) { v -> live()?.maskX = v }
                    addFxSlider(
                        getString(R.string.effect_mask_y),
                        -200f, 200f, cur.maskY, 0f
                    ) { v -> live()?.maskY = v }
                    addFxSlider(
                        getString(R.string.effect_mask_rotation),
                        0f, 359f, cur.maskRotation, 0f
                    ) { v -> live()?.maskRotation = v }
                    val invCb = com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                        text = getString(R.string.effect_mask_invert)
                        isChecked = cur.maskInvert
                        setOnCheckedChangeListener { _, checked ->
                            if (loadingUI) return@setOnCheckedChangeListener
                            live()?.maskInvert = checked
                            editor.save()
                        }
                    }
                    typeExtra.addView(invCb)
                    val fitCb = com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                        text = getString(R.string.effect_mask_fit_layer)
                        isChecked = cur.maskFitToLayer
                        setOnCheckedChangeListener { _, checked ->
                            if (loadingUI) return@setOnCheckedChangeListener
                            live()?.maskFitToLayer = checked
                            editor.save()
                        }
                    }
                    typeExtra.addView(fitCb)
                }
            }
        }

        val typeAuto = android.widget.AutoCompleteTextView(this).apply {
            setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, typeLabels))
            setText(typeLabels[typeIdx], false)
            isFocusable = false
            setOnClickListener { showDropDown() }
            setOnItemClickListener { _, _, pos, _ ->
                if (loadingUI) return@setOnItemClickListener
                live()?.type = types[pos]
                editor.save()
                refreshTypeExtra()
            }
        }
        root.addView(typeAuto)
        root.addView(typeExtra)
        refreshTypeExtra()

        // Delete
        val del = com.google.android.material.button.MaterialButton(this).apply {
            text = getString(R.string.effect_delete)
            setBackgroundColor(0xFFB00020.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                removeEffectLayer(layer.id)
            }
        }
        root.addView(del, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).also { it.topMargin = (10 * density).toInt() })

        return card
    }

    private fun setupAnimationsTab() {
        val addBtn = findViewById<View>(R.id.buttonAddAnimationLayer)
        addBtn.isClickable = true
        addBtn.isFocusable = true
        addBtn.setOnClickListener { addAnimationLayer() }
        rebuildAnimationLayerCards()
    }

    private fun addAnimationLayer() {
        val project = ProjectManager.getProject()
        project.animationLayers.add(AnimationLayer())
        editor.save()
        rebuildAnimationLayerCards()
    }

    private fun removeAnimationLayer(layerId: String) {
        val project = ProjectManager.getProject()
        project.animationLayers.removeAll { it.id == layerId }
        editor.save()
        rebuildAnimationLayerCards()
    }

    private fun rebuildAnimationLayerCards() {
        val container = findViewById<LinearLayout>(R.id.containerAnimationLayers)
        container.removeAllViews()
        val project = ProjectManager.getProject()
        project.animationLayers.forEachIndexed { index, layer ->
            container.addView(buildAnimationLayerCard(layer, index + 1))
        }
    }

    private fun animationTargetOptions(): List<Pair<String, String>> {
        val project = ProjectManager.getProject()
        val list = mutableListOf(
            "vbg" to getString(R.string.anim_target_vbg),
            "vol" to getString(R.string.anim_target_vol),
            "ckol" to getString(R.string.anim_target_ckol)
        )
        project.imageLayers.forEachIndexed { i, img ->
            list.add("img:${img.id}" to imageDisplayName(img, i + 1))
        }
        project.widgetLayers.forEachIndexed { i, w ->
            list.add("wdg:${w.id}" to widgetDisplayName(w, i + 1))
        }
        return list
    }

    private fun imageDisplayName(layer: ImageLayer, index1Based: Int): String {
        val custom = layer.customName.trim()
        return if (custom.isNotEmpty()) custom
        else getString(R.string.pics_layer_title, index1Based)
    }

    private fun widgetDisplayName(layer: WidgetLayer, index1Based: Int): String {
        val custom = layer.customName.trim()
        return if (custom.isNotEmpty()) custom
        else getString(R.string.widget_title, index1Based)
    }

    private fun animationDisplayName(layer: AnimationLayer, index1Based: Int): String {
        val custom = layer.customName.trim()
        return if (custom.isNotEmpty()) custom
        else getString(R.string.anim_card_title, index1Based)
    }

    private fun showRenameLayerDialog(
        currentName: String,
        defaultLabel: String,
        onSaved: (String) -> Unit
    ) {
        val density = resources.displayMetrics.density
        val input = android.widget.EditText(this).apply {
            setText(currentName)
            hint = defaultLabel
            setSelection(text.length)
            setSingleLine(true)
            maxLines = 1
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((20 * density).toInt(), (8 * density).toInt(), (20 * density).toInt(), 0)
            addView(TextView(this@MainActivity).apply {
                text = getString(R.string.layer_rename_message)
                textSize = 13f
                setPadding(0, 0, 0, (8 * density).toInt())
            })
            addView(input)
        }
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.layer_rename_title))
            .setView(box)
            .setNegativeButton(R.string.cancel, null)
            .setNeutralButton(R.string.layer_rename_reset) { _, _ ->
                onSaved("")
            }
            .setPositiveButton(R.string.ok) { _, _ ->
                onSaved(input.text.toString().trim())
            }
            .show()
    }

    private fun reactionLabel(r: AnimationReaction): String = when (r) {
        AnimationReaction.DISABLED -> getString(R.string.anim_reaction_disabled)
        AnimationReaction.UNLOCK -> getString(R.string.anim_reaction_unlock)
        AnimationReaction.LOOP -> getString(R.string.anim_reaction_loop)
        AnimationReaction.LOOP_REVERSE -> getString(R.string.anim_reaction_loop_reverse)
        AnimationReaction.HOME_SCROLL -> getString(R.string.anim_reaction_home_scroll)
        AnimationReaction.GYROSCOPE -> getString(R.string.anim_reaction_gyro)
        AnimationReaction.VISIBILITY -> getString(R.string.anim_reaction_visibility)
        AnimationReaction.FORMULA -> getString(R.string.anim_reaction_formula)
    }

    private fun actionLabel(a: AnimationAction): String = when (a) {
        AnimationAction.TRANSLATE -> getString(R.string.anim_action_translate)
        AnimationAction.TRANSLATE_INVERSE -> getString(R.string.anim_action_translate_inv)
        AnimationAction.ZOOM_IN -> getString(R.string.anim_action_zoom_in)
        AnimationAction.ZOOM_OUT -> getString(R.string.anim_action_zoom_out)
        AnimationAction.FADE_OUT -> getString(R.string.anim_action_fade_out)
        AnimationAction.FADE_IN -> getString(R.string.anim_action_fade_in)
        AnimationAction.ROTATE -> getString(R.string.anim_action_rotate)
    }

    private fun buildAnimationLayerCard(layer: AnimationLayer, number: Int): View {
        val density = resources.displayMetrics.density
        val pad = (12 * density).toInt()
        val layerId = layer.id

        fun live(): AnimationLayer? =
            ProjectManager.getProject().animationLayers.find { it.id == layerId }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        val card = com.google.android.material.card.MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (10 * density).toInt() }
            radius = 16 * density
            cardElevation = 2 * density
            setContentPadding(pad, pad, pad, pad)
        }
        card.addView(root)

        val titleTv = TextView(this).apply {
            text = animationDisplayName(layer, number)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0x18FFFFFF)
                cornerRadius = 8 * density
                setStroke((1 * density).toInt().coerceAtLeast(1), 0x55FFFFFF)
            }
            setPadding((10 * density).toInt(), (8 * density).toInt(), (10 * density).toInt(), (8 * density).toInt())
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val liveLayer = ProjectManager.getProject().animationLayers.find { it.id == layer.id }
                    ?: return@setOnClickListener
                showRenameLayerDialog(
                    liveLayer.customName,
                    getString(R.string.anim_card_title, number)
                ) { name ->
                    liveLayer.customName = name
                    text = animationDisplayName(liveLayer, number)
                    editor.save()
                }
            }
        }
        root.addView(titleTv)

        // --- Target dropdown ---
        val targets = animationTargetOptions()
        val targetLabels = targets.map { it.second }
        var targetIdx = targets.indexOfFirst { it.first == layer.targetKey }.coerceAtLeast(0)
        val targetAuto = android.widget.AutoCompleteTextView(this).apply {
            setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, targetLabels))
            setText(targetLabels[targetIdx], false)
            isFocusable = false
            setOnClickListener { showDropDown() }
            setOnItemClickListener { _, _, pos, _ ->
                if (loadingUI) return@setOnItemClickListener
                targetIdx = pos
                live()?.targetKey = targets[pos].first
                editor.save()
            }
        }
        root.addView(TextView(this).apply {
            text = getString(R.string.anim_label_target)
            setPadding(0, (8 * density).toInt(), 0, (2 * density).toInt())
        })
        root.addView(targetAuto, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // --- Reaction dropdown ---
        val reactions = AnimationReaction.entries
        val reactionLabels = reactions.map { reactionLabel(it) }
        var reactionIdx = reactions.indexOf(layer.reaction).coerceAtLeast(0)

        // Containers for conditional UI
        val reactionExtra = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (layer.reaction == AnimationReaction.DISABLED) View.GONE else View.VISIBLE
        }
        val actionExtra = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        // Se asigna más abajo; el checkbox no aplica a bucle / bucle con reversa
        var reverseCb: com.google.android.material.checkbox.MaterialCheckBox? = null

        fun refreshReactionExtra() {
            reactionExtra.removeAllViews()
            val cur = live() ?: layer
            when (cur.reaction) {
                AnimationReaction.DISABLED -> {
                    reactionExtra.visibility = View.GONE
                }
                AnimationReaction.HOME_SCROLL -> {
                    reactionExtra.visibility = View.VISIBLE
                    val row = LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        setPadding(0, (8 * density).toInt(), 0, 0)
                    }
                    val screenTv = TextView(this@MainActivity).apply {
                        text = getString(R.string.anim_home_screen, cur.homeScreenIndex)
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    }
                    fun updateScreenLabel(v: Int) {
                        screenTv.text = getString(R.string.anim_home_screen, v)
                    }
                    row.addView(screenTv)
                    row.addView(MaterialButton(this@MainActivity).apply {
                        text = "−"
                        setOnClickListener {
                            val n = (live()?.homeScreenIndex ?: 0) - 1
                            live()?.homeScreenIndex = n
                            updateScreenLabel(n)
                            editor.save()
                        }
                    })
                    row.addView(MaterialButton(this@MainActivity).apply {
                        text = "+"
                        setOnClickListener {
                            val n = (live()?.homeScreenIndex ?: 0) + 1
                            live()?.homeScreenIndex = n
                            updateScreenLabel(n)
                            editor.save()
                        }
                    })
                    reactionExtra.addView(row)
                }
                AnimationReaction.GYROSCOPE -> {
                    reactionExtra.visibility = View.VISIBLE
                    val instant = cur.gyroInstantRotation

                    // Checkbox: rotación instantánea directa (efecto brújula)
                    val instantCb = com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                        text = getString(R.string.anim_gyro_instant_rotation)
                        isChecked = instant
                        setPadding(0, (8 * density).toInt(), 0, 0)
                        setOnCheckedChangeListener { _, checked ->
                            if (loadingUI) return@setOnCheckedChangeListener
                            live()?.gyroInstantRotation = checked
                            editor.save()
                            refreshReactionExtra()
                        }
                    }
                    reactionExtra.addView(instantCb)

                    if (instant) {
                        reactionExtra.addView(com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                            text = getString(R.string.anim_gyro_invert_rotation)
                            isChecked = cur.gyroInvertRotation
                            setPadding(0, (4 * density).toInt(), 0, 0)
                            setOnCheckedChangeListener { _, checked ->
                                if (loadingUI) return@setOnCheckedChangeListener
                                live()?.gyroInvertRotation = checked
                                editor.save()
                            }
                        })
                    }

                    if (!instant) {
                        reactionExtra.addView(TextView(this@MainActivity).apply {
                            text = getString(R.string.anim_gyro_degrees)
                            setPadding(0, (8 * density).toInt(), 0, 0)
                        })
                        val gyroRow = LinearLayout(this@MainActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = android.view.Gravity.CENTER_VERTICAL
                        }
                        val valueTv = TextView(this@MainActivity).apply {
                            text = "${cur.gyroDegrees}°"
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        }
                        gyroRow.addView(valueTv)
                        reactionExtra.addView(gyroRow)
                        val gyroSlider = com.google.android.material.slider.Slider(this@MainActivity).apply {
                            valueFrom = 0f
                            valueTo = 359f
                            stepSize = 1f
                            value = cur.gyroDegrees.toFloat().coerceIn(0f, 359f)
                            addOnChangeListener { _, v, fromUser ->
                                if (!fromUser || loadingUI) return@addOnChangeListener
                                live()?.gyroDegrees = v.toInt()
                                valueTv.text = "${v.toInt()}°"
                                editor.save()
                            }
                        }
                        reactionExtra.addView(gyroSlider)
                        attachSliderResetButton(gyroSlider, valueTv, 90f) { v ->
                            live()?.gyroDegrees = v.toInt()
                            valueTv.text = "${v.toInt()}°"
                            editor.save()
                        }
                    }

                    // Indicador en vivo del ángulo (umbral o rotación directa)
                    val liveAngleTv = TextView(this@MainActivity).apply {
                        text = getString(R.string.anim_gyro_live, 0)
                        setPadding(0, (8 * density).toInt(), 0, 0)
                        setTextColor(0xFF1565C0.toInt())
                    }
                    reactionExtra.addView(liveAngleTv)
                    if (instant) {
                        reactionExtra.addView(TextView(this@MainActivity).apply {
                            text = getString(R.string.anim_gyro_instant_hint)
                            textSize = 12f
                            setPadding(0, (4 * density).toInt(), 0, 0)
                        })
                        // Grados de precisión 0..10 (0 = continuo e instantáneo)
                        reactionExtra.addView(TextView(this@MainActivity).apply {
                            text = getString(R.string.anim_gyro_precision)
                            setPadding(0, (10 * density).toInt(), 0, 0)
                        })
                        val precRow = LinearLayout(this@MainActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = android.view.Gravity.CENTER_VERTICAL
                        }
                        val precTv = TextView(this@MainActivity).apply {
                            text = "${cur.gyroPrecisionDeg.toInt()}°"
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        }
                        precRow.addView(precTv)
                        reactionExtra.addView(precRow)
                        val precSlider = com.google.android.material.slider.Slider(this@MainActivity).apply {
                            valueFrom = 0f
                            valueTo = 10f
                            stepSize = 1f
                            value = cur.gyroPrecisionDeg.coerceIn(0f, 10f)
                            addOnChangeListener { _, v, fromUser ->
                                if (!fromUser || loadingUI) return@addOnChangeListener
                                live()?.gyroPrecisionDeg = v
                                precTv.text = "${v.toInt()}°"
                                editor.save()
                            }
                        }
                        reactionExtra.addView(precSlider)
                        attachSliderResetButton(precSlider, precTv, 0f) { v ->
                            live()?.gyroPrecisionDeg = v
                            precTv.text = "${v.toInt()}°"
                            editor.save()
                        }
                        // Siempre visibles (con precisión 0 no afectan; evita crash al reconstruir layout)
                        addAnimSpeedAccel(reactionExtra, cur)
                    }
                    AnimationEngine.ensureSensors(this@MainActivity)
                    val gyroHandler = android.os.Handler(mainLooper)
                    val gyroTick = object : Runnable {
                        override fun run() {
                            if (liveAngleTv.parent == null) return
                            val deg = AnimationEngine.currentOrientationDeg().toInt()
                            val signed = AnimationEngine.currentTiltSignedDeg().toInt()
                            liveAngleTv.text = getString(R.string.anim_gyro_live, deg) +
                                "  (signed: ${signed}°)"
                            gyroHandler.postDelayed(this, 100L)
                        }
                    }
                    liveAngleTv.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                        override fun onViewAttachedToWindow(v: View) {
                            gyroHandler.post(gyroTick)
                        }
                        override fun onViewDetachedFromWindow(v: View) {
                            gyroHandler.removeCallbacks(gyroTick)
                        }
                    })
                    gyroHandler.post(gyroTick)
                }
                AnimationReaction.FORMULA -> {
                    reactionExtra.visibility = View.VISIBLE
                    reactionExtra.addView(MaterialButton(this@MainActivity).apply {
                        text = getString(R.string.anim_edit_formula)
                        setOnClickListener {
                            val l = live() ?: return@setOnClickListener
                            showAnimationFormulaDialog(l)
                        }
                    })
                }
                else -> {
                    reactionExtra.visibility = View.VISIBLE
                }
            }
            // Acción: oculta si desactivado o giroscopio con rotación instantánea
            val hideAction = cur.reaction == AnimationReaction.DISABLED ||
                (cur.reaction == AnimationReaction.GYROSCOPE && cur.gyroInstantRotation)
            if (hideAction) {
                actionExtra.visibility = View.GONE
            } else {
                actionExtra.visibility = View.VISIBLE
                rebuildAnimationActionExtra(actionExtra, layerId)
            }
            // Retorno invertido: oculto en bucle / desactivado / gyro instantáneo
            reverseCb?.visibility = when {
                cur.reaction == AnimationReaction.LOOP ||
                    cur.reaction == AnimationReaction.LOOP_REVERSE ||
                    cur.reaction == AnimationReaction.DISABLED -> View.GONE
                cur.reaction == AnimationReaction.GYROSCOPE && cur.gyroInstantRotation -> View.GONE
                else -> View.VISIBLE
            }
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.anim_label_reaction)
            setPadding(0, (10 * density).toInt(), 0, (2 * density).toInt())
        })
        val reactionAuto = android.widget.AutoCompleteTextView(this).apply {
            setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, reactionLabels))
            setText(reactionLabels[reactionIdx], false)
            isFocusable = false
            setOnClickListener { showDropDown() }
            setOnItemClickListener { _, _, pos, _ ->
                if (loadingUI) return@setOnItemClickListener
                reactionIdx = pos
                live()?.reaction = reactions[pos]
                editor.save()
                refreshReactionExtra()
            }
        }
        root.addView(reactionAuto)

        reverseCb = com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            text = getString(R.string.anim_reverse_on_deactivate)
            isChecked = layer.reverseOnDeactivate
            setPadding(0, (6 * density).toInt(), 0, 0)
            setOnCheckedChangeListener { _, checked ->
                if (loadingUI) return@setOnCheckedChangeListener
                live()?.reverseOnDeactivate = checked
                editor.save()
            }
            // Estado inicial según reacción actual
            visibility = when (layer.reaction) {
                AnimationReaction.LOOP,
                AnimationReaction.LOOP_REVERSE,
                AnimationReaction.DISABLED -> View.GONE
                else -> View.VISIBLE
            }
        }
        // reactionExtra primero (incluye checkbox de rotación instantánea del gyro)
        // y después el retorno invertido, para que "instantánea" quede encima
        root.addView(reactionExtra)
        root.addView(reverseCb)
        root.addView(actionExtra)
        refreshReactionExtra()

        root.addView(MaterialButton(this).apply {
            text = getString(R.string.anim_delete)
            setBackgroundColor(0xFFB00020.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (12 * density).toInt() }
            setOnClickListener { removeAnimationLayer(layerId) }
        })

        return card
    }

    private fun rebuildAnimationActionExtra(container: LinearLayout, layerId: String) {
        container.removeAllViews()
        val density = resources.displayMetrics.density
        fun live(): AnimationLayer? =
            ProjectManager.getProject().animationLayers.find { it.id == layerId }
        val cur = live() ?: return

        val actions = AnimationAction.entries
        val actionLabels = actions.map { actionLabel(it) }
        var actionIdx = actions.indexOf(cur.action).coerceAtLeast(0)

        val actionControls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        fun refreshActionControls() {
            actionControls.removeAllViews()
            val a = live() ?: return
            when (a.action) {
                AnimationAction.TRANSLATE, AnimationAction.TRANSLATE_INVERSE -> {
                    addAnimAngleSlider(actionControls, a.moveAngleDeg, getString(R.string.anim_move_angle)) { v ->
                        live()?.moveAngleDeg = v
                        editor.save()
                    }
                    actionControls.addView(MaterialButton(this@MainActivity).apply {
                        text = getString(R.string.anim_move_distance_btn, a.moveDistancePx.toInt())
                        setOnClickListener {
                            showAnimNumberDialog(
                                getString(R.string.anim_move_distance_title),
                                a.moveDistancePx.toInt().toString()
                            ) { n ->
                                live()?.moveDistancePx = n.toFloat().coerceAtLeast(0f)
                                editor.save()
                                rebuildAnimationLayerCards()
                                rebuildEffectLayerCards()
                            }
                        }
                    })
                    addAnimSpeedAccel(actionControls, a)
                }
                AnimationAction.ZOOM_IN, AnimationAction.ZOOM_OUT -> {
                    val zoomRow = LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        setPadding(0, (8 * density).toInt(), 0, 0)
                    }
                    val valueTv = TextView(this@MainActivity).apply {
                        text = getString(R.string.anim_zoom_amount, a.zoomAmount.toInt())
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    }
                    zoomRow.addView(valueTv)
                    actionControls.addView(zoomRow)
                    val zoomSlider = com.google.android.material.slider.Slider(this@MainActivity).apply {
                        valueFrom = 0f
                        valueTo = 1000f
                        stepSize = 1f
                        value = a.zoomAmount.coerceIn(0f, 1000f)
                        addOnChangeListener { _, v, fromUser ->
                            if (!fromUser || loadingUI) return@addOnChangeListener
                            live()?.zoomAmount = v
                            valueTv.text = getString(R.string.anim_zoom_amount, v.toInt())
                            editor.save()
                        }
                    }
                    actionControls.addView(zoomSlider)
                    attachSliderResetButton(zoomSlider, valueTv, 100f) { v ->
                        live()?.zoomAmount = v
                        valueTv.text = getString(R.string.anim_zoom_amount, v.toInt())
                        editor.save()
                    }
                    addAnimSpeedAccel(actionControls, a)
                }
                AnimationAction.FADE_OUT, AnimationAction.FADE_IN -> {
                    actionControls.addView(MaterialButton(this@MainActivity).apply {
                        text = getString(R.string.anim_fade_duration_btn, a.fadeDurationMs)
                        setOnClickListener {
                            showAnimNumberDialog(
                                getString(R.string.anim_fade_duration_title),
                                a.fadeDurationMs.toString()
                            ) { n ->
                                live()?.fadeDurationMs = n.toLong().coerceAtLeast(0L)
                                editor.save()
                                rebuildAnimationLayerCards()
                                rebuildEffectLayerCards()
                            }
                        }
                    })
                }
                AnimationAction.ROTATE -> {
                    actionControls.addView(com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                        text = getString(R.string.anim_rotate_ccw)
                        isChecked = a.rotationCounterClockwise
                        setOnCheckedChangeListener { _, checked ->
                            if (loadingUI) return@setOnCheckedChangeListener
                            live()?.rotationCounterClockwise = checked
                            editor.save()
                        }
                    })
                    val reaction = live()?.reaction ?: AnimationReaction.DISABLED
                    val canClock = reaction == AnimationReaction.LOOP
                    if (canClock) {
                        actionControls.addView(com.google.android.material.checkbox.MaterialCheckBox(this@MainActivity).apply {
                            text = getString(R.string.anim_clock_rotation)
                            isChecked = a.clockRotation
                            setOnCheckedChangeListener { _, checked ->
                                if (loadingUI) return@setOnCheckedChangeListener
                                live()?.clockRotation = checked
                                editor.save()
                                rebuildAnimationLayerCards()
                                rebuildEffectLayerCards()
                            }
                        })
                        if (a.clockRotation) {
                            // Offset del 12:00
                            addAnimAngleSlider(
                                actionControls,
                                a.rotationDegrees,
                                getString(R.string.anim_clock_noon_offset),
                                defaultValue = 0f
                            ) { v ->
                                live()?.rotationDegrees = v
                                editor.save()
                            }
                            // Manecilla: Hora / Minutos / Segundos
                            actionControls.addView(TextView(this@MainActivity).apply {
                                text = getString(R.string.anim_clock_hand)
                                setPadding(0, (8 * density).toInt(), 0, (2 * density).toInt())
                            })
                            val handGroup = android.widget.RadioGroup(this@MainActivity).apply {
                                orientation = android.widget.RadioGroup.HORIZONTAL
                            }
                            val rbHour = com.google.android.material.radiobutton.MaterialRadioButton(this@MainActivity).apply {
                                text = getString(R.string.anim_clock_hand_hour)
                                id = View.generateViewId()
                            }
                            val rbMin = com.google.android.material.radiobutton.MaterialRadioButton(this@MainActivity).apply {
                                text = getString(R.string.anim_clock_hand_minute)
                                id = View.generateViewId()
                            }
                            val rbSec = com.google.android.material.radiobutton.MaterialRadioButton(this@MainActivity).apply {
                                text = getString(R.string.anim_clock_hand_second)
                                id = View.generateViewId()
                            }
                            handGroup.addView(rbHour)
                            handGroup.addView(rbMin)
                            handGroup.addView(rbSec)
                            when (a.clockHand) {
                                ClockHand.HOUR -> handGroup.check(rbHour.id)
                                ClockHand.MINUTE -> handGroup.check(rbMin.id)
                                ClockHand.SECOND -> handGroup.check(rbSec.id)
                            }
                            handGroup.setOnCheckedChangeListener { _, checkedId ->
                                if (loadingUI) return@setOnCheckedChangeListener
                                live()?.clockHand = when (checkedId) {
                                    rbMin.id -> ClockHand.MINUTE
                                    rbSec.id -> ClockHand.SECOND
                                    else -> ClockHand.HOUR
                                }
                                editor.save()
                            }
                            actionControls.addView(handGroup)
                            // Movimiento: paso a paso / continuo
                            actionControls.addView(TextView(this@MainActivity).apply {
                                text = getString(R.string.anim_clock_motion)
                                setPadding(0, (8 * density).toInt(), 0, (2 * density).toInt())
                            })
                            val motionGroup = android.widget.RadioGroup(this@MainActivity).apply {
                                orientation = android.widget.RadioGroup.HORIZONTAL
                            }
                            val rbStep = com.google.android.material.radiobutton.MaterialRadioButton(this@MainActivity).apply {
                                text = getString(R.string.anim_clock_motion_step)
                                id = View.generateViewId()
                            }
                            val rbCont = com.google.android.material.radiobutton.MaterialRadioButton(this@MainActivity).apply {
                                text = getString(R.string.anim_clock_motion_continuous)
                                id = View.generateViewId()
                            }
                            motionGroup.addView(rbStep)
                            motionGroup.addView(rbCont)
                            when (a.clockHandMotion) {
                                ClockHandMotion.STEP -> motionGroup.check(rbStep.id)
                                ClockHandMotion.CONTINUOUS -> motionGroup.check(rbCont.id)
                            }
                            motionGroup.setOnCheckedChangeListener { _, checkedId ->
                                if (loadingUI) return@setOnCheckedChangeListener
                                live()?.clockHandMotion = if (checkedId == rbStep.id) {
                                    ClockHandMotion.STEP
                                } else {
                                    ClockHandMotion.CONTINUOUS
                                }
                                editor.save()
                            }
                            actionControls.addView(motionGroup)
                            // Sin velocidad/aceleración: lo marca el reloj del sistema
                        } else {
                            addAnimAngleSlider(actionControls, a.rotationDegrees, getString(R.string.anim_rotate_degrees), defaultValue = 90f) { v ->
                                live()?.rotationDegrees = v
                                editor.save()
                            }
                            addAnimSpeedAccel(actionControls, a)
                        }
                    } else {
                        addAnimAngleSlider(actionControls, a.rotationDegrees, getString(R.string.anim_rotate_degrees), defaultValue = 90f) { v ->
                            live()?.rotationDegrees = v
                            editor.save()
                        }
                        addAnimSpeedAccel(actionControls, a)
                    }
                }
            }
        }

        container.addView(TextView(this).apply {
            text = getString(R.string.anim_label_action)
            setPadding(0, (10 * density).toInt(), 0, (2 * density).toInt())
        })
        container.addView(android.widget.AutoCompleteTextView(this).apply {
            setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, actionLabels))
            setText(actionLabels[actionIdx], false)
            isFocusable = false
            setOnClickListener { showDropDown() }
            setOnItemClickListener { _, _, pos, _ ->
                if (loadingUI) return@setOnItemClickListener
                actionIdx = pos
                live()?.action = actions[pos]
                editor.save()
                refreshActionControls()
            }
        })
        container.addView(actionControls)
        refreshActionControls()
    }

    private fun addAnimAngleSlider(
        parent: LinearLayout,
        initial: Float,
        label: String,
        defaultValue: Float = 0f,
        onChange: (Float) -> Unit
    ) {
        val density = resources.displayMetrics.density
        val valueRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, (8 * density).toInt(), 0, 0)
        }
        val valueTv = TextView(this).apply {
            text = "$label: ${initial.toInt()}°"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        valueRow.addView(valueTv)
        parent.addView(valueRow)
        val slider = com.google.android.material.slider.Slider(this).apply {
            valueFrom = 0f
            valueTo = 359f
            stepSize = 1f
            value = initial.coerceIn(0f, 359f)
            addOnChangeListener { _, v, fromUser ->
                if (!fromUser || loadingUI) return@addOnChangeListener
                valueTv.text = "$label: ${v.toInt()}°"
                onChange(v)
            }
        }
        parent.addView(slider)
        attachSliderResetButton(slider, valueTv, defaultValue) { v ->
            valueTv.text = "$label: ${v.toInt()}°"
            onChange(v)
        }
    }

    private fun addAnimSpeedAccel(parent: LinearLayout, a: AnimationLayer) {
        val density = resources.displayMetrics.density
        fun live(): AnimationLayer? =
            ProjectManager.getProject().animationLayers.find { it.id == a.id }

        val speedRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, (8 * density).toInt(), 0, 0)
        }
        val speedTv = TextView(this).apply {
            text = getString(R.string.anim_speed, String.format("%.2f", a.speed))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        speedRow.addView(speedTv)
        parent.addView(speedRow)
        val speedSlider = com.google.android.material.slider.Slider(this).apply {
            valueFrom = 0.01f
            valueTo = 5f
            stepSize = 0.01f
            value = a.speed.coerceIn(0.01f, 5f)
            addOnChangeListener { _, v, fromUser ->
                if (!fromUser || loadingUI) return@addOnChangeListener
                live()?.speed = v
                speedTv.text = getString(R.string.anim_speed, String.format("%.2f", v))
                editor.save()
            }
        }
        parent.addView(speedSlider)
        attachSliderResetButton(speedSlider, speedTv, 0.25f) { v ->
            live()?.speed = v
            speedTv.text = getString(R.string.anim_speed, String.format("%.2f", v))
            editor.save()
        }

        val accelRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, (8 * density).toInt(), 0, 0)
        }
        val accelTv = TextView(this).apply {
            text = getString(R.string.anim_accel, String.format("%.2f", a.acceleration))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        accelRow.addView(accelTv)
        parent.addView(accelRow)
        val accelSlider = com.google.android.material.slider.Slider(this).apply {
            valueFrom = 0f
            valueTo = 2f
            stepSize = 0.01f
            value = a.acceleration.coerceIn(0f, 2f)
            addOnChangeListener { _, v, fromUser ->
                if (!fromUser || loadingUI) return@addOnChangeListener
                live()?.acceleration = v
                accelTv.text = getString(R.string.anim_accel, String.format("%.2f", v))
                editor.save()
            }
        }
        parent.addView(accelSlider)
        attachSliderResetButton(accelSlider, accelTv, 0f) { v ->
            live()?.acceleration = v
            accelTv.text = getString(R.string.anim_accel, String.format("%.2f", v))
            editor.save()
        }
    }

    private fun showAnimNumberDialog(title: String, initial: String, onOk: (Int) -> Unit) {
        val input = android.widget.EditText(this).apply {
            setText(initial)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(input)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                val n = input.text.toString().toIntOrNull() ?: return@setPositiveButton
                onOk(n)
            }
            .show()
    }

    private fun insertAtCursor(edit: android.widget.EditText, text: String) {
        val start = edit.selectionStart.coerceAtLeast(0)
        val end = edit.selectionEnd.coerceAtLeast(0)
        val a = minOf(start, end)
        val b = maxOf(start, end)
        edit.editableText.replace(a, b, text)
        val pos = a + text.length
        edit.setSelection(pos.coerceAtMost(edit.text.length))
        edit.requestFocus()
    }

    private fun showAnimationFormulaDialog(layer: AnimationLayer) {
        FormulaEditorDialog.show(
            this,
            getString(R.string.anim_edit_formula),
            layer.formula
        ) { fx ->
            layer.formula = fx
            editor.save()
            rebuildAnimationLayerCards()
            rebuildEffectLayerCards()
        }
    }

    private fun addImageLayer() {
        val project = ProjectManager.getProject()
        LayerStack.ensure(project)
        val layer = ImageLayer().apply {
            // Sistema nuevo: centro = 0 (el default del modelo es 0.5 por compat JSON legacy)
            x = 0f
            y = 0f
        }
        project.imageLayers.add(layer)
        project.layerStack.add(layer.id)
        editor.save()
        rebuildImageLayerCards()
        notifyImageLayersChanged()
    }

    private fun removeImageLayer(layerId: String) {
        val project = ProjectManager.getProject()
        val layer = project.imageLayers.find { it.id == layerId } ?: return
        ImageStorage.deleteImage(this, layer.fileName)
        project.imageLayers.removeAll { it.id == layerId }
        project.layerStack.removeAll { it == layerId }
        LayerStack.ensure(project)
        editor.save()
        rebuildImageLayerCards()
        notifyImageLayersChanged(reloadTextures = true)
    }

    private fun rebuildImageLayerCards() {
        val container = findViewById<LinearLayout>(R.id.containerImageLayers)
        container.removeAllViews()
        val project = ProjectManager.getProject()
        LayerStack.ensure(project)

        project.imageLayers.forEachIndexed { index, layer ->
            val card = buildImageLayerCard(layer, index + 1)
            container.addView(card)
        }
        rebuildImageSoftStartRows()
        rebuildImageDelayStartRows()
    }

    private fun rebuildImageSoftStartRows() {
        val container = findViewById<LinearLayout>(R.id.containerImageFadeDurations)
            ?: return
        container.removeAllViews()
        val project = ProjectManager.getProject()
        val density = resources.displayMetrics.density

        project.imageLayers.forEachIndexed { index, layer ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (16 * density).toInt(), 0, 0)
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            texts.addView(TextView(this).apply {
                text = imageDisplayName(layer, index + 1)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            val valueTv = TextView(this).apply {
                text = "${layer.fadeDurationMs} ms"
                textSize = 14f
                setPadding(0, (2 * density).toInt(), 0, 0)
            }
            texts.addView(valueTv)
            row.addView(texts)
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = getString(R.string.edit_ellipsis)
                setOnClickListener {
                    showImageLayerFadeDialog(layer.id, valueTv)
                }
            })
            container.addView(row)
        }
    }

    private fun showImageLayerFadeDialog(layerId: String, valueTv: TextView) {
        val project = ProjectManager.getProject()
        val layer = project.imageLayers.find { it.id == layerId } ?: return
        val input = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(layer.fadeDurationMs.toString())
            selectAll()
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 0, 48, 0)
            addView(input)
        }
        val idx = project.imageLayers.indexOfFirst { it.id == layerId }
        val titleName = if (idx >= 0) imageDisplayName(layer, idx + 1) else layerId
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.soft_start_named_title, titleName))
            .setMessage("Duración del fade en milisegundos.")
            .setView(box)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                val value = input.text.toString().toLongOrNull()
                if (value == null || value < 0L) {
                    Toast.makeText(this, getString(R.string.invalid_value_toast), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                layer.fadeDurationMs = value
                valueTv.text = "$value ms"
                editor.save()
                notifyImageLayersChanged()
            }
            .show()
    }

    private fun rebuildImageDelayStartRows() {
        val container = findViewById<LinearLayout>(R.id.containerImageDelayStarts) ?: return
        container.removeAllViews()
        val project = ProjectManager.getProject()
        val density = resources.displayMetrics.density
        project.imageLayers.forEachIndexed { index, layer ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (16 * density).toInt(), 0, 0)
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            texts.addView(TextView(this).apply {
                text = imageDisplayName(layer, index + 1)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            val valueTv = TextView(this).apply {
                text = "${layer.delayStartMs} ms"
                textSize = 14f
                setPadding(0, (2 * density).toInt(), 0, 0)
            }
            texts.addView(valueTv)
            row.addView(texts)
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = getString(R.string.edit_ellipsis)
                setOnClickListener {
                    showImageLayerDelayDialog(layer.id, valueTv)
                }
            })
            container.addView(row)
        }
    }

    private fun showImageLayerDelayDialog(layerId: String, valueTv: TextView) {
        val project = ProjectManager.getProject()
        val layer = project.imageLayers.find { it.id == layerId } ?: return
        val input = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(layer.delayStartMs.toString())
            selectAll()
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 0, 48, 0)
            addView(input)
        }
        val idx = project.imageLayers.indexOfFirst { it.id == layerId }
        val titleName = if (idx >= 0) imageDisplayName(layer, idx + 1) else layerId
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delay_start_named_title, titleName))
            .setMessage(getString(R.string.delay_before_soft_message))
            .setView(box)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                val value = input.text.toString().toLongOrNull()
                if (value == null || value < 0L) {
                    Toast.makeText(this, getString(R.string.invalid_value_toast), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                layer.delayStartMs = value
                valueTv.text = "$value ms"
                editor.save()
                notifyImageLayersChanged()
            }
            .show()
    }


    private fun rebuildWidgetSoftStartRows() {
        val container = findViewById<LinearLayout>(R.id.containerWidgetFadeDurations)
            ?: return
        container.removeAllViews()
        val project = ProjectManager.getProject()
        val density = resources.displayMetrics.density
        project.widgetLayers.forEachIndexed { index, layer ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (16 * density).toInt(), 0, 0)
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            texts.addView(TextView(this).apply {
                text = widgetDisplayName(layer, index + 1)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            val valueTv = TextView(this).apply {
                text = "${layer.fadeDurationMs} ms"
                textSize = 14f
                setPadding(0, (2 * density).toInt(), 0, 0)
            }
            texts.addView(valueTv)
            row.addView(texts)
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = getString(R.string.edit_ellipsis)
                setOnClickListener {
                    showWidgetLayerFadeDialog(layer.id, valueTv)
                }
            })
            container.addView(row)
        }
    }

    private fun showWidgetLayerFadeDialog(layerId: String, valueTv: TextView) {
        val project = ProjectManager.getProject()
        val layer = project.widgetLayers.find { it.id == layerId } ?: return
        val idx = project.widgetLayers.indexOfFirst { it.id == layerId }
        val titleName = if (idx >= 0) widgetDisplayName(layer, idx + 1) else layerId
        val input = android.widget.EditText(this).apply {
            setText(layer.fadeDurationMs.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.soft_start_named_title, titleName))
            .setMessage("Duración del fade-in en milisegundos.")
            .setView(input)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                val value = input.text.toString().toLongOrNull()?.coerceAtLeast(0L) ?: return@setPositiveButton
                layer.fadeDurationMs = value
                valueTv.text = "$value ms"
                editor.save()
                notifyWidgetLayersChanged()
            }
            .show()
    }

    private fun rebuildWidgetDelayStartRows() {
        val container = findViewById<LinearLayout>(R.id.containerWidgetDelayStarts)
            ?: return
        container.removeAllViews()
        val project = ProjectManager.getProject()
        val density = resources.displayMetrics.density
        project.widgetLayers.forEachIndexed { index, layer ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (16 * density).toInt(), 0, 0)
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            texts.addView(TextView(this).apply {
                text = widgetDisplayName(layer, index + 1)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            val valueTv = TextView(this).apply {
                text = "${layer.delayStartMs} ms"
                textSize = 14f
                setPadding(0, (2 * density).toInt(), 0, 0)
            }
            texts.addView(valueTv)
            row.addView(texts)
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = getString(R.string.edit_ellipsis)
                setOnClickListener {
                    showWidgetLayerDelayDialog(layer.id, valueTv)
                }
            })
            container.addView(row)
        }
    }

    private fun showWidgetLayerDelayDialog(layerId: String, valueTv: TextView) {
        val project = ProjectManager.getProject()
        val layer = project.widgetLayers.find { it.id == layerId } ?: return
        val idx = project.widgetLayers.indexOfFirst { it.id == layerId } + 1
        val input = android.widget.EditText(this).apply {
            setText(layer.delayStartMs.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delay_start_named_title, 
                if (idx >= 1) widgetDisplayName(layer, idx) else layerId))
            .setMessage(getString(R.string.delay_before_soft_message))
            .setView(input)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                val value = input.text.toString().toLongOrNull()?.coerceAtLeast(0L) ?: return@setPositiveButton
                layer.delayStartMs = value
                valueTv.text = "$value ms"
                editor.save()
                notifyWidgetLayersChanged()
            }
            .show()
    }


    private fun buildImageLayerCard(
        layer: ImageLayer,
        displayIndex: Int
    ): View {
        val density = resources.displayMetrics.density
        val pad = (12 * density).toInt()
        val layerId = layer.id
        fun liveLayer(): ImageLayer? =
            ProjectManager.getProject().imageLayers.find { it.id == layerId }

        val card = com.google.android.material.card.MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (8 * density).toInt() }
            radius = 16 * density
            cardElevation = 4 * density
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        // Título (tocar para renombrar)
        val titleTv = TextView(this).apply {
            text = imageDisplayName(layer, displayIndex)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, (2 * density).toInt(), 0, (2 * density).toInt())
            // Aspecto de campo editable
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0x18FFFFFF)
                cornerRadius = 8 * density
                setStroke((1 * density).toInt().coerceAtLeast(1), 0x55FFFFFF)
            }
            setPadding((10 * density).toInt(), (8 * density).toInt(), (10 * density).toInt(), (8 * density).toInt())
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val liveLayer = ProjectManager.getProject().imageLayers.find { it.id == layerId } ?: return@setOnClickListener
                showRenameLayerDialog(
                    liveLayer.customName,
                    getString(R.string.pics_layer_title, displayIndex)
                ) { name ->
                    liveLayer.customName = name
                    text = imageDisplayName(liveLayer, displayIndex)
                    editor.save()
                    rebuildAnimationLayerCards()
                    rebuildEffectLayerCards()
                    rebuildImageSoftStartRows()
                    rebuildImageDelayStartRows()
                }
            }
        }
        root.addView(titleTv)

        // Botones cargar / eliminar
        val rowBtns = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, pad, 0, 0)
        }
        val btnLoad = com.google.android.material.button.MaterialButton(this).apply {
            text = getString(R.string.pics_load_image)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = (6 * density).toInt()
            }
            setOnClickListener {
                pendingImageLayerId = layerId
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                        "image/png", "image/jpeg", "image/jpg", "image/webp",
                        "image/gif", "image/bmp", "image/*"
                    ))
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(
                    Intent.createChooser(intent, getString(R.string.pics_select_image)),
                    REQUEST_IMAGE_LAYER
                )
            }
        }
        val btnDel = com.google.android.material.button.MaterialButton(this).apply {
            text = getString(R.string.pics_delete_layer)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = (6 * density).toInt()
            }
            setBackgroundColor(0xFFB00020.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener { removeImageLayer(layerId) }
        }
        rowBtns.addView(btnLoad)
        rowBtns.addView(btnDel)
        root.addView(rowBtns)

        // Imagen por fórmula (p. ej. $mi(cover)$)
        val btnFormula = com.google.android.material.button.MaterialButton(
            this,
            null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = getString(R.string.pics_image_formula)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (6 * density).toInt() }
            setOnClickListener {
                val current = liveLayer()?.imageFormula.orEmpty().ifBlank { "\$mi(cover)\$" }
                FormulaEditorDialog.show(
                    this@MainActivity,
                    getString(R.string.pics_image_formula),
                    current
                ) { result ->
                    val live = liveLayer() ?: return@show
                    live.imageFormula = result.trim()
                    if (live.imageFormula.isNotBlank()) {
                        FormulaImageCache.requestRefresh(
                            this@MainActivity,
                            live.id,
                            live.imageFormula
                        )
                    } else {
                        FormulaImageCache.clearLayer(this@MainActivity, live.id)
                    }
                    editor.save()
                    notifyImageLayersChanged(reloadTextures = true)
                    rebuildImageLayerCards()
                }
            }
        }
        root.addView(btnFormula)

        // Archivo actual / fórmula
        val sourceLabel = when {
            layer.imageFormula.isNotBlank() ->
                getString(R.string.pics_formula_label, layer.imageFormula)
            else ->
                getString(R.string.pics_file_label, layer.fileName ?: getString(R.string.pics_file_none))
        }
        root.addView(TextView(this).apply {
            text = sourceLabel
            textSize = 12f
            setPadding(0, (8 * density).toInt(), 0, 0)
            tag = "file_${layer.id}"
        })

        // Igual que Video-OL / Widgets-OL: destildado = visible en bloqueo
        root.addView(com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            text = getString(R.string.disable_on_lockscreen)
            isChecked = layer.disableOnLockScreen
            setPadding(0, (8 * density).toInt(), 0, 0)
            setOnCheckedChangeListener { _, checked ->
                if (loadingUI) return@setOnCheckedChangeListener
                liveLayer()?.disableOnLockScreen = checked
                editor.save()
                notifyImageLayersChanged()
            }
        })

        val cbLauncherFadeOut = com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            text = getString(R.string.enable_launcher_fade_out)
            isChecked = layer.enableLauncherFadeOut
            visibility = if (layer.disableOnLauncher) View.VISIBLE else View.GONE
            setPadding((16 * density).toInt(), (2 * density).toInt(), 0, 0)
            setOnCheckedChangeListener { _, checked ->
                if (loadingUI) return@setOnCheckedChangeListener
                liveLayer()?.enableLauncherFadeOut = checked
                editor.save()
                notifyImageLayersChanged()
            }
        }

        root.addView(com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            text = getString(R.string.disable_on_launcher)
            isChecked = layer.disableOnLauncher
            setPadding(0, (4 * density).toInt(), 0, 0)
            setOnCheckedChangeListener { _, checked ->
                if (loadingUI) return@setOnCheckedChangeListener
                liveLayer()?.disableOnLauncher = checked
                if (!checked) {
                    liveLayer()?.enableLauncherFadeOut = false
                    cbLauncherFadeOut.isChecked = false
                }
                cbLauncherFadeOut.visibility = if (checked) View.VISIBLE else View.GONE
                editor.save()
                notifyImageLayersChanged()
            }
        })
        root.addView(cbLauncherFadeOut)

        // Ubicación en el stack de capas
        val btnPos = com.google.android.material.button.MaterialButton(this).apply {
            text = getString(R.string.pics_select_layer_pos)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = pad }
            setOnClickListener { showLayerPositionDialog(layerId) }
        }
        root.addView(btnPos)

        fun addSliderRow(
            title: String,
            valueFrom: Float,
            valueTo: Float,
            value: Float,
            defaultValue: Float,
            format: (Float) -> String,
            onChange: (Float) -> Unit
        ) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, (10 * density).toInt(), 0, 0)
            }
            row.addView(TextView(this).apply {
                text = title
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            val valueTv = TextView(this).apply { text = format(value) }
            row.addView(valueTv)
            root.addView(row)
            val slider = com.google.android.material.slider.Slider(this).apply {
                this.valueFrom = valueFrom
                this.valueTo = valueTo
                stepSize = 1f
                this.value = value.coerceIn(valueFrom, valueTo)
                addOnChangeListener { _, v, fromUser ->
                    valueTv.text = format(v)
                    if (fromUser && !loadingUI) {
                        onChange(v)
                        editor.save()
                        notifyImageLayersChanged()
                    }
                }
            }
            root.addView(slider)
            attachSliderResetButton(slider, valueTv, defaultValue) { v ->
                valueTv.text = format(v)
                onChange(v)
                editor.save()
                notifyImageLayersChanged()
            }
        }

        addSliderRow(getString(R.string.label_transparency), 0f, 100f, layer.opacity * 100f, 100f, { "${it.toInt()} %" }) {
            liveLayer()?.opacity = it / 100f
        }
        addSliderRow(getString(R.string.label_pos_x), -300f, 300f, PositionCoords.forSlider(layer.x), 0f, { it.toInt().toString() }) {
            liveLayer()?.x = it
        }
        addSliderRow(getString(R.string.label_pos_y), -300f, 300f, PositionCoords.forSlider(layer.y), 0f, { it.toInt().toString() }) {
            liveLayer()?.y = it
        }
        addSliderRow(getString(R.string.label_zoom), 10f, 800f, (layer.zoom * 100f).coerceIn(10f, 800f), 100f, { "${it.toInt()} %" }) {
            liveLayer()?.zoom = it / 100f
        }
        addSliderRow(getString(R.string.label_rotation), -180f, 180f, layer.rotation.coerceIn(-180f, 180f), 0f, { "${it.toInt()}°" }) {
            liveLayer()?.rotation = it
        }

        card.addView(root)
        return card
    }

    /**
     * @param reloadTextures true solo si cambió un archivo de imagen (carga/borrado).
     *        Cambios de orden/opacidad/posición no deben recargar texturas GL
     *        (eso a veces congelaba el preview).
     */
    private fun notifyImageLayersChanged(reloadTextures: Boolean = false) {
        if (reloadTextures) {
            findViewById<WallpaperPreviewView>(R.id.previewView).post {
                findViewById<WallpaperPreviewView>(R.id.previewView).reloadImageLayers()
            }
        }
        // El orden vive en ProjectManager.layerStack y se lee cada frame
        updatePreviewProject()
    }


    private fun showLayerPositionDialog(layerId: String) {
        val project = ProjectManager.getProject()
        LayerStack.ensure(project)
        val working = project.layerStack.toMutableList()

        val density = resources.displayMetrics.density
        val pad = (20 * density).toInt()
        // Altura máxima de la lista (~40 % de pantalla) para que Subir/Bajar queden siempre visibles
        val maxListH = (resources.displayMetrics.heightPixels * 0.40f).toInt().coerceAtLeast((200 * density).toInt())

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad / 2, pad, pad / 2)
        }

        val note = TextView(this).apply {
            text = getString(R.string.pics_layer_pos_note)
            textSize = 13f
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        container.addView(note)

        val listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt())
        }

        val scroll = object : android.widget.ScrollView(this) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val hSpec = View.MeasureSpec.makeMeasureSpec(maxListH, View.MeasureSpec.AT_MOST)
                super.onMeasure(widthMeasureSpec, hSpec)
            }
        }.apply {
            isFillViewport = false
            isVerticalScrollBarEnabled = true
            addView(
                listBox,
                android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }
        container.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        fun scrollToCurrent() {
            val idx = working.indexOf(layerId)
            if (idx < 0) return
            scroll.post {
                if (idx >= listBox.childCount) return@post
                val child = listBox.getChildAt(idx) ?: return@post
                // Centrar aproximadamente la fila actual en el viewport
                val targetY = (child.top - (scroll.height - child.height) / 2).coerceAtLeast(0)
                scroll.smoothScrollTo(0, targetY)
            }
        }

        fun refreshList() {
            listBox.removeAllViews()
            for (id in working) {
                val label = LayerStack.label(this, id, project)
                val tv = TextView(this).apply {
                    text = label
                    textSize = 16f
                    setPadding(0, (6 * density).toInt(), 0, (6 * density).toInt())
                    if (id == layerId) {
                        setTextColor(0xFFD32F2F.toInt())
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        text = getString(R.string.pics_layer_current, label)
                    }
                }
                listBox.addView(tv)
            }
            scrollToCurrent()
        }
        refreshList()

        // Botones Material 3 siempre debajo del scroll (siempre visibles)
        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER
            setPadding(0, (16 * density).toInt(), 0, (4 * density).toInt())
        }

        fun iconMoveButton(
            iconRes: Int,
            label: String,
            contentDesc: String,
            onClick: () -> Unit
        ): MaterialButton {
            return MaterialButton(
                this,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                this.icon = androidx.core.content.ContextCompat.getDrawable(
                    this@MainActivity,
                    iconRes
                )
                this.text = label
                contentDescription = contentDesc
                iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
                iconPadding = (6 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginStart = (4 * density).toInt()
                    marginEnd = (4 * density).toInt()
                }
                setOnClickListener { onClick() }
            }
        }

        val btnUp = iconMoveButton(
            R.drawable.ic_arrow_upward_24,
            getString(R.string.pics_move_up),
            getString(R.string.pics_move_up_cd)
        ) {
            val i = working.indexOf(layerId)
            if (i > 0) {
                working.removeAt(i)
                working.add(i - 1, layerId)
                refreshList()
            }
        }
        val btnDown = iconMoveButton(
            R.drawable.ic_arrow_downward_24,
            getString(R.string.pics_move_down),
            getString(R.string.pics_move_down_cd)
        ) {
            val i = working.indexOf(layerId)
            if (i >= 0 && i < working.lastIndex) {
                working.removeAt(i)
                working.add(i + 1, layerId)
                refreshList()
            }
        }
        btnRow.addView(btnUp)
        btnRow.addView(btnDown)
        container.addView(btnRow)

        val imgIdx = project.imageLayers.indexOfFirst { it.id == layerId }
        val wdgIdx = project.widgetLayers.indexOfFirst { it.id == layerId }
        val title = when {
            imgIdx >= 0 -> {
                val name = imageDisplayName(project.imageLayers[imgIdx], imgIdx + 1)
                getString(R.string.layer_pos_title_named, name)
            }
            wdgIdx >= 0 -> {
                val name = widgetDisplayName(project.widgetLayers[wdgIdx], wdgIdx + 1)
                getString(R.string.layer_pos_title_named, name)
            }
            else -> getString(R.string.pics_select_layer_pos)
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                project.layerStack.clear()
                project.layerStack.addAll(working)
                // Mantener coherencia VOL/CLOCK con el switch actual
                LayerStack.syncClockVolOrder(
                    project.layerStack,
                    project.clock.behindVideoOverlay
                )
                editor.save()
                notifyImageLayersChanged()
                notifyWidgetLayersChanged()
                Toast.makeText(this, getString(R.string.pics_order_updated), Toast.LENGTH_SHORT).show()
            }
            .show()
    }


    private fun setupSettingsTab() {
        findViewById<MaterialButton>(R.id.buttonLanguages).setOnClickListener {
            showLanguageDialog()
        }
        findViewById<MaterialButton>(R.id.buttonClearFonts).setOnClickListener {
            confirmClearUnusedFonts()
        }
        findViewById<MaterialButton>(R.id.buttonAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
        setupMusicSettingsUi()
    }

    private fun setupMusicSettingsUi() {
        refreshMusicSettingsLabels()
        findViewById<MaterialButton>(R.id.buttonMusicNotificationAccess).setOnClickListener {
            try {
                startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
            } catch (_: Exception) {
                try {
                    startActivity(Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                } catch (_: Exception) {
                    android.widget.Toast.makeText(
                        this,
                        R.string.settings_music_open_settings_failed,
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        findViewById<MaterialButton>(R.id.buttonMusicPreferredPlayer).setOnClickListener {
            showPreferredMusicPlayerDialog()
        }
    }

    private fun refreshMusicSettingsLabels() {
        val statusTv = findViewById<TextView>(R.id.textMusicAccessStatus) ?: return
        val enabled = MusicInfoProvider.isNotificationAccessEnabled(this)
        statusTv.text = getString(
            if (enabled) R.string.settings_music_access_on
            else R.string.settings_music_access_off
        )
        val pref = MusicInfoProvider.getPreferredPackage(this)
        val prefTv = findViewById<TextView>(R.id.textMusicPreferredPlayer)
        prefTv?.text = if (pref.isBlank()) {
            getString(R.string.settings_music_player_auto)
        } else {
            try {
                val pm = packageManager
                val appInfo = pm.getApplicationInfo(pref, 0)
                pm.getApplicationLabel(appInfo).toString() + " ($pref)"
            } catch (_: Exception) {
                pref
            }
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            if (::panelSettings.isInitialized && panelSettings.visibility == View.VISIBLE) {
                refreshMusicSettingsLabels()
            }
        } catch (_: Exception) {
        }
        try {
            MusicInfoProvider.refresh(this)
        } catch (_: Exception) {
        }
        try {
            SharedGlobalsStore.syncFromShared()
            SharedGlobalsStore.evaluateAssignmentFormulas(this)
            if (::panelGlobals.isInitialized) {
                rebuildGlobalVarCards()
            }
        } catch (_: Exception) {
        }
        startGlobalsTicker()
    }

    override fun onPause() {
        stopGlobalsTicker()
        super.onPause()
    }

    private var globalsTicker: Runnable? = null

    private fun startGlobalsTicker() {
        stopGlobalsTicker()
        val r = object : Runnable {
            override fun run() {
                try {
                    SharedGlobalsStore.evaluateAssignmentFormulas(this@MainActivity)
                    if (::panelGlobals.isInitialized && panelGlobals.visibility == View.VISIBLE) {
                        rebuildGlobalVarCards()
                    }
                } catch (_: Exception) {
                }
                panelVideo.postDelayed(this, 1500L)
            }
        }
        globalsTicker = r
        panelVideo.postDelayed(r, 1500L)
    }

    private fun stopGlobalsTicker() {
        globalsTicker?.let { runCatching { panelVideo.removeCallbacks(it) } }
        globalsTicker = null
    }

    private fun showPreferredMusicPlayerDialog() {
        data class Item(val label: String, val pkg: String)
        val items = mutableListOf(Item(getString(R.string.settings_music_player_auto), ""))
        // Paquetes comunes + el actual detectado
        val known = linkedSetOf(
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "com.google.android.music",
            "com.amazon.mp3",
            "com.apple.android.music",
            "com.soundcloud.android",
            "deezer.android.app",
            "com.aspiro.tidal",
            "com.sec.android.app.music",
            "com.miui.player",
            "com.maxmpz.audioplayer",
            "com.vanced.android.youtube.music"
        )
        MusicInfoProvider.refresh(this)
        val current = MusicInfoProvider.get().packageName
        if (current.isNotBlank()) known.add(current)
        val pm = packageManager
        for (pkg in known) {
            try {
                val info = pm.getApplicationInfo(pkg, 0)
                val label = pm.getApplicationLabel(info).toString()
                items += Item(label, pkg)
            } catch (_: Exception) {
            }
        }
        val labels = items.map { it.label }.toTypedArray()
        val currentPref = MusicInfoProvider.getPreferredPackage(this)
        val checked = items.indexOfFirst { it.pkg == currentPref }.coerceAtLeast(0)
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.settings_music_preferred_player)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                MusicInfoProvider.setPreferredPackage(this, items[which].pkg)
                refreshMusicSettingsLabels()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showLanguageDialog() {
        val options = LocaleHelper.SUPPORTED
        val languages = options.map { it.label }.toTypedArray()
        val tags = options.map { it.tag }.toTypedArray()
        val current = LocaleHelper.getLanguage(this)
        val checked = tags.indexOf(current).let { if (it >= 0) it else tags.indexOf(LocaleHelper.LANG_ES) }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.settings_language_dialog_title)
            .setSingleChoiceItems(languages, checked) { dialog, which ->
                val selected = tags[which]
                if (selected != LocaleHelper.getLanguage(this)) {
                    LocaleHelper.setLanguage(this, selected)
                    android.widget.Toast.makeText(
                        this,
                        R.string.language_changed,
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    recreate()
                }
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun setupProjectTab() {

        // BOTON DE GUARDAR
        
        findViewById<MaterialButton>(
            R.id.buttonSave
        ).setOnClickListener {
    
            saveClockSettings()
    
            refreshPreview()
    
            editor.save()
        }
        
        // BOTON DE SELECCIONAR PROYECTO (galería GitHub)

        findViewById<MaterialButton>(
            R.id.buttonSelectProject
        ).setOnClickListener {

            startActivityForResult(
                Intent(
                    this,
                    ProjectGalleryActivity::class.java
                ),
                FilePicker.REQUEST_GALLERY_PROJECT
            )
        }

        // BOTON DE IMPORTAR PROYECTO
    
        findViewById<MaterialButton>(
            R.id.buttonImportProject
        ).setOnClickListener {
    
            val intent = Intent(
                Intent.ACTION_OPEN_DOCUMENT
            )
            
            intent.addCategory(
                Intent.CATEGORY_OPENABLE
            )
            
            intent.type = "application/zip"
            
            startActivityForResult(
                intent,
                FilePicker.REQUEST_IMPORT_PROJECT
            )
    
        }
        
        // BOTON DE EXPORTAR PROYECTO
    
        findViewById<MaterialButton>(
            R.id.buttonExportProject
        ).setOnClickListener {
        
            findViewById<WallpaperPreviewView>(
                R.id.previewView
            ).capturePreview {
        
                exportPreviewBitmap = it
        
                val intent =
                    Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
        
                        addCategory(Intent.CATEGORY_OPENABLE)
        
                        type = "application/zip"
        
                        putExtra(
                            Intent.EXTRA_TITLE,
                            "RomasterProject.zip"
                        )
        
                    }
        
                startActivityForResult(
                    intent,
                    FilePicker.REQUEST_EXPORT_PROJECT
                )
        
            }
        
        }
        
        // BOTON DE PROYECTO NUEVO / FACTORY RESET
    
        findViewById<MaterialButton>(
            R.id.buttonNewProject
        ).setOnClickListener {

            // Limpiar clips de reversa del proyecto anterior
            ReverseVideoProcessor.clearAll(this)
            ImageStorage.clearAll(this)
            
            ProjectManager.resetProject()
        
            StorageManager.saveProject(
                this,
                ProjectManager.getProject()
            )
        
            reloadProjectUI()
        
            findViewById<WallpaperPreviewView>(
                R.id.previewView
            ).reloadPlayers()
        
        }

    }
    
    private fun setupButtons() {
        //Vacío, para futuros usos
    }
    
    private fun setupColorButtons() {

        findViewById<MaterialButton>(
            R.id.buttonClockColor
        ).setOnClickListener {
    
            ColorPickerDialog.show(
    
                this,
    
                clockColorHex
    
            ) { hex ->
    
                clockColorHex = hex
    
                updateClockColorUI()
    
                updatePreviewProject()
            }
        }
    
        findViewById<MaterialButton>(
            R.id.buttonDateColor
        ).setOnClickListener {
    
            ColorPickerDialog.show(
    
                this,
    
                dateColorHex
    
            ) { hex ->
    
                dateColorHex = hex
    
                updateDateColorUI()
    
                updatePreviewProject()
            }
        }

        findViewById<MaterialButton>(
            R.id.buttonClockBorderColor
        ).setOnClickListener {
            ColorPickerDialog.show(
                this,
                clockBorderColorHex
            ) { hex ->
                clockBorderColorHex = hex
                updateClockBorderColorUI()
                updatePreviewProject()
            }
        }

        findViewById<MaterialButton>(
            R.id.buttonDateBorderColor
        ).setOnClickListener {
            ColorPickerDialog.show(
                this,
                dateBorderColorHex
            ) { hex ->
                dateBorderColorHex = hex
                updateDateBorderColorUI()
                updatePreviewProject()
            }
        }

        findViewById<MaterialButton>(R.id.buttonMinutesColor).setOnClickListener {
            ColorPickerDialog.show(this, minutesColorHex) { hex ->
                minutesColorHex = hex
                updateMinutesColorUI()
                updatePreviewProject()
            }
        }

        findViewById<MaterialButton>(R.id.buttonColonColor).setOnClickListener {
            ColorPickerDialog.show(this, colonColorHex) { hex ->
                colonColorHex = hex
                updateColonColorUI()
                updatePreviewProject()
            }
        }

        findViewById<MaterialButton>(R.id.buttonSecondsColor).setOnClickListener {
            ColorPickerDialog.show(this, secondsColorHex) { hex ->
                secondsColorHex = hex
                updateSecondsColorUI()
                updatePreviewProject()
            }
        }

        findViewById<MaterialButton>(R.id.buttonAmPmColor).setOnClickListener {
            ColorPickerDialog.show(this, amPmColorHex) { hex ->
                amPmColorHex = hex
                updateAmPmColorUI()
                updatePreviewProject()
            }
        }

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockMulticolor
        ).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            val vis = if (checked) android.view.View.VISIBLE else android.view.View.GONE
            findViewById<android.view.View>(R.id.layoutMinutesColorSection).visibility = vis
            findViewById<android.view.View>(R.id.layoutColonColorSection).visibility = vis
            updatePreviewProject()
        }
    }
    
    private fun updateClockColorUI() {

        findViewById<View>(
            R.id.viewClockColor
        ).setBackgroundColor(
            Color.parseColor(clockColorHex)
        )
    
        findViewById<TextView>(
            R.id.textClockColor
        ).text =
            clockColorHex
    }
    
    private fun updateDateColorUI() {

        findViewById<View>(
            R.id.viewDateColor
        ).setBackgroundColor(
            Color.parseColor(dateColorHex)
        )
    
        findViewById<TextView>(
            R.id.textDateColor
        ).text =
            dateColorHex
    }

    private fun updateMinutesColorUI() {
        findViewById<View>(R.id.viewMinutesColor).setBackgroundColor(
            Color.parseColor(minutesColorHex)
        )
        findViewById<TextView>(R.id.textMinutesColor).text = minutesColorHex
    }

    private fun updateColonColorUI() {
        findViewById<View>(R.id.viewColonColor).setBackgroundColor(
            Color.parseColor(colonColorHex)
        )
        findViewById<TextView>(R.id.textColonColor).text = colonColorHex
    }

    private fun updateSecondsColorUI() {
        findViewById<View>(R.id.viewSecondsColor).setBackgroundColor(
            Color.parseColor(secondsColorHex)
        )
        findViewById<TextView>(R.id.textSecondsColor).text = secondsColorHex
    }

    private fun updateAmPmColorUI() {
        findViewById<View>(R.id.viewAmPmColor).setBackgroundColor(
            Color.parseColor(amPmColorHex)
        )
        findViewById<TextView>(R.id.textAmPmColor).text = amPmColorHex
    }

    private fun updateMulticolorVisibility(enabled: Boolean) {
        val vis = if (enabled) android.view.View.VISIBLE else android.view.View.GONE
        findViewById<android.view.View>(R.id.layoutMinutesColorSection).visibility = vis
        findViewById<android.view.View>(R.id.layoutColonColorSection).visibility = vis
    }

    private fun updateClockBorderColorUI() {
        findViewById<View>(
            R.id.viewClockBorderColor
        ).setBackgroundColor(
            Color.parseColor(clockBorderColorHex)
        )
        findViewById<TextView>(
            R.id.textClockBorderColor
        ).text = clockBorderColorHex
    }

    private fun updateDateBorderColorUI() {
        findViewById<View>(
            R.id.viewDateBorderColor
        ).setBackgroundColor(
            Color.parseColor(dateBorderColorHex)
        )
        findViewById<TextView>(
            R.id.textDateBorderColor
        ).text = dateBorderColorHex
    }
    
    private fun setupMaterialSliders() {

        setupClockSliders()
    
        setupVideoSliders()
    
        setupOverlaySliders()
    }
    
    private fun setupClockSliders() {

        // Defaults = valores iniciales del layout / primer arranque
        connectSlider(R.id.sliderClockSize, R.id.textClockSizeValue, 64f)
        connectSlider(R.id.sliderClockVerticalDeform, R.id.textClockVerticalDeform, 0f)
        connectSlider(R.id.sliderDateSize, R.id.textDateSizeValue, 64f)
        connectSlider(R.id.sliderDateVerticalDeform, R.id.textDateVerticalDeform, 0f)
        connectSlider(R.id.sliderClockBorderWidth, R.id.textClockBorderWidth, 0f)
        connectSlider(R.id.sliderClockCrystalBlur, R.id.textClockCrystalBlur, 12f)
        connectSlider(R.id.sliderClockReflectionOpacity, R.id.textClockReflectionOpacity, 45f)
        connectSlider(R.id.sliderClockReflectionGap, R.id.textClockReflectionGap, 0f)
        connectSlider(R.id.sliderClockReflectionAmount, R.id.textClockReflectionAmount, 100f)
        connectSlider(R.id.sliderVerticalHhMmGap, R.id.textVerticalHhMmGap, 400f)
        connectSlider(R.id.sliderClockBevelAngle, R.id.textClockBevelAngle, 315f)
        connectSlider(R.id.sliderClockBevelStrength, R.id.textClockBevelStrength, 40f)
        connectSlider(R.id.sliderDateBorderWidth, R.id.textDateBorderWidth, 0f)
        connectSlider(R.id.sliderFontWidth, R.id.textFontWidth, 100f)
        connectSlider(R.id.sliderFontWeight, R.id.textFontWeight, 400f)
        connectSlider(R.id.sliderFontOpticalSize, R.id.textFontOpticalSize, 28f)
        connectSlider(R.id.sliderFontGrade, R.id.textFontGrade, 0f)
        connectSlider(R.id.sliderFontSlant, R.id.textFontSlant, 0f)
        connectSlider(R.id.sliderFontXopq, R.id.textFontXopq, 96f)
        connectSlider(R.id.sliderFontYopq, R.id.textFontYopq, 79f)
        connectSlider(R.id.sliderFontXtra, R.id.textFontXtra, 468f)
        connectSlider(R.id.sliderFontYtuc, R.id.textFontYtuc, 712f)
        connectSlider(R.id.sliderFontYtlc, R.id.textFontYtlc, 514f)
        connectSlider(R.id.sliderFontYtas, R.id.textFontYtas, 750f)
        connectSlider(R.id.sliderFontYtde, R.id.textFontYtde, -203f)
        connectSlider(R.id.sliderFontYtfi, R.id.textFontYtfi, 738f)
        connectSlider(R.id.sliderX, R.id.textXValue, 0f)
        connectSlider(R.id.sliderY, R.id.textYValue, 0f)

        setupFontVariationsInfoButton()
        setupExpandableClockCards()
    }

    /**
     * Cards colapsables del tab Clock-OL.
     * Estado inicial: oculto → botón "mostrar [+]".
     */
    private fun setupExpandableClockCards() {
        bindExpandToggle(R.id.buttonExpandTimeFormat, R.id.contentTimeFormat)
        bindExpandToggle(R.id.buttonExpandDateFormat, R.id.contentDateFormat)
        bindExpandToggle(R.id.buttonExpandFontVariations, R.id.contentFontVariations)
    }

    private fun updateVerticalHhMmGapVisibility() {
        val vertical = findViewById<RadioGroup>(R.id.radioTimeFormat)
            .checkedRadioButtonId == R.id.radioHHMMVertical
        findViewById<android.view.View>(R.id.rowVerticalHhMmGap).visibility =
            if (vertical) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun bindExpandToggle(buttonId: Int, contentId: Int) {
        val button = findViewById<MaterialButton>(buttonId) ?: return
        val content = findViewById<android.view.View>(contentId) ?: return
        fun apply(expanded: Boolean) {
            content.visibility = if (expanded) android.view.View.VISIBLE else android.view.View.GONE
            button.text = if (expanded) getString(R.string.hide_collapse) else getString(R.string.show_expand)
        }
        // Respetar visibility del XML (por defecto gone)
        apply(content.visibility == android.view.View.VISIBLE)
        button.setOnClickListener {
            apply(content.visibility != android.view.View.VISIBLE)
        }
    }

    private fun setupFontVariationsInfoButton() {
        findViewById<MaterialButton>(R.id.buttonFontVariationsInfo)
            .setOnClickListener {
                showFontVariationsInfoDialog()
            }
    }

    private fun showFontVariationsInfoDialog() {
        val html = androidx.core.text.HtmlCompat.fromHtml(
            getString(R.string.font_axes_info_message),
            androidx.core.text.HtmlCompat.FROM_HTML_MODE_LEGACY
        )
        val padding = (20 * resources.displayMetrics.density).toInt()
        val scroll = android.widget.ScrollView(this).apply {
            isFillViewport = true
        }
        val textView = android.widget.TextView(this).apply {
            text = html
            textSize = 14.5f
            setTextColor(android.graphics.Color.parseColor("#E6FFFFFF"))
            setLineSpacing(0f, 1.12f)
            setPadding(padding, padding / 2, padding, padding)
            // Mejor legibilidad de viñetas
            setTextIsSelectable(true)
        }
        scroll.addView(textView)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.font_axes_info_title))
            .setView(scroll)
            .setPositiveButton(getString(R.string.font_axes_info_ok), null)
            .show()
    }
    
    private fun setupVideoSliders() {

        connectSlider(R.id.sliderVideoZoom, R.id.textVideoZoomValue, 100f)
        connectSlider(R.id.sliderVideoPosX, R.id.textVideoPosXValue, 0f)
        connectSlider(R.id.sliderVideoPosY, R.id.textVideoPosYValue, 0f)
        connectSlider(R.id.sliderVideoAlpha, R.id.textVideoAlphaValue, 100f)

        findViewById<MaterialCheckBox>(R.id.checkVideoDisableOnLock)
            .setOnCheckedChangeListener { _, _ ->
                if (loadingUI) return@setOnCheckedChangeListener
                updatePreviewProject()
            }
        findViewById<MaterialCheckBox>(R.id.checkVideoDisableOnLauncher)
            .setOnCheckedChangeListener { _, checked ->
                if (loadingUI) return@setOnCheckedChangeListener
                findViewById<MaterialCheckBox>(R.id.checkVideoEnableLauncherFadeOut)
                    .visibility = if (checked) View.VISIBLE else View.GONE
                updatePreviewProject()
            }
        findViewById<MaterialCheckBox>(R.id.checkVideoEnableLauncherFadeOut)
            .setOnCheckedChangeListener { _, _ ->
                if (loadingUI) return@setOnCheckedChangeListener
                updatePreviewProject()
            }
    }
    
    private fun setupOverlaySliders() {

        connectSlider(R.id.sliderOverlayAlpha, R.id.textOverlayAlphaValue, 100f)
        connectSlider(R.id.sliderOverlayZoom, R.id.textOverlayZoomValue, 100f)
        connectSlider(R.id.sliderOverlayPosX, R.id.textOverlayPosXValue, 0f)
        connectSlider(R.id.sliderOverlayPosY, R.id.textOverlayPosYValue, 0f)
        connectSlider(R.id.sliderOverlayRotation, R.id.textOverlayRotationValue, 0f)

        // -----------------------------
        // Chroma Key
        // -----------------------------
        connectSlider(R.id.sliderChromaThreshold, R.id.textChromaThresholdValue, 50f)
        connectSlider(R.id.sliderChromaSoftness, R.id.textChromaSoftnessValue, 20f)
    }
    
    private fun setupChromaCheckbox() {

        findViewById<MaterialCheckBox>(
            R.id.checkOverlayChroma
        ).setOnCheckedChangeListener { _, _ ->
    
            if (loadingUI)
                return@setOnCheckedChangeListener
    
            updatePreviewProject()
        }
    
    }
    
    private fun connectSlider(
        sliderId: Int,
        labelId: Int,
        defaultValue: Float? = null
    ) {
        val slider = findViewById<Slider>(sliderId)
        val label = findViewById<TextView>(labelId)

        slider.addOnChangeListener { _, value, fromUser ->
            label.text = value.toInt().toString()
            if (!fromUser || loadingUI) return@addOnChangeListener
            updatePreviewProject()
        }

        if (defaultValue != null) {
            attachSliderResetButton(slider, label, defaultValue)
        }
    }

    /**
     * Botón compacto ↺ al lado del valor del slider (Material icon button).
     * Restaura el valor por defecto del primer arranque.
     * También agrega botones − / + a los lados del slider para afinar el valor.
     */
    private fun attachSliderResetButton(
        slider: Slider,
        label: TextView,
        defaultValue: Float,
        onReset: ((Float) -> Unit)? = null
    ) {
        val parent = label.parent as? android.view.ViewGroup ?: return
        val tag = "slider_reset_${slider.id}"
        if (parent.findViewWithTag<android.view.View>(tag) == null) {
            val density = resources.displayMetrics.density
            val btn = MaterialButton(
                this,
                null,
                com.google.android.material.R.attr.materialIconButtonStyle
            ).apply {
                this.tag = tag
                text = "↺"
                contentDescription = "Restablecer valor"
                textSize = 14f
                minWidth = 0
                minimumWidth = (36 * density).toInt()
                minHeight = 0
                minimumHeight = (36 * density).toInt()
                insetTop = 0
                insetBottom = 0
                setPadding(
                    (4 * density).toInt(),
                    0,
                    (4 * density).toInt(),
                    0
                )
                setOnClickListener {
                    val v = defaultValue.coerceIn(slider.valueFrom, slider.valueTo)
                    val stepped = snapSliderValue(slider, v)
                    slider.value = stepped
                    if (onReset != null) {
                        onReset(stepped)
                    } else {
                        label.text = stepped.toInt().toString()
                        if (!loadingUI) {
                            updatePreviewProject()
                        }
                    }
                }
            }
            parent.addView(btn)
        }

        // − / + a los lados del slider (mismos side-effects que un cambio de valor)
        attachSliderStepButtons(slider) { v ->
            if (onReset != null) {
                onReset(v)
            } else if (!loadingUI) {
                updatePreviewProject()
            }
        }
    }

    /**
     * Envuelve un [Slider] en una fila: [ − ]  slider  [ + ]
     * Un toque avanza un step; mantener pulsado repite.
     */
    private fun attachSliderStepButtons(
        slider: Slider,
        onStep: ((Float) -> Unit)? = null
    ) {
        val parent = slider.parent as? android.view.ViewGroup ?: return
        // Ya envuelto
        if ((parent.tag as? String)?.startsWith("slider_step_wrap_") == true) return

        val density = resources.displayMetrics.density
        val wrapTag = "slider_step_wrap_${slider.id}_${System.identityHashCode(slider)}"
        val index = parent.indexOfChild(slider)
        if (index < 0) return
        val oldLp = slider.layoutParams
        parent.removeView(slider)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            tag = wrapTag
            layoutParams = oldLp ?: LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        fun makeStepButton(symbol: String, contentDesc: String): MaterialButton {
            return MaterialButton(
                this@MainActivity,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = symbol
                contentDescription = contentDesc
                textSize = 18f
                minWidth = 0
                minimumWidth = (36 * density).toInt()
                minHeight = 0
                minimumHeight = (36 * density).toInt()
                insetTop = 0
                insetBottom = 0
                setPadding(0, 0, 0, 0)
                cornerRadius = (18 * density).toInt()
                val size = (36 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    marginStart = (2 * density).toInt()
                    marginEnd = (2 * density).toInt()
                }
            }
        }

        fun applyDelta(dir: Int) {
            if (loadingUI) return
            val step = resolveSliderStep(slider)
            val next = snapSliderValue(slider, slider.value + dir * step)
            if (next == slider.value) return
            slider.value = next
            onStep?.invoke(next)
        }

        val btnMinus = makeStepButton("−", "Disminuir")
        val btnPlus = makeStepButton("+", "Aumentar")

        fun attachRepeat(btn: MaterialButton, dir: Int) {
            val handler = android.os.Handler(mainLooper)
            var repeating = false
            val repeatRunnable = object : Runnable {
                override fun run() {
                    if (!repeating) return
                    applyDelta(dir)
                    handler.postDelayed(this, 60L)
                }
            }
            btn.setOnClickListener { applyDelta(dir) }
            btn.setOnLongClickListener {
                repeating = true
                applyDelta(dir)
                handler.postDelayed(repeatRunnable, 350L)
                true
            }
            btn.setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    android.view.MotionEvent.ACTION_UP,
                    android.view.MotionEvent.ACTION_CANCEL -> {
                        repeating = false
                        handler.removeCallbacks(repeatRunnable)
                    }
                }
                false
            }
        }
        attachRepeat(btnMinus, -1)
        attachRepeat(btnPlus, +1)

        slider.layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )

        row.addView(btnMinus)
        row.addView(slider)
        row.addView(btnPlus)
        parent.addView(row, index)
    }

    private fun resolveSliderStep(slider: Slider): Float {
        if (slider.stepSize > 0f) return slider.stepSize
        val range = slider.valueTo - slider.valueFrom
        return when {
            range <= 2f -> 0.01f
            range <= 10f -> 0.1f
            range <= 100f -> 1f
            else -> 1f
        }
    }

    private fun snapSliderValue(slider: Slider, raw: Float): Float {
        val clamped = raw.coerceIn(slider.valueFrom, slider.valueTo)
        if (slider.stepSize <= 0f) return clamped
        val steps = kotlin.math.round((clamped - slider.valueFrom) / slider.stepSize)
        return (slider.valueFrom + steps * slider.stepSize)
            .coerceIn(slider.valueFrom, slider.valueTo)
    }
    
    private fun connectVolumeSlider(
        sliderId: Int,
        labelId: Int,
        iconId: Int,
        defaultValue: Float = 100f
    ) {
        val slider = findViewById<Slider>(sliderId)
        val label = findViewById<TextView>(labelId)
        val icon = findViewById<ImageView>(iconId)

        fun syncIcon(value: Float) {
            icon.setImageResource(
                if (value == 0f) R.drawable.baseline_volume_off_24
                else R.drawable.baseline_volume_up_24
            )
        }

        slider.addOnChangeListener { _, value, fromUser ->
            label.text = value.toInt().toString()
            syncIcon(value)
            if (!fromUser || loadingUI) return@addOnChangeListener
            updatePreviewProject()
        }

        attachSliderResetButton(slider, label, defaultValue)
    }
    
    private fun setupMaterialDropdowns() {
        //Vacío, para futuros agregados
    }
    
    private fun setupMaterialTextFields() {
        //Vacío, para futuros agregados
    }
    
    private fun setupBgSoundControls() {

        connectVolumeSlider(
            R.id.sliderBgSoundVolume,
            R.id.textBgSoundVolumeValue,
            R.id.imageBgSoundIcon
        )
    
        findViewById<MaterialButton>(
            R.id.buttonLoadBgSound
        ).setOnClickListener {
    
            AudioPicker.open(
                this,
                AudioPicker.REQUEST_BG_SOUND
            )
    
        }
        
        findViewById<MaterialButton>(
            R.id.buttonResetBgSound
        ).setOnClickListener {
        
            resetBackgroundSound()
        
        }
    
    }
    
    private fun setupOverlaySoundControls() {

        connectVolumeSlider(
            R.id.sliderOverlaySoundVolume,
            R.id.textOverlaySoundVolumeValue,
            R.id.imageOverlaySoundIcon
        )
    
        findViewById<MaterialButton>(
            R.id.buttonLoadOverlaySound
        ).setOnClickListener {
    
            AudioPicker.open(
                this,
                AudioPicker.REQUEST_OVERLAY_SOUND
            )
    
        }
        
        findViewById<MaterialButton>(
            R.id.buttonResetOverlaySound
        ).setOnClickListener {
        
            resetOverlaySound()
        
        }
    
    }

    private fun setupUnlockSoundControls() {
        connectVolumeSlider(
            R.id.sliderUnlockSoundVolume,
            R.id.textUnlockSoundVolumeValue,
            R.id.imageUnlockSoundIcon
        )
        findViewById<MaterialButton>(R.id.buttonLoadUnlockSound).setOnClickListener {
            AudioPicker.open(this, AudioPicker.REQUEST_UNLOCK_SOUND)
        }
        findViewById<MaterialButton>(R.id.buttonResetUnlockSound).setOnClickListener {
            resetUnlockSound()
        }
    }

    private fun resetUnlockSound() {
        val project = ProjectManager.getProject()
        project.unlockSoundPath = null
        project.unlockSoundDisplayName = null
        project.unlockSoundDuration = 0L
        project.unlockSoundVolume = 1f
        project.unlockSoundEnabled = true
        try {
            AudioStorage.deleteAudio(this, AudioStorage.UNLOCK_SOUND)
        } catch (_: Exception) {
        }
        findViewById<Slider>(R.id.sliderUnlockSoundVolume).value = 100f
        findViewById<TextView>(R.id.textUnlockSoundVolumeValue).text = "100"
        findViewById<TextView>(R.id.textUnlockSoundFile).text = getString(R.string.no_sound_selected)
        findViewById<TextView>(R.id.textUnlockSoundDuration).text = getString(R.string.duration_placeholder)
        findViewById<ImageView>(R.id.imageUnlockSoundIcon)
            .setImageResource(R.drawable.baseline_volume_up_24)
        ProjectManager.saveProject(project)
        editor.save()
    }
    
    private fun resetBackgroundSound() {

        val project =
            ProjectManager.getProject()
    
        if (project.layers.isEmpty()) {
    
            project.layers.add(
                VideoLayer()
            )
    
        }
    
        val layer =
            project.layers.first()
    
        layer.soundPath = null
        layer.soundDisplayName = null
        layer.soundDuration = 0L
        layer.soundVolume = 1f
    
        findViewById<Slider>(
            R.id.sliderBgSoundVolume
        ).value = 100f
    
        findViewById<TextView>(
            R.id.textBgSoundVolumeValue
        ).text = "100"
    
        findViewById<TextView>(
            R.id.textBgSoundFile
        ).text =
            getString(R.string.no_sound_selected)
    
        findViewById<TextView>(
            R.id.textBgSoundDuration
        ).text =
            getString(R.string.duration_placeholder)
        
        editor.save()
    
    }
    
    private fun resetOverlaySound() {

        val overlay =
            ProjectManager
                .getProject()
                .overlay
    
        overlay.soundPath = null
        overlay.soundDisplayName = null
        overlay.soundDuration = 0L
        overlay.soundVolume = 1f
    
        findViewById<Slider>(
            R.id.sliderOverlaySoundVolume
        ).value = 100f
    
        findViewById<TextView>(
            R.id.textOverlaySoundVolumeValue
        ).text = "100"
    
        findViewById<TextView>(
            R.id.textOverlaySoundFile
        ).text =
            getString(R.string.no_sound_selected)
    
        findViewById<TextView>(
            R.id.textOverlaySoundDuration
        ).text =
            getString(R.string.duration_placeholder)
        
        editor.save()
    
    }

    private fun loadClockSettings() {

        val clock =
            ProjectManager
                .getProject()
                .clock
        
        dateSpacingValue =
            clock.dateSpacing
        
        findViewById<TextView>(
            R.id.textDateSpacingValue
        ).text =
            formatDateSpacing(
                dateSpacingValue
            )
        
        findViewById<CheckBox>(
            R.id.checkClockLockScreen
        ).isChecked =
            clock.enabledOnLockScreen

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockCrystal
        ).isChecked = clock.crystalMode

        findViewById<TextView>(R.id.textClockCrystalTexture).text =
            getString(R.string.texture_label, clock.crystalTextureFile ?: "(ninguna)")

        findViewById<com.google.android.material.slider.Slider>(
            R.id.sliderClockCrystalBlur
        ).value = clock.crystalBlur.coerceIn(0f, 50f)
        findViewById<TextView>(R.id.textClockCrystalBlur).text =
            clock.crystalBlur.toInt().toString()

        val defocusLevel = clock.crystalDefocusLevel.coerceIn(0, 3)
        val defocusRadioId = when (defocusLevel) {
            1 -> R.id.radioClockDefocusLow
            2 -> R.id.radioClockDefocusMid
            3 -> R.id.radioClockDefocusHigh
            else -> R.id.radioClockDefocusNone
        }
        findViewById<android.widget.RadioGroup>(R.id.radioClockCrystalDefocus)
            .check(defocusRadioId)

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockReflection
        ).isChecked = clock.reflectionEnabled

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockBevel
        ).isChecked = clock.bevelEnabled

        findViewById<com.google.android.material.slider.Slider>(
            R.id.sliderClockReflectionOpacity
        ).value = clock.reflectionOpacity.coerceIn(0f, 100f)
        findViewById<TextView>(R.id.textClockReflectionOpacity).text =
            clock.reflectionOpacity.toInt().toString()

        findViewById<com.google.android.material.slider.Slider>(
            R.id.sliderClockReflectionGap
        ).value = clock.reflectionGap.coerceIn(0f, 2000f)
        findViewById<TextView>(R.id.textClockReflectionGap).text =
            clock.reflectionGap.toInt().toString()

        findViewById<Slider>(
            R.id.sliderClockReflectionAmount
        ).value = clock.reflectionAmount.coerceIn(0f, 100f)
        findViewById<TextView>(R.id.textClockReflectionAmount).text =
            clock.reflectionAmount.toInt().toString()

        findViewById<com.google.android.material.slider.Slider>(
            R.id.sliderClockBevelAngle
        ).value = clock.bevelAngle.coerceIn(0f, 360f)
        findViewById<TextView>(R.id.textClockBevelAngle).text =
            clock.bevelAngle.toInt().toString()

        findViewById<com.google.android.material.slider.Slider>(
            R.id.sliderClockBevelStrength
        ).value = clock.bevelStrength.coerceIn(0f, 100f)
        findViewById<TextView>(R.id.textClockBevelStrength).text =
            clock.bevelStrength.toInt().toString()
findViewById<CheckBox>(
            R.id.checkClock
        ).isChecked =
            clock.enabled

        findViewById<CheckBox>(
            R.id.checkDate
        ).isChecked =
            clock.showDate

        findViewById<CheckBox>(R.id.checkDateUppercase).isChecked = clock.dateUppercase
        findViewById<CheckBox>(R.id.checkDateTitleCase).isChecked = clock.dateTitleCase
        findViewById<CheckBox>(R.id.checkDateStripDiacritics).isChecked = clock.dateStripDiacritics

        when (
            clock.timeFormat
        ) {

            TimeFormat.HH_MM ->
                findViewById<RadioGroup>(
                    R.id.radioTimeFormat
                ).check(
                    R.id.radioHHMM
                )

            TimeFormat.HH_MM_VERTICAL ->
                findViewById<RadioGroup>(
                    R.id.radioTimeFormat
                ).check(
                    R.id.radioHHMMVertical
                )

            TimeFormat.HH_MM_SS ->
                findViewById<RadioGroup>(
                    R.id.radioTimeFormat
                ).check(
                    R.id.radioHHMMSS
                )

            TimeFormat.HH_MM_AM_PM ->
                findViewById<RadioGroup>(
                    R.id.radioTimeFormat
                ).check(
                    R.id.radioAMPM
                )
        }

        findViewById<com.google.android.material.slider.Slider>(
            R.id.sliderVerticalHhMmGap
        ).value = clock.verticalHhMmGap.coerceIn(0f, 800f)
        findViewById<TextView>(R.id.textVerticalHhMmGap).text =
            clock.verticalHhMmGap.toInt().toString()
        updateVerticalHhMmGapVisibility()

        when (
            clock.dateFormat
        ) {

            DateFormat.DOW_DD_MON ->
                findViewById<RadioGroup>(
                    R.id.radioDateFormat
                ).check(
                    R.id.radioDateShort
                )

            DateFormat.DD_MM_YYYY ->
                findViewById<RadioGroup>(
                    R.id.radioDateFormat
                ).check(
                    R.id.radioDateNumeric
                )

            DateFormat.DOW_DD_MON_YYYY ->
                findViewById<RadioGroup>(
                    R.id.radioDateFormat
                ).check(
                    R.id.radioDateLong
                )
        }
        findViewById<Slider>(
            R.id.sliderClockSize
        ).value =
            clock.clockSize
        
        findViewById<TextView>(
            R.id.textClockSizeValue
        ).text =
            clock.clockSize.toInt().toString()
        
        findViewById<Slider>(
            R.id.sliderDateSize
        ).value =
            clock.dateSize
        
        findViewById<TextView>(
            R.id.textDateSizeValue
        ).text =
            clock.dateSize.toInt().toString()
        
        findViewById<Slider>(
            R.id.sliderX
        ).value =
            PositionCoords.forSlider(clock.x)
        
        findViewById<TextView>(
            R.id.textXValue
        ).text =
            PositionCoords.forSlider(clock.x).toInt().toString()
        
        findViewById<Slider>(
            R.id.sliderY
        ).value =
            PositionCoords.forSlider(clock.y)
        
        findViewById<TextView>(
            R.id.textYValue
        ).text =
            PositionCoords.forSlider(clock.y).toInt().toString()

        findViewById<MaterialSwitch>(
            R.id.switchCenterOnColon
        ).isChecked =
            clock.centerOnColon

        findViewById<MaterialSwitch>(
            R.id.switchClockBehindOverlay
        ).isChecked =
            clock.behindVideoOverlay

        findViewById<MaterialSwitch>(
            R.id.switchSwapTimeDate
        ).isChecked =
            clock.swapTimeAndDate

        findViewById<CheckBox>(
            R.id.checkAllowOverlap
        ).isChecked =
            clock.allowOverlap

        findViewById<Slider>(
            R.id.sliderClockVerticalDeform
        ).value =
            clock.clockVerticalDeform.coerceIn(-500f, 500f)

        findViewById<TextView>(
            R.id.textClockVerticalDeform
        ).text =
            clock.clockVerticalDeform.toInt().toString()

        findViewById<Slider>(
            R.id.sliderDateVerticalDeform
        ).value =
            clock.dateVerticalDeform.coerceIn(-500f, 500f)

        findViewById<TextView>(
            R.id.textDateVerticalDeform
        ).text =
            clock.dateVerticalDeform.toInt().toString()

        findViewById<Slider>(
            R.id.sliderClockBorderWidth
        ).value =
            clock.clockBorderWidth.coerceIn(0f, 50f)

        findViewById<TextView>(
            R.id.textClockBorderWidth
        ).text =
            clock.clockBorderWidth.toInt().toString()

        findViewById<Slider>(
            R.id.sliderDateBorderWidth
        ).value =
            clock.dateBorderWidth.coerceIn(0f, 50f)

        findViewById<TextView>(
            R.id.textDateBorderWidth
        ).text =
            clock.dateBorderWidth.toInt().toString()

        clockBorderColorHex = clock.clockBorderColor
        dateBorderColorHex = clock.dateBorderColor
        updateClockBorderColorUI()
        updateDateBorderColorUI()

        fun loadAxis(sliderId: Int, textId: Int, value: Float, from: Float, to: Float) {
            val v = value.coerceIn(from, to)
            findViewById<Slider>(sliderId).value = v
            findViewById<TextView>(textId).text = v.toInt().toString()
        }
        loadAxis(R.id.sliderFontWidth, R.id.textFontWidth, clock.fontWidth, 25f, 151f)
        loadAxis(R.id.sliderFontWeight, R.id.textFontWeight, clock.fontWeight, 100f, 1000f)
        loadAxis(R.id.sliderFontOpticalSize, R.id.textFontOpticalSize, clock.fontOpticalSize, 8f, 144f)
        loadAxis(R.id.sliderFontGrade, R.id.textFontGrade, clock.fontGrade, -200f, 150f)
        loadAxis(R.id.sliderFontSlant, R.id.textFontSlant, clock.fontSlant, -10f, 0f)
        loadAxis(R.id.sliderFontXopq, R.id.textFontXopq, clock.fontXopq, 27f, 175f)
        loadAxis(R.id.sliderFontYopq, R.id.textFontYopq, clock.fontYopq, 25f, 135f)
        loadAxis(R.id.sliderFontXtra, R.id.textFontXtra, clock.fontXtra, 323f, 603f)
        loadAxis(R.id.sliderFontYtuc, R.id.textFontYtuc, clock.fontYtuc, 528f, 760f)
        loadAxis(R.id.sliderFontYtlc, R.id.textFontYtlc, clock.fontYtlc, 416f, 570f)
        loadAxis(R.id.sliderFontYtas, R.id.textFontYtas, clock.fontYtas, 649f, 854f)
        loadAxis(R.id.sliderFontYtde, R.id.textFontYtde, clock.fontYtde, -305f, -98f)
        loadAxis(R.id.sliderFontYtfi, R.id.textFontYtfi, clock.fontYtfi, 560f, 788f)
        
        when (clock.alignment) {

            TextAlignment.LEFT ->
                findViewById<RadioGroup>(
                    R.id.radioAlign
                ).check(
                    R.id.radioAlignLeft
                )
        
            TextAlignment.RIGHT ->
                findViewById<RadioGroup>(
                    R.id.radioAlign
                ).check(
                    R.id.radioAlignRight
                )
        
            else ->
                findViewById<RadioGroup>(
                    R.id.radioAlign
                ).check(
                    R.id.radioAlignCenter
                )
        }
        
        clockColorHex =
            clock.clockColor
        
        updateClockColorUI()
        
        dateColorHex =
            clock.dateColor
        
        updateDateColorUI()

        minutesColorHex = clock.minutesColor
        updateMinutesColorUI()
        colonColorHex = clock.colonColor
        updateColonColorUI()
        secondsColorHex = clock.secondsColor
        updateSecondsColorUI()
        amPmColorHex = clock.amPmColor
        updateAmPmColorUI()

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockMulticolor
        ).isChecked = clock.multicolorClock
        updateMulticolorVisibility(clock.multicolorClock)
        
        setupFontDropdown(
            R.id.dropClockFont,
            clock.clockFont
        )
        
        setupFontDropdown(
            R.id.dropDateFont,
            clock.dateFont
        )
        
        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockLockScreen
        ).setOnCheckedChangeListener { _, checked ->
        
            if (loadingUI)
                return@setOnCheckedChangeListener

            // Aplicar al instante (wallpaper lee ProjectManager)
            ProjectManager.getProject().clock.enabledOnLockScreen = checked
            editor.save()
            updatePreviewProject()
        }

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockCrystal
        ).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            ProjectManager.getProject().clock.crystalMode = checked
            editor.save()
            updatePreviewProject()
        }

        findViewById<android.widget.RadioGroup>(
            R.id.radioClockCrystalDefocus
        ).setOnCheckedChangeListener { _, checkedId ->
            if (loadingUI) return@setOnCheckedChangeListener
            val level = when (checkedId) {
                R.id.radioClockDefocusLow -> 1
                R.id.radioClockDefocusMid -> 2
                R.id.radioClockDefocusHigh -> 3
                else -> 0
            }
            ProjectManager.getProject().clock.crystalDefocusLevel = level
            FileLogger.log(this, "CrystalBlur UI: radio level=$level")
            editor.save()
            updatePreviewProject()
        }

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockReflection
        ).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            ProjectManager.getProject().clock.reflectionEnabled = checked
            editor.save()
            updatePreviewProject()
        }

        findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
            R.id.checkClockBevel
        ).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            ProjectManager.getProject().clock.bevelEnabled = checked
            editor.save()
            updatePreviewProject()
        }
findViewById<MaterialButton>(R.id.buttonLoadClockCrystalTexture).setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/png", "image/webp"))
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            startActivityForResult(
                Intent.createChooser(intent, "Textura del reloj (PNG)"),
                REQUEST_CLOCK_CRYSTAL_TEXTURE
            )
        }

        findViewById<MaterialButton>(R.id.buttonClearClockCrystalTexture).setOnClickListener {
            ProjectManager.getProject().clock.crystalTextureFile = null
            findViewById<TextView>(R.id.textClockCrystalTexture).text = getString(R.string.texture_none)
            editor.save()
            updatePreviewProject()
        }
        
        findViewById<CheckBox>(
            R.id.checkClock
        ).setOnCheckedChangeListener { _, _ ->
        
            if (loadingUI)
                return@setOnCheckedChangeListener
        
            updatePreviewProject()
        }
        
        findViewById<CheckBox>(
            R.id.checkDate
        ).setOnCheckedChangeListener { _, _ ->
        
            if (loadingUI)
                return@setOnCheckedChangeListener
        
            updatePreviewProject()
        }

        // Mayúsculas / Justificar excluyentes
        findViewById<CheckBox>(R.id.checkDateUppercase).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            if (checked) {
                val title = findViewById<CheckBox>(R.id.checkDateTitleCase)
                if (title.isChecked) {
                    title.isChecked = false
                }
            }
            updatePreviewProject()
        }
        findViewById<CheckBox>(R.id.checkDateTitleCase).setOnCheckedChangeListener { _, checked ->
            if (loadingUI) return@setOnCheckedChangeListener
            if (checked) {
                val upper = findViewById<CheckBox>(R.id.checkDateUppercase)
                if (upper.isChecked) {
                    upper.isChecked = false
                }
            }
            updatePreviewProject()
        }
        findViewById<CheckBox>(R.id.checkDateStripDiacritics).setOnCheckedChangeListener { _, _ ->
            if (loadingUI) return@setOnCheckedChangeListener
            updatePreviewProject()
        }

        findViewById<MaterialSwitch>(
            R.id.switchCenterOnColon
        ).setOnCheckedChangeListener { _, checked ->

            if (loadingUI)
                return@setOnCheckedChangeListener

            ProjectManager.getProject().clock.centerOnColon = checked
            editor.save()
            updatePreviewProject()
        }

        findViewById<MaterialSwitch>(
            R.id.switchClockBehindOverlay
        ).setOnCheckedChangeListener { _, checked ->

            if (loadingUI)
                return@setOnCheckedChangeListener

            val project = ProjectManager.getProject()
            project.clock.behindVideoOverlay = checked
            LayerStack.ensure(project)
            LayerStack.syncClockVolOrder(project.layerStack, checked)
            editor.save()
            rebuildImageLayerCards()
            notifyImageLayersChanged()
            updatePreviewProject()
        }

        findViewById<MaterialSwitch>(
            R.id.switchSwapTimeDate
        ).setOnCheckedChangeListener { _, _ ->

            if (loadingUI)
                return@setOnCheckedChangeListener

            updatePreviewProject()
        }

        findViewById<CheckBox>(
            R.id.checkAllowOverlap
        ).setOnCheckedChangeListener { _, _ ->

            if (loadingUI)
                return@setOnCheckedChangeListener

            updatePreviewProject()
        }
        
        findViewById<RadioGroup>(
            R.id.radioTimeFormat
        ).setOnCheckedChangeListener { _, _ ->
            updateVerticalHhMmGapVisibility()
            if (loadingUI)
                return@setOnCheckedChangeListener
        
            updatePreviewProject()
        }
        
        findViewById<RadioGroup>(
            R.id.radioDateFormat
        ).setOnCheckedChangeListener { _, _ ->
        
            if (loadingUI)
                return@setOnCheckedChangeListener
        
            updatePreviewProject()
        }
        
        findViewById<RadioGroup>(
            R.id.radioAlign
        ).setOnCheckedChangeListener { _, _ ->
        
            if (loadingUI)
                return@setOnCheckedChangeListener
        
            updatePreviewProject()
        }
    }

    private fun saveClockSettings() {

        val project =
            ProjectManager.getProject()
    
        project.clock =
            readClockSettingsFromUI()
    
        ProjectManager.saveProject(
            project
        )
    }

    @Deprecated("Activity Result API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
    
        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )
    
        if (resultCode != Activity.RESULT_OK)
            return

        // Galería: el proyecto ya fue importado en ProjectGalleryActivity
        if (requestCode == FilePicker.REQUEST_GALLERY_PROJECT) {
            reloadProjectUI()
            findViewById<WallpaperPreviewView>(
                R.id.previewView
            ).reloadPlayers()
            return
        }

        // Galería de fuentes: ya instalada en FontGalleryActivity
        if (requestCode == FilePicker.REQUEST_GALLERY_FONT) {
            reloadFontLibrary()
            rebuildWidgetLayerCards()
            editor.save()
            updatePreviewProject()
            return
        }

        // Galería de íconos: TTF+JSON instalados en IconFontGalleryActivity
        if (requestCode == FilePicker.REQUEST_GALLERY_ICON_FONT) {
            val name = data?.getStringExtra(
                com.romaster.livewallengine.gallery.IconFontGalleryActivity.EXTRA_ICON_FONT_NAME
            )
            pendingIconPick?.invoke(name)
            pendingIconPick = null
            rebuildWidgetLayerCards()
            notifyWidgetLayersChanged()
            return
        }

        // Import local de fuente de íconos (TTF luego JSON)
        if (requestCode == REQUEST_WIDGET_ICON_TTF) {
            val iconUri = data?.data ?: return
            handleWidgetIconTtf(iconUri)
            return
        }
        if (requestCode == REQUEST_WIDGET_ICON_JSON) {
            val iconUri = data?.data ?: return
            handleWidgetIconJson(iconUri)
            return
        }
    
        val uri =
            data?.data ?: return
    
        when (requestCode) {
    
            // ---------------------------------
            // Wallpaper
            // ---------------------------------
    
            VideoPicker.REQUEST_WALLPAPER -> {
                offerVideoImport(uri, isOverlay = false)
            }
    
            // ---------------------------------
            // Overlay
            // ---------------------------------
    
            VideoPicker.REQUEST_OVERLAY -> {
                offerVideoImport(uri, isOverlay = true)
            }

            VideoPicker.REQUEST_WALLPAPER_GIF -> {
                importGifAsVideo(uri, isOverlay = false)
            }

            VideoPicker.REQUEST_OVERLAY_GIF -> {
                importGifAsVideo(uri, isOverlay = true)
            }

            REQUEST_CLOCK_CRYSTAL_TEXTURE -> {
                if (resultCode == Activity.RESULT_OK && data?.data != null) {
                    try {
                        val name = "clock_crystal_texture.png"
                        val dir = File(filesDir, "images")
                        dir.mkdirs()
                        val out = File(dir, name)
                        contentResolver.openInputStream(data.data!!)?.use { input ->
                            out.outputStream().use { input.copyTo(it) }
                        }
                        ProjectManager.getProject().clock.crystalTextureFile = name
                        findViewById<TextView>(R.id.textClockCrystalTexture).text =
                            "Textura: $name"
                        editor.save()
                        updatePreviewProject()
                    } catch (e: Exception) {
                        Toast.makeText(this, getString(R.string.texture_load_error), Toast.LENGTH_SHORT).show()
                    }
                }
            }

            REQUEST_IMAGE_LAYER -> {
                val layerId = pendingImageLayerId
                pendingImageLayerId = null
                if (layerId != null) {
                    try {
                        val name = ImageStorage.importImage(this, uri, layerId)
                        val layer = ProjectManager.getProject().imageLayers
                            .find { it.id == layerId }
                        if (layer != null) {
                            layer.fileName = name
                            layer.imageFormula = ""
                            try { FormulaImageCache.clearLayer(this, layerId) } catch (_: Exception) {}
                            editor.save()
                            rebuildImageLayerCards()
                            notifyImageLayersChanged(reloadTextures = true)
                            Toast.makeText(this, getString(R.string.image_loaded), Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            this,
                            getString(R.string.image_load_error, e.message ?: e.javaClass.simpleName),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            REQUEST_EFFECT_MASK -> {
                val prefs = getSharedPreferences("rlwe_ui", MODE_PRIVATE)
                val effectId = pendingEffectMaskId
                    ?: prefs.getString(PREF_PENDING_EFFECT_MASK, null)
                pendingEffectMaskId = null
                prefs.edit().remove(PREF_PENDING_EFFECT_MASK).apply()
                if (effectId.isNullOrBlank()) {
                    Toast.makeText(
                        this,
                        getString(R.string.image_load_error, "no effect id"),
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    try {
                        val name = MaskStorage.importMask(this, uri, effectId)
                        val file = MaskStorage.getMaskFile(this, name)
                        if (!file.exists() || file.length() <= 0L) {
                            throw IllegalStateException("mask file empty")
                        }
                        val effect = ProjectManager.getProject().effectLayers
                            .find { it.id == effectId }
                        if (effect == null) {
                            Toast.makeText(
                                this,
                                getString(R.string.image_load_error, "effect not found"),
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            effect.maskFileName = name
                            effect.type = com.romaster.livewallengine.model.EffectType.CLIP_MASK
                            editor.save()
                            rebuildEffectLayerCards()
                            Toast.makeText(
                                this,
                                getString(R.string.effect_mask_file, name),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            this,
                            getString(R.string.image_load_error, e.message ?: e.javaClass.simpleName),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
    
            // ---------------------------------
            // Fuente
            // ---------------------------------
    
            FontPicker.REQUEST_FONT -> {
    
                FontStorage.importFont(
                    this,
                    uri
                )
    
                reloadFontLibrary()
                rebuildWidgetLayerCards()
    
                editor.save()
            }
    
            // ---------------------------------
            // Sonido BG
            // ---------------------------------
    
            AudioPicker.REQUEST_BG_SOUND -> {
    
                AudioStorage.copyAudio(
                    this,
                    uri,
                    AudioStorage.BG_SOUND
                )
    
                val project =
                    ProjectManager.getProject()
    
                if (project.layers.isEmpty()) {
    
                    project.layers.add(
                        VideoLayer()
                    )
    
                }
    
                val layer =
                    project.layers.first()
    
                val displayName =
                    AudioStorage.getDisplayName(
                        this,
                        uri
                    )
    
                val duration =
                    AudioStorage.getDuration(
                        this,
                        uri
                    )
    
                layer.soundPath =
                    AudioStorage.BG_SOUND
    
                layer.soundDisplayName =
                    displayName
    
                layer.soundDuration =
                    duration
    
                findViewById<TextView>(
                    R.id.textBgSoundFile
                ).text =
                    displayName
    
                findViewById<TextView>(
                    R.id.textBgSoundDuration
                ).text =
                    getString(R.string.duration_label, AudioStorage.formatDuration(
                            duration
                        ))
    
                ProjectManager.saveProject(
                    project
                )
    
                editor.save()
            }
    
            // ---------------------------------
            // Sonido Overlay
            // ---------------------------------
    
            AudioPicker.REQUEST_OVERLAY_SOUND -> {
    
                AudioStorage.copyAudio(
                    this,
                    uri,
                    AudioStorage.OVERLAY_SOUND
                )
    
                val project =
                    ProjectManager.getProject()
    
                val overlay =
                    project.overlay
    
                val displayName =
                    AudioStorage.getDisplayName(
                        this,
                        uri
                    )
    
                val duration =
                    AudioStorage.getDuration(
                        this,
                        uri
                    )
    
                overlay.soundPath =
                    AudioStorage.OVERLAY_SOUND
    
                overlay.soundDisplayName =
                    displayName
    
                overlay.soundDuration =
                    duration
    
                findViewById<TextView>(
                    R.id.textOverlaySoundFile
                ).text =
                    displayName
    
                findViewById<TextView>(
                    R.id.textOverlaySoundDuration
                ).text =
                    getString(R.string.duration_label, AudioStorage.formatDuration(
                            duration
                        ))
    
                ProjectManager.saveProject(
                    project
                )
    
                editor.save()
            }
            

            AudioPicker.REQUEST_UNLOCK_SOUND -> {
                AudioStorage.copyAudio(
                    this,
                    uri,
                    AudioStorage.UNLOCK_SOUND
                )
                val project = ProjectManager.getProject()
                val displayName = AudioStorage.getDisplayName(this, uri)
                val duration = AudioStorage.getDuration(this, uri)
                project.unlockSoundPath = AudioStorage.UNLOCK_SOUND
                project.unlockSoundDisplayName = displayName
                project.unlockSoundDuration = duration
                findViewById<TextView>(R.id.textUnlockSoundFile).text = displayName
                findViewById<TextView>(R.id.textUnlockSoundDuration).text =
                    getString(R.string.duration_label, AudioStorage.formatDuration(duration))
                ProjectManager.saveProject(project)
                editor.save()
            }

            FilePicker.REQUEST_EXPORT_PROJECT -> {

                val previewBitmap = exportPreviewBitmap
                exportPreviewBitmap = null

                val container = android.widget.LinearLayout(this).apply {
                    orientation = android.widget.LinearLayout.VERTICAL
                    setPadding(48, 32, 48, 16)
                }
                val label = TextView(this).apply {
                    text = getString(R.string.export_progress)
                    textSize = 16f
                }
                val bar = ProgressBar(
                    this,
                    null,
                    android.R.attr.progressBarStyleHorizontal
                ).apply {
                    max = 100
                    isIndeterminate = false
                    progress = 0
                }
                val detail = TextView(this).apply {
                    text = "0 %"
                    textSize = 13f
                    setPadding(0, 16, 0, 0)
                }
                container.addView(label)
                container.addView(bar)
                container.addView(detail)

                val dialog = AlertDialog.Builder(this)
                    .setView(container)
                    .setCancelable(false)
                    .create()
                dialog.show()

                lifecycleScope.launch {
                    val ok = try {
                        withContext(Dispatchers.IO) {
                            ProjectExporter.export(
                                this@MainActivity,
                                uri,
                                previewBitmap
                            ) { p ->
                                runOnUiThread {
                                    val pct = (p * 100f).toInt().coerceIn(0, 100)
                                    bar.progress = pct
                                    detail.text = "$pct %"
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        false
                    }

                    dialog.dismiss()
                    if (ok) {
                        Toast.makeText(
                            this@MainActivity,
                            getString(R.string.export_success),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            getString(R.string.export_error),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            
            FilePicker.REQUEST_IMPORT_PROJECT -> {

                // Antes de importar: borrar reversas del proyecto actual
                ReverseVideoProcessor.clearAll(this)

                ProjectImporter.import(
                    this,
                    uri
                )
                
                reloadProjectUI()

                findViewById<WallpaperPreviewView>(
                    R.id.previewView
                ).reloadPlayers()
                
            }
    
        }
    
    }
    
    private fun loadOverlaySettings() {

        val overlay =
            ProjectManager
                .getProject()
                .overlay
    
        findViewById<Slider>(
            R.id.sliderOverlayAlpha
        ).value =
            overlay.opacity * 100f
    
        findViewById<TextView>(
            R.id.textOverlayAlphaValue
        ).text =
            (overlay.opacity * 100f)
                .toInt()
                .toString()

        findViewById<MaterialCheckBox>(
            R.id.checkOverlayDisableOnLock
        ).isChecked =
            overlay.disableOnLockScreen

        findViewById<MaterialCheckBox>(
            R.id.checkOverlayDisableOnLauncher
        ).isChecked =
            overlay.disableOnLauncher

        findViewById<MaterialCheckBox>(
            R.id.checkOverlayEnableLauncherFadeOut
        ).apply {
            isChecked = overlay.enableLauncherFadeOut
            visibility = if (overlay.disableOnLauncher) View.VISIBLE else View.GONE
        }

        findViewById<MaterialCheckBox>(
            R.id.checkVideoOlEnabled
        ).isChecked = overlay.layerEnabled
        
        findViewById<RadioGroup>(
            R.id.radioGroupOverlayAspect
        ).check(
            when (overlay.aspectMode) {
                
                OverlayAspectMode.ORIGINAL ->
                    R.id.radioOverlayAspectOriginal
        
                OverlayAspectMode.SCREEN ->
                    R.id.radioOverlayAspectScreen
            }
        )
    
        findViewById<Slider>(
            R.id.sliderOverlayZoom
        ).value =
            overlay.scale * 100f
    
        findViewById<TextView>(
            R.id.textOverlayZoomValue
        ).text =
            (overlay.scale * 100f)
                .toInt()
                .toString()
    
        findViewById<Slider>(
            R.id.sliderOverlayPosX
        ).value =
            PositionCoords.forSlider(overlay.x)
    
        findViewById<TextView>(
            R.id.textOverlayPosXValue
        ).text =
            overlay.x.toInt().toString()
    
        findViewById<Slider>(
            R.id.sliderOverlayPosY
        ).value =
            PositionCoords.forSlider(overlay.y)
    
        findViewById<TextView>(
            R.id.textOverlayPosYValue
        ).text =
            overlay.y.toInt().toString()
    
        findViewById<Slider>(
            R.id.sliderOverlayRotation
        ).value =
            overlay.rotation
    
        findViewById<TextView>(
            R.id.textOverlayRotationValue
        ).text =
            overlay.rotation.toInt().toString()
        
        // -----------------------------
        // Audio Overlay
        // -----------------------------
        
        val volume =
            overlay.soundVolume * 100f
        
        findViewById<Slider>(
            R.id.sliderOverlaySoundVolume
        ).value =
            volume
        
        findViewById<TextView>(
            R.id.textOverlaySoundVolumeValue
        ).text =
            volume.toInt().toString()
        
        findViewById<ImageView>(
            R.id.imageOverlaySoundIcon
        ).setImageResource(
        
            if (volume == 0f)
        
                R.drawable.baseline_volume_off_24
        
            else
        
                R.drawable.baseline_volume_up_24
        
        )
        
        findViewById<TextView>(
            R.id.textOverlaySoundFile
        ).text =
            overlay.soundDisplayName
                ?: getString(R.string.no_sound_selected)
        
        findViewById<TextView>(
            R.id.textOverlaySoundDuration
        ).text =
        
            if (overlay.soundDuration > 0L)
        
                getString(R.string.duration_label, AudioStorage.formatDuration(
                        overlay.soundDuration
                    ))
        
            else
        
                getString(R.string.duration_placeholder)
    }
    
    private fun loadVideoLayerSettings() {

        val layer =
            ProjectManager
                .getProject()
                .layers
                .firstOrNull()
                ?: return

        findViewById<MaterialCheckBox>(
            R.id.checkVideoBgEnabled
        ).isChecked = layer.enabled
        
        // -----------------------------
        // Aspect Ratio
        // -----------------------------
        
        when (layer.fitMode) {

            VideoFitMode.FIT ->
                findViewById<MaterialButton>(
                    R.id.buttonFit
                ).isChecked = true
        
            VideoFitMode.FILL ->
                findViewById<MaterialButton>(
                    R.id.buttonFill
                ).isChecked = true
        
            VideoFitMode.STRETCH ->
                findViewById<MaterialButton>(
                    R.id.buttonStretch
                ).isChecked = true
        
            VideoFitMode.FREE ->
                findViewById<MaterialButton>(
                    R.id.buttonFree
                ).isChecked = true
        }
        
        findViewById<RadioGroup>(
            R.id.radioAspectRatio
        ).check(
        
            when (layer.aspectMode) {
        
                VideoAspectMode.R16_9 ->
                    R.id.radioAspect16x9
        
                VideoAspectMode.R16_10 ->
                    R.id.radioAspect16x10
        
                VideoAspectMode.R18_9 ->
                    R.id.radioAspect18x9
                
                VideoAspectMode.R20_9 ->
                    R.id.radioAspect20x9
        
                VideoAspectMode.R4_3 ->
                    R.id.radioAspect4x3
        
                VideoAspectMode.R3_2 ->
                    R.id.radioAspect3x2
        
                else ->
                    R.id.radioAspectOriginal
            }
        
        )
        
        // -----------------------------
        // Transformaciones
        // -----------------------------
        
        findViewById<Slider>(
            R.id.sliderVideoZoom
        ).value =
            layer.scale
    
        findViewById<TextView>(
            R.id.textVideoZoomValue
        ).text =
            layer.scale.toInt().toString()
    
        findViewById<Slider>(
            R.id.sliderVideoPosX
        ).value =
            PositionCoords.forSlider(layer.x)
    
        findViewById<TextView>(
            R.id.textVideoPosXValue
        ).text =
            layer.x.toInt().toString()
    
        findViewById<Slider>(
            R.id.sliderVideoPosY
        ).value =
            PositionCoords.forSlider(layer.y)
    
        findViewById<TextView>(
            R.id.textVideoPosYValue
        ).text =
            layer.y.toInt().toString()

        findViewById<Slider>(
            R.id.sliderVideoAlpha
        ).value =
            (layer.opacity * 100f).coerceIn(0f, 100f)

        findViewById<TextView>(
            R.id.textVideoAlphaValue
        ).text =
            (layer.opacity * 100f).toInt().toString()

        findViewById<MaterialCheckBox>(
            R.id.checkVideoDisableOnLock
        ).isChecked = layer.disableOnLockScreen

        findViewById<MaterialCheckBox>(
            R.id.checkVideoDisableOnLauncher
        ).isChecked = layer.disableOnLauncher

        findViewById<MaterialCheckBox>(
            R.id.checkVideoEnableLauncherFadeOut
        ).apply {
            isChecked = layer.enableLauncherFadeOut
            visibility = if (layer.disableOnLauncher) View.VISIBLE else View.GONE
        }
        
        // -----------------------------
        // Audio
        // -----------------------------
    
        val volume =
            layer.soundVolume * 100f
    
        findViewById<Slider>(
            R.id.sliderBgSoundVolume
        ).value =
            volume
    
        findViewById<TextView>(
            R.id.textBgSoundVolumeValue
        ).text =
            volume.toInt().toString()
    
        findViewById<ImageView>(
            R.id.imageBgSoundIcon
        ).setImageResource(
    
            if (volume == 0f)
    
                R.drawable.baseline_volume_off_24
    
            else
    
                R.drawable.baseline_volume_up_24
    
        )
    
        findViewById<TextView>(
            R.id.textBgSoundFile
        ).text =
            layer.soundDisplayName
                ?: getString(R.string.no_sound_selected)
    
        findViewById<TextView>(
            R.id.textBgSoundDuration
        ).text =
    
            if (
                layer.soundDuration > 0
            )
    
                getString(R.string.duration_label, AudioStorage.formatDuration(
                        layer.soundDuration
                    ))
    
            else
    
                getString(R.string.duration_placeholder)
        
        updateVideoModeUI()
    
    }
    
    private fun updateVideoModeUI() {

        FileLogger.log(
            this,
            "Entró a updateVideoModeUI()"
        )
    
        val freeCard =
            findViewById<MaterialCardView>(
                R.id.cardFreeMode
            )
    
        FileLogger.log(
            this,
            "freeCard = $freeCard"
        )
    
        val mode = readVideoFitModeFromUI()
    
        FileLogger.log(
            this,
            "mode = $mode"
        )
    
        
        freeCard.visibility =
            if (mode == VideoFitMode.FREE)
                View.VISIBLE
            else
                View.GONE
        
    }
    
    private fun readVideoFitModeFromUI(): VideoFitMode {

        val toggle =
            findViewById<MaterialButtonToggleGroup>(
                R.id.toggleVideoMode
            )
    
        return when (toggle.checkedButtonId) {
    
            R.id.buttonFit ->
                VideoFitMode.FIT
    
            R.id.buttonFill ->
                VideoFitMode.FILL
    
            R.id.buttonFree ->
                VideoFitMode.FREE
    
            else ->
                VideoFitMode.STRETCH
        }
    }
    
    private fun readOverlaySettingsFromUI(): OverlaySettings {

        val oldOverlay =
            ProjectManager
                .getProject()
                .overlay
    
        val overlay =
            oldOverlay.copy()
    
        overlay.videoPath =
            ProjectManager
                .getProject()
                .overlay
                .videoPath
    
        overlay.opacity =
            findViewById<Slider>(
                R.id.sliderOverlayAlpha
            ).value / 100f
    
        overlay.scale =
            findViewById<Slider>(
                R.id.sliderOverlayZoom
            ).value / 100f
    
        overlay.x =
            findViewById<Slider>(
                R.id.sliderOverlayPosX
            ).value
    
        overlay.y =
            findViewById<Slider>(
                R.id.sliderOverlayPosY
            ).value
    
        overlay.rotation =
            findViewById<Slider>(
                R.id.sliderOverlayRotation
            ).value
    
        overlay.chromaEnabled =
            findViewById<MaterialCheckBox>(
                R.id.checkOverlayChroma
            ).isChecked

        overlay.disableOnLockScreen =
            findViewById<MaterialCheckBox>(
                R.id.checkOverlayDisableOnLock
            ).isChecked

        overlay.disableOnLauncher =
            findViewById<MaterialCheckBox>(
                R.id.checkOverlayDisableOnLauncher
            ).isChecked

        overlay.enableLauncherFadeOut =
            findViewById<MaterialCheckBox>(
                R.id.checkOverlayEnableLauncherFadeOut
            ).isChecked

        overlay.layerEnabled =
            findViewById<MaterialCheckBox>(
                R.id.checkVideoOlEnabled
            ).isChecked
        
        overlay.chromaColor =
            ProjectManager
                .getProject()
                .overlay
                .chromaColor
        
        overlay.threshold =
            findViewById<Slider>(
                R.id.sliderChromaThreshold
            ).value
        
        overlay.softness =
            findViewById<Slider>(
                R.id.sliderChromaSoftness
            ).value
        
        // -----------------------------
        // Audio
        // -----------------------------
        
        overlay.soundVolume =
            findViewById<Slider>(
                R.id.sliderOverlaySoundVolume
            ).value / 100f
        
        overlay.soundEnabled =
            overlay.soundVolume > 0f

        // Sonido al desbloquear
        val proj = ProjectManager.getProject()
        proj.unlockSoundVolume =
            findViewById<Slider>(R.id.sliderUnlockSoundVolume).value / 100f
        proj.unlockSoundEnabled = proj.unlockSoundVolume > 0f
        
        // -----------------------------
        // Aspect Ratio
        // -----------------------------
        
        overlay.aspectMode =
            when (
                findViewById<RadioGroup>(
                    R.id.radioGroupOverlayAspect
                ).checkedRadioButtonId
            ) {
                R.id.radioOverlayAspectOriginal ->
                    OverlayAspectMode.ORIGINAL
        
                R.id.radioOverlayAspectScreen ->
                    OverlayAspectMode.SCREEN
                
                else ->
                    OverlayAspectMode.ORIGINAL
            }
    
        return overlay
    }
    
    private fun confirmClearUnusedFonts() {
        val project = ProjectManager.getProject()
        val clock = project.clock
        val keepText = mutableSetOf<String>()
        clock.clockFont?.takeIf { it.isNotBlank() }?.let { keepText += it }
        clock.dateFont?.takeIf { it.isNotBlank() }?.let { keepText += it }
        project.widgetLayers.forEach { w ->
            w.fontName?.takeIf { it.isNotBlank() }?.let { keepText += it }
        }
        val keepIcons = project.widgetLayers
            .mapNotNull { it.iconFontName?.takeIf { n -> n.isNotBlank() } }
            .toSet()

        val keepMsg = buildString {
            if (keepText.isNotEmpty()) append(getString(R.string.clear_fonts_keep_text, keepText.joinToString(", ")))
            if (keepIcons.isNotEmpty()) {
                if (isNotEmpty()) append("\n")
                append(getString(R.string.clear_fonts_keep_icons, keepIcons.joinToString(", ")))
            }
            if (isEmpty()) append(getString(R.string.clear_fonts_keep_none))
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.clear_fonts_title)
            .setMessage(getString(R.string.clear_fonts_confirm, keepMsg))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                val deletedText = FontStorage.clearUnusedFonts(this, keepText)
                val deletedIcons = try {
                    com.romaster.livewallengine.font.IconFontStorage.clearUnused(this, keepIcons)
                } catch (_: Exception) {
                    0
                }
                // Restaurar selección desde el proyecto (no resetear a predeterminada)
                val clock = ProjectManager.getProject().clock
                setupFontDropdown(R.id.dropClockFont, clock.clockFont)
                setupFontDropdown(R.id.dropDateFont, clock.dateFont)
                rebuildWidgetLayerCards()
                val total = deletedText + deletedIcons
                Toast.makeText(
                    this,
                    if (total == 0) getString(R.string.clear_fonts_none)
                    else getString(R.string.clear_fonts_done, total, deletedText, deletedIcons),
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun setupFontDropdowns() {
        val clock = ProjectManager.getProject().clock
        setupFontDropdown(R.id.dropClockFont, clock.clockFont)
        setupFontDropdown(R.id.dropDateFont, clock.dateFont)
    }
    
    private fun reloadFontLibrary() {

        val clockSelection =
            findViewById<AutoCompleteTextView>(
                R.id.dropClockFont
            ).text
                .toString()
    
        val dateSelection =
            findViewById<AutoCompleteTextView>(
                R.id.dropDateFont
            ).text
                .toString()
    
        setupFontDropdown(
            R.id.dropClockFont,
            clockSelection
        )
    
        setupFontDropdown(
            R.id.dropDateFont,
            dateSelection
        )
    }
    
    private fun setupFontDropdown(

        dropdownId: Int,
    
        selected: String? = null
    
    ) {
    
        val fonts =
            mutableListOf<String>()
    
        fonts.add(
            "Fuente predeterminada"
        )
    
        fonts.addAll(
            FontStorage.getInstalledFonts(
                this
            )
        )
    
        val adapter =
            ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                fonts
            )
    
        val dropdown =
            findViewById<AutoCompleteTextView>(
                dropdownId
            )
    
        dropdown.setAdapter(
            adapter
        )
    
        val preferred = selected?.takeIf { it.isNotBlank() }
        val index = when {
            preferred == null -> 0 // Fuente predeterminada
            fonts.indexOf(preferred) >= 0 -> fonts.indexOf(preferred)
            else -> fonts.indexOfFirst { it.equals(preferred, ignoreCase = true) }
                .takeIf { it >= 0 } ?: 0
        }

        dropdown.setText(fonts[index], false)
    
        dropdown.setOnItemClickListener {
    
            _, _, _, _ ->
    
            if (!loadingUI) {
    
                updatePreviewProject()
            }
        }
    }
    
    private fun refreshPreview() {

        findViewById<WallpaperPreviewView>(
            R.id.previewView
        ).refresh()
    }
    
    private fun updatePreviewProject() {

        syncProjectFromUI()
    
        refreshPreview()
    
        editor.save()
    
    }
    
    private fun syncProjectFromUI() {

        val project =
            ProjectManager.getProject()
    
        project.clock =
            readClockSettingsFromUI()
    
        project.overlay =
            readOverlaySettingsFromUI()
        
        readPlaybackSettingsFromUI()
    
        val layer =
            readVideoLayerFromUI()
    
        if (project.layers.isEmpty()) {
            project.layers.add(layer)
        } else {
            project.layers[0] = layer
        }
    
    }
    

    /**
     * Pregunta si re-encodear el video (bucles más suaves) o copiarlo tal cual.
     */
    private fun offerVideoImport(uri: Uri, isOverlay: Boolean) {
        AlertDialog.Builder(this)
            .setTitle(R.string.video_rectify_title)
            .setMessage(getString(R.string.video_rectify_message))
            .setPositiveButton(R.string.yes) { _, _ ->
                importVideoWithTranscode(uri, isOverlay)
            }
            .setNegativeButton(R.string.no) { _, _ ->
                importVideoDirect(uri, isOverlay)
            }
            .setCancelable(true)
            .show()
    }

    private fun importVideoDirect(uri: Uri, isOverlay: Boolean) {
        try {
            val path = if (isOverlay) {
                VideoStorage.importOverlayVideo(this, uri)
            } else {
                VideoStorage.importWallpaperVideo(this, uri)
            }
            applyImportedVideo(path, isOverlay)
            Toast.makeText(this, getString(R.string.video_imported), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                getString(R.string.video_import_error, e.message ?: e.javaClass.simpleName),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun importVideoWithTranscode(uri: Uri, isOverlay: Boolean) {
        val outName = if (isOverlay) {
            VideoStorage.OVERLAY_VIDEO
        } else {
            VideoStorage.WALLPAPER_VIDEO
        }
        val outFile = VideoStorage.getVideoFile(this, outName)

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 32, 48, 16)
        }
        val label = TextView(this).apply {
            text = getString(R.string.video_rectifying)
            textSize = 16f
        }
        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            isIndeterminate = false
            progress = 0
        }
        val detail = TextView(this).apply {
            text = "0 %"
            textSize = 13f
            setPadding(0, 16, 0, 0)
        }
        container.addView(label)
        container.addView(bar)
        container.addView(detail)

        val dialog = AlertDialog.Builder(this)
            .setView(container)
            .setCancelable(false)
            .create()
        dialog.show()

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    VideoTranscoder.transcode(
                        context = this@MainActivity,
                        sourceUri = uri,
                        outputFile = outFile
                    ) { p ->
                        runOnUiThread {
                            val pct = (p * 100f).toInt().coerceIn(0, 100)
                            bar.progress = pct
                            detail.text = "$pct %"
                        }
                    }
                }
                applyImportedVideo(outName, isOverlay)
                dialog.dismiss()
                Toast.makeText(
                    this@MainActivity,
                    "Video rectificado e importado",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                dialog.dismiss()
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.video_rectify_error, e.message ?: e.javaClass.simpleName),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun applyImportedVideo(path: String, isOverlay: Boolean) {
        val project = ProjectManager.getProject()
        if (isOverlay) {
            project.overlayVideo = path
            clearPingPong(locked = true)
            clearPingPong(locked = false)
            loadingUI = true
            findViewById<CheckBox>(R.id.checkCueLockedPingPong).isChecked = false
            findViewById<CheckBox>(R.id.checkCueUnlockedPingPong).isChecked = false
            loadingUI = false
        } else {
            project.wallpaperVideo = path
        }
        editor.save()
        refreshPreview()
        findViewById<WallpaperPreviewView>(R.id.previewView).reloadPlayers()
    }

    /**
     * Carga black_screen.mp4 desde res/raw como video de usuario
     * (sí se exporta en el zip, a diferencia del test por defecto).
     */
    private fun loadBlackScreenVideo(isOverlay: Boolean) {
        try {
            val path = VideoStorage.copyFromRaw(this, R.raw.black_screen, isOverlay)
            applyImportedVideo(path, isOverlay)
            Toast.makeText(
                this,
                if (isOverlay) getString(R.string.video_black_ol) else getString(R.string.video_black_bg),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error: ${e.message ?: e.javaClass.simpleName}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Reset de fábrica de la tab Video-BG o Video-OL:
     * - borra el video en disco y deja la ruta en null (player → res/raw/test.mp4)
     * - restaura todos los settings de esa tab a DefaultProject
     * - refresca la UI de esa tab
     */
    private fun resetVideoSlot(isOverlay: Boolean) {
        try {
            val fileName = if (isOverlay) {
                VideoStorage.OVERLAY_VIDEO
            } else {
                VideoStorage.WALLPAPER_VIDEO
            }
            val file = VideoStorage.getVideoFile(this, fileName)
            if (file.exists()) {
                file.delete()
            }

            val defaults = DefaultProject.create()
            val project = ProjectManager.getProject()

            if (isOverlay) {
                project.overlayVideo = null
                project.overlay = defaults.overlay.copy()
                clearPingPong(locked = true)
                clearPingPong(locked = false)
            } else {
                project.wallpaperVideo = null
                val defaultLayer = defaults.layers.firstOrNull()?.copy()
                    ?: com.romaster.livewallengine.model.VideoLayer()
                if (project.layers.isEmpty()) {
                    project.layers.add(defaultLayer)
                } else {
                    project.layers[0] = defaultLayer
                }
            }

            editor.save()

            loadingUI = true
            try {
                if (isOverlay) {
                    loadOverlaySettings()
                    findViewById<CheckBox>(R.id.checkCueLockedPingPong)?.isChecked = false
                    findViewById<CheckBox>(R.id.checkCueUnlockedPingPong)?.isChecked = false
                } else {
                    loadVideoLayerSettings()
                }
            } finally {
                loadingUI = false
            }

            refreshPreview()
            findViewById<WallpaperPreviewView>(R.id.previewView).reloadPlayers()
            Toast.makeText(
                this,
                if (isOverlay) getString(R.string.video_reset_ol)
                else getString(R.string.video_reset_bg),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                getString(R.string.error_generic, e.message ?: e.javaClass.simpleName),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Importa un GIF → MP4 (nombres fijos wallpaper/overlay).
     * Antes pregunta si se quiere rellenar la transparencia con un color
     * (para usar luego como chroma key).
     */
    private fun importGifAsVideo(uri: android.net.Uri, isOverlay: Boolean) {
        AlertDialog.Builder(this)
            .setTitle(R.string.gif_transparency_title)
            .setMessage(getString(R.string.gif_transparency_message))
            .setPositiveButton(R.string.yes) { _, _ ->
                // Mismo selector que tipografías / colores del reloj
                ColorPickerDialog.show(
                    this,
                    "#00FF00" // verde típico de chroma por defecto
                ) { hex ->
                    val fill = try {
                        android.graphics.Color.parseColor(hex)
                    } catch (_: Exception) {
                        android.graphics.Color.GREEN
                    }
                    startGifConversion(uri, isOverlay, fill)
                }
            }
            .setNegativeButton(R.string.no) { _, _ ->
                // Fondo negro (comportamiento anterior)
                startGifConversion(uri, isOverlay, android.graphics.Color.BLACK)
            }
            .setNeutralButton(getString(R.string.cancel), null)
            .show()
    }

    private fun startGifConversion(
        uri: android.net.Uri,
        isOverlay: Boolean,
        transparencyFillColor: Int
    ) {
        val outName = if (isOverlay) {
            VideoStorage.OVERLAY_VIDEO
        } else {
            VideoStorage.WALLPAPER_VIDEO
        }
        val outFile = VideoStorage.getVideoFile(this, outName)

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 32, 48, 16)
        }
        val label = TextView(this).apply {
            text = getString(R.string.gif_converting)
            textSize = 16f
        }
        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            isIndeterminate = false
            progress = 0
        }
        val detail = TextView(this).apply {
            text = "0 %"
            textSize = 13f
            setPadding(0, 16, 0, 0)
        }
        container.addView(label)
        container.addView(bar)
        container.addView(detail)

        val dialog = AlertDialog.Builder(this)
            .setView(container)
            .setCancelable(false)
            .create()
        dialog.show()

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    GifToMp4Converter.convert(
                        context = this@MainActivity,
                        sourceUri = uri,
                        outputFile = outFile,
                        transparencyFillColor = transparencyFillColor
                    ) { p ->
                        runOnUiThread {
                            val pct = (p * 100f).toInt().coerceIn(0, 100)
                            bar.progress = pct
                            detail.text = "$pct %"
                        }
                    }
                }

                val project = ProjectManager.getProject()
                if (isOverlay) {
                    project.overlayVideo = outName
                    clearPingPong(locked = true)
                    clearPingPong(locked = false)
                    loadingUI = true
                    findViewById<CheckBox>(R.id.checkCueLockedPingPong).isChecked = false
                    findViewById<CheckBox>(R.id.checkCueUnlockedPingPong).isChecked = false
                    loadingUI = false
                } else {
                    project.wallpaperVideo = outName
                }
                editor.save()
                dialog.dismiss()
                Toast.makeText(
                    this@MainActivity,
                    "GIF importado como video",
                    Toast.LENGTH_SHORT
                ).show()
                refreshPreview()
                findViewById<WallpaperPreviewView>(R.id.previewView).reloadPlayers()
            } catch (e: Exception) {
                dialog.dismiss()
                Toast.makeText(
                    this@MainActivity,
                    "Error al convertir GIF: ${e.message ?: e.javaClass.simpleName}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun reloadProjectUI() {
        loadingUI = true
        try {
            reloadFontLibrary()
            rebuildImageLayerCards()
            rebuildWidgetLayerCards()
            rebuildAnimationLayerCards()
            rebuildEffectLayerCards()
            loadVideoLayerSettings()
            loadOverlaySettings()
            loadChromaSettings()
            loadPlaybackSettings()
            loadClockSettings()
        } finally {
            loadingUI = false
        }
        refreshPreview()
        try {
            findViewById<WallpaperPreviewView>(R.id.previewView).reloadWidgetLayers()
        } catch (_: Exception) {
        }
    }

    /**
     * Misma lógica que [reloadProjectUI] pero cediendo el main thread entre
     * bloques pesados (proyectos con muchas capas / widgets / efectos).
     */
    private suspend fun reloadProjectUIAsync() {
        loadingUI = true
        try {
            reloadFontLibrary()
            yield()
            rebuildImageLayerCards()
            yield()
            rebuildWidgetLayerCards()
            yield()
            rebuildAnimationLayerCards()
            yield()
            rebuildEffectLayerCards()
            yield()
            loadVideoLayerSettings()
            loadOverlaySettings()
            loadChromaSettings()
            loadPlaybackSettings()
            loadClockSettings()
        } finally {
            loadingUI = false
        }
        refreshPreview()
        try {
            findViewById<WallpaperPreviewView>(R.id.previewView).reloadWidgetLayers()
        } catch (_: Exception) {
        }
    }
    
    private fun readClockSettingsFromUI(): ClockSettings {

        val clock = ClockSettings()
        
        clock.enabledOnLockScreen =
            findViewById<CheckBox>(
                R.id.checkClockLockScreen
            ).isChecked

        clock.crystalMode =
            findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
                R.id.checkClockCrystal
            ).isChecked

        clock.crystalBlur =
            findViewById<com.google.android.material.slider.Slider>(
                R.id.sliderClockCrystalBlur
            ).value
        clock.crystalDefocusLevel = when (
            findViewById<android.widget.RadioGroup>(R.id.radioClockCrystalDefocus)
                .checkedRadioButtonId
        ) {
            R.id.radioClockDefocusLow -> 1
            R.id.radioClockDefocusMid -> 2
            R.id.radioClockDefocusHigh -> 3
            else -> 0
        }
        // crystalTextureFile se gestiona al cargar/quitar textura
        clock.crystalTextureFile =
            ProjectManager.getProject().clock.crystalTextureFile

        clock.reflectionEnabled =
            findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
                R.id.checkClockReflection
            ).isChecked

        clock.bevelEnabled =
            findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
                R.id.checkClockBevel
            ).isChecked

        clock.reflectionOpacity =
            findViewById<com.google.android.material.slider.Slider>(
                R.id.sliderClockReflectionOpacity
            ).value

        clock.reflectionGap =
            findViewById<com.google.android.material.slider.Slider>(
                R.id.sliderClockReflectionGap
            ).value

        clock.reflectionAmount =
            findViewById<com.google.android.material.slider.Slider>(
                R.id.sliderClockReflectionAmount
            ).value

        clock.bevelAngle =
            findViewById<com.google.android.material.slider.Slider>(
                R.id.sliderClockBevelAngle
            ).value

        clock.bevelStrength =
            findViewById<com.google.android.material.slider.Slider>(
                R.id.sliderClockBevelStrength
            ).value
clock.enabled =
            findViewById<CheckBox>(
                R.id.checkClock
            ).isChecked
    
        clock.showDate =
            findViewById<CheckBox>(
                R.id.checkDate
            ).isChecked

        clock.dateUppercase =
            findViewById<CheckBox>(R.id.checkDateUppercase).isChecked
        clock.dateTitleCase =
            findViewById<CheckBox>(R.id.checkDateTitleCase).isChecked
        clock.dateStripDiacritics =
            findViewById<CheckBox>(R.id.checkDateStripDiacritics).isChecked
    
        clock.timeFormat =
            when (
                findViewById<RadioGroup>(
                    R.id.radioTimeFormat
                ).checkedRadioButtonId
            ) {
    
                R.id.radioHHMMSS ->
                    TimeFormat.HH_MM_SS

                R.id.radioHHMMVertical ->
                    TimeFormat.HH_MM_VERTICAL
    
                R.id.radioAMPM ->
                    TimeFormat.HH_MM_AM_PM
    
                else ->
                    TimeFormat.HH_MM
            }

        clock.verticalHhMmGap =
            findViewById<com.google.android.material.slider.Slider>(
                R.id.sliderVerticalHhMmGap
            ).value
    
        clock.dateFormat =
            when (
                findViewById<RadioGroup>(
                    R.id.radioDateFormat
                ).checkedRadioButtonId
            ) {
    
                R.id.radioDateNumeric ->
                    DateFormat.DD_MM_YYYY
    
                R.id.radioDateLong ->
                    DateFormat.DOW_DD_MON_YYYY
    
                else ->
                    DateFormat.DOW_DD_MON
            }
    
        clock.clockSize =
            findViewById<Slider>(
                R.id.sliderClockSize
            ).value
    
        clock.dateSize =
            findViewById<Slider>(
                R.id.sliderDateSize
            ).value
        
        clock.x =
            findViewById<Slider>(
                R.id.sliderX
            ).value
        
        clock.y =
            findViewById<Slider>(
                R.id.sliderY
            ).value

        clock.centerOnColon =
            findViewById<MaterialSwitch>(
                R.id.switchCenterOnColon
            ).isChecked

        clock.behindVideoOverlay =
            findViewById<MaterialSwitch>(
                R.id.switchClockBehindOverlay
            ).isChecked

        clock.swapTimeAndDate =
            findViewById<MaterialSwitch>(
                R.id.switchSwapTimeDate
            ).isChecked

        clock.allowOverlap =
            findViewById<CheckBox>(
                R.id.checkAllowOverlap
            ).isChecked

        clock.clockVerticalDeform =
            findViewById<Slider>(
                R.id.sliderClockVerticalDeform
            ).value

        clock.dateVerticalDeform =
            findViewById<Slider>(
                R.id.sliderDateVerticalDeform
            ).value


        clock.clockBorderWidth =
            findViewById<Slider>(
                R.id.sliderClockBorderWidth
            ).value

        clock.dateBorderWidth =
            findViewById<Slider>(
                R.id.sliderDateBorderWidth
            ).value

        clock.clockBorderColor = clockBorderColorHex
        clock.dateBorderColor = dateBorderColorHex

        clock.fontWidth =
            findViewById<Slider>(R.id.sliderFontWidth).value
        clock.fontWeight =
            findViewById<Slider>(R.id.sliderFontWeight).value
        clock.fontOpticalSize =
            findViewById<Slider>(R.id.sliderFontOpticalSize).value
        clock.fontGrade =
            findViewById<Slider>(R.id.sliderFontGrade).value
        clock.fontSlant =
            findViewById<Slider>(R.id.sliderFontSlant).value
        clock.fontXopq =
            findViewById<Slider>(R.id.sliderFontXopq).value
        clock.fontYopq =
            findViewById<Slider>(R.id.sliderFontYopq).value
        clock.fontXtra =
            findViewById<Slider>(R.id.sliderFontXtra).value
        clock.fontYtuc =
            findViewById<Slider>(R.id.sliderFontYtuc).value
        clock.fontYtlc =
            findViewById<Slider>(R.id.sliderFontYtlc).value
        clock.fontYtas =
            findViewById<Slider>(R.id.sliderFontYtas).value
        clock.fontYtde =
            findViewById<Slider>(R.id.sliderFontYtde).value
        clock.fontYtfi =
            findViewById<Slider>(R.id.sliderFontYtfi).value
        
        clock.dateSpacing =
            dateSpacingValue
    
        clock.alignment =
            when (
                findViewById<RadioGroup>(
                    R.id.radioAlign
                ).checkedRadioButtonId
            ) {
    
                R.id.radioAlignLeft ->
                    TextAlignment.LEFT
    
                R.id.radioAlignRight ->
                    TextAlignment.RIGHT
    
                else ->
                    TextAlignment.CENTER
            }
    
        clock.clockColor =
            clockColorHex
        
        clock.dateColor =
            dateColorHex

        clock.multicolorClock =
            findViewById<com.google.android.material.checkbox.MaterialCheckBox>(
                R.id.checkClockMulticolor
            ).isChecked
        clock.minutesColor = minutesColorHex
        clock.colonColor = colonColorHex
        clock.secondsColor = secondsColorHex
        clock.amPmColor = amPmColorHex
    
        clock.clockFont =
            findViewById<AutoCompleteTextView>(
                R.id.dropClockFont
            ).text
                .toString()
                .takeIf {
                    it != "Fuente predeterminada"
                }
    
        clock.dateFont =
            findViewById<AutoCompleteTextView>(
                R.id.dropDateFont
            ).text
                .toString()
                .takeIf {
                    it != "Fuente predeterminada"
                }
    
        return clock
    }
    
    private fun readVideoLayerFromUI(): VideoLayer {
    
        val oldLayer =
            ProjectManager
                .getProject()
                .layers
                .firstOrNull()
    
        val layer =
            oldLayer ?: VideoLayer()

        layer.enabled =
            findViewById<MaterialCheckBox>(
                R.id.checkVideoBgEnabled
            ).isChecked
    
        // -----------------------------
        // Aspect Ratio
        // -----------------------------
        
        layer.fitMode = readVideoFitModeFromUI()

        FileLogger.log(
            this,
            "readVideoLayerFromUI -> fitMode=${layer.fitMode}"
        )
        
        layer.aspectMode =
            when (
                findViewById<RadioGroup>(
                    R.id.radioAspectRatio
                ).checkedRadioButtonId
            ) {
        
                R.id.radioAspect16x9 ->
                    VideoAspectMode.R16_9
        
                R.id.radioAspect16x10 ->
                    VideoAspectMode.R16_10
        
                R.id.radioAspect18x9 ->
                    VideoAspectMode.R18_9
                
                R.id.radioAspect20x9 ->
                VideoAspectMode.R20_9
        
                R.id.radioAspect4x3 ->
                    VideoAspectMode.R4_3
        
                R.id.radioAspect3x2 ->
                    VideoAspectMode.R3_2
        
                else ->
                    VideoAspectMode.ORIGINAL
            }
        // -----------------------------
        // Transformaciones
        // -----------------------------
    
        layer.scale =
            findViewById<Slider>(
                R.id.sliderVideoZoom
            ).value
    
        layer.x =
            findViewById<Slider>(
                R.id.sliderVideoPosX
            ).value
    
        layer.y =
            findViewById<Slider>(
                R.id.sliderVideoPosY
            ).value

        layer.opacity =
            findViewById<Slider>(
                R.id.sliderVideoAlpha
            ).value / 100f

        layer.disableOnLockScreen =
            findViewById<MaterialCheckBox>(
                R.id.checkVideoDisableOnLock
            ).isChecked

        layer.disableOnLauncher =
            findViewById<MaterialCheckBox>(
                R.id.checkVideoDisableOnLauncher
            ).isChecked

        layer.enableLauncherFadeOut =
            findViewById<MaterialCheckBox>(
                R.id.checkVideoEnableLauncherFadeOut
            ).isChecked
    
        // -----------------------------
        // Audio
        // -----------------------------
    
        layer.soundVolume =
            findViewById<Slider>(
                R.id.sliderBgSoundVolume
            ).value / 100f
    
        layer.soundEnabled =
            layer.soundVolume > 0f
    
        return layer
    
    }
    
    private fun setupPreviewSize() {

        val previewCard =
            findViewById<MaterialCardView>(
                R.id.cardPreview
            )

        // Misma fuente de tamaño que el wallpaper y el virtual size del preview.
        val (screenWidth, screenHeight) = realScreenSizePx()

        // ~65% del alto, manteniendo aspect ratio EXACTO de la pantalla real.
        val previewHeight =
            (screenHeight * 0.65f).toInt()

        val previewWidth =
            (previewHeight.toFloat() *
                    screenWidth /
                    screenHeight).toInt()

        previewCard.layoutParams =
            previewCard.layoutParams.apply {
                width = previewWidth
                height = previewHeight
            }
    }

    private fun realScreenSizePx(): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.maximumWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
    }
    
    private fun loadDeviceInformation() {

        // ---------------------------------
        // Resolución de pantalla
        // ---------------------------------
    
        val (width, height) =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    
                val bounds =
                    windowManager
                        .currentWindowMetrics
                        .bounds
    
                bounds.width() to bounds.height()
    
            } else {
    
                val displayMetrics =
                    resources.displayMetrics
    
                displayMetrics.widthPixels to
                        displayMetrics.heightPixels
            }
    
    
        // ---------------------------------
        // Aspect Ratio
        // ---------------------------------
    
        val gcdValue =
            gcd(
                width,
                height
            )
    
        val aspectWidth =
            width / gcdValue
    
        val aspectHeight =
            height / gcdValue
    
    
        val aspectRatio =
            width.toFloat() /
                    height.toFloat()
    
    
        // ---------------------------------
        // OpenGL ES
        // ---------------------------------
    
        val openGlInfo =
            getOpenGLInfo()
    
    
        // ---------------------------------
        // Información del dispositivo
        // ---------------------------------
    
        val manufacturer =
            Build.MANUFACTURER
                .replaceFirstChar {
                    it.uppercase()
                }
    
        val model =
            Build.MODEL
    
    
        val deviceName =
            if (
                model.startsWith(
                    manufacturer,
                    ignoreCase = true
                )
            ) {
    
                model
    
            } else {
    
                "$manufacturer $model"
            }
    
    
        // ---------------------------------
        // Información de Android
        // ---------------------------------
    
        val androidVersion =
            Build.VERSION.RELEASE
    
        val apiLevel =
            Build.VERSION.SDK_INT
    
    
        // ---------------------------------
        // Actualizar UI
        // ---------------------------------
    
        // Device info content always in English (only card title is localized)
        findViewById<TextView>(
            R.id.textScreenResolution
        ).text =
            "Resolution: ${height} × ${width} px"
    
        findViewById<TextView>(
            R.id.textAspectRatio
        ).text =
            "Aspect Ratio: " +
                    "$aspectHeight:$aspectWidth " +
                    "(${String.format("%.3f", aspectRatio)})"
    
        findViewById<TextView>(
            R.id.textOpenGLVersion
        ).text =
            "OpenGL ES: ${openGlInfo.version}"
    
        findViewById<TextView>(
            R.id.textOpenGLRenderer
        ).text =
            "Renderer: ${openGlInfo.renderer}"
    
        findViewById<TextView>(
            R.id.textOpenGLVendor
        ).text =
            "Vendor: ${openGlInfo.vendor}"
    
        findViewById<TextView>(
            R.id.textDeviceName
        ).text =
            "Device: $deviceName"
    
        findViewById<TextView>(
            R.id.textAndroidVersion
        ).text =
            "Android Version: Android $androidVersion " +
                    "(API $apiLevel)"
    }
    
    private fun gcd(
        a: Int,
        b: Int
    ): Int {
    
        var x = a
        var y = b
        
        while (y != 0) {
    
            val temp = x % y
    
            x = y
            y = temp
        }
    
        return x
    }
    
    private data class OpenGLInfo(
        val version: String,
        val renderer: String,
        val vendor: String
    )
    
    private fun getOpenGLInfo(): OpenGLInfo {

        var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
        var context: EGLContext = EGL14.EGL_NO_CONTEXT
        var surface: EGLSurface = EGL14.EGL_NO_SURFACE
    
        return try {
    
            // ---------------------------------
            // Obtener display EGL
            // ---------------------------------
    
            display =
                EGL14.eglGetDisplay(
                    EGL14.EGL_DEFAULT_DISPLAY
                )
    
            if (display == EGL14.EGL_NO_DISPLAY) {
                throw RuntimeException(
                    "No se pudo obtener EGLDisplay"
                )
            }
    
            val version = IntArray(2)
    
            if (
                !EGL14.eglInitialize(
                    display,
                    version,
                    0,
                    version,
                    1
                )
            ) {
                throw RuntimeException(
                    "No se pudo inicializar EGL"
                )
            }
    
            // ---------------------------------
            // Elegir configuración EGL
            // ---------------------------------
    
            val configAttributes = intArrayOf(
    
                EGL14.EGL_RENDERABLE_TYPE,
                EGL14.EGL_OPENGL_ES2_BIT,
    
                EGL14.EGL_SURFACE_TYPE,
                EGL14.EGL_PBUFFER_BIT,
    
                EGL14.EGL_RED_SIZE,
                8,
    
                EGL14.EGL_GREEN_SIZE,
                8,
    
                EGL14.EGL_BLUE_SIZE,
                8,
    
                EGL14.EGL_ALPHA_SIZE,
                8,
    
                EGL14.EGL_NONE
            )
    
            val configs =
                arrayOfNulls<EGLConfig>(1)
    
            val numConfigs =
                IntArray(1)
    
            if (
                !EGL14.eglChooseConfig(
                    display,
                    configAttributes,
                    0,
                    configs,
                    0,
                    1,
                    numConfigs,
                    0
                )
            ) {
                throw RuntimeException(
                    "No se pudo elegir EGLConfig"
                )
            }
    
            val config =
                configs[0]
                    ?: throw RuntimeException(
                        "EGLConfig nulo"
                    )
    
            // ---------------------------------
            // Crear superficie invisible 1x1
            // ---------------------------------
    
            val surfaceAttributes = intArrayOf(
    
                EGL14.EGL_WIDTH,
                1,
    
                EGL14.EGL_HEIGHT,
                1,
    
                EGL14.EGL_NONE
            )
    
            surface =
                EGL14.eglCreatePbufferSurface(
                    display,
                    config,
                    surfaceAttributes,
                    0
                )
    
            if (surface == EGL14.EGL_NO_SURFACE) {
                throw RuntimeException(
                    "No se pudo crear EGLSurface"
                )
            }
    
            // ---------------------------------
            // Crear contexto OpenGL ES 2.0
            // ---------------------------------
    
            val contextAttributes = intArrayOf(
    
                EGL14.EGL_CONTEXT_CLIENT_VERSION,
                2,
    
                EGL14.EGL_NONE
            )
    
            context =
                EGL14.eglCreateContext(
                    display,
                    config,
                    EGL14.EGL_NO_CONTEXT,
                    contextAttributes,
                    0
                )
    
            if (context == EGL14.EGL_NO_CONTEXT) {
                throw RuntimeException(
                    "No se pudo crear EGLContext"
                )
            }
    
            // ---------------------------------
            // Activar contexto
            // ---------------------------------
    
            if (
                !EGL14.eglMakeCurrent(
                    display,
                    surface,
                    surface,
                    context
                )
            ) {
                throw RuntimeException(
                    "No se pudo activar EGLContext"
                )
            }
    
            // ---------------------------------
            // Consultar información real
            // ---------------------------------
    
            val glVersion =
                GLES20.glGetString(
                    GLES20.GL_VERSION
                )
                    ?: "Desconocido"
    
            val renderer =
                GLES20.glGetString(
                    GLES20.GL_RENDERER
                )
                    ?: "Desconocido"
    
            val vendor =
                GLES20.glGetString(
                    GLES20.GL_VENDOR
                )
                    ?: "Desconocido"
    
            OpenGLInfo(
                version = glVersion,
                renderer = renderer,
                vendor = vendor
            )
    
        } catch (e: Exception) {
    
            OpenGLInfo(
                version = "Desconocido",
                renderer = "Desconocido",
                vendor = "Desconocido"
            )
    
        } finally {
    
            // ---------------------------------
            // Liberar contexto
            // ---------------------------------
    
            if (
                display != EGL14.EGL_NO_DISPLAY
            ) {
    
                EGL14.eglMakeCurrent(
                    display,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_CONTEXT
                )
    
                if (
                    context != EGL14.EGL_NO_CONTEXT
                ) {
    
                    EGL14.eglDestroyContext(
                        display,
                        context
                    )
                }
    
                if (
                    surface != EGL14.EGL_NO_SURFACE
                ) {
    
                    EGL14.eglDestroySurface(
                        display,
                        surface
                    )
                }
    
                EGL14.eglTerminate(
                    display
                )
            }
        }
    }
    
}


/**
 * ArrayAdapter que no filtra: siempre lista todos los ítems.
 * Necesario para ExposedDropdownMenu con texto fijo seleccionado
 * (si no, solo aparece la opción cuyo texto coincide con el campo).
 */
private class NonFilteringArrayAdapter(
    context: android.content.Context,
    resource: Int,
    private val items: List<String>
) : ArrayAdapter<String>(context, resource, ArrayList(items)) {

    override fun getFilter(): android.widget.Filter {
        return object : android.widget.Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                return FilterResults().apply {
                    values = ArrayList(items)
                    count = items.size
                }
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                clear()
                val list = results?.values as? List<String> ?: items
                addAll(list)
                notifyDataSetChanged()
            }
        }
    }
}

