package server;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class FileIO {
    private static final Set<String> WARNED_MISSING_FILES = new HashSet<>();

    public static byte[] readFile(String url) {
        try {
            FileInputStream fis = new FileInputStream(url);
            byte[] ab = new byte[fis.available()];
            fis.read(ab, 0, ab.length);
            fis.close();
            return ab;
        } catch(IOException e) {
            warnMissing(url);
        }
        return new byte[0];
    }

    public static byte[] readFileOrFallback(String url, String fallbackUrl) {
        byte[] data = readFile(url);
        if (data.length > 0 || fallbackUrl == null || fallbackUrl.equals(url)) {
            return data;
        }
        byte[] fallbackData = readFile(fallbackUrl);
        if (fallbackData.length > 0) {
            System.out.println("Missing asset, using fallback: " + url + " -> " + fallbackUrl);
        }
        return fallbackData;
    }

    private static void warnMissing(String url) {
        synchronized (WARNED_MISSING_FILES) {
            if (WARNED_MISSING_FILES.add(url)) {
                System.out.println("Missing asset: " + url);
            }
        }
    }

    public static void writeFile(String url, byte[] ab) {
        try {
            File f = new File(url);
            if(f.exists())
                f.delete();
            f.createNewFile();
            FileOutputStream fos = new FileOutputStream(url);
            fos.write(ab);
            fos.flush();
            fos.close();
        } catch(IOException e) {
            e.printStackTrace();
        }
    }
}
