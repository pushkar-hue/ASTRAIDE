package com.astra.ide.theme;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.UIManager;

public class UITheme {

    public static final Color DARK_BG_PRIMARY = new Color(43, 43, 43);
    public static final Color DARK_BG_SECONDARY = new Color(50, 50, 50);
    public static final Color DARK_EDITOR_BG = new Color(30, 30, 30);
    public static final Color DARK_CONSOLE_BG = new Color(35, 35, 35);
    public static final Color DARK_TEXT_FG = new Color(210, 210, 210);
    public static final Color DARK_LINE_NUMBER_BG = new Color(45, 45, 45);
    public static final Color DARK_LINE_NUMBER_FG = new Color(100, 100, 100);
    public static final Color DARK_LINE_NUMBER_BORDER = new Color(60, 60, 60);
    public static final Color DARK_SELECTION_BG = new Color(75, 110, 175);
    public static final Color DARK_SELECTION_FG = DARK_TEXT_FG;
    public static final Color DARK_CARET_FG = new Color(220, 220, 170);

    public static void applyDarkTheme() {
        UIManager.put("Panel.background", DARK_BG_PRIMARY);
        UIManager.put("Viewport.background", DARK_EDITOR_BG);
        // ... (copy all the UIManager.put calls from your original applyDarkUIManagerSettings method here)
        UIManager.put("Frame.background", DARK_BG_PRIMARY);
        UIManager.put("Window.background", DARK_BG_PRIMARY);
        UIManager.put("control", DARK_BG_SECONDARY);
        UIManager.put("text", DARK_TEXT_FG);
        UIManager.put("info", DARK_TEXT_FG);
        UIManager.put("Button.background", new Color(70, 73, 75));
        UIManager.put("Button.foreground", DARK_TEXT_FG);
        UIManager.put("Button.select", new Color(90, 93, 95));
        UIManager.put("Button.focus", new Color(DARK_SELECTION_BG.getRed(), DARK_SELECTION_BG.getGreen(), DARK_SELECTION_BG.getBlue(), 50));
        UIManager.put("Button.border", BorderFactory.createLineBorder(new Color(80,80,80)));
        UIManager.put("TextPane.background", DARK_EDITOR_BG);
        UIManager.put("TextPane.foreground", DARK_TEXT_FG);
        UIManager.put("TextPane.caretForeground", DARK_CARET_FG);
        UIManager.put("TextPane.selectionBackground", DARK_SELECTION_BG);
        UIManager.put("TextPane.selectedTextColor", DARK_SELECTION_FG);
        UIManager.put("TextArea.background", DARK_CONSOLE_BG);
        UIManager.put("TextArea.foreground", DARK_TEXT_FG);
        UIManager.put("TextArea.caretForeground", DARK_CARET_FG);
        UIManager.put("TextArea.selectionBackground", DARK_SELECTION_BG);
        UIManager.put("TextArea.selectedTextColor", DARK_SELECTION_FG);
        UIManager.put("TextField.background", DARK_BG_SECONDARY);
        UIManager.put("TextField.foreground", DARK_TEXT_FG);
        UIManager.put("TextField.caretForeground", DARK_CARET_FG);
        UIManager.put("TextField.selectionBackground", DARK_SELECTION_BG);
        UIManager.put("TextField.selectedTextColor", DARK_SELECTION_FG);
        UIManager.put("TextField.border", BorderFactory.createLineBorder(DARK_LINE_NUMBER_BORDER));
        UIManager.put("MenuBar.background", DARK_BG_PRIMARY);
        UIManager.put("MenuBar.foreground", DARK_TEXT_FG);
        UIManager.put("MenuBar.border", BorderFactory.createLineBorder(DARK_LINE_NUMBER_BORDER));
        UIManager.put("Menu.background", DARK_BG_PRIMARY);
        UIManager.put("Menu.foreground", DARK_TEXT_FG);
        UIManager.put("Menu.selectionBackground", DARK_SELECTION_BG);
        UIManager.put("Menu.selectionForeground", DARK_SELECTION_FG);
        UIManager.put("Menu.acceleratorForeground", new Color(170, 170, 170));
        UIManager.put("Menu.border", BorderFactory.createEmptyBorder(2,5,2,5));
        UIManager.put("MenuItem.background", DARK_BG_PRIMARY);
        UIManager.put("MenuItem.foreground", DARK_TEXT_FG);
        UIManager.put("MenuItem.selectionBackground", DARK_SELECTION_BG);
        UIManager.put("MenuItem.selectionForeground", DARK_SELECTION_FG);
        UIManager.put("MenuItem.acceleratorForeground", new Color(170, 170, 170));
        UIManager.put("MenuItem.acceleratorSelectionForeground", DARK_SELECTION_FG);
        UIManager.put("MenuItem.border", BorderFactory.createEmptyBorder(2,5,2,5));
        UIManager.put("PopupMenu.background", DARK_BG_PRIMARY);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(DARK_LINE_NUMBER_BORDER));
        Color scrollBarTrackColor = DARK_BG_SECONDARY;
        Color scrollBarThumbColor = new Color(100, 100, 100);
        Color scrollBarThumbShadow = new Color(70, 70, 70);
        Color scrollBarThumbHighlight = new Color(130, 130, 130);
        UIManager.put("ScrollBar.background", scrollBarTrackColor);
        UIManager.put("ScrollBar.foreground", DARK_TEXT_FG);
        UIManager.put("ScrollBar.track", scrollBarTrackColor);
        UIManager.put("ScrollBar.thumb", scrollBarThumbColor);
        UIManager.put("ScrollBar.thumbShadow", scrollBarThumbShadow);
        UIManager.put("ScrollBar.thumbDarkShadow", scrollBarThumbShadow.darker());
        UIManager.put("ScrollBar.thumbHighlight", scrollBarThumbHighlight);
        UIManager.put("ScrollBar.trackHighlight", scrollBarTrackColor);
        UIManager.put("ScrollBar.width", 15);
        UIManager.put("ScrollBar.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPane.background", DARK_BG_PRIMARY);
        UIManager.put("SplitPane.dividerSize", 7);
        UIManager.put("SplitPaneDivider.background", DARK_BG_SECONDARY);
        UIManager.put("SplitPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("OptionPane.background", DARK_BG_PRIMARY);
        UIManager.put("OptionPane.messageForeground", DARK_TEXT_FG);
        UIManager.put("FileChooser.background", DARK_BG_PRIMARY);
        UIManager.put("List.background", DARK_EDITOR_BG);
        UIManager.put("List.foreground", DARK_TEXT_FG);
        UIManager.put("List.selectionBackground", DARK_SELECTION_BG);
        UIManager.put("List.selectionForeground", DARK_SELECTION_FG);
        UIManager.put("Label.foreground", DARK_TEXT_FG);
        UIManager.put("ScrollPane.background", DARK_BG_PRIMARY);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
    }
}