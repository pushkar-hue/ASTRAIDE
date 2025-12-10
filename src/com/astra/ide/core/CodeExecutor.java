package com.astra.ide.core;

import java.io.BufferedReader;
import com.astra.ide.ai.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class CodeExecutor {
    AIAssistant aiAssistant;

    public void compileAndRun(File currentFile, String code, JTextArea consoleArea) {
        consoleArea.setText("");
        Path sourcePath;
        String classToRun;

        if (currentFile != null && currentFile.exists()) {
            sourcePath = currentFile.toPath();
            classToRun = currentFile.getName().substring(0, currentFile.getName().lastIndexOf('.'));
             try {
                Files.write(sourcePath, code.getBytes());
            } catch (IOException e) {
                consoleArea.append("Error saving file before compilation: " + e.getMessage() + "\n");
                return;
            }
        } else {
             consoleArea.append("Please save the file as a .java file before compiling.\n");
             return;
        }

        consoleArea.append("Compiling " + sourcePath.getFileName() + "...\n");
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            consoleArea.append("JDK not found. Please ensure a JDK is installed and on the system PATH (not just a JRE).\n");
            return;
        }

        ByteArrayOutputStream errStream = new ByteArrayOutputStream();
        int compilationResult = compiler.run(null, null, errStream, sourcePath.toAbsolutePath().toString());
        String compileErrors = errStream.toString();

        if (!compileErrors.isEmpty()) {
            consoleArea.append("Compilation Output (Errors/Warnings):\n" + compileErrors + "\n");
        }

        if (compilationResult == 0) {
            consoleArea.append("Compilation successful.\nRunning " + classToRun + "...\n\n");
            runProcess(sourcePath, classToRun, consoleArea);
        } else {
            consoleArea.append("Compilation failed.\n");
            
            // --- AI Logic Start ---
            if (aiAssistant != null) {
                consoleArea.append("Thinking...\n");
                aiAssistant.analyzeError(code, compileErrors, new AIAssistant.AICallback() {
                    @Override
                    public void onSuccess(String hint) {
                        SwingUtilities.invokeLater(() -> 
                            consoleArea.append("\n🤖 AI Hint:\n" + hint + "\n\n")
                        );
                    }

                    @Override
                    public void onError(String errorMessage) {
                        SwingUtilities.invokeLater(() -> 
                            consoleArea.append("\n(AI unavailable: " + errorMessage + ")\n")
                        );
                    }
                }); 
            } 
           
        }
    }

    private void runProcess(Path sourcePath, String className, JTextArea consoleArea) {
        try {
            ProcessBuilder pb = new ProcessBuilder("java", "-cp", sourcePath.getParent().toString(), className);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Read output in a separate thread to avoid blocking the UI
            new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        final String outputLine = line;
                        SwingUtilities.invokeLater(() -> consoleArea.append(outputLine + "\n"));
                    }
                } catch (IOException ex) {
                    SwingUtilities.invokeLater(() -> consoleArea.append("Error reading program output: " + ex.getMessage() + "\n"));
                }
                try {
                    int exitCode = process.waitFor();
                    SwingUtilities.invokeLater(() -> consoleArea.append("\nProgram finished with exit code: " + exitCode + "\n"));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    SwingUtilities.invokeLater(() -> consoleArea.append("Program execution interrupted.\n"));
                }
            }).start();
        } catch (IOException e) {
            consoleArea.append("Error running class '" + className + "': " + e.getMessage() + "\n");
        }
    }
    
    public void setAIAssistant(AIAssistant aiAssistant) {
        this.aiAssistant = aiAssistant;
    }
}