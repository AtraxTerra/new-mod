package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

/** Les couleurs de chaque feu, une ligne par feu. */
final class Palette {

    private static GpuTextureView view;

    private Palette() {
    }

    static GpuTextureView view() {
        if (view == null) {
            GpuDevice device = RenderSystem.getDevice();
            GpuTexture texture = device.createTexture("Onde de Choc / feux", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                    GpuFormat.RGBA8_UNORM, Fire.WIDTH, Fire.ROWS, 1, 1);
            byte[] pixels = Fire.pixels();
            ByteBuffer data = MemoryUtil.memAlloc(pixels.length);
            try {
                data.put(pixels).flip();
                device.createCommandEncoder().writeToTexture(texture, data, 0, 0, 0, 0, Fire.WIDTH, Fire.ROWS);
            } finally {
                MemoryUtil.memFree(data);
            }
            view = device.createTextureView(texture);
        }
        return view;
    }
}
