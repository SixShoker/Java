package JavaW.Practice3;

import java.util.Objects;

public class Task11 {
    public static void main(String[] args) {
        System.out.println("Задача 11: Равенство в иерархии");
        Point p = new Point(1, 2);
        ColoredPoint cp = new ColoredPoint(1, 2, "red");
        System.out.println("p.equals(cp): " + p.equals(cp));
        System.out.println("cp.equals(p): " + cp.equals(p));
        System.out.println("Симметричность нарушена (compile-time тип разный).");
        System.out.println("--- Исправление 1: strict class equality ---");
        PointStrict ps = new PointStrict(1, 2);
        ColoredPointStrict cps = new ColoredPointStrict(1, 2, "red");
        System.out.println(ps.equals(cps) + " / " + cps.equals(ps));
        System.out.println("--- Исправление 2: композиция цвета ---");
        ColorPointComp cc = new ColorPointComp(new PointBase(1, 2), "red");
        System.out.println(cc.equals(new ColorPointComp(new PointBase(1, 2), "red")));
        System.out.println("final value class проще для equality (нет наследственной иерархии).");
    }

    static class Point {
        private final int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return this.x == p.x && this.y == p.y;
        }
        @Override
        public int hashCode() { return Objects.hash(x, y); }
    }

    static class ColoredPoint extends Point {
        private final String color;
        ColoredPoint(int x, int y, String color) { super(x, y); this.color = color; }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ColoredPoint)) return false;
            ColoredPoint cp = (ColoredPoint) o;
            return super.equals(o) && color.equals(cp.color);
        }
        @Override
        public int hashCode() { return Objects.hash(super.hashCode(), color); }
    }

    static class PointStrict {
        private final int x, y;
        PointStrict(int x, int y) { this.x = x; this.y = y; }
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            PointStrict p = (PointStrict) o;
            return x == p.x && y == p.y;
        }
        @Override
        public int hashCode() { return Objects.hash(x, y); }
    }

    static class ColoredPointStrict extends PointStrict {
        private final String color;
        ColoredPointStrict(int x, int y, String color) { super(x, y); this.color = color; }
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            ColoredPointStrict cp = (ColoredPointStrict) o;
            return super.equals(o) && color.equals(cp.color);
        }
        @Override
        public int hashCode() { return Objects.hash(super.hashCode(), color); }
    }

    static final class PointBase {
        private final int x, y;
        PointBase(int x, int y) { this.x = x; this.y = y; }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof PointBase)) return false;
            PointBase p = (PointBase) o;
            return x == p.x && y == p.y;
        }
        @Override
        public int hashCode() { return Objects.hash(x, y); }
    }

    static final class ColorPointComp {
        private final PointBase base;
        private final String color;
        ColorPointComp(PointBase base, String color) {
            this.base = Objects.requireNonNull(base);
            this.color = Objects.requireNonNull(color);
        }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ColorPointComp)) return false;
            ColorPointComp c = (ColorPointComp) o;
            return base.equals(c.base) && color.equals(c.color);
        }
        @Override
        public int hashCode() { return Objects.hash(base, color); }
    }
}
