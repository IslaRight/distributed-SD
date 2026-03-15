package com.example.inventory.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtil {

  private static final String SALT = "inventory_seckill";

  private PasswordUtil() {
  }

  public static String encode(String raw) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      String s = SALT + raw;
      byte[] hash = md.digest(s.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : hash) {
        sb.append(String.format("%02x", b));
      }
      return sb.toString();
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("SHA-256 not available", e);
    }
  }

  public static boolean matches(String raw, String encoded) {
    return encode(raw).equals(encoded);
  }
}
