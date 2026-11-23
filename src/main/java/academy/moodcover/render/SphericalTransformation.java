package academy.moodcover.render;

public final class SphericalTransformation implements NonlinearTransformation {
    @Override
    public Point apply(Point point) {
        double rSquared = point.x() * point.x() + point.y() * point.y();
        if (rSquared == 0) {
            return point;
        }
        return new Point(point.x() / rSquared, point.y() / rSquared);
    }
}
