/*
 * SoundDriver.java
 *
 * Created on February 20, 2006, 1:30 PM
 *
 */

package org.invade;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.UnsupportedAudioFileException;
import org.invade.resources.ResourceAnchor;

public class SoundDriver {
    
    private static boolean soundEnabled = true;
    
    public static void play(String soundResource) {
        if( isSoundEnabled() ) {
            try {
                InputStream in = ResourceAnchor.class.getResourceAsStream("sounds/" + soundResource);
                if (in == null) return;
                InputStream bufferedIn = new BufferedInputStream(in);
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(bufferedIn);
                Clip clip = AudioSystem.getClip();
                clip.addLineListener(new LineListener() {
                    @Override
                    public void update(LineEvent event) {
                        if (event.getType() == LineEvent.Type.STOP) {
                            event.getLine().close();
                        }
                    }
                });
                clip.open(audioIn);
                clip.start();
            } catch(IOException | UnsupportedAudioFileException | javax.sound.sampled.LineUnavailableException ex) {
                ex.printStackTrace();
            }
        }
    }
    
    public static synchronized boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    public static synchronized void setSoundEnabled(boolean newValue) {
        soundEnabled = newValue;
    }
}
