package com.shilapi.xcertplay.engine.vehicle
/**
 * The head unit's factory audio profile (Geely/ECARX `carplay_config.json`).
 *
 * The app loads the profile and injects it into [com.shilapi.xcertplay.engine.media.AndroidMediaSink] so the
 * protocol module stays vendor-neutral and never reads vehicle identity by itself.
 */
interface FactoryAudioProfile {
    /** The factory audio usage for [kind] (for example `MEDIA` or `ALERT`), or [fallback]. */
    fun audioUsage(kind: String, fallback: Int): Int

    /** The factory recorder source for a microphone stream, or null when the platform default applies. */
    fun microphoneSource(audioType: String, sampleRate: Int, wireless: Boolean): Int?
}