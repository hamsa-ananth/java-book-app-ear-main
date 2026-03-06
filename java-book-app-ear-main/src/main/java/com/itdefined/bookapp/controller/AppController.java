package com.itdefined.bookapp.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;

@RestController
public class AppController {

    private final long startTime = System.currentTimeMillis();

    // ──────────────────────────────────────────────
    // Root — returns the host's IP address
    // ──────────────────────────────────────────────
    @GetMapping("/")
    public Map<String, String> root() throws Exception {
        String hostname = InetAddress.getLocalHost().getHostName();
        // UDP socket trick to find the real network IP
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(new InetSocketAddress("8.8.8.8", 80));
            String ip = socket.getLocalAddress().getHostAddress();
            return Map.of("hostname", hostname, "ip", ip, "message", "Hello from " + ip);
        }
    }

    // ──────────────────────────────────────────────
    // Health & Readiness — standard K8s probe endpoints
    // ──────────────────────────────────────────────
    @GetMapping({"/healthz", "/ready", "/live", "/status"})
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    // ──────────────────────────────────────────────
    // Ping — classic connectivity check
    // ──────────────────────────────────────────────
    @GetMapping(value = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public String ping() {
        return "pong\n";
    }

    // ──────────────────────────────────────────────
    // Info — build metadata
    // ──────────────────────────────────────────────
    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "app", "java-book-app",
                "version", "1.0.0",
                "java", System.getProperty("java.version"),
                "platform", System.getProperty("os.name"),
                "arch", System.getProperty("os.arch"),
                "env", System.getenv().getOrDefault("APP_ENV", "production")
        );
    }

    // ──────────────────────────────────────────────
    // Metrics — uptime and memory stats
    // ──────────────────────────────────────────────
    @GetMapping(value = "/metrics", produces = MediaType.TEXT_PLAIN_VALUE)
    public String metrics() {
        Runtime rt = Runtime.getRuntime();
        long uptime = (System.currentTimeMillis() - startTime) / 1000;
        return String.join("\n",
                "memory_used_bytes " + (rt.totalMemory() - rt.freeMemory()),
                "",
                "memory_max_bytes " + rt.maxMemory(),
                "",
                "uptime_seconds " + uptime,
                ""
        );
    }
}
