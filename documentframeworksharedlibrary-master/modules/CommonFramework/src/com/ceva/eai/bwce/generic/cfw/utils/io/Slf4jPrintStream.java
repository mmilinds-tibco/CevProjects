package com.ceva.eai.bwce.generic.cfw.utils.io;

import org.slf4j.Logger;
import org.slf4j.spi.LocationAwareLogger;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * A PrintStream that redirects all output to an SLF4J logger. Each line is
 * logged once when a newline ('\n') is encountered.
 */
public class Slf4jPrintStream extends PrintStream {
	private final Logger logger;
	private final int level;
	private final String fqcn;
	private final StringBuilder buffer = new StringBuilder();

	// SLF4J LocationAwareLogger level constants
	public static final int TRACE = LocationAwareLogger.TRACE_INT;
	public static final int DEBUG = LocationAwareLogger.DEBUG_INT;
	public static final int INFO = LocationAwareLogger.INFO_INT;
	public static final int WARN = LocationAwareLogger.WARN_INT;
	public static final int ERROR = LocationAwareLogger.ERROR_INT;

	public Slf4jPrintStream(Logger logger, int level) {
		super(new NullOutputStream(), true, StandardCharsets.UTF_8);
		this.logger = logger;
		this.level = level;
		this.fqcn = Slf4jPrintStream.class.getName();
	}

	public static Slf4jPrintStream info(Logger logger) {
		return new Slf4jPrintStream(logger, INFO);
	}

	public static Slf4jPrintStream debug(Logger logger) {
		return new Slf4jPrintStream(logger, DEBUG);
	}

	public static Slf4jPrintStream error(Logger logger) {
		return new Slf4jPrintStream(logger, ERROR);
	}

	@Override
	public synchronized void write(int b) {
		char c = (char) b;
		buffer.append(c);
		if (c == '\n') {
			flushBuffer();
		}
	}

	@Override
	public synchronized void write(byte[] buf, int off, int len) {
		for (int i = off; i < off + len; i++) {
			write(buf[i]);
		}
	}

	@Override
	public synchronized void flush() {
		flushBuffer();
	}

	private void flushBuffer() {
		if (buffer.length() == 0) {
			return;
		}
		String msg = buffer.toString().trim();
		buffer.setLength(0);
		log(msg);
	}

	private void log(String msg) {
		if (logger instanceof LocationAwareLogger) {
			((LocationAwareLogger) logger).log(null, fqcn, level, msg, null, null);
			return;
		}
		switch (level) {
		case TRACE:
			logger.trace(msg);
			break;
		case DEBUG:
			logger.debug(msg);
			break;
		case INFO:
			logger.info(msg);
			break;
		case WARN:
			logger.warn(msg);
			break;
		case ERROR:
			logger.error(msg);
			break;
		default:
			logger.info(msg);
		}
	}

	private static class NullOutputStream extends OutputStream {
		@Override
		public void write(int b) {
		}
	}
}
