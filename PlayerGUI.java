/*
Author:       Ryan J. Brady
Date:         01/03/2026
Last Edited:  03/19/2026

This file contains code for the User Interface for the
"TidalWAV Player" audio player as well as the main method.

*/

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.*;
import javax.swing.*;

public class PlayerGUI {

    private wavplayer player = new wavplayer();

    /* Player GUI Method creates frame for TidalWAV player and adds buttons, playlist box,
       and allows for drag and drop capabilities. */

    public PlayerGUI() {
        JFrame frame = new JFrame("TidalWAV Player");
        frame.setSize(400, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new FlowLayout());

        /* Create JList for playlist of .wav files within a scrollpane.*/
        DefaultListModel<File> playlist = new DefaultListModel<>();
        JList<File> list = new JList<>(playlist);
        frame.add(new JScrollPane(list));

        /* Create JButtons for open file, play, and stop */
        JButton openPlayer = new JButton("Open");
        JButton playAudio = new JButton("Play");
        JButton stopAudio = new JButton("Stop");

        frame.add(openPlayer);
        frame.add(playAudio);
        frame.add(stopAudio);

        /* Listens for "Open" JButton to be clicked
           Opens file explorer and allows user to load file. */
        openPlayer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                    File file = fileChooser.getSelectedFile();
                    playlist.addElement(file);
                    player.load(file);
                }
            }
        });

        /* Listens for "Play" button to be clicked, calls
           playAudio method from wavplayer class */
        playAudio.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.playAudio();
            }
        });

        /* Listens for "Stop" button to be clicked, calls
           stopAudio method from wavplayer class */
        stopAudio.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.stopAudio();
            }
        });

        frame.setVisible(true);
        
        /* frame.setTransferHandler allows for drag and drop of files into the playlist box.
           It checks to make sure that the data file is of the correct format and adds the file
           to the playlist. */
        frame.setTransferHandler(new TransferHandler() {
            public boolean canImport(TransferSupport supporter){
                return supporter.isDataFlavorSupported(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
            }

            public boolean ImportData(TransferSupport supporter) {
                try {
                    java.util.List<File> files = (java.util.List<File>)
                        supporter.getTransferable().getTransferData(
                            java.awt.datatransfer.DataFlavor.javaFileListFlavor);

                    File file = files.get(0);
                    playlist.addElement(file);
                    player.load(file);

                    return true;
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });

        loadFiles("songs", playlist);
        folderWatch("songs", playlist);

        frame.setVisible(true);
    }

    /* folderWatch method watches folder: "songs" and updates TidalWAV
       Player playlist with files in "songs" folder. Player will auto update
       with new .wav files placed in "songs" folder. 
       Some assistance from StackOverflow and ChatGPT. */
    private void folderWatch(String folderPath, DefaultListModel<File> playlist) {
        new Thread(() -> {
            try {
                WatchService watch = FileSystems.getDefault().newWatchService();

                Path path = Paths.get(folderPath);
                path.register(watch, StandardWatchEventKinds.ENTRY_CREATE);

                while (true) { 
                    WatchKey key = watch.take();

                    for (WatchEvent<?> event: key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();

                        if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                            Path newFile = (Path) event.context();
                            File file = new File(folderPath + File.separator + newFile.toString());

                            /* Ensure that file is a .wav file */
                            if (file.getName().toLowerCase().endsWith(".wav")) {

                                SwingUtilities.invokeLater(() -> {
                                    playlist.addElement(file);
                                    System.out.println("The file " + file.getName() + " has been successfully added.");
                                });
                            }
                        }
                    }
                    key.reset();
                }
            } 
            /* If folder does not exist, print StackTrace */
            catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /* loadFiles method reloads existing files in the "songs" folder upon opening. */
    private void loadFiles(String folderPath, DefaultListModel<File> playlist) {
        File folder = new File(folderPath);

        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();

            if (files != null) {
                for (File file : files) {
                    /* Do not add non .wav files that may have been added to folder while player was closed. */
                    if (file.getName().toLowerCase().endsWith(".wav")) {
                        playlist.addElement(file);
                    }
                }
            }
        }
    }


    /* Main method, calls constructor for PlayerGUI class  */
    public static void main(String[] args) {
        new PlayerGUI();
    }
}