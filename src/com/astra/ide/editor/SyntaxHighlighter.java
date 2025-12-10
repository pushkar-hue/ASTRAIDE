package com.astra.ide.editor;

import java.awt.Color;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import com.astra.ide.theme.UITheme;

public class SyntaxHighlighter {

    private JTextPane textPane;
    private StyledDocument doc;

    private static final Color KEYWORD_COLOR = new Color(204, 120, 50);
    private static final Color COMMENT_COLOR = new Color(128, 128, 128);
    private static final Color STRING_COLOR = new Color(106, 135, 89);

    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
            "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
            "finally", "float", "for", "goto", "if", "implements", "import", "instanceof",
            "int", "interface", "long", "native", "new", "package", "private", "protected",
            "public", "return", "short", "static", "strictfp", "super", "switch", "synchronized",
            "this", "throw", "throws", "transient", "try", "void", "volatile", "while",
            "true", "false", "null"
    ));

    public SyntaxHighlighter(JTextPane textPane) {
        this.textPane = textPane;
        this.doc = textPane.getStyledDocument();
    }

    public void highlight() {
        SwingUtilities.invokeLater(() -> {
            String text;
            try {
                text = doc.getText(0, doc.getLength());
            } catch (BadLocationException e) {
                return;
            }

            // Clear previous styles
            SimpleAttributeSet defaultAttrs = new SimpleAttributeSet();
            StyleConstants.setForeground(defaultAttrs, UITheme.DARK_TEXT_FG);
            doc.setCharacterAttributes(0, text.length(), defaultAttrs, true);

            // Apply styles
            applyStyle(Pattern.compile("\\b(" + String.join("|", KEYWORDS) + ")\\b"), KEYWORD_COLOR, true, false);
            applyStyle(Pattern.compile("\"([^\"\\\\]|\\\\.)*\""), STRING_COLOR, false, false);
            applyStyle(Pattern.compile("//.*"), COMMENT_COLOR, false, true);
            applyStyle(Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL), COMMENT_COLOR, false, true);
        });
    }

    private void applyStyle(Pattern pattern, Color color, boolean isBold, boolean isItalic) {
        String text;
        try {
            text = doc.getText(0, doc.getLength());
        } catch (BadLocationException e) {
            return;
        }

        Style style = textPane.addStyle("Style_" + pattern.pattern(), null);
        StyleConstants.setForeground(style, color);
        StyleConstants.setBold(style, isBold);
        StyleConstants.setItalic(style, isItalic);

        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            doc.setCharacterAttributes(matcher.start(), matcher.end() - matcher.start(), style, false);
        }
    }
}