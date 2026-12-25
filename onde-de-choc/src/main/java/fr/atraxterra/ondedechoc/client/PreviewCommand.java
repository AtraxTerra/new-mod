package fr.atraxterra.ondedechoc.client;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.fx.Preview;
import fr.atraxterra.ondedechoc.render.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.util.Locale;

/** /ondedechoc : montre un effet la ou l'on regarde, chez soi seulement et sans rien casser. */
public final class PreviewCommand {

    private PreviewCommand() {
    }

    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ondedechoc")
                .then(Commands.literal("arret").executes(context -> {
                    Engine.clear();
                    return 1;
                }))
                .then(Commands.literal("mesure").executes(context -> {
                    context.getSource().sendSystemMessage(Component.translatable("ondedechoc.commande.mesure", Engine.count(), Renderer.drawn,
                            String.format(Locale.ROOT, "%.2f", Renderer.spent * 1e-6), String.format(Locale.ROOT, "%.2f", Renderer.thought * 1e-6),
                            Minecraft.getInstance().getFps()));
                    return 1;
                }))
                .then(Commands.argument("effet", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(Preview.names(), builder))
                        .executes(context -> show(context, 1f))
                        .then(Commands.argument("taille", FloatArgumentType.floatArg(0.1f, 10f))
                                .executes(context -> show(context, FloatArgumentType.getFloat(context, "taille"))))));
    }

    private static int show(CommandContext<CommandSourceStack> context, float size) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.level == null) {
            return 0;
        }
        Preview wanted = Preview.named(StringArgumentType.getString(context, "effet"));
        if (wanted == null) {
            context.getSource().sendFailure(Component.translatable("ondedechoc.commande.inconnu", String.join(", ", Preview.names())));
            return 0;
        }
        HitResult hit = game.player.pick(400, 1f, false);
        Vec3 at = hit.getLocation();
        if (hit.getType() == HitResult.Type.MISS) {
            // rien en vue : au sol, droit devant, assez loin pour tout voir
            Vec3 way = Vec3.directionFromRotation(0f, game.player.getYRot()).scale(wanted.distance * Math.sqrt(size));
            at = game.player.position().add(way);
            int bx = (int) Math.floor(at.x);
            int bz = (int) Math.floor(at.z);
            // au-dela des troncons charges, la hauteur est inconnue : celle de la mer fait l'affaire
            double floor = Ground.loaded(game.level, bx, bz)
                    ? game.level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz) : Math.min(at.y, game.level.getSeaLevel() + 1);
            at = new Vec3(at.x, floor, at.z);
        }
        wanted.start(game.level, at.x, at.y + 0.5, at.z, size);
        return 1;
    }
}
