package com.drawinggenerator;

import java.awt.*;
import java.util.Random;

abstract class Figure {
    protected Color color;
    protected double x, y;
    protected double[] bounds;

    public Figure(double x, double y) {
        this.x = x;
        this.y = y;
        Random rand = new Random();
        this.color = new Color(rand.nextInt(200), rand.nextInt(200), rand.nextInt(200));
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public abstract void draw(Graphics2D g2d, double scaleX, double scaleY,
                              double xMin, double yMin, int panelHeight,
                              double zoom, double offsetX, double offsetY);

    public double[] getBounds() {
        return bounds;
    }

    protected int toScreenX(double x, double scaleX, double xMin, double zoom, double offsetX) {
        return (int) (((x - offsetX) - xMin) * scaleX * zoom);
    }

    protected int toScreenY(double y, double scaleY, double yMin, int panelHeight, double zoom, double offsetY) {
        return panelHeight - (int) (((y - offsetY) - yMin) * scaleY * zoom);
    }

    public boolean isVisible(double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        if (bounds == null || bounds.length < 4) return true;

        double figMinX = bounds[0];
        double figMaxX = bounds[1];
        double figMinY = bounds[2];
        double figMaxY = bounds[3];

        return !(figMaxX < viewMinX || figMinX > viewMaxX ||
                figMaxY < viewMinY || figMinY > viewMaxY);
    }
}