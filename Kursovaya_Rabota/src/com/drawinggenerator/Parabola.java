package com.drawinggenerator;

import java.awt.*;

class Parabola extends Figure {
    private double a;
    private double width;

    public Parabola(double vertexX, double vertexY, double a, double width) {
        super(vertexX, vertexY);
        this.a = a;
        this.width = width;
        double halfWidth = width / 2;
        double maxY = Math.max(vertexY, vertexY + a * halfWidth * halfWidth);
        double minY = Math.min(vertexY, vertexY + a * halfWidth * halfWidth);
        this.bounds = new double[]{
                vertexX - halfWidth, vertexX + halfWidth,
                minY, maxY
        };
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int steps = 50;
        int[] xPoints = new int[steps];
        int[] yPoints = new int[steps];

        for (int i = 0; i < steps; i++) {
            double t = (i / (double)(steps-1)) - 0.5;
            double px = x + t * width;
            double py = y + a * (t * width) * (t * width);

            xPoints[i] = toScreenX(px, scaleX, xMin, zoom, offsetX);
            yPoints[i] = toScreenY(py, scaleY, yMin, panelHeight, zoom, offsetY);
        }

        g2d.drawPolyline(xPoints, yPoints, steps);
    }
}