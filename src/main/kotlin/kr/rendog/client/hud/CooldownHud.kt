package kr.rendog.client.hud

import kr.rendog.client.config.Config
import kr.rendog.client.data.CoolDownType
import kr.rendog.client.registry.WeaponCoolRegistry
import kr.rendog.client.service.WeaponDataService
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.TextColor
import kotlin.jvm.optionals.getOrNull
import kotlin.math.roundToInt

class CooldownHud (
    private val weaponCoolRegistry: WeaponCoolRegistry,
    private val weaponDataService: WeaponDataService
): HudElement {

    private val mc = Minecraft.getInstance()

    override fun extractRenderState(drawContext: GuiGraphicsExtractor, tickDelta: DeltaTracker) {
        if (!Config.cooldownEnabled) return
        val player = mc.player ?: return
        val matrices = drawContext.pose()

        val baseX = (mc.window.guiScaledWidth / 2.0f).roundToInt().toFloat() - 0.5f
        val baseY = (mc.window.guiScaledHeight / 2.0f).roundToInt().toFloat()

        val x = if (Config.cooldownGUIX != 0.0) baseX * (1 + Config.cooldownGUIX.toFloat())
        else baseX
        val y = if (Config.cooldownGUIY != 0.0) baseY * (1 + Config.cooldownGUIY.toFloat())
        else baseY

        val scale = Config.cooldownGUIScale.toFloat()
        matrices.pushMatrix()
        matrices.translate(x, y)
        matrices.translate(-90.0f * scale, 0.0f)
        matrices.scale(scale, scale)
        val leftCoolColor = TextColor.parseColor(Config.cooldownGUILeftColor).result().getOrNull()?.value ?: 16777045
        val rightCoolColor = TextColor.parseColor(Config.cooldownGUIRightColor).result().getOrNull()?.value ?: 16733525
        val extension = Config.cooldownGUIExtension.toInt()
        if (extension != 0) {
            ((4 - extension) * 9 until 36).forEach { slot ->
                drawCooldown(drawContext, player, slot, 2, 2, leftCoolColor, rightCoolColor)
                matrices.translate(20.0f, 0.0f)
                if ((slot + 1) % 9 == 0) {
                    matrices.translate(-180.0f, 20.0f)
                }
            }
        }
        repeat(9) { slot ->
            drawCooldown(drawContext, player, slot, 2, 2, leftCoolColor, rightCoolColor)
            matrices.translate(20.0f, 0.0f)
        }
        matrices.popMatrix()
    }

    private fun drawCooldown(drawContext: GuiGraphicsExtractor, player: Player, slot: Int, x: Int, y: Int, leftCoolColor: Int, rightCoolColor: Int) {
        val weapon = player.inventory.getItem(slot)
        val weaponName = weapon.hoverName.string
        val group = weaponDataService.getGroup(weaponName)

        val cd = weaponCoolRegistry.find(group) ?: run {
            drawCooldownItem(drawContext, weapon, x, y, "", "", leftCoolColor, rightCoolColor)
            return
        }

        val currentMillis = System.currentTimeMillis()
        val rightCooldown = ((cd.rightCD + (weaponDataService.getFinalWeaponCooldown(weaponName, CoolDownType.RIGHT) * 1000) - currentMillis) / 100.0).roundToInt() / 10.0
        val leftCooldown = ((cd.leftCD + (weaponDataService.getFinalWeaponCooldown(weaponName, CoolDownType.LEFT) * 1000) - currentMillis) / 100.0).roundToInt() / 10.0

        val rightCoolText = if (rightCooldown <= 0) ""
        else if (rightCooldown > 60) convert2Min(rightCooldown)
        else "$rightCooldown"

        val leftCoolText = if (leftCooldown <= 0) ""
        else if (leftCooldown > 60) convert2Min(leftCooldown)
        else "$leftCooldown"
        drawCooldownItem(drawContext, weapon, x, y, rightCoolText, leftCoolText, leftCoolColor, rightCoolColor)
    }

    private fun drawCooldownItem(drawContext: GuiGraphicsExtractor, itemStack: ItemStack, x: Int, y: Int, rightCool: String, leftCool: String, leftCoolColor: Int, rightCoolColor: Int) {
        if (!Config.cooldownGUIRenderOnlyText) drawContext.fakeItem(itemStack, x, y)
        if (leftCool.isBlank() && rightCool.isBlank()) return


        if (leftCool.isNotBlank()) {
            drawContext.text(mc.font, leftCool, x, y, leftCoolColor or 0xFF000000.toInt(), Config.cooldownGUITextShadow)
        }
        if (rightCool.isNotBlank()) {
            drawContext.text(mc.font, rightCool, x + 17 - mc.font.width(rightCool), y + 9, rightCoolColor or 0xFF000000.toInt(), Config.cooldownGUITextShadow)
        }

    }

    private fun convert2Min(time: Double): String {
        val minute = (time / 60).toInt()
        val second = (time.roundToInt() % 60)
        return if (second < 10) "$minute:0$second"
        else "$minute:$second"
    }
}