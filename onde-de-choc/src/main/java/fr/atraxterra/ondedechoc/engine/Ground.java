package fr.atraxterra.ondedechoc.engine;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

/** Le sol autour d'une explosion : sa hauteur tout autour, et la couleur de sa poussiere. */
public final class Ground {

    /** La hauteur du sol sous l'explosion, ou NaN si elle est trop haut dans les airs. */
    public final float floor;
    /** La couleur de la poussiere levee. */
    public final float r;
    public final float g;
    public final float b;
    /** L'explosion a lieu sur l'eau. */
    public final boolean water;
    /** Elle a lieu dans l'eau : elle n'aura pas de feu. */
    public final boolean drowned;
    private final float reach;
    private final int ways;
    private final int rings;
    private final float[] heights;
    /** Ce qui reste de la poussiere a cet endroit : une falaise la disperse. */
    private final float[] covers;
    private final double x;
    private final double z;
    /** Sous terre, le sol est celui de la salle, pas celui de la surface. */
    private final boolean inside;
    private boolean partial;

    /**
     * @param drop jusqu'a combien de blocs plus bas le sol compte encore
     * @param reach jusqu'a quelle distance la poussiere courra
     */
    public Ground(ClientLevel level, double x, double y, double z, float drop, float reach) {
        this(level, x, y, z, drop, reach, 24, 10);
    }

    public Ground(ClientLevel level, double x, double y, double z, float drop, float reach, int ways, int rings) {
        this.reach = reach;
        this.ways = ways;
        this.rings = rings;
        this.heights = new float[ways * rings];
        this.covers = new float[ways * rings];
        this.x = x;
        this.z = z;
        Vec3 from = new Vec3(x, y + 0.6, z);
        HitResult hit = level.clip(new ClipContext(from, from.add(0, -drop - 0.6, 0), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY, CollisionContext.empty()));
        BlockPos under = BlockPos.containing(hit.getLocation().add(0, -0.2, 0));
        boolean found = hit.getType() != HitResult.Type.MISS;
        // trop loin pour connaitre le terrain : l'explosion est supposee au sol
        boolean blind = !loaded(level, under.getX(), under.getZ());
        this.floor = blind ? (float) y - 0.5f : found ? (float) hit.getLocation().y : Float.NaN;
        // la place d'une charge qui vient de sauter est encore vide : on regarde aussi au-dessus
        this.drowned = wet(level, BlockPos.containing(x, y, z)) || wet(level, BlockPos.containing(x, y + 1, z));

        float red = 0;
        float green = 0;
        float blue = 0;
        int seen = 0;
        int sea = 0;
        if (found && !blind) {
            for (int i = 0; i < 5; i++) {
                BlockPos at = i == 0 ? under : under.relative(Direction.from2DDataValue(i - 1), 2);
                // la charge depasse du sol, et ses voisins sont en l'air : on cherche ce qu'il y a dessous
                for (int down = 0; down < 3 && level.getBlockState(at).isAir(); down++) {
                    at = at.below();
                }
                if (wet(level, at)) {
                    sea++;
                }
                int rgb = dust(level, at, level.getBlockState(at));
                if (rgb != 0) {
                    red += (rgb >> 16 & 0xFF) / 255f;
                    green += (rgb >> 8 & 0xFF) / 255f;
                    blue += (rgb & 0xFF) / 255f;
                    seen++;
                }
            }
        }
        this.water = drowned || sea >= 3;
        this.inside = found && !blind && level.getHeight(Heightmap.Types.MOTION_BLOCKING, under.getX(), under.getZ()) > floor + 4;
        survey(level, null);
        float share = seen == 0 ? 0f : 1f / seen;
        // la poussiere est toujours un peu plus claire et plus grise que le bloc dont elle vient
        float fade = seen == 0 ? 1f : water ? 0f : 0.45f;
        this.r = Curves.mix(red * share, 0.46f, fade);
        this.g = Curves.mix(green * share, 0.435f, fade);
        this.b = Curves.mix(blue * share, 0.40f, fade);
    }

    /** Le relief au-dela des troncons du joueur, connu par un autre mod ; {@link Integer#MIN_VALUE} la ou il ne sait pas. */
    @FunctionalInterface
    public interface Relief {
        int top(int x, int z);
    }

    /** Des hauteurs manquent encore : le terrain n'etait pas charge partout. */
    public boolean partial() {
        return partial;
    }

    /** Releve le terrain autour ; {@code far} comble ce que le jeu ne connait pas. */
    public void survey(ClientLevel level, @Nullable Relief far) {
        if (Float.isNaN(floor)) {
            return;
        }
        partial = false;
        float step = reach / rings;
        for (int way = 0; way < ways; way++) {
            float angle = way * (float) (Math.PI * 2 / ways);
            float last = floor;
            float cover = 1f;
            for (int ring = 0; ring < rings; ring++) {
                float out = reach * (ring + 1) / rings;
                int bx = (int) Math.floor(x + Curves.cos(angle) * out);
                int bz = (int) Math.floor(z + Curves.sin(angle) * out);
                float height = last;
                if (!inside) {
                    if (loaded(level, bx, bz)) {
                        height = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                    } else if (far != null && far.top(bx, bz) != Integer.MIN_VALUE) {
                        height = far.top(bx, bz);
                    } else {
                        partial = true;
                    }
                }
                // la poussiere devale les pentes et passe les bosses, pas les falaises
                last = Curves.clamp(height, last - step * 1.6f - 2f, last + step * 0.8f + 2f);
                heights[way * rings + ring] = last;
                if (last - height > 2.5f) {
                    cover *= 0.35f;
                }
                covers[way * rings + ring] = cover;
            }
        }
    }

    /** Chez le joueur, un troncon absent repond quand meme : il faut le demander a sa source. */
    public static boolean loaded(ClientLevel level, int x, int z) {
        return level.getChunkSource().getChunk(x >> 4, z >> 4, false) != null;
    }

    public boolean near() {
        return !Float.isNaN(floor);
    }

    /** La hauteur du sol dans cette direction, a cette distance de l'explosion. */
    public float height(float angle, float far) {
        if (Float.isNaN(floor)) {
            return 0f;
        }
        float w = angle / (float) (Math.PI * 2) * ways;
        int way = (int) Math.floor(w);
        float turn = w - way;
        float r = Curves.clamp(far / reach * rings - 1f, -1f, rings - 1.001f);
        int ring = (int) Math.floor(r);
        float along = r - ring;
        return Curves.mix(at(way, ring, along), at(way + 1, ring, along), turn);
    }

    /** La part de la poussiere qui arrive jusque-la, de 0 a 1. */
    public float cover(float angle, float far) {
        if (Float.isNaN(floor)) {
            return 0f;
        }
        int way = Math.floorMod(Math.round(angle / (float) (Math.PI * 2) * ways), ways);
        return covers[way * rings + Math.clamp(Math.round(far / reach * rings - 1f), 0, rings - 1)];
    }

    private float at(int way, int ring, float along) {
        int row = Math.floorMod(way, ways) * rings;
        float a = ring < 0 ? floor : heights[row + ring];
        return Curves.mix(a, heights[row + ring + 1], along);
    }

    private static boolean wet(ClientLevel level, BlockPos at) {
        return level.getFluidState(at).is(FluidTags.WATER);
    }

    private static int dust(ClientLevel level, BlockPos at, BlockState state) {
        // sur l'eau, ce n'est pas de la poussiere : des embruns, presque blancs
        if (wet(level, at)) {
            return 0xF2F6F8;
        }
        MapColor color = state.getMapColor(level, at);
        // sous l'herbe et les feuilles, c'est la terre qui vole
        if (state.is(BlockTags.DIRT) || color == MapColor.GRASS || color == MapColor.PLANT || color == MapColor.WOOD) {
            return 0x8C6B4A;
        }
        return color == MapColor.NONE ? 0 : color.col;
    }
}
