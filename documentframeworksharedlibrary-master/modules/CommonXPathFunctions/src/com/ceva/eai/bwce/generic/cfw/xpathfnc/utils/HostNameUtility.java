package com.ceva.eai.bwce.generic.cfw.xpathfnc.utils;

import java.io.*;
import java.lang.management.ManagementFactory;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Scanner;

public class HostNameUtility {

    public static InetAddress getLocalInetAddress() {
        InetAddress addr = null;
        try {
            try (final DatagramSocket datagramSocket = new DatagramSocket()) {
                datagramSocket.connect(InetAddress.getByName("8.8.8.8"), 12345);
                addr = datagramSocket.getLocalAddress();
            }
        } catch (UnknownHostException | SocketException e) {
            try {
                addr = InetAddress.getLocalHost();
            } catch (UnknownHostException uhe) {
                throw new RuntimeException(uhe);
            }
        }
        return addr;
    }

    private static String hostName;

    public static String getHostName() {
        if (hostName != null && !hostName.isEmpty()) {
            return hostName;
        }
        hostName = getSystemEnv("HOSTNAME");
        if (hostName != null && !hostName.isEmpty()) {
            return hostName;
        }
        hostName = getSystemEnv("COMPUTERNAME");
        if (hostName != null && !hostName.isEmpty()) {
            return hostName;
        }
        hostName = execReadToString("hostname");
        if (hostName != null && !hostName.isEmpty()) {
            return hostName;
        }
        hostName = execReadToString("cat /etc/hostname");
        if (hostName != null && !hostName.isEmpty()) {
            return hostName;
        }
        hostName = getLocalInetAddress().getHostName();
        if (hostName != null && !hostName.isEmpty()) {
            return hostName;
        }
        String name = ManagementFactory.getRuntimeMXBean().getName();
        hostName = name.split("@")[1];
        if (hostName != null && !hostName.isEmpty()) {
            return hostName;
        }
        try {
            java.net.InetAddress localMachine = java.net.InetAddress.getLocalHost();
            hostName = localMachine.getCanonicalHostName();
        } catch (java.net.UnknownHostException uhe) {
            hostName = "LOCAL";
        }
        return hostName;
    }
    
    private static String execReadToString(String execCommand) {
        String result = "";
        try {
            try (Scanner s = new Scanner(Runtime.getRuntime().exec(execCommand).getInputStream()).useDelimiter("\\A")) {
                result = s.hasNext() ? s.next().trim() : "";
            }
        } catch (IOException ioe) {
            // ignore
        }
        return result;
    }

    private static String getSystemEnv(final String name) {
        String result = System.getenv(name);
        if (result != null && result.length() > 0) {
            result = result.trim();
            result = result.replaceAll("\\r\\n", "");
        } else {
            result = "";
        }
        return result;
    }    
	
}
