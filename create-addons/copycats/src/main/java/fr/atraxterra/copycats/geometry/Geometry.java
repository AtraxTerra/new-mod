package fr.atraxterra.copycats.geometry;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The shape of a state of a copycat
 */
public final class Geometry {
    private final List<Part> parts;
    private final VoxelShape shape;

    public Geometry(final List<Part> parts) {
        this.parts = List.copyOf(parts);
        VoxelShape shape = Shapes.empty();

        for (final Part part : parts) {
            for (final Box box : part.boxes()) {
                shape = Shapes.or(shape, box.shape());
            }
        }

        this.shape = shape;
    }

    /**
     * @param parts some of them can be null, they are left out
     */
    public static Geometry of(final @Nullable Part... parts) {
        return new Geometry(Arrays.stream(parts).filter(Objects::nonNull).toList());
    }

    public List<Part> parts() {
        return this.parts;
    }

    public @Nullable Part part(final int slot) {
        for (final Part part : this.parts) {
            if (part.slot() == slot) {
                return part;
            }
        }

        return null;
    }

    public VoxelShape shape() {
        return this.shape;
    }

    /**
     * The corners of the parts after a turn, whatever their slots are: the same for two states which look the same
     */
    public Set<List<Integer>> corners(final Turn turn) {
        return this.parts.stream().map(part -> part.turned(turn).corners()).collect(Collectors.toSet());
    }
}
