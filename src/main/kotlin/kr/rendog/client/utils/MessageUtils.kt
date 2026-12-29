package kr.rendog.client.utils

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

object MessageUtils {
    private val mc = Minecraft.getInstance()

    fun sendMessage(text: String) {
        val player = mc.player ?: return
        player.sendSystemMessage(Component.literal(text))
    }

    fun sendErrorMessage(text: String) {
        sendMessage("§4${text}")
    }
}