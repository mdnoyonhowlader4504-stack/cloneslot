package com.cloneslot.app.container;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class SuExecutor {
    public static String run(String cmd) {
        StringBuilder out = new StringBuilder();
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = br.readLine()) != null) {
                out.append(line).append("\n");
            }
            p.waitFor();
        } catch (Exception e) {
            return "ERR:" + e.getMessage();
        }
        return out.toString().trim();
    }
}
