package com.example.ui

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.*
import kotlin.math.sin

class AmbientSynth {
    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun startPlaying(frequency: Double = 432.0) {
        if (synthJob != null) return
        Log.d("AmbientSynth", "Starting ambient synthesizer at $frequency Hz")

        synthJob = scope.launch {
            val sampleRate = 22050 // Lower sample rate is fine and uses less CPU
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            try {
                val track = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM
                )
                audioTrack = track
                track.play()

                val buffer = ShortArray(bufferSize)
                var angle1 = 0.0
                var angle2 = 0.0
                
                // We will combine two soft Solfeggio frequencies (e.g. 432Hz and 136.1Hz Om frequency)
                // for a rich, warm, multi-tonal drone.
                val increment1 = 2 * Math.PI * frequency / sampleRate
                val increment2 = 2 * Math.PI * (frequency / 2.0) / sampleRate // Harmonic octave lower

                while (isActive) {
                    for (i in buffer.indices) {
                        val sample1 = sin(angle1) * 0.15
                        val sample2 = sin(angle2) * 0.10
                        val combined = sample1 + sample2
                        buffer[i] = (combined * Short.MAX_VALUE).toInt().toShort()
                        
                        angle1 += increment1
                        if (angle1 >= 2 * Math.PI) angle1 -= 2 * Math.PI
                        
                        angle2 += increment2
                        if (angle2 >= 2 * Math.PI) angle2 -= 2 * Math.PI
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (e: Exception) {
                Log.e("AmbientSynth", "Error in synthesising sound: ${e.message}")
            }
        }
    }

    fun stopPlaying() {
        Log.d("AmbientSynth", "Stopping ambient synthesizer")
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            // Ignore
        }
        audioTrack = null
    }
}
