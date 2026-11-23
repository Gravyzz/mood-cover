package academy.moodcover.render;

public final class SwirlTransformation implements NonlinearTransformation {
    @Override
    public Point apply(Point point) {
        double rSquared = point.x() * point.x() + point.y() * point.y();
        double newX = point.x() * Math.sin(rSquared) - point.y() * Math.cos(rSquared);
        double newY = point.x() * Math.cos(rSquared) + point.y() * Math.sin(rSquared);
        return new Point(newX, newY);
    }
}
