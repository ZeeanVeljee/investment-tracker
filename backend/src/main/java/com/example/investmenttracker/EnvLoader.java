package com.example.investmenttracker;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class EnvLoader {
    public static void loadEnvFile() {
        try {
            Path envFile = Paths.get(".env");
            if (!envFile.toFile().exists()) {
                // Try in parent directory (if running from target/)
                envFile = Paths.get("..", ".env");
            }
            
            if (envFile.toFile().exists()) {
                Map<String, String> envVars = parseEnvFile(envFile.toFile().getAbsolutePath());
                for (Map.Entry<String, String> entry : envVars.entrySet()) {
                    if (System.getenv(entry.getKey()) == null) {
                        System.setProperty(entry.getKey(), entry.getValue());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not load .env file: " + e.getMessage());
        }
    }

    private static Map<String, String> parseEnvFile(String filePath) throws IOException {
        Map<String, String> envVars = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int equalsIndex = line.indexOf('=');
                if (equalsIndex > 0) {
                    String key = line.substring(0, equalsIndex).trim();
                    String value = line.substring(equalsIndex + 1).trim();
                    // Remove quotes if present
                    if ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    envVars.put(key, value);
                }
            }
        }
        return envVars;
    }
}

