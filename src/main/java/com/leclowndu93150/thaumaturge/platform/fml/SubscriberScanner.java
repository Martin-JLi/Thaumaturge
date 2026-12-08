package com.leclowndu93150.thaumaturge.platform.fml;

import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.EventBus;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Replaces FML's annotation scan: finds {@code @EventBusSubscriber} classes in the mod jar with ASM (without loading
 * classes that do not match the current environment) and registers their static {@code @SubscribeEvent} methods on the
 * mod bus or the game bus, depending on the event type.
 */
public final class SubscriberScanner {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge/subscribers");
    private static final String DESC = "Lcom/leclowndu93150/thaumaturge/platform/fml/common/EventBusSubscriber;";
    private static final String DIST_DESC = "Lcom/leclowndu93150/thaumaturge/platform/api/distmarker/Dist;";

    private SubscriberScanner() {}

    public static void scanAndRegister(String modId) {
        Dist current = Dist.current();
        List<String> classes = new ArrayList<>();
        net.fabricmc.loader.api.ModContainer container = FabricLoader.getInstance().getModContainer(modId).orElseThrow();
        for (Path root : container.getRootPaths()) {
            try (Stream<Path> files = Files.walk(root)) {
                files.filter(p -> p.toString().endsWith(".class")).forEach(p -> {
                    String name = check(p, current);
                    if (name != null) {
                        classes.add(name);
                    }
                });
            } catch (IOException e) {
                throw new IllegalStateException("Failed to scan " + root, e);
            }
        }
        for (String name : classes) {
            try {
                Class<?> type = Class.forName(name, true, SubscriberScanner.class.getClassLoader());
                register(type);
            } catch (ClassNotFoundException | LinkageError e) {
                LOGGER.error("Failed to load event subscriber {}", name, e);
            }
        }
        LOGGER.info("Registered {} event subscriber classes", classes.size());
    }

    public static void register(Class<?> type) {
        for (Method method : type.getDeclaredMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || !Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            Class<?> eventType = method.getParameterTypes()[0];
            EventBus bus = ModLoader.MOD_BUS.accepts(eventType) ? ModLoader.MOD_BUS : NeoForge.EVENT_BUS;
            bus.registerMethod(null, method, annotation);
        }
    }

    private static String check(Path file, Dist current) {
        try (InputStream in = Files.newInputStream(file)) {
            ClassReader reader = new ClassReader(in);
            Visitor visitor = new Visitor();
            reader.accept(visitor, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            if (!visitor.annotated) {
                return null;
            }
            if (!visitor.dists.isEmpty() && !visitor.dists.contains(current.name())) {
                return null;
            }
            return reader.getClassName().replace('/', '.');
        } catch (IOException e) {
            return null;
        }
    }

    private static final class Visitor extends ClassVisitor {
        boolean annotated;
        final List<String> dists = new ArrayList<>();

        Visitor() {
            super(Opcodes.ASM9);
        }

        @Override
        public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
            if (!DESC.equals(descriptor)) {
                return null;
            }
            annotated = true;
            return new AnnotationVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitArray(String name) {
                    if (!"value".equals(name)) {
                        return null;
                    }
                    return new AnnotationVisitor(Opcodes.ASM9) {
                        @Override
                        public void visitEnum(String n, String desc, String value) {
                            if (DIST_DESC.equals(desc)) {
                                dists.add(value);
                            }
                        }
                    };
                }
            };
        }
    }
}
