package com.drawinggenerator;

import javax.swing.*;

    class SingleFileDrawingApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DrawingApp app = new DrawingApp();
            app.setVisible(true);
        });
    }
}