package dev.aldi.sayuti.editor.manage;

import org.w3c.dom.Document;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.xml.parsers.DocumentBuilderFactory;

public class LibraryUpdateChecker {
    private static final String MAVEN_BASE = "https://repo1.maven.org/maven2/";

    /** Mengembalikan {group, artifact, version} untuk nama folder library, atau null kalau tidak diketahui. */
    public static String[] resolveCoordinate(String libName) {
        String saved = LocalLibrariesUtil.readCoordinate(libName);
        if (saved != null) {
            String[] parts = saved.split(":");
            if (parts.length == 3) return parts;
        }

        int idx = libName.lastIndexOf("-v");
        if (idx <= 0) return null;
        String artifact = libName.substring(0, idx);
        String version = libName.substring(idx + 2);

        String dependency = LocalLibrariesUtil.getKnownDependencies().get(libName);
        if (dependency == null) return null;
        String[] parts = dependency.split(":");
        if (parts.length == 3 && parts[1].equals(artifact)) {
            return new String[]{parts[0], artifact, version};
        }
        return null;
    }

    /** Mengembalikan versi yang lebih baru dari Maven Central, atau null. Panggil dari background thread. */
    public static String findUpdate(String libName) {
        String[] coord = resolveCoordinate(libName);
        if (coord == null) return null;
        String latest = fetchLatestVersion(coord[0], coord[1]);
        if (latest == null || !isNewer(latest, coord[2])) return null;
        return latest;
    }

    private static String fetchLatestVersion(String group, String artifact) {
        String url = MAVEN_BASE + group.replace('.', '/') + "/" + artifact + "/maven-metadata.xml";
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (InputStream in = connection.getInputStream()) {
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in);
                String version = firstTagText(doc, "release");
                return version != null ? version : firstTagText(doc, "latest");
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String firstTagText(Document doc, String tag) {
        var nodes = doc.getElementsByTagName(tag);
        if (nodes.getLength() == 0) return null;
        String text = nodes.item(0).getTextContent();
        return text == null || text.trim().isEmpty() ? null : text.trim();
    }

    static boolean isNewer(String latest, String current) {
        String[] a = latest.split("[.\\-]");
        String[] b = current.split("[.\\-]");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            String x = i < a.length ? a[i] : "0";
            String y = i < b.length ? b[i] : "0";
            int cmp;
            try {
                cmp = Integer.compare(Integer.parseInt(x), Integer.parseInt(y));
            } catch (NumberFormatException e) {
                cmp = x.compareTo(y);
            }
            if (cmp != 0) return cmp > 0;
        }
        return false;
    }
}