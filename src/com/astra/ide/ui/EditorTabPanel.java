package com.astra.ide.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.undo.UndoManager;
import com.astra.ide.editor.SyntaxHighlighter;

public class EditorTabPanel extends JPanel {

    private JTextPane editorPane;
    private File file;
    private UndoManager undoManager;
    private SyntaxHighlighter syntaxHighlighter;
    private String originalContent = "";
    private boolean isDirty = false; // To track unsaved changes

    public EditorTabPanel() {
        super(new BorderLayout());

        editorPane = new JTextPane();
        editorPane.setFont(new Font("JetBrains Mono", Font.PLAIN, 14));
        editorPane.setMargin(new Insets(10, 10, 10, 10));

        undoManager = new UndoManager();
        editorPane.getDocument().addUndoableEditListener(undoManager);

        syntaxHighlighter = new SyntaxHighlighter(editorPane);

        editorPane.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                syntaxHighlighter.highlight();
                isDirty = true;
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                syntaxHighlighter.highlight();
                isDirty = true;
            }
            @Override
            public void changedUpdate(DocumentEvent e) {}
        });

        JScrollPane scrollPane = new JScrollPane(editorPane);
        TextLineNumber tln = new TextLineNumber(editorPane, syntaxHighlighter);
        scrollPane.setRowHeaderView(tln);

        this.add(scrollPane, BorderLayout.CENTER);
    }

    // --- Public Getters and Setters ---
    public String getText() { return editorPane.getText(); }
    public void setText(String text) {
        this.originalContent = text;
        editorPane.setText(text);
        undoManager.discardAllEdits();
        syntaxHighlighter.highlight();
        isDirty = false;
    }

    public File getFile() { return file; }
    public void setFile(File file) {
        this.file = file;
        try {
            String content = new String(Files.readAllBytes(file.toPath()));
            setText(content);
        } catch (IOException e) {
            setText("Could not load file: " + e.getMessage());
        }
    }
    
    public JTextPane getTextPane() { return editorPane; }
    public UndoManager getUndoManager() { return undoManager; }
    public boolean isDirty() { return isDirty; }
    public void markAsSaved() { isDirty = false; }
}