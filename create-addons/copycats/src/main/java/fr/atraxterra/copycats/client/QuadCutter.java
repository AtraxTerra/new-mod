package fr.atraxterra.copycats.client;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Piece;
import fr.atraxterra.copycats.geometry.Slant;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Cuts the sides of a block like a piece of a copycat. All lengths are in pixels here
 */
final class QuadCutter {
    private static final float EPSILON = 0.002F;

    private QuadCutter() {
    }

    /**
     * A corner of a side, with its place in the texture and its color
     */
    private record Corner(float x, float y, float z, float u, float v, int color, int normal) {

        float along(final Axis axis) {
            return switch (axis) {
                case X -> this.x;
                case Y -> this.y;
                case Z -> this.z;
            };
        }

        Corner with(final Axis axis, final float value) {
            return new Corner(axis == Axis.X ? value : this.x, axis == Axis.Y ? value : this.y, axis == Axis.Z ? value : this.z, this.u, this.v, this.color, this.normal);
        }

        Corner towards(final Corner other, final float part) {
            return new Corner(
                    this.x + (other.x - this.x) * part, this.y + (other.y - this.y) * part, this.z + (other.z - this.z) * part,
                    this.u + (other.u - this.u) * part, this.v + (other.v - this.v) * part,
                    part < 0.5F ? this.color : other.color, part < 0.5F ? this.normal : other.normal);
        }

        double distance(final Corner other) {
            return Math.abs(this.x - other.x) + Math.abs(this.y - other.y) + Math.abs(this.z - other.z);
        }
    }

    /**
     * @param info what the new sides are painted with
     * @return what remains of a side in a piece, which can be nothing or more than one side
     */
    static List<BakedQuad> cut(final BakedQuad quad, final Piece piece, final BakedQuad.MaterialInfo info) {
        if (piece.isHidden(quad.direction())) {
            return List.of();
        }

        final Box source = piece.source();
        List<Corner> corners = new ArrayList<>(4);

        for (int i = 0; i < 4; i++) {
            final Vector3fc position = quad.position(i);
            corners.add(new Corner(position.x() * 16, position.y() * 16, position.z() * 16, UVPair.unpackU(quad.packedUV(i)), UVPair.unpackV(quad.packedUV(i)), quad.bakedColors().color(i), quad.bakedNormals().normal(i)));
        }

        final Corner first = corners.getFirst();

        if (!isWithin(source, corners, quad.direction())) {
            return List.of();
        }

        for (final Axis axis : Axis.VALUES) {
            if (source.min(axis) > 0) {
                corners = keep(corners, corner -> corner.along(axis) - source.min(axis));
            }

            if (source.max(axis) < 16) {
                corners = keep(corners, corner -> source.max(axis) - corner.along(axis));
            }
        }

        BakedNormals normals = null;

        if (piece.slant() != null) {
            final Slant slant = piece.slant();
            final Axis up = slant.top().getAxis();
            final float top = Part.border(slant.top());

            if (corners.stream().allMatch(corner -> Math.abs(corner.along(up) - top) < EPSILON)) {
                // the slanted side has the texture of the flat one above it
                corners = corners.stream().map(corner -> corner.with(up, Slant.towards(slant.top(), slant.height(Slant.towards(slant.rise(), corner.along(slant.rise().getAxis())))))).toList();
                normals = BakedNormals.of(normal(slant));
            } else {
                corners = keep(corners, corner -> slant.height(Slant.towards(slant.rise(), corner.along(slant.rise().getAxis()))) - Slant.towards(slant.top(), corner.along(up)));
            }
        }

        corners = clean(corners);

        if (corners.size() < 3) {
            return List.of();
        }

        return build(startAt(corners, first), piece, quad, info, normals);
    }

    private static int normal(final Slant slant) {
        final Vector3f normal = slant.top().getUnitVec3f().mul(16, new Vector3f()).sub(slant.rise().getUnitVec3f().mul(slant.high() - slant.low(), new Vector3f()));
        return BakedNormals.pack(normal.normalize());
    }

    /**
     * Whether a side which is parallel to one of the box is in the box. Between two boxes, it belongs to the one which it covers
     */
    private static boolean isWithin(final Box box, final List<Corner> corners, final Direction side) {
        final Axis axis = side.getAxis();
        final float depth = corners.getFirst().along(axis);

        if (corners.stream().anyMatch(corner -> Math.abs(corner.along(axis) - depth) > EPSILON)) {
            return true;
        }

        final float min = box.min(axis), max = box.max(axis);

        if (side.getAxisDirection() == AxisDirection.POSITIVE) {
            return (depth > min + EPSILON || min <= 0) && depth < max + EPSILON;
        }

        return depth > min - EPSILON && (depth < max - EPSILON || max >= 16);
    }

    /**
     * Cuts away what is behind a plane
     *
     * @param distance how far a point is in front of it
     */
    private static List<Corner> keep(final List<Corner> corners, final ToDoubleFunction<Corner> distance) {
        final List<Corner> kept = new ArrayList<>(corners.size() + 1);

        for (int i = 0; i < corners.size(); i++) {
            final Corner corner = corners.get(i), next = corners.get((i + 1) % corners.size());
            final double here = distance.applyAsDouble(corner), there = distance.applyAsDouble(next);

            if (here >= 0) {
                kept.add(corner);
            }

            if (here > 0 && there < 0 || here < 0 && there > 0) {
                kept.add(corner.towards(next, (float) (here / (here - there))));
            }
        }

        return kept;
    }

    /**
     * Without the corners which are at the same place as another one. Two are left when nothing remains but a line
     */
    private static List<Corner> clean(final List<Corner> corners) {
        final List<Corner> clean = new ArrayList<>(corners.size());

        for (final Corner corner : corners) {
            if (clean.stream().noneMatch(other -> other.distance(corner) < EPSILON)) {
                clean.add(corner);
            }
        }

        // no corner on the straight line between two others either
        for (int i = 0; i < clean.size() && clean.size() > 2; i++) {
            final Corner before = clean.get((i + clean.size() - 1) % clean.size()), corner = clean.get(i), after = clean.get((i + 1) % clean.size());
            final Vector3f first = new Vector3f(corner.x - before.x, corner.y - before.y, corner.z - before.z);
            final Vector3f second = new Vector3f(after.x - corner.x, after.y - corner.y, after.z - corner.z);

            if (first.cross(second).length() < EPSILON) {
                clean.remove(i--);
            }
        }

        return clean;
    }

    /**
     * The corners in the same order, from the one which was the first one: the light of the game relies on it
     */
    private static List<Corner> startAt(final List<Corner> corners, final Corner first) {
        int start = 0;

        for (int i = 1; i < corners.size(); i++) {
            // the first corner is only compared along the side, it might have been moved by a slant
            if (corners.get(i).distance(first) < corners.get(start).distance(first) - EPSILON) {
                start = i;
            }
        }

        final List<Corner> ordered = new ArrayList<>(corners.subList(start, corners.size()));
        ordered.addAll(corners.subList(0, start));
        return ordered;
    }

    private static List<BakedQuad> build(final List<Corner> corners, final Piece piece, final BakedQuad quad, final BakedQuad.MaterialInfo info, final @Nullable BakedNormals normals) {
        final List<BakedQuad> built = new ArrayList<>(2);

        // four corners at once. A triangle has its last one twice
        for (int i = 1; i + 1 < corners.size(); i += 2) {
            final Corner a = corners.getFirst(), b = corners.get(i), c = corners.get(i + 1), d = corners.get(Math.min(i + 2, corners.size() - 1));
            built.add(new BakedQuad(
                    position(a, piece), position(b, piece), position(c, piece), position(d, piece),
                    UVPair.pack(a.u, a.v), UVPair.pack(b.u, b.v), UVPair.pack(c.u, c.v), UVPair.pack(d.u, d.v),
                    quad.direction(), info,
                    normals == null ? BakedNormals.of(a.normal, b.normal, c.normal, d.normal) : normals,
                    BakedColors.of(a.color, b.color, c.color, d.color)));
        }

        return built;
    }

    private static Vector3f position(final Corner corner, final Piece piece) {
        return new Vector3f(corner.x + piece.x(), corner.y + piece.y(), corner.z + piece.z()).div(16);
    }
}
