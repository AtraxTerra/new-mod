package dev.simulated_team.simulated.api.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Declares config values as fields and registers them in a {@link ModConfigSpec}. Create Fly has a config system of its own, which NeoForge
 * neither syncs nor shows in its config screen.
 */
public abstract class ConfigBase {

    public ModConfigSpec specification;

    protected int depth;
    protected final List<CValue<?>> allValues = new ArrayList<>();
    protected final List<ConfigBase> children = new ArrayList<>();

    public abstract String getName();

    public void registerAll(final ModConfigSpec.Builder builder) {
        this.allValues.forEach(value -> value.register(builder));
    }

    public void onLoad() {
        this.children.forEach(ConfigBase::onLoad);
    }

    public void onReload() {
        this.children.forEach(ConfigBase::onReload);
    }

    protected ConfigBool b(final boolean current, final String name, final String... comment) {
        return new ConfigBool(name, current, comment);
    }

    protected ConfigFloat f(final float current, final float min, final float max, final String name, final String... comment) {
        return new ConfigFloat(name, current, min, max, comment);
    }

    protected ConfigFloat f(final float current, final float min, final String name, final String... comment) {
        return this.f(current, min, Float.MAX_VALUE, name, comment);
    }

    protected ConfigInt i(final int current, final int min, final int max, final String name, final String... comment) {
        return new ConfigInt(name, current, min, max, comment);
    }

    protected ConfigInt i(final int current, final int min, final String name, final String... comment) {
        return this.i(current, min, Integer.MAX_VALUE, name, comment);
    }

    protected ConfigInt i(final int current, final String name, final String... comment) {
        return this.i(current, Integer.MIN_VALUE, Integer.MAX_VALUE, name, comment);
    }

    protected <T extends Enum<T>> ConfigEnum<T> e(final T defaultValue, final String name, final String... comment) {
        return new ConfigEnum<>(name, defaultValue, comment);
    }

    protected ConfigGroup group(final int depth, final String name, final String... comment) {
        return new ConfigGroup(name, depth, comment);
    }

    protected <T extends ConfigBase> T nested(final int depth, final Supplier<T> constructor, final String... comment) {
        final T config = constructor.get();
        new ConfigGroup(config.getName(), depth, comment);
        new CValue<Boolean>(config.getName(), builder -> {
            config.depth = depth;
            config.registerAll(builder);
            if (config.depth > depth) {
                builder.pop(config.depth - depth);
            }
            return null;
        });
        this.children.add(config);
        return config;
    }

    public class CValue<V> {
        @Nullable
        protected ModConfigSpec.ConfigValue<V> value;
        protected final String name;
        private final Function<ModConfigSpec.Builder, ModConfigSpec.@Nullable ConfigValue<V>> provider;

        public CValue(final String name, final Function<ModConfigSpec.Builder, ModConfigSpec.@Nullable ConfigValue<V>> provider, final String... comment) {
            this.name = name;
            this.provider = builder -> {
                this.addComments(builder, comment);
                return provider.apply(builder);
            };
            ConfigBase.this.allValues.add(this);
        }

        protected void addComments(final ModConfigSpec.Builder builder, final String... comment) {
            if (comment.length > 0) {
                final String[] lines = new String[comment.length + 1];
                // an empty comment line isn't allowed
                lines[0] = ".";
                System.arraycopy(comment, 0, lines, 1, comment.length);
                builder.comment(lines);
            }
        }

        public void register(final ModConfigSpec.Builder builder) {
            this.value = this.provider.apply(builder);
        }

        public V get() {
            if (this.value == null) {
                throw new AssertionError("Config " + this.getName() + " was accessed, but not registered before!");
            }

            return this.value.get();
        }

        public void set(final V value) {
            if (this.value == null) {
                throw new AssertionError("Config " + this.getName() + " was accessed, but not registered before!");
            }

            this.value.set(value);
            this.value.save();
        }

        public String getName() {
            return this.name;
        }
    }

    /**
     * Marks the values that follow as part of a group
     */
    public class ConfigGroup extends CValue<Boolean> {
        private final int groupDepth;
        private final String[] comment;

        public ConfigGroup(final String name, final int depth, final String... comment) {
            super(name, builder -> null, comment);
            this.groupDepth = depth;
            this.comment = comment;
        }

        @Override
        public void register(final ModConfigSpec.Builder builder) {
            if (ConfigBase.this.depth > this.groupDepth) {
                builder.pop(ConfigBase.this.depth - this.groupDepth);
            }
            ConfigBase.this.depth = this.groupDepth;
            this.addComments(builder, this.comment);
            builder.push(this.getName());
            ConfigBase.this.depth++;
        }
    }

    public class ConfigBool extends CValue<Boolean> {
        public ConfigBool(final String name, final boolean def, final String... comment) {
            super(name, builder -> builder.define(name, def), comment);
        }
    }

    public class ConfigEnum<T extends Enum<T>> extends CValue<T> {
        public ConfigEnum(final String name, final T defaultValue, final String[] comment) {
            super(name, builder -> builder.defineEnum(name, defaultValue), comment);
        }
    }

    public class ConfigFloat extends CValue<Double> {
        public ConfigFloat(final String name, final float current, final float min, final float max, final String... comment) {
            super(name, builder -> builder.defineInRange(name, current, min, max), comment);
        }

        public float getF() {
            return this.get().floatValue();
        }
    }

    public class ConfigInt extends CValue<Integer> {
        public ConfigInt(final String name, final int current, final int min, final int max, final String... comment) {
            super(name, builder -> builder.defineInRange(name, current, min, max), comment);
        }
    }
}
