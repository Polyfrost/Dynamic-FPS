package net.lostluma.dynamic_fps.impl.fabric.config;

import net.lostluma.dynamic_fps.impl.fabric.config.option.IdleCondition;

public class IdleConfig {
	private int timeout;
	private IdleCondition condition;

	public int timeout() {
		return this.timeout;
	}

	public void setTimeout(int value) {
		this.timeout = value;
	}

	public IdleCondition condition() {
		return this.condition;
	}

	public void setCondition(IdleCondition value) {
		this.condition = value;
	}
}
