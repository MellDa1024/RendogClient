package kr.rendog.client.utils

import net.minecraft.ChatFormatting

object TextUtils {
    fun String.deColorize(): String {
        return ChatFormatting.stripFormatting(this)!!
    }
}