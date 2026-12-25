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

/**
 * Distant Horizons dessine le relief lointain a part, avec sa propre profondeur. Son
 * interface publique la donne : la fumee passe alors derriere ses collines, et la lueur
 * des explosions les eclaire.
 */
public final class Horizons implements FarDepth.Source {

    private GpuTexture wrapped;
    private GpuTextureView view;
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
    public GpuTextureView depth() {
        IDhApiRenderProxy proxy = DhApi.Delayed.renderProxy;
        if (failed || !ready || proxy == null) {
            return null;
        }
        try {
            DhApiResult<IDhApiBlazeTextureWrapper> result = proxy.getDhDepthTextureBlazeWrapper();
            Object object = result.success && result.payload != null ? result.payload.getWrappedMcObject() : null;
            // la 3.3 rend un tableau : la texture, sa vue, son echantillonneur
            Object[] parts = object instanceof Object[] array ? array : new Object[]{object};
            GpuTextureView found = null;
            for (Object part : parts) {
                if (part instanceof GpuTextureView ready && !ready.isClosed()) {
                    found = ready;
                } else if (found == null && part instanceof GpuTexture texture && !texture.isClosed()) {
                    found = view(texture);
                }
            }
            if (!told) {
                told = true;
                OndeDeChoc.LOG.info(found != null ? "Distant Horizons : profondeur trouvee, la fumee passe derriere son relief"
                        : "Distant Horizons ne donne pas sa profondeur ({}) : la fumee passera devant son relief", result.message);
            }
            return found;
        } catch (RuntimeException | LinkageError error) {
            failed = true;
            OndeDeChoc.LOG.warn("La profondeur de Distant Horizons est illisible ; la fumee passera devant son relief", error);
            return null;
        }
    }

    private GpuTextureView view(GpuTexture texture) {
        if (texture != wrapped) {
            forget();
            wrapped = texture;
            view = RenderSystem.getDevice().createTextureView(texture);
        }
        return view;
    }

    @Override
    public void forget() {
        if (view != null) {
            view.close();
            view = null;
        }
        wrapped = null;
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
