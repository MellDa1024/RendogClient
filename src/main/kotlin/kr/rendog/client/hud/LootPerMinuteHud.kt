package kr.rendog.client.hud

import kr.rendog.client.config.Config
import kr.rendog.client.service.LootPerMinuteService
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor
import kotlin.jvm.optionals.getOrNull
import kotlin.math.roundToInt

class LootPerMinuteHud(
    private val lootPerMinuteService: LootPerMinuteService
): HudElement {

    private val mc = Minecraft.getInstance()

    override fun extractRenderState(drawContext: GuiGraphicsExtractor, tickDelta: DeltaTracker) {
        if (!Config.lootPerMinuteEnabled) return
        val matrices = drawContext.pose()

        val baseX = (mc.window.guiScaledWidth / 2.0f).roundToInt().toFloat()
        val baseY = (mc.window.guiScaledHeight / 2.0f).roundToInt().toFloat()

        val x = if (Config.lootPerMinuteGUIX != 0.0) baseX * (1 + Config.lootPerMinuteGUIX.toFloat())
        else baseX
        val y = if (Config.lootPerMinuteGUIY != 0.0) baseY * (1 + Config.lootPerMinuteGUIY.toFloat())
        else baseY

        val scale = Config.lootPerMinuteGUIScale.toFloat()
        matrices.pushMatrix()
        matrices.translate(x, y)
        matrices.scale(scale, scale)

        val lpm = lootPerMinuteService.getLPM()
        val startColor = TextColor.parseColor(Config.lootPerMinuteGUIStartColor).result().getOrNull()
        val endColor = TextColor.parseColor(Config.lootPerMinuteGUIEndColor).result().getOrNull()
        val color = if (startColor == null || endColor == null) {
            16777215
        } else {
            getColor(startColor.value, endColor.value, (lpm / 250.0).coerceIn(0.0, 1.0))
        }
        val text = Component.literal(Config.lootPerMinuteGUIPrefix).append(Component.literal(" $lpm").withColor(color))
        drawContext.text(mc.font, text, -mc.font.width("${Config.lootPerMinuteGUIPrefix} ") - mc.font.width("$lpm") / 2, 0, -1, Config.lootPerMinuteGUITextShadow)
        matrices.popMatrix()
    }

    private fun getColor(startColor: Int, endColor: Int, coefficient: Double): Int {
        val sr = (startColor shr 16) and 0xFF
        val sg = (startColor shr 8) and 0xFF
        val sb = startColor and 0xFF

        val tr = (endColor shr 16) and 0xFF
        val tg = (endColor shr 8) and 0xFF
        val tb = endColor and 0xFF

        val rr = (sr * (1 - coefficient) + tr * coefficient).toInt().coerceIn(0, 255)
        val rg = (sg * (1 - coefficient) + tg * coefficient).toInt().coerceIn(0, 255)
        val rb = (sb * (1 - coefficient) + tb * coefficient).toInt().coerceIn(0, 255)

        return (rr shl 16) or (rg shl 8) or rb
    }
}