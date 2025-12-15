package com.drawinggenerator;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

class ControlPanel extends JPanel {
    private DrawingPanel drawingPanel;
    private Parameters params;

    private JSpinner figureCountSpinner;
    private JTextField xMinField, xMaxField, yMinField, yMaxField;
    private JSlider densitySlider;
    private JCheckBox gridCheckBox;

    private JCheckBox lineCheckBox, circleCheckBox, rectangleCheckBox;
    private JCheckBox triangleCheckBox, parabolaCheckBox, trapezoidCheckBox;

    private JButton zoomInButton, zoomOutButton, resetViewButton;

    public ControlPanel(DrawingPanel drawingPanel) {
        this.drawingPanel = drawingPanel;
        this.params = new Parameters();

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(350, 700));
        setBackground(new Color(245, 245, 245));

        JScrollPane scrollPane = new JScrollPane(createMainPanel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void generateInitialFigures() {
        System.out.println("ControlPanel: Начальная генерация фигур...");
        updateParameters();
        drawingPanel.generateRandomFigures(params);
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(245, 245, 245));

        mainPanel.add(createGeneralParamsPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createCoordinateAreaPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createDensityPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createFigureTypesPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createZoomControlsPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createGenerateButton());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createControlsHelpPanel());

        return mainPanel;
    }

    private JPanel createGeneralParamsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Общие параметры"));
        panel.setBackground(Color.WHITE);

        panel.add(new JLabel("Количество фигур:"));
        figureCountSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 200, 1));
        panel.add(figureCountSpinner);

        panel.add(new JLabel("Показать сетку:"));
        gridCheckBox = new JCheckBox("", true);
        panel.add(gridCheckBox);

        return panel;
    }

    private JPanel createCoordinateAreaPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Координатная область"));
        panel.setBackground(Color.WHITE);

        panel.add(new JLabel("X min:"));
        xMinField = new JTextField("-20");
        panel.add(xMinField);

        panel.add(new JLabel("X max:"));
        xMaxField = new JTextField("20");
        panel.add(xMaxField);

        panel.add(new JLabel("Y min:"));
        yMinField = new JTextField("-20");
        panel.add(yMinField);

        panel.add(new JLabel("Y max:"));
        yMaxField = new JTextField("20");
        panel.add(yMaxField);

        return panel;
    }

    private JPanel createDensityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Кучность распределения"));
        panel.setBackground(Color.WHITE);

        densitySlider = new JSlider(0, 10, 3);
        densitySlider.setMajorTickSpacing(2);
        densitySlider.setMinorTickSpacing(1);
        densitySlider.setPaintTicks(true);
        densitySlider.setPaintLabels(true);

        JLabel label = new JLabel("Кучность: 1.5 (средняя)");
        densitySlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int value = densitySlider.getValue();
                String desc;
                if (value <= 2) desc = "равномерно";
                else if (value <= 4) desc = "слабая";
                else if (value <= 6) desc = "средняя";
                else if (value <= 8) desc = "сильная";
                else desc = "очень сильная";
                label.setText(String.format("Кучность: %.1f (%s)", value/2.0, desc));
            }
        });

        panel.add(label, BorderLayout.NORTH);
        panel.add(densitySlider, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFigureTypesPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Типы фигур для генерации"));
        panel.setBackground(Color.WHITE);

        lineCheckBox = new JCheckBox("Линии", true);
        circleCheckBox = new JCheckBox("Окружности", true);
        rectangleCheckBox = new JCheckBox("Прямоугольники", true);
        triangleCheckBox = new JCheckBox("Треугольники", true);
        parabolaCheckBox = new JCheckBox("Параболы", true);
        trapezoidCheckBox = new JCheckBox("Трапеции", true);

        panel.add(lineCheckBox);
        panel.add(circleCheckBox);
        panel.add(rectangleCheckBox);
        panel.add(triangleCheckBox);
        panel.add(parabolaCheckBox);
        panel.add(trapezoidCheckBox);

        return panel;
    }

    private JPanel createZoomControlsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Управление видом"));
        panel.setBackground(Color.WHITE);

        zoomInButton = new JButton("+ Приблизить");
        zoomOutButton = new JButton("- Отдалить");
        resetViewButton = new JButton("Сброс вида");
        JLabel zoomLabel = new JLabel("Масштаб: 1.0x", SwingConstants.CENTER);

        zoomInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingPanel.requestFocus();
                KeyEvent keyEvent = new KeyEvent(drawingPanel, KeyEvent.KEY_PRESSED,
                        System.currentTimeMillis(), 0, KeyEvent.VK_PLUS, '+');
                drawingPanel.dispatchEvent(keyEvent);
            }
        });

        zoomOutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingPanel.requestFocus();
                KeyEvent keyEvent = new KeyEvent(drawingPanel, KeyEvent.KEY_PRESSED,
                        System.currentTimeMillis(), 0, KeyEvent.VK_MINUS, '-');
                drawingPanel.dispatchEvent(keyEvent);
            }
        });

        resetViewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingPanel.requestFocus();
                KeyEvent keyEvent = new KeyEvent(drawingPanel, KeyEvent.KEY_PRESSED,
                        System.currentTimeMillis(), 0, KeyEvent.VK_0, '0');
                drawingPanel.dispatchEvent(keyEvent);
            }
        });

        panel.add(zoomInButton);
        panel.add(zoomLabel);
        panel.add(zoomOutButton);
        panel.add(resetViewButton);
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        return panel;
    }

    private JPanel createControlsHelpPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Управление просмотром"));
        panel.setBackground(Color.WHITE);

        JTextArea helpText = new JTextArea();
        helpText.setText("Управление в области просмотра:\n" +
                "• Колесо мыши - масштабирование\n" +
                "• Ctrl + ЛКМ - перемещение\n" +
                "• Стрелки - перемещение\n" +
                "• +/- - масштабирование\n" +
                "• 0 - сброс вида\n" +
                "• Клик в область - фокус для клавиш");
        helpText.setEditable(false);
        helpText.setBackground(Color.WHITE);
        helpText.setFont(new Font("Monospaced", Font.PLAIN, 11));

        panel.add(helpText);
        return panel;
    }

    private JPanel createGenerateButton() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);

        JButton generateButton = new JButton("СГЕНЕРИРОВАТЬ СЛУЧАЙНЫЙ РИСУНОК");
        generateButton.setFont(new Font("Arial", Font.BOLD, 14));
        generateButton.setBackground(new Color(70, 130, 180));
        generateButton.setForeground(Color.WHITE);
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Нажата кнопка генерации!");
                updateParameters();
                drawingPanel.generateRandomFigures(params);
            }
        });

        panel.add(generateButton);
        return panel;
    }

    private void updateParameters() {
        System.out.println("Обновление параметров...");

        // Общие параметры
        params.setFigureCount((Integer) figureCountSpinner.getValue());
        params.setShowGrid(gridCheckBox.isSelected());

        // Координатная область
        try {
            params.setXMin(Double.parseDouble(xMinField.getText()));
            params.setXMax(Double.parseDouble(xMaxField.getText()));
            params.setYMin(Double.parseDouble(yMinField.getText()));
            params.setYMax(Double.parseDouble(yMaxField.getText()));

            if (params.getXMin() >= params.getXMax() || params.getYMin() >= params.getYMax()) {
                throw new NumberFormatException("Некорректные границы области");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка в координатах! Убедитесь, что min < max.",
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Кучность
        params.setDensity(densitySlider.getValue() / 2.0);

        // Выбранные типы фигур
        List<Parameters.FigureType> selectedTypes = new ArrayList<>();

        if (lineCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.LINE);
        if (circleCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.CIRCLE);
        if (rectangleCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.RECTANGLE);
        if (triangleCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.TRIANGLE);
        if (parabolaCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.PARABOLA);
        if (trapezoidCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.TRAPEZOID);

        if (selectedTypes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Выберите хотя бы один тип фигуры!",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        params.setSelectedFigureTypes(selectedTypes);

        System.out.println("Параметры обновлены:");
        System.out.println("  Количество фигур: " + params.getFigureCount());
        System.out.println("  Типы фигур: " + selectedTypes.size());
        System.out.println("  Область: [" + params.getXMin() + ", " + params.getXMax() + "] x [" +
                params.getYMin() + ", " + params.getYMax() + "]");
        System.out.println("  Кучность: " + params.getDensity());
    }
}