package academy.moodcover.render;

public final class HorseshoeTransformation implements NonlinearTransformation {

    @Override
    public Point apply(Point point) {
        double r = Math.sqrt(point.x() * point.x() + point.y() * point.y());
        if (r == 0) {
            return point;
        }
        double newX = (point.x() - point.y()) * (point.x() + point.y()) / r;
        double newY = 2 * point.x() * point.y() / r;
        return new Point(newX, newY);
    }
}
