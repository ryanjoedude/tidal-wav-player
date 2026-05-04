/*
Author:       Ryan J. Brady
Date:         01/03/2026
Last Edited:  03/19/2026

This file contains code for the wavplayer class, utilized by PlayerGUI.java
to successfully output audio from .wav files.

*/

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import javax.sound.sampled.*;

public class wavplayer {

    private Clip clip;

    /* Load method checks audio stream of file and opens audio clip
       Catch statements account for multiple types of errors:
       FileNotFound, UnsupportedAudioFile, LineUnavailable, and IOException as a safety net.
       @param file to be played */

    public void load(File file){
        try { 
            AudioInputStream audio = AudioSystem.getAudioInputStream(file); 

            clip = AudioSystem.getClip();
            clip.open(audio);
        }
        catch(FileNotFoundException e){
            System.out.println("The file could not be found");
        }

        catch(UnsupportedAudioFileException e){
            System.out.println("Audio file is not of supported type");
        }
        catch(LineUnavailableException e){
            System.out.println("Unable to access audio");
        }

        catch (IOException e) {
            System.out.println("Something went wrong");
        }
    }

    /* playAudio method sets frame position to 0 and begins playing audio. */
    public void playAudio(){
        if (clip != null) {
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /* stopAudio method stops all audio upon calling. */
    public void stopAudio(){
        if (clip != null) {
            clip.stop();
        }
    }
}