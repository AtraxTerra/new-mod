package com.minecolonies.api.tileentities;

import net.minecraft.world.level.storage.ValueOutput;
import com.ldtteam.common.compat.TagIO;
import net.minecraft.world.level.storage.ValueInput;
import com.minecolonies.api.util.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import static com.minecolonies.api.util.constant.Constants.TAG_STRING;
import static com.minecolonies.api.util.constant.NbtTagConstants.TAG_CONTENT;

public class AbstractTileEntityNamedGrave extends BlockEntity
{
    /**
     * The position it faces.
     */
    public static final EnumProperty<Direction> FACING       = HorizontalDirectionalBlock.FACING;

    /**
     * The text displayed on the name plate
     */
    private ArrayList<String> textLines = new ArrayList<>();

    public AbstractTileEntityNamedGrave(BlockEntityType<?> tileEntityTypeIn, final BlockPos pos, final BlockState state)
    {
        super(tileEntityTypeIn, pos, state);
        textLines.add("Unknown Citizen");
    }

    public ArrayList<String> getTextLines()
    {
        return textLines;
    }

    public void setTextLines(final ArrayList<String> content)
    {
        this.textLines = content;
        setChanged();
    }

    @Override
    public void loadAdditional(final ValueInput input)
    {
        final CompoundTag compound = TagIO.read(input);
        final HolderLookup.Provider provider = input.lookup();
        super.loadAdditional(input);

        textLines.clear();
        if (compound.contains(TAG_CONTENT))
        {
            final ListTag lines = compound.getListOrEmpty(TAG_CONTENT);
            for (int i = 0; i < lines.size(); i++)
            {
                final String line = lines.getStringOr(i, "");
                textLines.add(line);
            }
        }
    }

    @Override
    public void saveAdditional(final ValueOutput output)
    {
        final CompoundTag compound = new CompoundTag();
        final HolderLookup.Provider provider = TagIO.provider(level);
        super.saveAdditional(output);

        @NotNull final ListTag lines = new ListTag();
        for (@NotNull final String line : textLines)
        {
            lines.add(StringTag.valueOf(line));
        }
        compound.put(TAG_CONTENT, lines);
        TagIO.write(output, compound);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @NotNull
    @Override
    public CompoundTag getUpdateTag(@NotNull final HolderLookup.Provider provider)
    {
        return TagIO.collect(provider, this::saveWithId);
    }

    @Override
    public void onDataPacket(final Connection net, final ValueInput input)
    {
        final HolderLookup.Provider provider = input.lookup();
        this.loadAdditional(TagIO.input(provider, TagIO.read(input)));
    }

    @Override
    public void handleUpdateTag(final ValueInput input)
    {
        final CompoundTag tag = TagIO.read(input);
        final HolderLookup.Provider provider = input.lookup();
        this.loadAdditional(TagIO.input(provider, tag));
    }

    @Override
    public void setChanged()
    {
        if (level != null)
        {
            WorldUtil.markChunkDirty(level, worldPosition);
        }
    }
}
