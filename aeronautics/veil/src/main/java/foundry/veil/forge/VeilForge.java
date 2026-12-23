package foundry.veil.forge;

import foundry.veil.Veil;
import net.neoforged.fml.common.Mod;

@Mod(Veil.MODID)
public class VeilForge {

    public VeilForge() {
        Veil.init();
    }
}
