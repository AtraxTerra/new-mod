package dev.qwxon.tracks.client;

import java.util.ArrayList;
import java.util.List;

/**
 * The way a track takes around its wheels, seen from the side: from the first wheel to the last one along the ground, up
 * around it and back over the top. It is the line where the track touches the wheels.
 */
public final class TrackPath {
    private static final double FULL_TURN = Math.PI * 2.0;
    private static final double SAG = 0.012;
    private static final double MAX_SAG = 0.1;
    private static final double ARC_STEP = Math.PI / 8.0;

    /**
     * @param grounded pressed on the ground: the track passes under it even when its neighbors are lower
     */
    public record Wheel(double x, double y, double radius, boolean grounded) {
    }

    /**
     * @param angle where the track goes there, 0 along the ground
     */
    public record Point(double x, double y, double angle) {
    }

    private interface Piece {
        double length();

        /**
         * @return how many parts to draw it in
         */
        int steps();

        Point at(double distance);
    }

    private record Straight(double x, double y, double angle, double length, double sag) implements Piece {
        @Override
        public int steps() {
            return (int) Math.ceil(this.length * 2.0);
        }

        @Override
        public Point at(final double distance) {
            if (this.sag == 0.0) {
                return new Point(this.x + Math.cos(this.angle) * distance, this.y + Math.sin(this.angle) * distance, this.angle);
            }
            // hangs like a wave, level at both ends where it meets the wheels
            final double phase = FULL_TURN * distance / this.length;
            final double slope = Math.atan(this.sag * Math.PI * Math.sin(phase) / this.length);
            return new Point(this.x + Math.cos(this.angle) * distance, this.y + Math.sin(this.angle) * distance - this.sag * (1.0 - Math.cos(phase)) / 2.0,
                    // backwards, going down is turning the other way
                    this.angle + (Math.cos(this.angle) < 0.0 ? slope : -slope));
        }
    }

    private record Arc(Wheel wheel, double from, double length) implements Piece {
        @Override
        public int steps() {
            return (int) Math.ceil(this.length / this.wheel.radius() / ARC_STEP);
        }

        @Override
        public Point at(final double distance) {
            final double angle = this.from + distance / this.wheel.radius();
            return pointOn(this.wheel, angle);
        }
    }

    private final List<Piece> pieces = new ArrayList<>();
    private double length;

    /**
     * @param wheels from the left to the right
     */
    public TrackPath(final List<Wheel> wheels) {
        final List<Wheel> bottom = withoutHollows(wheels, true);
        final List<Wheel> top = withoutHollows(wheels.reversed(), false);
        final int ends = bottom.size() - 1;

        final List<Wheel> loop = new ArrayList<>(bottom);
        loop.addAll(top.subList(Math.min(1, top.size()), Math.max(1, top.size() - 1)));
        final int count = loop.size();
        if (count == 1) {
            this.add(new Arc(loop.getFirst(), 0.0, FULL_TURN * loop.getFirst().radius()));
            return;
        }

        final double[] angles = new double[count];
        for (int i = 0; i < count; i++) {
            angles[i] = tangent(loop.get(i), loop.get((i + 1) % count));
        }

        // how far each wheel turns the track; a negative turn cuts the corner instead
        final double[] turns = new double[count];
        final double[] cuts = new double[count];
        for (int i = 0; i < count; i++) {
            final double turn = angles[i] - angles[(i + count - 1) % count];
            turns[i] = i == 0 || i == ends ? positive(turn) : centered(turn);
            cuts[i] = turns[i] < 0.0 ? loop.get(i).radius() * Math.tan(-turns[i] / 2.0) : 0.0;
        }

        for (int i = 0; i < count; i++) {
            final int next = (i + 1) % count;
            if (turns[i] > 0.0) {
                this.add(new Arc(loop.get(i), angles[i] - turns[i], turns[i] * loop.get(i).radius()));
            }
            final Point from = pointOn(loop.get(i), angles[i]);
            final Point to = pointOn(loop.get(next), angles[i]);
            final double full = Math.hypot(to.x() - from.x(), to.y() - from.y());
            final double cut = Math.min(cuts[i], full);
            final double straight = Math.max(0.0, full - cut - cuts[next]);
            this.add(new Straight(from.x() + Math.cos(angles[i]) * cut, from.y() + Math.sin(angles[i]) * cut, angles[i], straight,
                    i >= ends ? Math.min(MAX_SAG, SAG * straight * straight) : 0.0));
        }
    }

    private void add(final Piece piece) {
        this.pieces.add(piece);
        this.length += piece.length();
    }

    /**
     * Leaves out the wheels the track would pass by without touching them
     */
    private static List<Wheel> withoutHollows(final List<Wheel> wheels, final boolean ground) {
        final List<Wheel> kept = new ArrayList<>();
        for (final Wheel wheel : wheels) {
            if (!kept.isEmpty() && Math.hypot(wheel.x() - kept.getLast().x(), wheel.y() - kept.getLast().y()) <= Math.abs(wheel.radius() - kept.getLast().radius()) + 1.0E-3) {
                // one wheel in the other
                if (wheel.radius() > kept.getLast().radius()) {
                    kept.set(kept.size() - 1, wheel);
                }
                continue;
            }
            while (kept.size() > 1 && !(ground && kept.getLast().grounded())
                    && centered(tangent(kept.getLast(), wheel) - tangent(kept.get(kept.size() - 2), kept.getLast())) <= 0.0) {
                kept.removeLast();
            }
            kept.add(wheel);
        }
        return kept;
    }

    /**
     * @return the direction of the line that leaves both wheels on its left
     */
    private static double tangent(final Wheel from, final Wheel to) {
        final double x = to.x() - from.x();
        final double y = to.y() - from.y();
        final double ratio = (to.radius() - from.radius()) / Math.hypot(x, y);
        return Math.atan2(y, x) - Math.asin(Math.clamp(ratio, -1.0, 1.0));
    }

    private static Point pointOn(final Wheel wheel, final double angle) {
        return new Point(wheel.x() + Math.sin(angle) * wheel.radius(), wheel.y() - Math.cos(angle) * wheel.radius(), angle);
    }

    private static double positive(final double angle) {
        final double turn = angle - FULL_TURN * Math.floor(angle / FULL_TURN);
        return turn > FULL_TURN - 1.0E-6 ? 0.0 : turn;
    }

    private static double centered(final double angle) {
        return angle - FULL_TURN * Math.round(angle / FULL_TURN);
    }

    public double length() {
        return this.length;
    }

    public interface Visitor {
        /**
         * @param start how far along the track the part starts
         */
        void visit(Point from, Point to, double start, double end);
    }

    /**
     * Goes along the track in short straight parts
     */
    public void forEachPart(final Visitor visitor) {
        double start = 0.0;
        for (final Piece piece : this.pieces) {
            final int steps = piece.steps();
            Point from = piece.at(0.0);
            for (int i = 1; i <= steps; i++) {
                final Point to = piece.at(piece.length() * i / steps);
                visitor.visit(from, to, start + piece.length() * (i - 1) / steps, start + piece.length() * i / steps);
                from = to;
            }
            start += piece.length();
        }
    }
}
