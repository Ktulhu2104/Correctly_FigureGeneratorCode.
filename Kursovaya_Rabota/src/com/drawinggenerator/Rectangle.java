package com.drawinggenerator;

import java.awt.*;

class Rectangle extends Figure {
    private double width, height;

    public Rectangle(double x, double y, double width, double height) {
        super(x, y);
        this.width = width;
        this.height = height;
        this.bounds = new double[]{x, x + width, y, y + height};
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int screenX = toScreenX(x, scaleX, xMin, zoom, offsetX);
        int screenY = toScreenY(y + height, scaleY, yMin, panelHeight, zoom, offsetY);
        int screenWidth = (int) (width * scaleX * zoom);
        int screenHeight = (int) (height * scaleY * zoom);

        g2d.drawRect(screenX, screenY, screenWidth, screenHeight);
    }
}