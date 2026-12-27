package com.hlysine.create_connected.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Declares config values as fields and registers them in a {@link ModConfigSpec}. Create Fly has a config system of its own,
 * which NeoForge neither syncs nor shows in its config screen.
 */
public abstract class ConfigBase {

    public ModConfigSpec specification;

    protected int depth;
    protected List<CValue<?>> allValues = new ArrayList<>();
    protected List<ConfigBase> children = new ArrayList<>();

    public abstract @NotNull String getName();

    public void registerAll(ModConfigSpec.Builder builder) {
        for (CValue<?> value : allValues)
            value.register(builder);
    }

    public void onLoad() {
        children.forEach(ConfigBase::onLoad);
    }

    public void onReload() {
        children.forEach(ConfigBase::onReload);
    }

    protected ConfigBool b(boolean current, String name, String... comment) {
        return new ConfigBool(name, current, comment);
    }

    protected ConfigFloat f(float current, float min, float max, String name, String... comment) {
        return new ConfigFloat(name, current, min, max, comment);
    }

    protected ConfigFloat f(float current, float min, String name, String... comment) {
        return f(current, min, Float.MAX_VALUE, name, comment);
    }

    protected ConfigInt i(int current, int min, int max, String name, String... comment) {
        return new ConfigInt(name, current, min, max, comment);
    }

    protected <T extends ConfigBase> T nested(int depth, Supplier<T> constructor, String... comment) {
        T config = constructor.get();
        allValues.add(new ConfigGroup(config.getName(), depth, comment));
        allValues.add(new CValue<Boolean>(config.getName(), builder -> {
            config.depth = depth;
            config.registerAll(builder);
            if (config.depth > depth)
                builder.pop(config.depth - depth);
            return null;
        }));
        children.add(config);
        return config;
    }

    private <V extends CValue<?>> V track(V value) {
        allValues.add(value);
        return value;
    }

    public static class CValue<V> {
        protected ModConfigSpec.@Nullable ConfigValue<V> value;
        protected final String name;
        private final String[] comment;
        private final Function<ModConfigSpec.Builder, ModConfigSpec.ConfigValue<V>> provider;

        protected CValue(String name, Function<ModConfigSpec.Builder, ModConfigSpec.ConfigValue<V>> provider, String... comment) {
            this.name = name;
            this.provider = provider;
            this.comment = comment;
        }

        protected void addComments(ModConfigSpec.Builder builder) {
            if (comment.length == 0)
                return;
            String[] lines = new String[comment.length + 1];
            // an empty line is not allowed
            lines[0] = ".";
            System.arraycopy(comment, 0, lines, 1, comment.length);
            builder.comment(lines);
        }

        public void register(ModConfigSpec.Builder builder) {
            addComments(builder);
            value = provider.apply(builder);
        }

        public V get() {
            if (value == null)
                throw new IllegalStateException("Config " + name + " was read before it was registered");
            return value.get();
        }

        public void set(V newValue) {
            if (value == null)
                throw new IllegalStateException("Config " + name + " was written before it was registered");
            value.set(newValue);
            value.save();
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Puts the values that follow in a group.
     */
    protected class ConfigGroup extends CValue<Boolean> {
        private final int groupDepth;

        ConfigGroup(String name, int depth, String... comment) {
            super(name, builder -> null, comment);
            this.groupDepth = depth;
        }

        @Override
        public void register(ModConfigSpec.Builder builder) {
            if (ConfigBase.this.depth > groupDepth)
                builder.pop(ConfigBase.this.depth - groupDepth);
            ConfigBase.this.depth = groupDepth;
            addComments(builder);
            builder.push(getName());
            ConfigBase.this.depth++;
        }
    }

    public class ConfigBool extends CValue<Boolean> {
        ConfigBool(String name, boolean def, String... comment) {
            super(name, builder -> builder.define(name, def), comment);
            track(this);
        }
    }

    public class ConfigFloat extends CValue<Double> {
        ConfigFloat(String name, float current, float min, float max, String... comment) {
            super(name, builder -> builder.defineInRange(name, current, min, max), comment);
            track(this);
        }

        public float getF() {
            return get().floatValue();
        }
    }

    public class ConfigInt extends CValue<Integer> {
        ConfigInt(String name, int current, int min, int max, String... comment) {
            super(name, builder -> builder.defineInRange(name, current, min, max), comment);
            track(this);
        }
    }
}
