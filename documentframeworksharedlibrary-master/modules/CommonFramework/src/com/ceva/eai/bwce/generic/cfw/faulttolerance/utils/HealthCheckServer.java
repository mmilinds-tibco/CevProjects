package com.ceva.eai.bwce.generic.cfw.faulttolerance.utils;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HealthCheckServer {

	private final static Logger logger = LoggerFactory.getLogger(HealthCheckServer.class);
	private final LeaderState state;
	private HttpServer server;
	private int portNumber = 9096;

	public HealthCheckServer(LeaderState state) {
		this.state = state;
	}
	
	public HealthCheckServer withPortNumber(int portNumber) {
		this.portNumber = portNumber;
		return this;
	}
	
	public void start() throws IOException {
		this.server = HttpServer.create(new InetSocketAddress(portNumber), 0);
		this.server.createContext("/status", new StatusHandler());
		this.server.setExecutor(null);
		this.server.start();
		logger.info("Health check server started on http://localhost:{}/status", portNumber);
	}

	public void stop() {
		if (this.server != null) {
			this.server.stop(10);
			logger.info("Health check server stopped");
		}
	}

	class StatusHandler implements HttpHandler {

		@Override
		public void handle(HttpExchange exchange) throws IOException {
			String appState = state.getLastKnownState();
			boolean isLeader = state.isLeader();

			int statusCode = ("Running".equalsIgnoreCase(appState) || "Paused".equalsIgnoreCase(appState)) ? 200 : 500;

			String response = String.format("App State: %s\nLeadership: %s", appState, isLeader ? "Leader" : "Follower");

			exchange.sendResponseHeaders(statusCode, response.length());
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(response.getBytes());
			}
		}
	}
}
