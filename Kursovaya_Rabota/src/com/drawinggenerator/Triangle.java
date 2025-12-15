package com.drawinggenerator;

import java.awt.*;

class Triangle extends Figure {
    private double x2, y2, x3, y3;

    public Triangle(double x1, double y1, double x2, double y2, double x3, double y3) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
        this.x3 = x3;
        this.y3 = y3;
        double minX = Math.min(Math.min(x1, x2), x3);
        double maxX = Math.max(Math.max(x1, x2), x3);
        double minY = Math.min(Math.min(y1, y2), y3);
        double maxY = Math.max(Math.max(y1, y2), y3);
        this.bounds = new double[]{minX, maxX, minY, maxY};
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int[] xPoints = {
                toScreenX(x, scaleX, xMin, zoom, offsetX),
                toScreenX(x2, scaleX, xMin, zoom, offsetX),
                toScreenX(x3, scaleX, xMin, zoom, offsetX)
        };

        int[] yPoints = {
                toScreenY(y, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y2, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y3, scaleY, yMin, panelHeight, zoom, offsetY)
        };

        g2d.drawPolygon(xPoints, yPoints, 3);
    }
}