package com.sparkleserv.sargujapolice.security;

import android.os.Build;
import java.io.File;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public final class RootCheck {

    private static final String[] SU_PATHS = new String[] {
            "/system/bin/","/system/xbin/","/sbin/","/system/sd/xbin/",
            "/system/bin/failsafe/","/data/local/xbin/","/data/local/bin/","/data/local/"
    };

    public static boolean isDeviceRooted() {
        return checkBuildTags() || checkSuFile() || checkWhichSu() || checkDangerousProps();
    }

    private static boolean checkBuildTags() {
        String buildTags = Build.TAGS;
        return buildTags != null && buildTags.contains("test-keys");
    }

    private static boolean checkSuFile() {
        for (String path : SU_PATHS) {
            if (new File(path + "su").exists()) return true;
        }
        return false;
    }

    private static boolean checkWhichSu() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"which", "su"});
            try (BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                return in.readLine() != null;
            }
        } catch (Exception ignored) { }
        return false;
    }

    private static boolean checkDangerousProps() {
        // lightweight heuristics (avoid heavy I/O here)
        String fingerprint = Build.FINGERPRINT != null ? Build.FINGERPRINT.toLowerCase() : "";
        return fingerprint.contains("test-keys") || fingerprint.contains("dev-keys");
    }

    private RootCheck() {}
}
