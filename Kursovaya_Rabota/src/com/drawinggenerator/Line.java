package com.drawinggenerator;

import java.awt.*;

class Line extends Figure {
    private double x2, y2;

    public Line(double x1, double y1, double x2, double y2) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
        this.bounds = new double[]{
                Math.min(x1, x2), Math.max(x1, x2),
                Math.min(y1, y2), Math.max(y1, y2)
        };
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int screenX1 = toScreenX(x, scaleX, xMin, zoom, offsetX);
        int screenY1 = toScreenY(y, scaleY, yMin, panelHeight, zoom, offsetY);
        int screenX2 = toScreenX(x2, scaleX, xMin, zoom, offsetX);
        int screenY2 = toScreenY(y2, scaleY, yMin, panelHeight, zoom, offsetY);

        g2d.drawLine(screenX1, screenY1, screenX2, screenY2);
    }
}