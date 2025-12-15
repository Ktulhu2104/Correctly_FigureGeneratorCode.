package com.drawinggenerator;

import java.util.ArrayList;
import java.util.List;

class Parameters {
    private int figureCount = 10;
    private List<FigureType> selectedFigureTypes = new ArrayList<>();
    private double xMin = -20;
    private double xMax = 20;
    private double yMin = -20;
    private double yMax = 20;
    private double density = 1.5;
    private boolean showGrid = true;

    public Parameters() {
        selectedFigureTypes.add(FigureType.LINE);
        selectedFigureTypes.add(FigureType.CIRCLE);
        selectedFigureTypes.add(FigureType.RECTANGLE);
        selectedFigureTypes.add(FigureType.TRIANGLE);
        selectedFigureTypes.add(FigureType.PARABOLA);
        selectedFigureTypes.add(FigureType.TRAPEZOID);
    }

    // Копирующий конструктор
    public Parameters(Parameters other) {
        this.figureCount = other.figureCount;
        this.selectedFigureTypes = new ArrayList<>(other.selectedFigureTypes);
        this.xMin = other.xMin;
        this.xMax = other.xMax;
        this.yMin = other.yMin;
        this.yMax = other.yMax;
        this.density = other.density;
        this.showGrid = other.showGrid;
    }

    // Геттеры и сеттеры
    public int getFigureCount() { return figureCount; }
    public void setFigureCount(int count) { this.figureCount = count; }

    public List<FigureType> getSelectedFigureTypes() { return selectedFigureTypes; }
    public void setSelectedFigureTypes(List<FigureType> types) { this.selectedFigureTypes = types; }

    public double getXMin() { return xMin; }
    public void setXMin(double min) { this.xMin = min; }

    public double getXMax() { return xMax; }
    public void setXMax(double max) { this.xMax = max; }

    public double getYMin() { return yMin; }
    public void setYMin(double min) { this.yMin = min; }

    public double getYMax() { return yMax; }
    public void setYMax(double max) { this.yMax = max; }

    public double getDensity() { return density; }
    public void setDensity(double density) { this.density = density; }

    public boolean isShowGrid() { return showGrid; }
    public void setShowGrid(boolean show) { this.showGrid = show; }

    enum FigureType {
        LINE, CIRCLE, RECTANGLE, TRIANGLE, PARABOLA, TRAPEZOID
    }
}