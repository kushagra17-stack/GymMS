import ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Apply dark system properties before any Swing calls
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Customise global UIManager for a dark look
        UIManager.put("Panel.background",          new java.awt.Color(0x1A1A2E));
        UIManager.put("ScrollPane.background",     new java.awt.Color(0x1A1A2E));
        UIManager.put("Viewport.background",       new java.awt.Color(0x1A1A2E));
        UIManager.put("OptionPane.background",     new java.awt.Color(0x141414));
        UIManager.put("OptionPane.messageForeground", java.awt.Color.WHITE);
        UIManager.put("Button.background",         new java.awt.Color(0x0F3460));
        UIManager.put("Button.foreground",         java.awt.Color.WHITE);
        UIManager.put("Button.font",               new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        UIManager.put("Label.foreground",          java.awt.Color.WHITE);
        UIManager.put("Label.font",                new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        UIManager.put("TextField.background",      new java.awt.Color(0x2C3E50));
        UIManager.put("TextField.foreground",      java.awt.Color.WHITE);
        UIManager.put("TextField.caretForeground", java.awt.Color.WHITE);
        UIManager.put("ComboBox.background",       new java.awt.Color(0x16213E));
        UIManager.put("ComboBox.foreground",       java.awt.Color.WHITE);
        UIManager.put("Table.background",          new java.awt.Color(0x16213E));
        UIManager.put("Table.foreground",          java.awt.Color.WHITE);
        UIManager.put("Table.gridColor",           new java.awt.Color(0x2C3E50));
        UIManager.put("TableHeader.background",    new java.awt.Color(0x0F3460));
        UIManager.put("TableHeader.foreground",    new java.awt.Color(0x95A5A6));
        UIManager.put("ScrollBar.background",      new java.awt.Color(0x141414));
        UIManager.put("ScrollBar.thumb",           new java.awt.Color(0x2C3E50));
        UIManager.put("ScrollBar.thumbHighlight",  new java.awt.Color(0xE94560));
        UIManager.put("Dialog.background",         new java.awt.Color(0x141414));
        UIManager.put("PasswordField.background",  new java.awt.Color(0x2C3E50));
        UIManager.put("PasswordField.foreground",  java.awt.Color.WHITE);
        UIManager.put("PasswordField.caretForeground", java.awt.Color.WHITE);

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
