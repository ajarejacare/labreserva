package br.edu.ifsp.labreserva.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de senhas com PBKDF2 (HMAC-SHA256).
 *
 * Formato guardado no banco:  iteracoes:salt(base64):hash(base64)
 * Exemplo:                    210000:0GXo010dz0/mIwkk2r+4Ww==:KZg/TI07EH...
 *
 * Cada senha tem um "salt" aleatório, então duas senhas iguais geram hashes diferentes.
 */
public final class SenhaUtil {

    private static final int ITERACOES = 210_000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH = 32;

    private SenhaUtil() {
    }

    /** Gera o texto que deve ser gravado na coluna senha_hash. */
    public static String gerarHash(String senha) {
        byte[] salt = new byte[TAMANHO_SALT];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derivar(senha, salt, ITERACOES, TAMANHO_HASH);

        return ITERACOES + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    /** Confere uma senha digitada contra o texto guardado no banco. */
    public static boolean verificar(String senha, String armazenado) {
        if (senha == null || armazenado == null) {
            return false;
        }

        String[] partes = armazenado.split(":");
        if (partes.length != 3) {
            return false;
        }

        try {
            int iteracoes = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] esperado = Base64.getDecoder().decode(partes[2]);

            byte[] calculado = derivar(senha, salt, iteracoes, esperado.length);

            // Comparação em tempo constante (não vaza em qual byte começou a diferença).
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException e) {
            // Hash mal formatado no banco: trata como senha errada.
            return false;
        }
    }

    private static byte[] derivar(String senha, byte[] salt, int iteracoes, int tamanhoBytes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, tamanhoBytes * 8);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponível nesta JVM.", e);
        }
    }
}
