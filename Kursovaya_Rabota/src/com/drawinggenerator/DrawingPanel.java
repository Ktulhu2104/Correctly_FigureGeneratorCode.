package com.drawinggenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

class DrawingPanel extends JPanel {
    private List<Figure> figures = new ArrayList<>();
    private Parameters params;

    private double zoom = 1.0;
    private double offsetX = 0.0;
    private double offsetY = 0.0;
    private Point dragStart = null;

    public DrawingPanel() {
        this.params = new Parameters();
        setBackground(Color.WHITE);
        setFocusable(true);

        // Добавляем слушатели для масштабирования колесиком мыши
        addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                double zoomFactor = 1.1;
                double oldZoom = zoom;

                if (e.getWheelRotation() < 0) {
                    zoom *= zoomFactor;
                } else {
                    zoom /= zoomFactor;
                }

                zoom = Math.max(0.1, Math.min(10.0, zoom));

                if (oldZoom != zoom) {
                    Point mousePos = e.getPoint();
                    double scaleX = getWidth() / (params.getXMax() - params.getXMin());
                    double scaleY = getHeight() / (params.getYMax() - params.getYMin());

                    double worldX = offsetX + mousePos.x / (scaleX * oldZoom);
                    double worldY = offsetY - mousePos.y / (scaleY * oldZoom);

                    offsetX = worldX - mousePos.x / (scaleX * zoom);
                    offsetY = worldY + mousePos.y / (scaleY * zoom);
                }

                repaint();
            }
        });

        // Добавляем слушатели для перетаскивания
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON2 ||
                        (e.getButton() == MouseEvent.BUTTON1 && e.isControlDown())) {
                    dragStart = e.getPoint();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragStart = null;
                setCursor(Cursor.getDefaultCursor());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart != null) {
                    Point dragEnd = e.getPoint();
                    double scaleX = getWidth() / (params.getXMax() - params.getXMin());
                    double scaleY = getHeight() / (params.getYMax() - params.getYMin());

                    offsetX -= (dragEnd.x - dragStart.x) / (scaleX * zoom);
                    offsetY += (dragEnd.y - dragStart.y) / (scaleY * zoom);

                    dragStart = dragEnd;
                    repaint();
                }
            }
        });

        // Добавляем слушатели для горячих клавиш
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                double moveStep = (params.getXMax() - params.getXMin()) / 10 / zoom;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        offsetY -= moveStep;
                        break;
                    case KeyEvent.VK_DOWN:
                        offsetY += moveStep;
                        break;
                    case KeyEvent.VK_LEFT:
                        offsetX -= moveStep;
                        break;
                    case KeyEvent.VK_RIGHT:
                        offsetX += moveStep;
                        break;
                    case KeyEvent.VK_PLUS:
                    case KeyEvent.VK_EQUALS:
                        zoom *= 1.1;
                        zoom = Math.min(10.0, zoom);
                        break;
                    case KeyEvent.VK_MINUS:
                        zoom /= 1.1;
                        zoom = Math.max(0.1, zoom);
                        break;
                    case KeyEvent.VK_0:
                        zoom = 1.0;
                        offsetX = 0.0;
                        offsetY = 0.0;
                        break;
                }
                repaint();
            }
        });
    }

    public void generateRandomFigures(Parameters newParams) {
        System.out.println("DrawingPanel: Генерация фигур с параметрами:");
        System.out.println("  Количество: " + newParams.getFigureCount());
        System.out.println("  Область: [" + newParams.getXMin() + ", " + newParams.getXMax() + "] x [" +
                newParams.getYMin() + ", " + newParams.getYMax() + "]");
        System.out.println("  Кучность: " + newParams.getDensity());

        this.params = newParams;
        FigureGenerator generator = new FigureGenerator(params);
        figures = generator.generateRandomFigures();

        if (figures.isEmpty()) {
            System.out.println("ВНИМАНИЕ: Не сгенерировано ни одной фигуры!");
        } else {
            System.out.println("УСПЕХ: Сгенерировано " + figures.size() + " фигур");
        }

        zoom = 1.0;
        offsetX = 0.0;
        offsetY = 0.0;
        repaint();
        requestFocus();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double baseScaleX = getWidth() / (params.getXMax() - params.getXMin());
        double baseScaleY = getHeight() / (params.getYMax() - params.getYMin());

        double viewWidth = (params.getXMax() - params.getXMin()) / zoom;
        double viewHeight = (params.getYMax() - params.getYMin()) / zoom;
        double viewMinX = params.getXMin() + offsetX;
        double viewMaxX = viewMinX + viewWidth;
        double viewMinY = params.getYMin() + offsetY;
        double viewMaxY = viewMinY + viewHeight;

        if (params.isShowGrid()) {
            drawGrid(g2d, baseScaleX, baseScaleY, viewMinX, viewMaxX, viewMinY, viewMaxY);
        }

        drawAxes(g2d, baseScaleX, baseScaleY, viewMinX, viewMaxX, viewMinY, viewMaxY);

        int visibleCount = 0;
        for (Figure figure : figures) {
            if (figure.isVisible(viewMinX, viewMaxX, viewMinY, viewMaxY)) {
                figure.draw(g2d, baseScaleX, baseScaleY,
                        params.getXMin(), params.getYMin(), getHeight(),
                        zoom, offsetX, offsetY);
                visibleCount++;
            }
        }

        drawInfo(g2d, visibleCount, viewMinX, viewMaxX, viewMinY, viewMaxY);
    }

    private void drawGrid(Graphics2D g2d, double scaleX, double scaleY,
                          double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        g2d.setColor(new Color(220, 220, 220));
        g2d.setStroke(new BasicStroke(1));

        int startX = (int) Math.floor(viewMinX);
        int endX = (int) Math.ceil(viewMaxX);
        int startY = (int) Math.floor(viewMinY);
        int endY = (int) Math.ceil(viewMaxY);

        for (int x = startX; x <= endX; x++) {
            int screenX = toScreenX(x, scaleX, params.getXMin(), zoom, offsetX);
            g2d.drawLine(screenX, 0, screenX, getHeight());
        }

        for (int y = startY; y <= endY; y++) {
            int screenY = toScreenY(y, scaleY, params.getYMin(), getHeight(), zoom, offsetY);
            g2d.drawLine(0, screenY, getWidth(), screenY);
        }
    }

    private void drawAxes(Graphics2D g2d, double scaleX, double scaleY,
                          double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));

        if (0 >= viewMinX && 0 <= viewMaxX) {
            int zeroX = toScreenX(0, scaleX, params.getXMin(), zoom, offsetX);
            if (zeroX >= 0 && zeroX <= getWidth()) {
                g2d.drawLine(zeroX, 0, zeroX, getHeight());
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                g2d.drawString("Y", zeroX + 5, 15);
            }
        }

        if (0 >= viewMinY && 0 <= viewMaxY) {
            int zeroY = toScreenY(0, scaleY, params.getYMin(), getHeight(), zoom, offsetY);
            if (zeroY >= 0 && zeroY <= getHeight()) {
                g2d.drawLine(0, zeroY, getWidth(), zeroY);
                g2d.drawString("X", getWidth() - 20, zeroY - 5);
            }
        }
    }

    private void drawInfo(Graphics2D g2d, int visibleCount,
                          double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));

        String info = String.format("Фигур: %d/%d | Масштаб: %.2fx | Область: [%.1f, %.1f]x[%.1f, %.1f]",
                visibleCount, figures.size(), zoom, viewMinX, viewMaxX, viewMinY, viewMaxY);
        g2d.drawString(info, 10, 20);

        String controls = "Управление: Ctrl+ЛКМ - перемещение | Колесо мыши - масштаб";
        g2d.drawString(controls, 10, getHeight() - 10);
    }

    private int toScreenX(double x, double scaleX, double xMin, double zoom, double offsetX) {
        return (int) (((x - offsetX) - xMin) * scaleX * zoom);
    }

    private int toScreenY(double y, double scaleY, double yMin, int panelHeight, double zoom, double offsetY) {
        return panelHeight - (int) (((y - offsetY) - yMin) * scaleY * zoom);
    }
}