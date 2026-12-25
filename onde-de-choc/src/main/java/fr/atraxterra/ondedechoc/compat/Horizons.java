package fr.atraxterra.ondedechoc.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiBlazeTextureWrapper;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiRenderProxy;
import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiCancelableEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.DhApiResult;
import com.seibel.distanthorizons.api.objects.math.DhApiMat4f;
import fr.atraxterra.ondedechoc.OndeDeChoc;
import fr.atraxterra.ondedechoc.render.FarDepth;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

/**
 * Distant Horizons dessine le relief lointain a part, avec sa propre profondeur. Son
 * interface publique la donne : la fumee passe alors derriere ses collines, et la lueur
 * des explosions les eclaire.
 */
public final class Horizons implements FarDepth.Source {

    private final Layer depth = new Layer();
    private final Layer color = new Layer();
    /** Distance = b / (a + profondeur), dans la projection de Distant Horizons. */
    private float a;
    private float b;
    /** Ou commence le relief de Distant Horizons, en blocs. */
    private float near;
    private boolean ready;
    private boolean failed;
    private boolean told;

    private Horizons() {
    }

    public static void register() {
        Horizons horizons = new Horizons();
        DhApiEventRegister.on(DhApiBeforeRenderEvent.class, new DhApiBeforeRenderEvent() {
            @Override
            public void beforeRender(DhApiCancelableEventParam<DhApiRenderParam> event) {
                horizons.project(event.value.dhProjectionMatrix);
                horizons.near = event.value.nearClipPlane;
            }
        });
        FarDepth.use(horizons);
    }

    private void project(DhApiMat4f matrix) {
        // selon la convention, le -1 de la perspective est d'un cote ou de l'autre de la diagonale
        float shift = Math.abs(matrix.m32 + 1f) < 1.0e-4f ? matrix.m23 : matrix.m32;
        float scale = matrix.m22;
        if (DhApi.Delayed.renderProxy.getDepthRange() == EDhApiDepthRange.NEG_ONE_TO_POS_ONE) {
            a = (scale - 1f) * 0.5f;
            b = shift * 0.5f;
        } else {
            a = scale;
            b = shift;
        }
        ready = true;
    }

    @Override
    public @Nullable GpuTextureView depth() {
        GpuTextureView found = read(depth, IDhApiRenderProxy::getDhDepthTextureBlazeWrapper);
        if (!told && ready && !failed) {
            told = true;
            OndeDeChoc.LOG.info(found != null ? "Distant Horizons : profondeur trouvee, la fumee passe derriere son relief"
                    : "Distant Horizons ne donne pas sa profondeur : la fumee passera devant son relief");
        }
        return found;
    }

    @Override
    public @Nullable GpuTextureView color() {
        return read(color, IDhApiRenderProxy::getDhColorTextureBlazeWrapper);
    }

    private @Nullable GpuTextureView read(Layer layer, Function<IDhApiRenderProxy, DhApiResult<IDhApiBlazeTextureWrapper>> from) {
        IDhApiRenderProxy proxy = DhApi.Delayed.renderProxy;
        if (failed || !ready || proxy == null) {
            return null;
        }
        try {
            DhApiResult<IDhApiBlazeTextureWrapper> result = from.apply(proxy);
            return layer.view(result.success && result.payload != null ? result.payload.getWrappedMcObject() : null);
        } catch (RuntimeException | LinkageError error) {
            failed = true;
            OndeDeChoc.LOG.warn("Les images de Distant Horizons sont illisibles ; la fumee passera devant son relief", error);
            return null;
        }
    }

    @Override
    public void forget() {
        depth.close();
        color.close();
    }

    /** Une image de Distant Horizons, et la vue ouverte dessus s'il n'en donne pas. */
    private static final class Layer {
        private @Nullable GpuTexture wrapped;
        private @Nullable GpuTextureView view;

        @Nullable GpuTextureView view(@Nullable Object object) {
            // la 3.3 rend un tableau : la texture, sa vue, son echantillonneur
            Object[] parts = object instanceof Object[] array ? array : new Object[]{object};
            GpuTextureView found = null;
            for (Object part : parts) {
                if (part instanceof GpuTextureView ready && !ready.isClosed()) {
                    return ready;
                }
                if (part instanceof GpuTexture texture && !texture.isClosed()) {
                    found = open(texture);
                }
            }
            return found;
        }

        private GpuTextureView open(GpuTexture texture) {
            if (texture != wrapped || view == null) {
                close();
                wrapped = texture;
                view = RenderSystem.getDevice().createTextureView(texture);
            }
            return view;
        }

        void close() {
            if (view != null) {
                view.close();
                view = null;
            }
            wrapped = null;
        }
    }

    @Override
    public float a() {
        return a;
    }

    @Override
    public float b() {
        return b;
    }

    // les memes distances que son shader vanilla_fade
    @Override
    public float fadeStart() {
        return (near + 16f) * 1.5f;
    }

    @Override
    public float fadeEnd() {
        return (near + 16f) * 1.9f;
    }

    @Override
    public float empty() {
        return DhApi.Delayed.renderProxy.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 0f : 1f;
    }
}
