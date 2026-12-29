package kr.rendog.client.handler

import kr.rendog.client.RendogClient
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join
import net.fabricmc.fabric.api.networking.v1.PacketSender
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.network.chat.Component

class ServerJoinHandler: Join {
    private val rendogServerIp = arrayOf("rendog.kr", "global.rendog.kr", "private-scn-sev99.scn.pw:1799", "rendog.kr:25565", "global.rendog.kr:25565")

    override fun onPlayReady(handler: ClientPacketListener, sender: PacketSender, client: Minecraft) {
        val address = handler.serverData?.ip
        if (address == null || !rendogServerIp.contains(address.lowercase())) {
            RendogClient.LOG.info("Player is not in RendogServer! Disconnecting, it may crash or bricked in SinglePlayer...")
            handler.connection.disconnect(Component.literal("RendogClient is only available in RendogServer."))
        }
    }
}