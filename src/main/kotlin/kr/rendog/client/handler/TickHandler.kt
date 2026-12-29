package kr.rendog.client.handler

import kr.rendog.client.service.WeaponCoolService
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartLevelTick
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel

class TickHandler (
    private val weaponCoolService: WeaponCoolService
): StartLevelTick {
    private val mc = Minecraft.getInstance()

    override fun onStartTick(world: ClientLevel) {
        val player = mc.player ?: return
        weaponCoolService.handleLastSwap(player.inventory.selectedSlot)
    }
}