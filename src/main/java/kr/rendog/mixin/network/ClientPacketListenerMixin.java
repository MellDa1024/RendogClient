package kr.rendog.mixin.network;

import kr.rendog.client.config.Config;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Redirect(
            method = "handlePlayerInfoUpdate",
            at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V")
    )
    private void suppressPlayerInfoUpdateWarning(Logger logger, String msg, Object o1, Object o2) {
        // Ignoring player info update for unknown player
        if (!Config.suppressPacketWarnings) {
            logger.warn(msg, o1, o2);
        }
    }

    @Redirect(
            method = "handleSetEntityPassengersPacket",
            at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;)V")
    )
    private void suppressSetEntityPassengersPacketWarning(Logger logger, String msg) {
        // Received passengers for unknown entity
        if (!Config.suppressPacketWarnings) {
            logger.warn(msg);
        }
    }

    @Redirect(
            method = "createEntityFromPacket",
            at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;)V")
    )
    private void suppressCreateEntityFromPacketWarning(Logger logger, String msg, Object o) {
        // Server attempted to add player prior to sending player info
        if (!Config.suppressPacketWarnings) {
            logger.warn(msg, o);
        }
    }

    @Redirect(
            method = "handleAddEntity",
            at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;)V")
    )
    private void suppressAddEntityWarning(Logger logger, String msg, Object o) {
        // Skipping Entity with id
        if (!Config.suppressPacketWarnings) {
            logger.warn(msg, o);
        }
    }
}
