package com.drawinggenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class FigureGenerator {
    private Parameters params;
    private Random rand;

    public FigureGenerator(Parameters params) {
        this.params = params;
        this.rand = new Random();
    }

    public List<Figure> generateRandomFigures() {
        List<Figure> figures = new ArrayList<>();
        List<Parameters.FigureType> availableTypes = params.getSelectedFigureTypes();

        if (availableTypes.isEmpty()) {
            System.out.println("Нет выбранных типов фигур!");
            return figures;
        }

        System.out.println("Генерация " + params.getFigureCount() + " фигур...");
        System.out.println("Доступные типы: " + availableTypes.size());

        List<double[]> clusterCenters = generateClusterCenters();

        for (int i = 0; i < params.getFigureCount(); i++) {
            Parameters.FigureType type = availableTypes.get(rand.nextInt(availableTypes.size()));
            double[] position = generatePositionWithDensity(clusterCenters);
            double posX = position[0];
            double posY = position[1];

            Figure figure = createRandomFigure(type, posX, posY);
            if (figure != null) {
                figures.add(figure);
            }
        }

        System.out.println("Сгенерировано фигур: " + figures.size());
        return figures;
    }

    private List<double[]> generateClusterCenters() {
        List<double[]> centers = new ArrayList<>();
        double density = params.getDensity();

        int clusterCount = (int) Math.max(1, density);

        for (int i = 0; i < clusterCount; i++) {
            double centerX = randomInRange(params.getXMin(), params.getXMax());
            double centerY = randomInRange(params.getYMin(), params.getYMax());
            centers.add(new double[]{centerX, centerY});
        }

        return centers;
    }

    private double[] generatePositionWithDensity(List<double[]> clusterCenters) {
        double density = params.getDensity();

        if (density < 0.5 || clusterCenters.isEmpty()) {
            double posX = randomInRange(params.getXMin(), params.getXMax());
            double posY = randomInRange(params.getYMin(), params.getYMax());
            return new double[]{posX, posY};
        } else {
            double[] center = clusterCenters.get(rand.nextInt(clusterCenters.size()));
            double spread = Math.min(params.getXMax() - params.getXMin(),
                    params.getYMax() - params.getYMin()) / (density * 2);

            double posX = center[0] + rand.nextGaussian() * spread;
            double posY = center[1] + rand.nextGaussian() * spread;

            posX = Math.max(params.getXMin(), Math.min(params.getXMax(), posX));
            posY = Math.max(params.getYMin(), Math.min(params.getYMax(), posY));

            return new double[]{posX, posY};
        }
    }

    private Figure createRandomFigure(Parameters.FigureType type, double posX, double posY) {
        double areaWidth = params.getXMax() - params.getXMin();
        double areaHeight = params.getYMax() - params.getYMin();

        try {
            switch (type) {
                case LINE:
                    double length = randomInRange(areaWidth * 0.1, areaWidth * 0.3);
                    double angle = rand.nextDouble() * 2 * Math.PI;
                    double x2 = posX + Math.cos(angle) * length;
                    double y2 = posY + Math.sin(angle) * length;
                    x2 = clamp(x2, params.getXMin(), params.getXMax());
                    y2 = clamp(y2, params.getYMin(), params.getYMax());
                    return new Line(posX, posY, x2, y2);

                case CIRCLE:
                    double maxRadius = Math.min(
                            Math.min(posX - params.getXMin(), params.getXMax() - posX),
                            Math.min(posY - params.getYMin(), params.getYMax() - posY)
                    );
                    double radius = randomInRange(maxRadius * 0.1, maxRadius * 0.5);
                    if (radius < 0.5) radius = 0.5;
                    return new Circle(posX, posY, radius);

                case RECTANGLE:
                    double maxWidth = Math.min(areaWidth * 0.4, params.getXMax() - posX);
                    double maxHeight = Math.min(areaHeight * 0.4, params.getYMax() - posY);
                    double width = randomInRange(areaWidth * 0.05, maxWidth);
                    double height = randomInRange(areaHeight * 0.05, maxHeight);
                    if (width < 1) width = 1;
                    if (height < 1) height = 1;
                    return new Rectangle(posX, posY, width, height);

                case TRIANGLE:
                    double size = areaWidth * 0.2;
                    double x2_t = posX + randomInRange(-size, size);
                    double y2_t = posY + randomInRange(-size, size);
                    double x3_t = posX + randomInRange(-size, size);
                    double y3_t = posY + randomInRange(-size, size);
                    x2_t = clamp(x2_t, params.getXMin(), params.getXMax());
                    y2_t = clamp(y2_t, params.getYMin(), params.getYMax());
                    x3_t = clamp(x3_t, params.getXMin(), params.getXMax());
                    y3_t = clamp(y3_t, params.getYMin(), params.getYMax());
                    return new Triangle(posX, posY, x2_t, y2_t, x3_t, y3_t);

                case PARABOLA:
                    double a = randomInRange(-2.0, 2.0);
                    double parabolaWidth = randomInRange(areaWidth * 0.1, areaWidth * 0.4);
                    return new Parabola(posX, posY, a, parabolaWidth);

                case TRAPEZOID:
                    double base1 = randomInRange(areaWidth * 0.05, areaWidth * 0.3);
                    double base2 = randomInRange(areaWidth * 0.05, areaWidth * 0.3);
                    double trapezoidHeight = randomInRange(areaHeight * 0.05, areaHeight * 0.2);
                    double trapezoidAngle = randomInRange(-Math.PI/6, Math.PI/6);
                    return new Trapezoid(posX, posY, base1, base2, trapezoidHeight, trapezoidAngle);

                default:
                    return new Circle(posX, posY, areaWidth * 0.1);
            }
        } catch (Exception e) {
            System.err.println("Ошибка создания фигуры типа " + type + ": " + e.getMessage());
            return new Circle(posX, posY, 2.0); // Фигура по умолчанию
        }
    }

    private double randomInRange(double min, double max) {
        return min + rand.nextDouble() * (max - min);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}