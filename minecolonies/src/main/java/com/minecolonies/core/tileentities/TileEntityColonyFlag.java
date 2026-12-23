package com.minecolonies.core.tileentities;

import net.minecraft.world.level.storage.ValueOutput;
import com.ldtteam.common.compat.TagIO;
import net.minecraft.world.level.storage.ValueInput;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.IColonyView;
import com.minecolonies.api.tileentities.MinecoloniesTileEntities;
import com.minecolonies.api.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import static com.minecolonies.api.util.constant.NbtTagConstants.*;

public class TileEntityColonyFlag extends BlockEntity
{
    /** A list of the default banner patterns, for colonies that have not chosen a flag */
    private BannerPatternLayers patterns = BannerPatternLayers.EMPTY;

    /** The colony of the player that placed this banner */
    public int colonyId = -1;

    public TileEntityColonyFlag(final BlockPos pos, final BlockState state) { super(MinecoloniesTileEntities.COLONY_FLAG.get(), pos, state); }

    public BannerPatternLayers getPatterns()
    {
        if (level != null && level.getGameTime() % 20 == 0)
        {
            final IColonyView view = IColonyManager.getInstance().getColonyView(colonyId, level.dimension());
            if (view != null && this.patterns != view.getColonyFlag())
            {
                this.patterns = view.getColonyFlag();
                setChanged();
            }
        }

        return this.patterns;
    }

    @Override
    public void saveAdditional(final ValueOutput output)
    {
        final CompoundTag compound = new CompoundTag();
        final HolderLookup.Provider provider = TagIO.provider(level);
        super.saveAdditional(output);

        compound.put(TAG_BANNER_PATTERNS, Utils.serializeCodecMess(BannerPatternLayers.CODEC, provider, this.patterns));

        compound.putInt(TAG_COLONY_ID, colonyId);
        TagIO.write(output, compound);
    }

    @Override
    public void loadAdditional(final ValueInput input)
    {
        final CompoundTag compound = TagIO.read(input);
        final HolderLookup.Provider provider = input.lookup();
        super.loadAdditional(input);

        if (compound.contains(TAG_BANNER_PATTERNS))
        {
            this.patterns = Utils.deserializeCodecMess(BannerPatternLayers.CODEC, provider, compound.get(TAG_BANNER_PATTERNS));
        }

        this.colonyId = compound.getIntOr(TAG_COLONY_ID, 0);

        if(this.colonyId == -1 && this.hasLevel())
        {
            IColony colony = IColonyManager.getInstance().getIColony(this.getLevel(), worldPosition);
            if (colony != null)
            {
                this.colonyId = colony.getID();
                this.setChanged();
            }
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(@NotNull final HolderLookup.Provider provider) { return TagIO.collect(provider, this::saveWithId); }

    @Override
    public void onDataPacket(final Connection net, final ValueInput input)
    {
        final HolderLookup.Provider provider = input.lookup();
        final CompoundTag compound = TagIO.read(input);
        this.loadAdditional(TagIO.input(provider, compound));
    }
}
