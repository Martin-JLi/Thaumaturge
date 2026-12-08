package com.leclowndu93150.thaumaturge.platform.neoforge.common;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.EnumGetMethod;
import com.electronwill.nightconfig.core.InMemoryFormat;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.leclowndu93150.thaumaturge.platform.fml.config.LoadedConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge's config specification: a tree of typed, validated and commented values backed by a NightConfig
 * {@link CommentedConfig}. Files are loaded/saved by {@link com.leclowndu93150.thaumaturge.platform.fml.config.ConfigTracker}.
 */
public class ModConfigSpec {
    private final Map<List<String>, String> levelComments;
    private final Map<List<String>, String> levelTranslationKeys;
    private final UnmodifiableConfig spec;
    private final UnmodifiableConfig values;
    private @Nullable LoadedConfig loadedConfig;

    private ModConfigSpec(UnmodifiableConfig spec, UnmodifiableConfig values, Map<List<String>, String> levelComments, Map<List<String>, String> levelTranslationKeys) {
        this.spec = spec;
        this.values = values;
        this.levelComments = levelComments;
        this.levelTranslationKeys = levelTranslationKeys;
    }

    public boolean isEmpty() {
        return spec.isEmpty();
    }

    public @Nullable String getLevelComment(List<String> path) {
        return levelComments.get(path);
    }

    public @Nullable String getLevelTranslationKey(List<String> path) {
        return levelTranslationKeys.get(path);
    }

    /** Binds (or with {@code null}, unbinds) the loaded config backing this spec. */
    public void acceptConfig(@Nullable LoadedConfig config) {
        this.loadedConfig = config;
        if (config != null && !isCorrect(config.config())) {
            correct(config.config());
            config.save();
        }
        afterReload();
    }

    public @Nullable LoadedConfig getLoadedConfig() {
        return loadedConfig;
    }

    public boolean isLoaded() {
        return loadedConfig != null;
    }

    public UnmodifiableConfig getSpec() {
        return spec;
    }

    public UnmodifiableConfig getValues() {
        return values;
    }

    public void afterReload() {
        resetCaches(RestartType.NONE);
    }

    public void resetCaches(RestartType restartType) {
        forEachValue(values.valueMap().values(), value -> {
            if (value.getSpec().restartType() == restartType) {
                value.clearCache();
            }
        });
    }

    private static void forEachValue(Iterable<Object> values, Consumer<ConfigValue<?>> consumer) {
        for (Object value : values) {
            if (value instanceof ConfigValue<?> configValue) {
                consumer.accept(configValue);
            } else if (value instanceof Config inner) {
                forEachValue(inner.valueMap().values(), consumer);
            }
        }
    }

    /** Writes the current values to disk and fires {@code ModConfigEvent.Reloading}. */
    public void save() {
        Objects.requireNonNull(loadedConfig, "Cannot save config value without assigned Config object present").save();
    }

    public boolean isCorrect(UnmodifiableCommentedConfig config) {
        return correct(spec, config, new LinkedList<>(), (a, p, o, n) -> {
        }, true) == 0;
    }

    public int correct(CommentedConfig config) {
        return correct(config, (action, path, incorrectValue, correctedValue) -> {
        });
    }

    public int correct(CommentedConfig config, CorrectionListener listener) {
        return correct(spec, config, new LinkedList<>(), listener, false);
    }

    private int correct(UnmodifiableConfig spec, UnmodifiableCommentedConfig config, LinkedList<String> path, CorrectionListener listener, boolean dryRun) {
        int count = 0;
        Map<String, Object> specMap = spec.valueMap();
        Map<String, Object> configMap = config.valueMap();
        for (Map.Entry<String, Object> specEntry : specMap.entrySet()) {
            String key = specEntry.getKey();
            Object specValue = specEntry.getValue();
            Object configValue = configMap.get(key);
            CorrectionAction action = configValue == null ? CorrectionAction.ADD : CorrectionAction.REPLACE;
            path.addLast(key);
            if (specValue instanceof Config section) {
                if (configValue instanceof CommentedConfig commented) {
                    count += correct(section, commented, path, listener, dryRun);
                    if (count > 0 && dryRun) {
                        return count;
                    }
                } else if (dryRun) {
                    return 1;
                } else {
                    CommentedConfig created = ((CommentedConfig) config).createSubConfig();
                    configMap.put(key, created);
                    listener.onCorrect(action, List.copyOf(path), configValue, created);
                    count++;
                    count += correct(section, created, path, listener, false);
                }
                String comment = levelComments.get(path);
                if (!commentsMatch(config.getComment(key), comment)) {
                    if (dryRun) {
                        return 1;
                    }
                    ((CommentedConfig) config).setComment(key, comment);
                }
            } else {
                ValueSpec valueSpec = (ValueSpec) specValue;
                if (!valueSpec.test(configValue)) {
                    if (dryRun) {
                        return 1;
                    }
                    Object corrected = valueSpec.correct(configValue);
                    configMap.put(key, corrected);
                    listener.onCorrect(action, List.copyOf(path), configValue, corrected);
                    count++;
                }
                if (!commentsMatch(config.getComment(key), valueSpec.getComment())) {
                    if (dryRun) {
                        return 1;
                    }
                    ((CommentedConfig) config).setComment(key, valueSpec.getComment());
                }
            }
            path.removeLast();
        }
        for (Iterator<Map.Entry<String, Object>> it = configMap.entrySet().iterator(); it.hasNext();) {
            Map.Entry<String, Object> entry = it.next();
            if (!specMap.containsKey(entry.getKey())) {
                if (dryRun) {
                    return 1;
                }
                it.remove();
                path.addLast(entry.getKey());
                listener.onCorrect(CorrectionAction.REMOVE, List.copyOf(path), entry.getValue(), null);
                path.removeLast();
                count++;
            }
        }
        return count;
    }

    private static boolean commentsMatch(@Nullable String a, @Nullable String b) {
        boolean blankA = a == null || a.isBlank();
        boolean blankB = b == null || b.isBlank();
        if (blankA || blankB) {
            return blankA == blankB;
        }
        return a.replace("\r\n", "\n").equals(b.replace("\r\n", "\n"));
    }

    static List<String> split(String path) {
        return Arrays.asList(path.split("\\."));
    }

    public enum RestartType {
        NONE, WORLD, GAME
    }

    public enum CorrectionAction {
        ADD, REPLACE, REMOVE
    }

    @FunctionalInterface
    public interface CorrectionListener {
        void onCorrect(CorrectionAction action, List<String> path, @Nullable Object incorrectValue, @Nullable Object correctedValue);
    }

    public static class Builder {
        private final Config spec = Config.of(LinkedHashMap::new, InMemoryFormat.withUniversalSupport());
        private final Map<List<String>, String> levelComments = new HashMap<>();
        private final Map<List<String>, String> levelTranslationKeys = new HashMap<>();
        private final List<String> currentPath = new ArrayList<>();
        private final List<ConfigValue<?>> values = new ArrayList<>();
        private BuilderContext context = new BuilderContext();

        public <T> ConfigValue<T> define(String path, T defaultValue) {
            return define(split(path), defaultValue);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue) {
            return define(path, defaultValue, o -> o != null && defaultValue.getClass().isAssignableFrom(o.getClass()));
        }

        public <T> ConfigValue<T> define(String path, T defaultValue, Predicate<Object> validator) {
            return define(split(path), defaultValue, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue, Predicate<Object> validator) {
            Objects.requireNonNull(defaultValue, "Default value can not be null");
            return define(path, () -> defaultValue, validator);
        }

        public <T> ConfigValue<T> define(String path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return define(split(path), defaultSupplier, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return define(path, defaultSupplier, validator, Object.class);
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator, Class<?> clazz) {
            context.setClazz(clazz);
            return define(path, new ValueSpec(defaultSupplier, validator, context, path), defaultSupplier);
        }

        public <T> ConfigValue<T> define(List<String> path, ValueSpec value, Supplier<T> defaultSupplier) {
            List<String> fullPath = fullPath(path);
            spec.set(fullPath, value);
            context = new BuilderContext();
            return new ConfigValue<>(this, fullPath, defaultSupplier);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(String path, V defaultValue, V min, V max, Class<V> clazz) {
            return defineInRange(split(path), () -> defaultValue, min, max, clazz);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(List<String> path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz) {
            Range<V> range = new Range<>(clazz, min, max);
            context.setRange(range);
            context.addRangeComment(range);
            if (min.compareTo(max) > 0) {
                throw new IllegalArgumentException("Range min must be less then max.");
            }
            return define(path, defaultSupplier, range);
        }

        public <T> ConfigValue<T> defineInList(String path, T defaultValue, Collection<? extends T> acceptableValues) {
            return defineInList(split(path), () -> defaultValue, acceptableValues);
        }

        public <T> ConfigValue<T> defineInList(List<String> path, Supplier<T> defaultSupplier, Collection<? extends T> acceptableValues) {
            return define(path, defaultSupplier, acceptableValues::contains);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return defineList(split(path), () -> defaultValue, null, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return defineList(split(path), () -> defaultValue, newElementSupplier, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return defineList(split(path), defaultSupplier, null, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return defineList(split(path), () -> defaultValue, null, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return defineList(split(path), () -> defaultValue, newElementSupplier, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return defineList(split(path), defaultSupplier, null, elementValidator, true);
        }

        private <T> ConfigValue<List<? extends T>> defineList(List<String> path, Supplier<List<? extends T>> defaultSupplier, @Nullable Supplier<T> newElementSupplier, Predicate<Object> elementValidator, boolean allowEmpty) {
            context.setClazz(List.class);
            Predicate<Object> listValidator = value -> {
                if (!(value instanceof List<?> list) || (!allowEmpty && list.isEmpty())) {
                    return false;
                }
                for (Object element : list) {
                    if (!elementValidator.test(element)) {
                        return false;
                    }
                }
                return true;
            };
            ValueSpec valueSpec = new ValueSpec(defaultSupplier, listValidator, context, path) {
                @Override
                public Object correct(@Nullable Object value) {
                    if (!(value instanceof List<?> list) || (!allowEmpty && list.isEmpty())) {
                        return getDefault();
                    }
                    List<Object> copy = new ArrayList<>(list);
                    copy.removeIf(element -> !elementValidator.test(element));
                    if (!allowEmpty && copy.isEmpty()) {
                        return getDefault();
                    }
                    return copy;
                }
            };
            return define(path, valueSpec, defaultSupplier);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue) {
            return defineEnum(split(path), defaultValue, EnumGetMethod.NAME_IGNORECASE, defaultValue.getDeclaringClass().getEnumConstants());
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, EnumGetMethod converter) {
            return defineEnum(split(path), defaultValue, converter, defaultValue.getDeclaringClass().getEnumConstants());
        }

        @SafeVarargs
        public final <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, V... acceptableValues) {
            return defineEnum(split(path), defaultValue, EnumGetMethod.NAME_IGNORECASE, acceptableValues);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, Collection<V> acceptableValues) {
            return defineEnum(split(path), defaultValue, EnumGetMethod.NAME_IGNORECASE, acceptableValues.toArray(Enum[]::new));
        }

        @SuppressWarnings("unchecked")
        private <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, EnumGetMethod converter, Enum<?>[] acceptable) {
            List<Enum<?>> acceptableValues = List.of(acceptable);
            Class<V> clazz = defaultValue.getDeclaringClass();
            context.setClazz(clazz);
            context.addComment("Allowed Values: " + String.join(", ", acceptableValues.stream().map(Enum::name).toList()));
            Predicate<Object> validator = value -> {
                if (value instanceof Enum<?> e) {
                    return acceptableValues.contains(e);
                }
                if (value == null) {
                    return false;
                }
                try {
                    return acceptableValues.contains(converter.get(value, clazz));
                } catch (IllegalArgumentException | ClassCastException e) {
                    return false;
                }
            };
            ValueSpec valueSpec = new ValueSpec(() -> defaultValue, validator, context, path) {
                @Override
                public Object correct(@Nullable Object value) {
                    return defaultValue;
                }
            };
            List<String> fullPath = fullPath(path);
            spec.set(fullPath, valueSpec);
            context = new BuilderContext();
            return new EnumValue<>(this, fullPath, () -> defaultValue, converter, clazz);
        }

        public BooleanValue define(String path, boolean defaultValue) {
            return define(split(path), () -> defaultValue);
        }

        public BooleanValue define(String path, Supplier<Boolean> defaultSupplier) {
            return define(split(path), defaultSupplier);
        }

        public BooleanValue define(List<String> path, boolean defaultValue) {
            return define(path, () -> defaultValue);
        }

        public BooleanValue define(List<String> path, Supplier<Boolean> defaultSupplier) {
            context.setClazz(Boolean.class);
            ValueSpec valueSpec = new ValueSpec(defaultSupplier, o -> o instanceof Boolean || "true".equalsIgnoreCase(String.valueOf(o)) || "false".equalsIgnoreCase(String.valueOf(o)), context,
                    path) {
                @Override
                public Object correct(@Nullable Object value) {
                    if (value instanceof String text && (text.equalsIgnoreCase("true") || text.equalsIgnoreCase("false"))) {
                        return Boolean.parseBoolean(text);
                    }
                    return getDefault();
                }
            };
            List<String> fullPath = fullPath(path);
            spec.set(fullPath, valueSpec);
            context = new BuilderContext();
            return new BooleanValue(this, fullPath, defaultSupplier);
        }

        public DoubleValue defineInRange(String path, double defaultValue, double min, double max) {
            return defineInRange(split(path), () -> defaultValue, min, max);
        }

        public DoubleValue defineInRange(List<String> path, Supplier<Double> defaultSupplier, double min, double max) {
            return new DoubleValue(this, defineInRange(path, defaultSupplier, min, max, Double.class).getPath(), defaultSupplier);
        }

        public IntValue defineInRange(String path, int defaultValue, int min, int max) {
            return defineInRange(split(path), () -> defaultValue, min, max);
        }

        public IntValue defineInRange(List<String> path, Supplier<Integer> defaultSupplier, int min, int max) {
            return new IntValue(this, defineInRange(path, defaultSupplier, min, max, Integer.class).getPath(), defaultSupplier);
        }

        public LongValue defineInRange(String path, long defaultValue, long min, long max) {
            return defineInRange(split(path), () -> defaultValue, min, max);
        }

        public LongValue defineInRange(List<String> path, Supplier<Long> defaultSupplier, long min, long max) {
            return new LongValue(this, defineInRange(path, defaultSupplier, min, max, Long.class).getPath(), defaultSupplier);
        }

        public Builder comment(String comment) {
            context.addComment(comment);
            return this;
        }

        public Builder comment(String... comment) {
            for (String line : comment) {
                context.addComment(line);
            }
            return this;
        }

        public Builder translation(String translationKey) {
            context.setTranslationKey(translationKey);
            return this;
        }

        public Builder worldRestart() {
            context.restartType = RestartType.WORLD;
            return this;
        }

        public Builder gameRestart() {
            context.restartType = RestartType.GAME;
            return this;
        }

        public Builder push(String path) {
            return push(split(path));
        }

        public Builder push(List<String> path) {
            currentPath.addAll(path);
            if (context.hasComment()) {
                levelComments.put(List.copyOf(currentPath), context.buildComment());
                context.clearComment();
            }
            if (context.translationKey != null) {
                levelTranslationKeys.put(List.copyOf(currentPath), context.translationKey);
                context.translationKey = null;
            }
            context.ensureEmpty();
            return this;
        }

        public Builder pop() {
            return pop(1);
        }

        public Builder pop(int count) {
            if (count > currentPath.size()) {
                throw new IllegalArgumentException("Attempted to pop " + count + " elements when we only had: " + currentPath);
            }
            for (int i = 0; i < count; i++) {
                currentPath.removeLast();
            }
            return this;
        }

        public <T> com.mojang.datafixers.util.Pair<T, ModConfigSpec> configure(java.util.function.Function<Builder, T> consumer) {
            T result = consumer.apply(this);
            return com.mojang.datafixers.util.Pair.of(result, build());
        }

        public ModConfigSpec build() {
            context.ensureEmpty();
            Config valueConfig = Config.of(Config.getDefaultMapCreator(true, true), InMemoryFormat.withSupport(ConfigValue.class::isAssignableFrom));
            values.forEach(value -> valueConfig.set(value.getPath(), value));
            ModConfigSpec result = new ModConfigSpec(spec.unmodifiable(), valueConfig.unmodifiable(), Map.copyOf(levelComments), Map.copyOf(levelTranslationKeys));
            values.forEach(value -> value.spec = result);
            return result;
        }

        private List<String> fullPath(List<String> path) {
            List<String> full = new ArrayList<>(currentPath);
            full.addAll(path);
            return List.copyOf(full);
        }
    }

    private static final class BuilderContext {
        private final List<String> comment = new ArrayList<>();
        private @Nullable String translationKey;
        private @Nullable Range<?> range;
        private RestartType restartType = RestartType.NONE;
        private Class<?> clazz = Object.class;

        void addComment(String value) {
            Objects.requireNonNull(value, "Passed in null value for comment");
            comment.add(value);
        }

        void addRangeComment(Range<?> range) {
            comment.add("Range: " + range);
        }

        void clearComment() {
            comment.clear();
        }

        boolean hasComment() {
            return !comment.isEmpty();
        }

        String buildComment() {
            return String.join("\n", comment);
        }

        void setTranslationKey(@Nullable String value) {
            translationKey = value;
        }

        void setRange(Range<?> value) {
            range = value;
            setClazz(value.getClazz());
        }

        void setClazz(Class<?> value) {
            clazz = value;
        }

        void ensureEmpty() {
            if (hasComment() || translationKey != null || range != null || restartType != RestartType.NONE) {
                throw new IllegalStateException("Non-empty builder context (unused comment, translation, range or restart flag)");
            }
        }
    }

    public static class Range<V extends Comparable<? super V>> implements Predicate<Object> {
        private final Class<? extends V> clazz;
        private final V min;
        private final V max;

        private Range(Class<V> clazz, V min, V max) {
            this.clazz = clazz;
            this.min = min;
            this.max = max;
        }

        public static Range<Integer> of(int min, int max) {
            return new Range<>(Integer.class, min, max);
        }

        public Class<? extends V> getClazz() {
            return clazz;
        }

        public V getMin() {
            return min;
        }

        public V getMax() {
            return max;
        }

        private boolean isNumber(@Nullable Object other) {
            return Number.class.isAssignableFrom(clazz) && other instanceof Number;
        }

        @Override
        public boolean test(@Nullable Object value) {
            if (isNumber(value)) {
                Number n = (Number) value;
                boolean result = ((Number) min).doubleValue() <= n.doubleValue() && n.doubleValue() <= ((Number) max).doubleValue();
                if (result && (clazz == Integer.class || clazz == Long.class)) {
                    // Whole-number ranges reject fractional values.
                    result = n.doubleValue() == Math.rint(n.doubleValue());
                }
                return result;
            }
            if (!clazz.isInstance(value)) {
                return false;
            }
            V c = clazz.cast(value);
            return c.compareTo(min) >= 0 && c.compareTo(max) <= 0;
        }

        public Object correct(@Nullable Object value, Object def) {
            if (isNumber(value)) {
                Number n = (Number) value;
                if (n.doubleValue() < ((Number) min).doubleValue()) {
                    return min;
                }
                if (n.doubleValue() > ((Number) max).doubleValue()) {
                    return max;
                }
                return convert(n);
            }
            if (!clazz.isInstance(value)) {
                return def;
            }
            V c = clazz.cast(value);
            return c.compareTo(min) < 0 ? min : c.compareTo(max) > 0 ? max : value;
        }

        private Object convert(Number n) {
            if (clazz == Integer.class) {
                return (int) Math.round(n.doubleValue());
            }
            if (clazz == Long.class) {
                return Math.round(n.doubleValue());
            }
            if (clazz == Double.class) {
                return n.doubleValue();
            }
            if (clazz == Float.class) {
                return n.floatValue();
            }
            return n;
        }

        @Override
        public String toString() {
            if (clazz == Integer.class) {
                if (max.equals(Integer.MAX_VALUE)) {
                    return "> " + min;
                } else if (min.equals(Integer.MIN_VALUE)) {
                    return "< " + max;
                }
            }
            return min + " ~ " + max;
        }
    }

    public static class ValueSpec {
        private final @Nullable String comment;
        private final @Nullable String translationKey;
        private final @Nullable Range<?> range;
        private final Class<?> clazz;
        private final Supplier<?> supplier;
        private final Predicate<Object> validator;
        private final RestartType restartType;

        private ValueSpec(Supplier<?> supplier, Predicate<Object> validator, BuilderContext context, List<String> path) {
            Objects.requireNonNull(supplier, "Default supplier can not be null");
            Objects.requireNonNull(validator, "Validator can not be null");
            this.comment = context.hasComment() ? context.buildComment() : null;
            this.translationKey = context.translationKey;
            this.range = context.range;
            this.clazz = context.clazz;
            this.supplier = supplier;
            this.validator = validator;
            this.restartType = context.restartType;
        }

        public @Nullable String getComment() {
            return comment;
        }

        public @Nullable String getTranslationKey() {
            return translationKey;
        }

        @SuppressWarnings("unchecked")
        public <V extends Comparable<? super V>> @Nullable Range<V> getRange() {
            return (Range<V>) range;
        }

        public RestartType restartType() {
            return restartType;
        }

        public Class<?> getClazz() {
            return clazz;
        }

        public boolean test(@Nullable Object value) {
            return validator.test(value);
        }

        public Object correct(@Nullable Object value) {
            return range == null ? getDefault() : range.correct(value, getDefault());
        }

        public Object getDefault() {
            return supplier.get();
        }
    }

    public static class ConfigValue<T> implements Supplier<T> {
        private final Builder parent;
        private final List<String> path;
        private final Supplier<T> defaultSupplier;
        private @Nullable T cachedValue;
        private @Nullable ModConfigSpec spec;

        ConfigValue(Builder parent, List<String> path, Supplier<T> defaultSupplier) {
            this.parent = parent;
            this.path = path;
            this.defaultSupplier = defaultSupplier;
            parent.values.removeIf(existing -> existing.path.equals(path));
            parent.values.add(this);
        }

        public List<String> getPath() {
            return new ArrayList<>(path);
        }

        @Override
        public T get() {
            if (cachedValue == null) {
                cachedValue = getRaw();
            }
            return cachedValue;
        }

        public T getRaw() {
            Objects.requireNonNull(spec, "Cannot get config value before spec is built");
            LoadedConfig loaded = spec.loadedConfig;
            if (loaded == null) {
                throw new IllegalStateException("Cannot get config value before config is loaded.");
            }
            return getRaw(loaded.config(), path, defaultSupplier);
        }

        public T getRaw(Config config, List<String> path, Supplier<T> defaultSupplier) {
            return config.getOrElse(path, defaultSupplier);
        }

        public T getDefault() {
            return defaultSupplier.get();
        }

        public Builder next() {
            return parent;
        }

        public void save() {
            Objects.requireNonNull(spec, "Cannot save config value before spec is built").save();
        }

        public void set(T value) {
            Objects.requireNonNull(spec, "Cannot set config value before spec is built");
            LoadedConfig loaded = Objects.requireNonNull(spec.loadedConfig, "Cannot set config value without assigned Config object present");
            loaded.config().set(path, value);
            if (getSpec().restartType() == RestartType.NONE) {
                cachedValue = value;
            }
        }

        public ValueSpec getSpec() {
            return parent.spec.get(path);
        }

        public void clearCache() {
            cachedValue = null;
        }
    }

    public static class BooleanValue extends ConfigValue<Boolean> {
        BooleanValue(Builder parent, List<String> path, Supplier<Boolean> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }

        public boolean getAsBoolean() {
            return get();
        }

        @Override
        public Boolean getRaw(Config config, List<String> path, Supplier<Boolean> defaultSupplier) {
            Object value = config.get(path);
            if (value instanceof Boolean b) {
                return b;
            }
            return value instanceof String text ? Boolean.parseBoolean(text) : defaultSupplier.get();
        }
    }

    public static class IntValue extends ConfigValue<Integer> {
        IntValue(Builder parent, List<String> path, Supplier<Integer> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }

        public int getAsInt() {
            return get();
        }

        @Override
        public Integer getRaw(Config config, List<String> path, Supplier<Integer> defaultSupplier) {
            Object value = config.get(path);
            return value instanceof Number n ? n.intValue() : defaultSupplier.get();
        }
    }

    public static class LongValue extends ConfigValue<Long> {
        LongValue(Builder parent, List<String> path, Supplier<Long> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }

        public long getAsLong() {
            return get();
        }

        @Override
        public Long getRaw(Config config, List<String> path, Supplier<Long> defaultSupplier) {
            Object value = config.get(path);
            return value instanceof Number n ? n.longValue() : defaultSupplier.get();
        }
    }

    public static class DoubleValue extends ConfigValue<Double> {
        DoubleValue(Builder parent, List<String> path, Supplier<Double> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }

        public double getAsDouble() {
            return get();
        }

        @Override
        public Double getRaw(Config config, List<String> path, Supplier<Double> defaultSupplier) {
            Object value = config.get(path);
            return value instanceof Number n ? n.doubleValue() : defaultSupplier.get();
        }
    }

    public static class EnumValue<T extends Enum<T>> extends ConfigValue<T> {
        private final EnumGetMethod converter;
        private final Class<T> clazz;

        EnumValue(Builder parent, List<String> path, Supplier<T> defaultSupplier, EnumGetMethod converter, Class<T> clazz) {
            super(parent, path, defaultSupplier);
            this.converter = converter;
            this.clazz = clazz;
        }

        @Override
        public T getRaw(Config config, List<String> path, Supplier<T> defaultSupplier) {
            Object value = config.get(path);
            if (value == null) {
                return defaultSupplier.get();
            }
            if (clazz.isInstance(value)) {
                return clazz.cast(value);
            }
            try {
                return converter.get(value, clazz);
            } catch (IllegalArgumentException | ClassCastException e) {
                return defaultSupplier.get();
            }
        }
    }
}
