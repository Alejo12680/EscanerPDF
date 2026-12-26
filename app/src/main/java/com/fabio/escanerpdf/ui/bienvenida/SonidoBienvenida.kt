package com.fabio.escanerpdf.ui.bienvenida

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import com.fabio.escanerpdf.R

private const val VOLUMEN = 0.8f

class SonidoBienvenida(contexto: Context) {

    private val audio = contexto.getSystemService(AudioManager::class.java)
    private val reproductor = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private var cargado = false
    private val sonidoMas: Int

    init {
        reproductor.setOnLoadCompleteListener { _, _, estado -> cargado = estado == 0 }
        sonidoMas = reproductor.load(contexto, R.raw.sonido_mas, 1)
    }

    fun reproducirMas() {
        if (!cargado || audio.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        reproductor.play(sonidoMas, VOLUMEN, VOLUMEN, 1, 0, 1f)
    }

    fun liberar() {
        reproductor.release()
    }
}
