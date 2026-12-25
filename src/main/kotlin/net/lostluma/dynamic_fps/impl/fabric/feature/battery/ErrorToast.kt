package net.lostluma.dynamic_fps.impl.fabric.feature.battery

import net.lostluma.dynamic_fps.impl.fabric.util.Components
import net.minecraft.network.chat.Component

class ErrorToast(description: Component) : BaseToast(Components.translatable("toast", "error"), description, null)
