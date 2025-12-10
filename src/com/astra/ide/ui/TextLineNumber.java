package com.astra.ide.ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.JTextComponent;

import com.astra.ide.editor.SyntaxHighlighter;
import com.astra.ide.theme.UITheme;

public class TextLineNumber extends JComponent implements DocumentListener, ComponentListener, PropertyChangeListener {
    private final JTextComponent component;
    // We don't need the highlighter reference here anymore.
    // private final SyntaxHighlighter highlighter; 
    private int lastDigits;
    private static final int PADDING = 5;

    public TextLineNumber(JTextComponent component, SyntaxHighlighter highlighter) {
        this.component = component;
        setFont(component.getFont());
        setBackground(UITheme.DARK_LINE_NUMBER_BG);
        setForeground(UITheme.DARK_LINE_NUMBER_FG);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.DARK_LINE_NUMBER_BORDER));
        setOpaque(true);
        component.getDocument().addDocumentListener(this);
        component.addComponentListener(this);
        component.addPropertyChangeListener("font", this);
        documentChanged();
    }

    private void updatePreferredWidth() {
        Element root = component.getDocument().getDefaultRootElement();
        int lines = root.getElementCount();
        int digits = Math.max(String.valueOf(lines).length(), 2);
        if (lastDigits != digits) {
            lastDigits = digits;
            FontMetrics fm = getFontMetrics(getFont());
            int width = fm.stringWidth(String.valueOf(lines)) + PADDING * 2;
            Dimension d = getPreferredSize();
            if (d == null || d.width != width) {
                setPreferredSize(new Dimension(width, 0));
                if (getParent() != null) {
                    getParent().revalidate();
                }
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        FontMetrics fm = component.getFontMetrics(component.getFont());
        Insets insets = getInsets();
        Rectangle clip = g.getClipBounds();

        int rowStartOffset = component.viewToModel2D(new Point(0, clip.y));
        int endOffset = component.viewToModel2D(new Point(0, clip.y + clip.height));

        Element root = component.getDocument().getDefaultRootElement();

        while (rowStartOffset <= endOffset) {
            try {
                int row = root.getElementIndex(rowStartOffset);
                String lineNumber = String.valueOf(row + 1);
                
                Rectangle r = component.modelToView2D(rowStartOffset).getBounds();
                int y = r.y + fm.getAscent(); // Use getAscent() for better alignment
                int x = getWidth() - fm.stringWidth(lineNumber) - PADDING;

                g.drawString(lineNumber, x, y);

                // **THE FIX IS HERE:** Check if there is a next line before trying to access it.
                if (row + 1 < root.getElementCount()) {
                    rowStartOffset = root.getElement(row + 1).getStartOffset();
                } else {
                    // This was the last line, so we're done.
                    break;
                }
            } catch (BadLocationException e) {
                // This can happen during rapid text changes, safe to break the loop.
                break;
            }
        }
    }

    private void documentChanged() {
        SwingUtilities.invokeLater(() -> {
            updatePreferredWidth();
            repaint();
        });
    }

    @Override public void insertUpdate(DocumentEvent e) { documentChanged(); }
    @Override public void removeUpdate(DocumentEvent e) { documentChanged(); }
    @Override public void changedUpdate(DocumentEvent e) { documentChanged(); }
    @Override public void componentResized(ComponentEvent e) { documentChanged(); }
    @Override public void componentMoved(ComponentEvent e) {}
    @Override public void componentShown(ComponentEvent e) { documentChanged(); }
    @Override public void componentHidden(ComponentEvent e) {}
    @Override public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals("font")) {
            setFont((Font) evt.getNewValue());
            documentChanged();
        }
    }
}