package kr.rendog.client.hud

import kr.rendog.client.config.Config
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.world.effect.MobEffects
import net.minecraft.network.chat.Component
import kotlin.math.roundToInt

class GodModeInfoHud: HudElement {

    private val mc = Minecraft.getInstance()

    override fun extractRenderState(drawContext: GuiGraphicsExtractor, tickDelta: DeltaTracker) {
        if (!Config.godModeInfoEnabled) return
        val player = mc.player ?: return
        val matrices = drawContext.pose()

        val baseX = (mc.window.guiScaledWidth / 2.0f).roundToInt().toFloat()
        val baseY = (mc.window.guiScaledHeight / 2.0f).roundToInt().toFloat()

        val x = if (Config.godModeInfoGUIX != 0.0) baseX * (1 + Config.godModeInfoGUIX.toFloat())
        else baseX
        val y = if (Config.godModeInfoGUIY != 0.0) baseY * (1 + Config.godModeInfoGUIY.toFloat())
        else baseY

        val scale = Config.godModeInfoGUIScale.toFloat()
        matrices.pushMatrix()
        matrices.translate(x, y)
        matrices.scale(scale, scale)

        val luckEffect = player.getEffect(MobEffects.LUCK)
        if (luckEffect != null) {
            val duration = luckEffect.duration
            val texts = Config.godModeInfoText
                .replace("&", "§")
                .replace("%DURATION%", convert(duration, luckEffect.isInfiniteDuration))
                .replace("%UNIT%", getUnit(duration, luckEffect.isInfiniteDuration))
                .split("\\n").map { Component.literal(it) }
            texts.forEachIndexed { index, text ->
                drawContext.text(mc.font, text, -mc.font.width(text) / 2, index * 9, -1, Config.godModeInfoGUITextShadow)
            }
        }
        matrices.popMatrix()
    }

    private fun convert(duration: Int, isInfinite: Boolean): String {
        if (isInfinite) return "Infinity"
        return when (Config.godModeInfoDurationUnit) {
            Config.Companion.DurationUnitEnum.SECOND -> "${(duration.toDouble() / 2).toInt() / 10.0}"
            Config.Companion.DurationUnitEnum.TICK -> "$duration"
        }
    }

    private fun getUnit(duration: Int, isInfinite: Boolean): String {
        return when (Config.godModeInfoDurationUnit) {
            Config.Companion.DurationUnitEnum.SECOND -> {
                if (isInfinite || duration > 20) "Seconds"
                else "Second"
            }
            Config.Companion.DurationUnitEnum.TICK -> {
                if (isInfinite || duration > 1) "Ticks"
                else "Tick"
            }
        }
    }
}