package kr.rendog.client.hud

import kr.rendog.client.config.Config
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.util.Mth
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import org.joml.Quaternionf
import org.joml.Vector3f
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.roundToInt

class PlayerModelHud : HudElement {

    private val mc = Minecraft.getInstance()

    override fun extractRenderState(drawContext: GuiGraphicsExtractor, tickDelta: DeltaTracker) {
        if (!Config.playerModelEnabled) return
        val player = mc.player ?: return

        val scaledWidth = mc.window.guiScaledWidth
        val scaledHeight = mc.window.guiScaledHeight
        val baseX = (scaledWidth / 2.0f).roundToInt()
        val baseY = (scaledHeight / 2.0f).roundToInt()

        val x = if (Config.playerModelGUIX != 0.0) baseX * (1 + Config.playerModelGUIX.toFloat())
        else baseX.toFloat()
        val y = if (Config.playerModelGUIY != 0.0) baseY * (1 + Config.playerModelGUIY.toFloat())
        else baseY.toFloat()

        val scale = Config.playerModelGUIScale.toFloat()

        val partialTick = tickDelta.getGameTimeDeltaPartialTick(false)
        val yaw = if (Config.playerModelEmulateYaw) Mth.wrapDegrees(player.getViewYRot(partialTick) + 180f) else 0f
        val pitch = if (Config.playerModelEmulatePitch) player.getViewXRot(partialTick) else 0f

        val state = mc.entityRenderDispatcher.extractEntity(player, partialTick) as? LivingEntityRenderState ?: return
        val turn = atan(-yaw / 40f) * 20f
        state.bodyRot = 180f + turn
        state.yRot = turn
        state.xRot = atan(pitch / 40f) * 20f
        state.nameTag = null
        val size = (30 * scale).roundToInt().coerceAtLeast(1)
        val cx = x.roundToInt()
        val feet = y.roundToInt()
        drawContext.entity(state, size.toFloat(), Vector3f(), Quaternionf().rotateZ(PI.toFloat()), null,
            cx - size * 2, feet - size * 3, cx + size * 2, feet + size * 3)
    }
}
