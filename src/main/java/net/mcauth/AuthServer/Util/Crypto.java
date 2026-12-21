package net.mcauth.AuthServer.Util;

import net.mcauth.AuthServer.Main;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Crypto {

    private static Main main = Main.getInstance();

    public static String sha256(String input) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            main.logger.error("SHA-256 not available", e);

            throw new IllegalStateException(e);

        }

    }

}
