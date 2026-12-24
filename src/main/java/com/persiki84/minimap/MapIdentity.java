package com.persiki84.minimap;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class MapIdentity {
    private MapIdentity() {}

    // WHY: старые имена склеивали кириллицу и пунктуацию. Нижний регистр безопасен и на NTFS.
    public static String directory(String kind, String identity) {
        try {
            byte[] data = identity.getBytes(StandardCharsets.UTF_8);
            return kind + "-" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException(missing);
        }
    }
}
