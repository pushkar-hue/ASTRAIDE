package com.astra.ide.ui;

import javax.swing.*;
import com.astra.ide.ai.AIAssistant;
import com.astra.ide.core.CodeExecutor;
import com.astra.ide.core.FileManager;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Enhanced MainFrame with AI assistant integration
 */
public class MainFrame extends JFrame {

    private JTextArea consoleArea;
    private FileManager fileManager;
    private CodeExecutor codeExecutor;
    private FileExplorerPanel fileExplorerPanel;
    private JTabbedPane tabbedPane;
    private int newFileCounter = 1;
    private AIAssistant aiAssistant;
    private JCheckBoxMenuItem aiToggle;

    public MainFrame() {
        setTitle("ASTRA IDE");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        fileManager = new FileManager(this);
        codeExecutor = new CodeExecutor();

        // Initialize AI Assistant (will prompt for API key on first use)
        initializeAI();

        initComponents();
        setupMenu();
    }
    
    /**
     * Initialize AI assistant with API key from preferences
     */
    private void initializeAI() {
        // Try to load saved API key
        String savedKey = loadAPIKeyFromPreferences();
        
        if (savedKey != null && !savedKey.isEmpty()) {
            aiAssistant = new AIAssistant(savedKey);
            codeExecutor.setAIAssistant(aiAssistant);
        }
    }
    
    /**
     * Prompt user for Gemini API key
     */
    private void setupAPIKey() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel label = new JLabel("<html><b>Enter your Google Gemini API Key:</b><br>" +
            "Get your free API key from: https://aistudio.google.com/app/apikey</html>");
        JTextField keyField = new JTextField(40);
        
        String savedKey = loadAPIKeyFromPreferences();
        if (savedKey != null) {
            keyField.setText(savedKey);
        }
        
        panel.add(label, BorderLayout.NORTH);
        panel.add(keyField, BorderLayout.CENTER);
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "AI Assistant Setup", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String apiKey = keyField.getText().trim();
            if (!apiKey.isEmpty()) {
                saveAPIKeyToPreferences(apiKey);
                aiAssistant = new AIAssistant(apiKey);
                codeExecutor.setAIAssistant(aiAssistant);
                if (aiToggle != null) {
                    aiToggle.setSelected(true);
                }
                JOptionPane.showMessageDialog(this, 
                    "AI Assistant enabled! It will provide hints when compilation errors occur.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void askAIQuestion() {
        if (aiAssistant == null) {
            JOptionPane.showMessageDialog(this, "Please setup the AI API Key first.");
            setupAPIKey();
            return;
        }

        // Get the code from the currently active tab
        EditorTabPanel activeEditor = getActiveEditor();
        String code = (activeEditor != null) ? activeEditor.getText() : "";

        // Show input dialog
        String question = JOptionPane.showInputDialog(this, 
            "What would you like to ask about your code?", 
            "Ask AI Tutor", 
            JOptionPane.QUESTION_MESSAGE);

        if (question != null && !question.trim().isEmpty()) {
            consoleArea.append("\nYou asked: " + question + "\n");
            consoleArea.append("AI Tutor is thinking...\n");
            
            aiAssistant.askCodeQuestion(code, question, new AIAssistant.AICallback() {
                @Override
                public void onSuccess(String answer) {
                    SwingUtilities.invokeLater(() -> 
                        consoleArea.append("\n🤖 AI Answer:\n" + answer + "\n\n")
                    );
                }

                @Override
                public void onError(String errorMessage) {
                    SwingUtilities.invokeLater(() -> 
                        consoleArea.append("\n(AI Error: " + errorMessage + ")\n")
                    );
                }
            });
        }
    }
    /**
     * Save API key to Java preferences
     */
    private void saveAPIKeyToPreferences(String apiKey) {
        java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(MainFrame.class);
        prefs.put("gemini_api_key", apiKey);
    }
    
    /**
     * Load API key from Java preferences
     */
    private String loadAPIKeyFromPreferences() {
        java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(MainFrame.class);
        return prefs.get("gemini_api_key", null);
    }
    
    // --- Public methods for other classes to call ---

    public void createNewFileTab() {
        EditorTabPanel newEditor = new EditorTabPanel();
        String title = "Untitled-" + newFileCounter++;
        tabbedPane.addTab(title, newEditor);
        tabbedPane.setSelectedComponent(newEditor);
    }

    public void openFileInNewTab(File file) {
        EditorTabPanel newEditor = new EditorTabPanel();
        newEditor.setFile(file);
        tabbedPane.addTab(file.getName(), newEditor);
        tabbedPane.setSelectedComponent(newEditor);
    }
    
    public EditorTabPanel getActiveEditor() {
        Component selected = tabbedPane.getSelectedComponent();
        return (selected instanceof EditorTabPanel) ? (EditorTabPanel) selected : null;
    }
    
    public void updateTabTitle(EditorTabPanel editor, String newTitle) {
        int index = tabbedPane.indexOfComponent(editor);
        if (index != -1) {
            tabbedPane.setTitleAt(index, newTitle);
        }
    }
    
    public void compileSpecificFile(File file) {
        try {
            String content = Files.readString(Path.of(file.getAbsolutePath()));
            codeExecutor.compileAndRun(file, content, consoleArea);
        } catch (IOException e) {
            consoleArea.setText("Error reading file to compile: " + e.getMessage());
        }
    }

    // --- Component and Menu Setup ---

    private void initComponents() {
        tabbedPane = new JTabbedPane();
        consoleArea = new JTextArea();
        consoleArea.setEditable(false);
        consoleArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 13));
        consoleArea.setMargin(new Insets(10, 10, 10, 10));
        
        JSplitPane editorConsoleSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, 
            tabbedPane, new JScrollPane(consoleArea));
        editorConsoleSplit.setResizeWeight(0.75);
        editorConsoleSplit.setBorder(BorderFactory.createEmptyBorder());

        fileExplorerPanel = new FileExplorerPanel(this, fileManager);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, 
            fileExplorerPanel, editorConsoleSplit);
        mainSplit.setResizeWeight(0.2);
        mainSplit.setBorder(BorderFactory.createEmptyBorder());
        
        add(mainSplit, BorderLayout.CENTER);
    }

    private void setupMenu() {
        JMenuBar menuBar = new JMenuBar();
        
        // File Menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        newItem.addActionListener(e -> fileManager.newFile());
        fileMenu.add(newItem);
        
        JMenuItem openItem = new JMenuItem("Open...");
        openItem.addActionListener(e -> fileManager.openFile());
        fileMenu.add(openItem);

        JMenuItem openFolderItem = new JMenuItem("Open Folder...");
        openFolderItem.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                fileExplorerPanel.loadDirectory(fc.getSelectedFile());
            }
        });
        fileMenu.add(openFolderItem);
        
        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> fileManager.saveFile());
        fileMenu.add(saveItem);

        // Edit Menu
        JMenu editMenu = new JMenu("Edit");
        JMenuItem undoItem = new JMenuItem("Undo");
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(e -> {
            EditorTabPanel active = getActiveEditor();
            if (active != null && active.getUndoManager().canUndo()) {
                active.getUndoManager().undo();
            }
        });
        editMenu.add(undoItem);
        
        JMenuItem redoItem = new JMenuItem("Redo");
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        redoItem.addActionListener(e -> {
            EditorTabPanel active = getActiveEditor();
            if (active != null && active.getUndoManager().canRedo()) {
                active.getUndoManager().redo();
            }
        });
        editMenu.add(redoItem);
        
        // Build Menu
        JMenu buildMenu = new JMenu("Build");
        JMenuItem compileRunItem = new JMenuItem("Compile and Run");
        compileRunItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        compileRunItem.addActionListener(e -> {
            EditorTabPanel active = getActiveEditor();
            if (active != null) {
                if (active.isDirty()) {
                    fileManager.saveFile();
                }
                if (active.getFile() != null) {
                    codeExecutor.compileAndRun(active.getFile(), active.getText(), consoleArea);
                } else {
                    JOptionPane.showMessageDialog(this, "Please save the file before compiling.");
                }
            }
        });
        buildMenu.add(compileRunItem);

        // AI Menu
        JMenu aiMenu = new JMenu("AI Assistant");
        
        aiToggle = new JCheckBoxMenuItem("Enable AI Hints");
        aiToggle.setSelected(aiAssistant != null);
        aiToggle.addActionListener(e -> {
            if (aiToggle.isSelected()) {
                if (aiAssistant == null) {
                    setupAPIKey();
                }
            } else {
                codeExecutor.setAIAssistant(null);
            }
        });
        aiMenu.add(aiToggle);
        
        JMenuItem setupKeyItem = new JMenuItem("Setup API Key...");
        setupKeyItem.addActionListener(e -> setupAPIKey());
        aiMenu.add(setupKeyItem);
        
        aiMenu.addSeparator();
        
        JMenuItem aboutAIItem = new JMenuItem("About AI Assistant");
        aboutAIItem.addActionListener(e -> showAIInfo());
        aiMenu.add(aboutAIItem);
        
       
        JMenuItem askItem = new JMenuItem("Ask AI about Code...");
        askItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK)); // Ctrl+I shortcut
        askItem.addActionListener(e -> askAIQuestion());
        aiMenu.add(askItem);
        
        aiMenu.addSeparator();

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(buildMenu);
        menuBar.add(aiMenu);
        setJMenuBar(menuBar);
    }
    
    /**
     * Show information about the AI assistant
     */
    private void showAIInfo() {
        String message = "<html><body style='width: 400px'>" +
            "<h2>🤖 AI Assistant</h2>" +
            "<p>The AI Assistant uses Google's Gemini 2.5 Flash to help you learn Java.</p>" +
            "<p><b>How it works:</b></p>" +
            "<ul>" +
            "<li>When your code has compilation errors, the AI analyzes them</li>" +
            "<li>Instead of giving you the answer, it provides <b>hints</b></li>" +
            "<li>This helps you learn by discovering solutions yourself</li>" +
            "</ul>" +
            "<p><b>Getting Started:</b></p>" +
            "<ol>" +
            "<li>Get a free API key from: <a href='https://aistudio.google.com/app/apikey'>Google AI Studio</a></li>" +
            "<li>Go to AI Assistant → Setup API Key</li>" +
            "<li>Enable the AI Assistant toggle</li>" +
            "</ol>" +
            "<p><i>Note: The AI requires internet connection to work.</i></p>" +
            "</body></html>";
        
        JEditorPane editorPane = new JEditorPane("text/html", message);
        editorPane.setEditable(false);
        editorPane.setOpaque(false);
        
        JOptionPane.showMessageDialog(this, editorPane, 
            "About AI Assistant", JOptionPane.INFORMATION_MESSAGE);
    }
}