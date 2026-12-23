package dev.simulated_team.simulated.registrate.core;

import com.zurrtum.create.client.flywheel.lib.visualization.SimpleEntityVisualizer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class EntityBuilder<T extends Entity, P> extends Builder<EntityType<?>, EntityType<T>, P, EntityBuilder<T, P>> {

    /**
     * Stands for {@link EntityRendererProvider}, see {@link BlockEntityBuilder.RendererFactory}
     */
    @FunctionalInterface
    public interface RendererFactory<T extends Entity> {
        EntityRenderer<T, ?> create(EntityRendererProvider.Context context);
    }

    private final EntityType.EntityFactory<T> factory;
    private final MobCategory category;
    private Consumer<EntityType.Builder<T>> properties = builder -> {};
    /* only read on the client */
    @Nullable Supplier<?> renderer;
    @Nullable Supplier<?> visual;

    public EntityBuilder(final Registrate owner, final P parent, final String name, final EntityType.EntityFactory<T> factory, final MobCategory category) {
        super(owner, parent, name, Registries.ENTITY_TYPE, EntityEntry::new);
        this.factory = factory;
        this.category = category;
    }

    public EntityBuilder<T, P> properties(final Consumer<EntityType.Builder<T>> consumer) {
        this.properties = this.properties.andThen(consumer);
        return this;
    }

    public EntityBuilder<T, P> renderer(final Supplier<RendererFactory<? super T>> renderer) {
        this.renderer = renderer;
        return this;
    }

    /**
     * The vanilla renderer is still called, for what the visual doesn't draw
     */
    public EntityBuilder<T, P> visual(final Supplier<SimpleEntityVisualizer.Factory<? super T>> visual) {
        this.visual = visual;
        return this;
    }

    @Override
    protected EntityType<T> create() {
        final EntityType.Builder<T> builder = EntityType.Builder.of(this.factory, this.category);
        this.properties.accept(builder);
        return builder.build(this.entry().getKey());
    }

    @Override
    public EntityEntry<T> register() {
        this.owner.entities.add(this);
        return (EntityEntry<T>) super.register();
    }
}
