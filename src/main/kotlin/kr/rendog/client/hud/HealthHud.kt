package kr.rendog.client.hud

import kr.rendog.client.config.Config
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor
import kotlin.jvm.optionals.getOrNull
import kotlin.math.roundToInt
import kotlin.math.roundToLong

class HealthHud: HudElement {

    private val mc = Minecraft.getInstance()

    override fun extractRenderState(drawContext: GuiGraphicsExtractor, tickDelta: DeltaTracker) {
        if (!Config.healthEnabled) return
        val player = mc.player ?: return
        val matrices = drawContext.pose()

        val baseX = (mc.window.guiScaledWidth / 2.0f).roundToInt().toFloat()
        val baseY = (mc.window.guiScaledHeight / 2.0f).roundToInt().toFloat()

        val x = if (Config.healthGUIX != 0.0) baseX * (1 + Config.healthGUIX.toFloat())
        else baseX
        val y = if (Config.healthGUIY != 0.0) baseY * (1 + Config.healthGUIY.toFloat())
        else baseY

        val scale = Config.healthGUIScale.toFloat()
        matrices.pushMatrix()
        matrices.translate(x, y)
        matrices.scale(scale, scale)

        val health = if (player.health == 20f) Config.maxHealth
        else Config.maxHealth / 20 * player.health

        val color = if (health == Config.maxHealth) TextColor.parseColor(Config.healthGUIFullHealthColor).result().getOrNull() ?: TextColor.fromRgb(15898880)
        else if (health > Config.lowHealthThreshold) TextColor.parseColor(Config.healthGUINormalColor).result().getOrNull() ?: TextColor.fromRgb(16777215)
        else TextColor.parseColor(Config.healthGUILowHealthColor).result().getOrNull() ?: TextColor.fromRgb(10027008)

        val text = Component.literal(Config.healthGUIPrefix).append(Component.literal(" ${health.roundToLong()}").withColor(color.value))
        drawContext.text(mc.font, text, -mc.font.width("${Config.healthGUIPrefix} ") - mc.font.width("${health.roundToLong()}") / 2, 0, -1, Config.healthGUITextShadow)
        matrices.popMatrix()
    }
}