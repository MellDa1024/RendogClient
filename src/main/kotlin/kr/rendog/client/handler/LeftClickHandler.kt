package kr.rendog.client.handler

import kr.rendog.client.data.CoolDownType
import kr.rendog.client.service.WeaponCoolService
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer

class LeftClickHandler (
    private val weaponCoolService: WeaponCoolService
): ClientPreAttackCallback {
    override fun onClientPlayerPreAttack(client: Minecraft, player: LocalPlayer, clickCount: Int): Boolean {
        if (clickCount == 0) return false
        weaponCoolService.tryUpdate(player, player.mainHandItem, CoolDownType.LEFT)
        return false
    }
}