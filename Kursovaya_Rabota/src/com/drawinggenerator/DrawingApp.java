package com.drawinggenerator;

import javax.swing.*;
import java.awt.*;

class DrawingApp extends JFrame {
    private DrawingPanel drawingPanel;
    private ControlPanel controlPanel;

    public DrawingApp() {
        setTitle("Генератор случайных рисунков - Курсовая работа");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        drawingPanel = new DrawingPanel();
        controlPanel = new ControlPanel(drawingPanel);

        add(controlPanel, BorderLayout.WEST);
        add(drawingPanel, BorderLayout.CENTER);

        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Генерируем начальные фигуры
        SwingUtilities.invokeLater(() -> {
            controlPanel.generateInitialFigures();
        });
    }
}