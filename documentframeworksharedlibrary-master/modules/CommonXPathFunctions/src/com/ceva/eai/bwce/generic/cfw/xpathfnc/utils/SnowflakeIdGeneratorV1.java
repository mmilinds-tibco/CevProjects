package com.ceva.eai.bwce.generic.cfw.xpathfnc.utils;

import java.lang.management.ManagementFactory;
import java.lang.reflect.InvocationTargetException;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Enumeration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class SnowflakeIdGeneratorV1 {

	private static final int EPOCH_BITS = 41;
	private static final int NODE_ID_BITS = 10;
	private static final int SEQUENCE_BITS = 12;
	private static final long maxNodeId = (1L << NODE_ID_BITS) - 1;
	private static final long maxSequence = (1L << SEQUENCE_BITS) - 1;
	// Custom Epoch (January 1, 2020 Midnight UTC = 2020-01-01T00:00:00Z)
	private static final long DEFAULT_CUSTOM_EPOCH = 1577836800000L;
	private final long nodeId;
	private final long customEpoch;
	private volatile long lastTimestamp = -1L;
	private volatile long sequence = 0L;
	private static ConcurrentMap<Long,SnowflakeIdGeneratorV1> instances  = new ConcurrentHashMap<>() ;

	static public SnowflakeIdGeneratorV1 getInstance() {
		return instances.computeIfAbsent(1L, id -> new SnowflakeIdGeneratorV1(id));
	}

	static public SnowflakeIdGeneratorV1 getInstance(long nodeId) {
		return instances.computeIfAbsent(nodeId, id -> new SnowflakeIdGeneratorV1(id));
	}	


	static public SnowflakeIdGeneratorV1 getInstance(long nodeId, long customEpoch) {
		return instances.computeIfAbsent(nodeId, id -> new SnowflakeIdGeneratorV1(id, customEpoch));
	}

	// Create Snowflake with a varnodeId and custom epoch
	private SnowflakeIdGeneratorV1(long nodeId, long customEpoch) {
		// System.out.println("maxNodeId:" + maxNodeId + " maxSequence:" + maxSequence);

		if (nodeId < 0 || nodeId > maxNodeId) {
			throw new IllegalArgumentException(String.format("NodeId must be between %d and %d", 0, maxNodeId));
		}
		this.nodeId = nodeId;
		this.customEpoch = customEpoch;
	}

	// Create Snowflake with a varnodeId
	private SnowflakeIdGeneratorV1(long nodeId) {
		this(nodeId, DEFAULT_CUSTOM_EPOCH);
	}

	// Let Snowflake generate a varnodeId
	private SnowflakeIdGeneratorV1() {
		this.nodeId = createNodeId();
		this.customEpoch = DEFAULT_CUSTOM_EPOCH;
	}

	public synchronized long nextId() {
		long currentTimestamp = timestamp();

		if (currentTimestamp < lastTimestamp) {
			throw new IllegalStateException("Invalid System Clock!");
		}

		if (currentTimestamp == lastTimestamp) {
			sequence = (sequence + 1) & maxSequence;
			if (sequence == 0) {
				// Sequence Exhausted, wait till next millisecond.
				currentTimestamp = waitNextMillis(currentTimestamp);
			}
		} else {
			// reset sequence to start with zero for the next millisecond
			sequence = 0;
		}

		lastTimestamp = currentTimestamp;

		long id = currentTimestamp << (NODE_ID_BITS + SEQUENCE_BITS) | (nodeId << SEQUENCE_BITS) | sequence;

		return id;
	}

	// Get current timestamp in milliseconds, adjust for the custom epoch.
	private long timestamp() {
		return Instant.now().toEpochMilli() - customEpoch;
	}

	// Block and wait till next millisecond
	private long waitNextMillis(long currentTimestamp) {
		while (currentTimestamp == lastTimestamp) {
			currentTimestamp = timestamp();
		}
		return currentTimestamp;
	}

	private long createNodeId() {
		long varnodeId;
		try {
			StringBuilder sb = new StringBuilder();
			Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
			while (networkInterfaces.hasMoreElements()) {
				NetworkInterface networkInterface = networkInterfaces.nextElement();
				byte[] mac = networkInterface.getHardwareAddress();
				if (mac != null) {
					for (byte macPort : mac) {
						sb.append(String.format("%02X", macPort));
					}
				}
			}
			sb.append(getProcessID());
			varnodeId = sb.toString().hashCode();
		} catch (SocketException ex) {
			varnodeId = (new SecureRandom().nextInt());
		}
		varnodeId = varnodeId & maxNodeId;
		return varnodeId;
	}

	private String getProcessID() {
		String result;
		try {
			java.lang.management.RuntimeMXBean runtime = java.lang.management.ManagementFactory.getRuntimeMXBean();
			java.lang.reflect.Field jvm = runtime.getClass().getDeclaredField("jvm");
			jvm.setAccessible(true);
			Object mgmt = jvm.get(runtime);
			java.lang.reflect.Method pid_method = mgmt.getClass().getDeclaredMethod("getProcessId");
			pid_method.setAccessible(true);

			int pid = (Integer) pid_method.invoke(mgmt);
			result = Integer.toString(pid);
		} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
			result = ManagementFactory.getRuntimeMXBean().getName().replace("@", "_");
		}
		return result;
	}

	public long[] parse(long id) {
		long maskNodeId = ((1L << NODE_ID_BITS) - 1) << SEQUENCE_BITS;
		long maskSequence = (1L << SEQUENCE_BITS) - 1;

		long timestamp = (id >> (NODE_ID_BITS + SEQUENCE_BITS)) + customEpoch;
		long varnodeId = (id & maskNodeId) >> SEQUENCE_BITS;
		long varsequence = id & maskSequence;

		return new long[] { timestamp, varnodeId, varsequence };
	}

	public static long getNextID() {
		return SnowflakeIdGeneratorV1.getInstance().nextId();
	}

	public static String getNextIDStr() {
		return Long.toString(SnowflakeIdGeneratorV1.getInstance().nextId());
	}

	@Override
	public String toString() {
		return "SequenceGenerator Settings [EPOCH_BITS=" + EPOCH_BITS + ", NODE_ID_BITS=" + NODE_ID_BITS + ", SEQUENCE_BITS=" + SEQUENCE_BITS + ", CUSTOM_EPOCH=" + customEpoch + ", NodeId=" + nodeId + "]";
	}

}
