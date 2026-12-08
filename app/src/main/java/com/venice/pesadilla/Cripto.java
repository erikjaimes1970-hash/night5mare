package com.venice.pesadilla;

import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class Cripto {

    public static byte[] azar(int n) {
        byte[] b = new byte[n];
        new SecureRandom().nextBytes(b);
        return b;
    }

    public static SecretKey derivar(String clave, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), salt, 120000, 256);
        SecretKeyFactory f;
        try {
            f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        } catch (Exception e) {
            f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
        }
        return new SecretKeySpec(f.generateSecret(spec).getEncoded(), "AES");
    }

    public static String sello(String clave, byte[] salt) throws Exception {
        byte[] iv = azar(12);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, derivar(clave, salt), new GCMParameterSpec(128, iv));
        byte[] ct = c.doFinal("PESADILLA".getBytes("UTF-8"));
        byte[] todo = new byte[iv.length + ct.length];
        System.arraycopy(iv, 0, todo, 0, iv.length);
        System.arraycopy(ct, 0, todo, iv.length, ct.length);
        return android.util.Base64.encodeToString(todo, android.util.Base64.NO_WRAP);
    }

    public static boolean comprobar(String clave, byte[] salt, String sello) {
        try {
            byte[] todo = android.util.Base64.decode(sello, android.util.Base64.NO_WRAP);
            byte[] iv = new byte[12];
            byte[] ct = new byte[todo.length - 12];
            System.arraycopy(todo, 0, iv, 0, 12);
            System.arraycopy(todo, 12, ct, 0, ct.length);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, derivar(clave, salt), new GCMParameterSpec(128, iv));
            return new String(c.doFinal(ct), "UTF-8").equals("PESADILLA");
        } catch (Exception e) {
            return false;
        }
    }
}