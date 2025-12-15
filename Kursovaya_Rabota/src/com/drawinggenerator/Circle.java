package com.drawinggenerator;

import java.awt.*;

class Circle extends Figure {
    private double radius;

    public Circle(double centerX, double centerY, double radius) {
        super(centerX, centerY);
        this.radius = radius;
        this.bounds = new double[]{
                centerX - radius, centerX + radius,
                centerY - radius, centerY + radius
        };
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int screenX = toScreenX(x - radius, scaleX, xMin, zoom, offsetX);
        int screenY = toScreenY(y + radius, scaleY, yMin, panelHeight, zoom, offsetY);
        int diameter = (int) (radius * 2 * scaleX * zoom);

        g2d.drawOval(screenX, screenY, diameter, diameter);
    }
}