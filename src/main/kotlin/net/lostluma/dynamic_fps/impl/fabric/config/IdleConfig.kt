package net.lostluma.dynamic_fps.impl.fabric.config

import net.lostluma.dynamic_fps.impl.fabric.config.option.IdleCondition

class IdleConfig private constructor(
    var timeout: Int,
    var condition: IdleCondition,
)
