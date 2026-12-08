package com.leclowndu93150.thaumaturge.platform.fml.common;

import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Classes carrying this annotation are discovered by {@code SubscriberScanner} and their static listeners registered. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {
    Dist[] value() default {Dist.CLIENT, Dist.DEDICATED_SERVER};

    String modid() default "";
}
