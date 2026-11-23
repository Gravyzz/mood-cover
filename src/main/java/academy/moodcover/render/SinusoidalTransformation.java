package academy.moodcover.render;

public final class SinusoidalTransformation implements NonlinearTransformation {

    @Override
    public Point apply(Point point) {
        double newX = Math.sin(point.x());
        double newY = Math.sin(point.y());
        return new Point(newX, newY);
    }
}
