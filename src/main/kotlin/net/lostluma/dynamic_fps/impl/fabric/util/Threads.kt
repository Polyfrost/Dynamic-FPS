package net.lostluma.dynamic_fps.impl.fabric.util

import net.minecraft.client.Minecraft

object Threads {
    /**
     * Schedule a task on the main thread.
     */
    fun runOnMainThread(runnable: Runnable) {
        Minecraft.getInstance().submit(runnable)
    }

    /**
     * Create a thread and immediately start it.
     */
    fun create(name: String, runnable: Runnable): Thread {
        val thread = Thread(runnable, "dynamic-fps-$name")
        thread.start()
        return thread
    }
}
