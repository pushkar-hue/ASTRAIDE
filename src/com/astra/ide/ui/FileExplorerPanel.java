package com.astra.ide.ui;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import com.astra.ide.core.FileManager;

public class FileExplorerPanel extends JPanel {

    private JTree fileTree;
    private MainFrame mainFrame; // We need a reference to the main frame now
    private DefaultTreeModel treeModel;
    private JPopupMenu contextMenu;
    private File rightClickedFile;

    public FileExplorerPanel(MainFrame mainFrame, FileManager fileManager) {
        super(new BorderLayout());
        this.mainFrame = mainFrame;

        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode("Open a folder...");
        treeModel = new DefaultTreeModel(rootNode);
        fileTree = new JTree(treeModel);

        loadDirectory(new File(System.getProperty("user.home")));
        createContextMenu();

        fileTree.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                TreePath path = fileTree.getPathForLocation(e.getX(), e.getY());
                if (path == null) return;

                // For double-click to open
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) path.getLastPathComponent();
                    if (selectedNode.getUserObject() instanceof FileTreeNode) {
                        File file = ((FileTreeNode) selectedNode.getUserObject()).getFile();
                        if (file.isFile()) {
                            mainFrame.openFileInNewTab(file);
                        }
                    }
                }
                
                // For right-click context menu
                if (SwingUtilities.isRightMouseButton(e)) {
                    fileTree.setSelectionPath(path); // Select the node under the cursor
                    DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) path.getLastPathComponent();
                    if (selectedNode.getUserObject() instanceof FileTreeNode) {
                        rightClickedFile = ((FileTreeNode) selectedNode.getUserObject()).getFile();
                        if (rightClickedFile.isFile()) {
                            contextMenu.show(fileTree, e.getX(), e.getY());
                        }
                    }
                }
            }
        });

        add(new JScrollPane(fileTree), BorderLayout.CENTER);
    }
    
    private void createContextMenu() {
        contextMenu = new JPopupMenu();
        JMenuItem compileItem = new JMenuItem("Compile and Run");
        compileItem.addActionListener(e -> {
            if (rightClickedFile != null) {
                mainFrame.compileSpecificFile(rightClickedFile);
            }
        });
        contextMenu.add(compileItem);
    }

    public void loadDirectory(File directory) {
        if (directory == null || !directory.isDirectory()) return;

        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(new FileTreeNode(directory));
        createNodes(rootNode, directory);
        treeModel.setRoot(rootNode);
    }

    private void createNodes(DefaultMutableTreeNode parentNode, File parentFile) {
        File[] files = parentFile.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory() || file.getName().endsWith(".java")) { // Only show folders and .java files
                DefaultMutableTreeNode childNode = new DefaultMutableTreeNode(new FileTreeNode(file));
                parentNode.add(childNode);
            }
        }
    }

    private class FileTreeNode {
        private File file;
        public FileTreeNode(File file) { this.file = file; }
        public File getFile() { return file; }
        @Override public String toString() { return file.getName(); }
    }
}