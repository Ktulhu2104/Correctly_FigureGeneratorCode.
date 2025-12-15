package com.drawinggenerator;

import java.awt.*;

class Trapezoid extends Figure {
    private double base1, base2, height;
    private double angle;

    public Trapezoid(double centerX, double centerY, double base1, double base2,
                     double height, double angle) {
        super(centerX, centerY);
        this.base1 = base1;
        this.base2 = base2;
        this.height = height;
        this.angle = angle;

        double offset1 = (base2 - base1) / 2;
        double x1 = centerX - base1/2;
        double x2 = centerX + base1/2;
        double x3 = centerX + base2/2 + offset1 * Math.tan(angle);
        double x4 = centerX - base2/2 + offset1 * Math.tan(angle);

        double minX = Math.min(Math.min(x1, x2), Math.min(x3, x4));
        double maxX = Math.max(Math.max(x1, x2), Math.max(x3, x4));
        double minY = centerY - height/2;
        double maxY = centerY + height/2;

        this.bounds = new double[]{minX, maxX, minY, maxY};
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        double offset1 = (base2 - base1) / 2;

        double x1 = x - base1/2;
        double y1 = y - height/2;

        double x2 = x + base1/2;
        double y2 = y - height/2;

        double x3 = x + base2/2 + offset1 * Math.tan(angle);
        double y3 = y + height/2;

        double x4 = x - base2/2 + offset1 * Math.tan(angle);
        double y4 = y + height/2;

        int[] xPoints = {
                toScreenX(x1, scaleX, xMin, zoom, offsetX),
                toScreenX(x2, scaleX, xMin, zoom, offsetX),
                toScreenX(x3, scaleX, xMin, zoom, offsetX),
                toScreenX(x4, scaleX, xMin, zoom, offsetX)
        };

        int[] yPoints = {
                toScreenY(y1, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y2, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y3, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y4, scaleY, yMin, panelHeight, zoom, offsetY)
        };

        g2d.drawPolygon(xPoints, yPoints, 4);
    }
}