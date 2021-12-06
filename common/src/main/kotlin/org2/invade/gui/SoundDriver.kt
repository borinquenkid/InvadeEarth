/*
 * SoundDriver.java
 *
 * Created on February 20, 2006, 1:30 PM
 *
 */
package org2.invade.gui

import org2.invade.resources.ResourceAnchor
import sun.audio.AudioStream
import sun.audio.AudioPlayer
import java.io.IOException
import kotlin.jvm.Synchronized

object SoundDriver {
    @get:Synchronized
    @set:Synchronized
    var isSoundEnabled = true
    fun play(soundResource: String) {
        if (isSoundEnabled) {
            try {
                val `in` = ResourceAnchor::class.java.getResourceAsStream("sounds/$soundResource")
                val `as` = AudioStream(`in`)
                AudioPlayer.player.start(`as`)
            } catch (ex: IOException) {
                ex.printStackTrace()
            }
        }
    }
}