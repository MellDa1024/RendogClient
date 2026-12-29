package kr.rendog.client.handler

import kr.rendog.client.data.CoolDownType
import kr.rendog.client.service.WeaponCoolService
import net.fabricmc.fabric.api.event.player.UseItemCallback
import net.minecraft.world.entity.player.Player
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.level.Level

class RightClickHandler (
    private val weaponCoolService: WeaponCoolService
): UseItemCallback {

    //This is fine because RendogServer plays in Adventure Mode so...
    override fun interact(player: Player, world: Level, hand: InteractionHand): InteractionResult {
        if (player.isSpectator) return InteractionResult.PASS
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS
        if (!world.isClientSide) return InteractionResult.PASS

        weaponCoolService.tryUpdate(player, player.mainHandItem, CoolDownType.RIGHT)
        return InteractionResult.PASS
    }
}