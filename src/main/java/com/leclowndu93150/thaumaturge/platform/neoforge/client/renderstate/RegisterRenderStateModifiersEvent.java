package com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate;

import com.google.common.reflect.TypeToken;
import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import java.util.function.BiConsumer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.ApiStatus;

/**
 * Fired once during client initialization to register modifiers that attach custom data to render states.
 *
 * <p>NeoForge's map decoration modifiers are not supported on Fabric (unused by Thaumaturge).
 */
public class RegisterRenderStateModifiersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterRenderStateModifiersEvent() {}

    public <E extends Entity, S extends EntityRenderState> void registerEntityModifier(TypeToken<? extends EntityRenderer<? extends E, ? extends S>> baseRenderer, BiConsumer<E, S> modifier) {
        RenderStateExtensions.registerEntity(baseRenderer.getRawType(), modifier);
    }

    public <E extends Entity, S extends EntityRenderState> void registerEntityModifier(Class<? extends EntityRenderer<? extends E, ? extends S>> baseRenderer, BiConsumer<E, S> modifier) {
        RenderStateExtensions.registerEntity(baseRenderer, modifier);
    }

    public void registerAvatarEntityModifier(AvatarRenderStateModifier modifier) {
        RenderStateExtensions.registerEntity(AvatarRenderer.class, coerce(modifier));
    }

    @SuppressWarnings("unchecked")
    private static <T extends Avatar & ClientAvatarEntity> BiConsumer<?, ?> coerce(AvatarRenderStateModifier modifier) {
        return (BiConsumer<T, AvatarRenderState>) modifier::accept;
    }

    public void registerMapModifier(BiConsumer<MapItemSavedData, MapRenderState> modifier) {
        RenderStateExtensions.registerMap(modifier);
    }
}
