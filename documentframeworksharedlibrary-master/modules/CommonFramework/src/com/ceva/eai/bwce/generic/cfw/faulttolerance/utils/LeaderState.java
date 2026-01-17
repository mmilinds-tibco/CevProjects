package com.ceva.eai.bwce.generic.cfw.faulttolerance.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LeaderState {

	private volatile String lastKnownState = "Unknown";
	private final Map<String, Boolean> starterLeadership = new ConcurrentHashMap<>();

	// --- Application-wide state (optional) ---
	public synchronized void updateState(String state) {
		this.lastKnownState = state;
	}

	public synchronized String getLastKnownState() {
		return this.lastKnownState;
	}

	// --- Per-starter leadership ---
	public void setLeaderFor(String starterName, boolean isLeader) {
		starterLeadership.put(starterName, isLeader);
	}

	public boolean isLeaderFor(String starterName) {
		return starterLeadership.getOrDefault(starterName, false);
	}

	// --- Optional: overall leader if *any* starter is leader ---
	public synchronized boolean isLeader() {
		return starterLeadership.containsValue(true);
	}
}
