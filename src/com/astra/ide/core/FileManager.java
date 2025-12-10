package com.astra.ide.core;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import com.astra.ide.ui.EditorTabPanel;
import com.astra.ide.ui.MainFrame;

public class FileManager {

    private MainFrame mainFrame;

    public FileManager(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    public void newFile() {
        mainFrame.createNewFileTab();
    }

    public void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(mainFrame) == JFileChooser.APPROVE_OPTION) {
            mainFrame.openFileInNewTab(fileChooser.getSelectedFile());
        }
    }
    
    public boolean saveFile() {
        EditorTabPanel activeEditor = mainFrame.getActiveEditor();
        if (activeEditor == null) return false;

        if (activeEditor.getFile() == null) {
            return saveFileAs();
        } else {
            return saveFileLogic(activeEditor, activeEditor.getFile());
        }
    }

    public boolean saveFileAs() {
        EditorTabPanel activeEditor = mainFrame.getActiveEditor();
        if (activeEditor == null) return false;

        JFileChooser fileChooser = new JFileChooser();
        if (activeEditor.getFile() != null) {
            fileChooser.setSelectedFile(activeEditor.getFile());
        }

        if (fileChooser.showSaveDialog(mainFrame) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".java")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".java");
            }
            return saveFileLogic(activeEditor, fileToSave);
        }
        return false;
    }

    private boolean saveFileLogic(EditorTabPanel editor, File fileToSave) {
        try {
            Files.write(fileToSave.toPath(), editor.getText().getBytes());
            editor.setFile(fileToSave); // Associate file with the tab
            editor.markAsSaved();
            mainFrame.updateTabTitle(editor, fileToSave.getName());
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(mainFrame, "Error saving file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}