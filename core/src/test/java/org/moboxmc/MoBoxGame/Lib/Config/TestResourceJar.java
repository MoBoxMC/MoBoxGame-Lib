package org.moboxmc.MoBoxGame.Lib.Config;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

/**
 * 测试用临时子插件 JAR 构造器。
 */
final class TestResourceJar {
    private static final String ANCHOR_PATH = "org/moboxmc/MoBoxGame/Lib/Config/SubpluginAnchor.class";

    private TestResourceJar() {
    }

    static URLClassLoader create(File jarFile, Map<String,byte[]> entries) throws IOException {
        byte[] anchorBytes = readOwnClass();
        JarOutputStream output = new JarOutputStream(new FileOutputStream(jarFile));
        try {
            addEntry(output,ANCHOR_PATH,anchorBytes);
            for (Map.Entry<String,byte[]> entry : entries.entrySet()) {
                addEntry(output,entry.getKey(),entry.getValue());
            }
        } finally {
            output.close();
        }
        return new URLClassLoader(new URL[]{jarFile.toURI().toURL()},null);
    }

    static byte[] utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] readOwnClass() throws IOException {
        InputStream input = SubpluginAnchor.class.getResourceAsStream("SubpluginAnchor.class");
        if (input == null) {
            throw new IOException("找不到测试锚点类字节码");
        }
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) >= 0) {
                output.write(buffer,0,read);
            }
            return output.toByteArray();
        } finally {
            input.close();
        }
    }

    private static void addEntry(JarOutputStream output, String name, byte[] data) throws IOException {
        JarEntry entry = new JarEntry(name);
        entry.setTime(0L);
        output.putNextEntry(entry);
        output.write(data);
        output.closeEntry();
    }
}
