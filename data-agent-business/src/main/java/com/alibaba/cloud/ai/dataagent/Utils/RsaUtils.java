package com.alibaba.cloud.ai.dataagent.Utils;

import org.apache.tomcat.util.codec.binary.Base64;

import javax.crypto.Cipher;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * RSA加密解密
 *
 * @author ruoyi
 **/
public class RsaUtils
{
    // Rsa 私钥
    public static String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDKyFcm3mslFNYBummPy0AEw2U7XNWFt45jdjz6uCa6VRrgt7sPeyAHrN8zbjvHRK002S4+ulQN344ME9qKQ5Sox4ye9bwmHl8ehYfRQYAlo4WyNnapiP4+Ae9TfO2dIDXsJ5DzxA4/fbmxWtgZhqcTdcqntjOUyduUpJqrrtNgiwIDAQAB";
    public static String privateKey = "MIICcwIBADANBgkqhkiG9w0BAQEFAASCAl0wggJZAgEAAoGBAMrIVybeayUU1gG6aY/LQATDZTtc1YW3jmN2PPq4JrpVGuC3uw97IAes3zNuO8dErTTZLj66VA3fjgwT2opDlKjHjJ71vCYeXx6Fh9FBgCWjhbI2dqmI/j4B71N87Z0gNewnkPPEDj99ubFa2BmGpxN1yqe2M5TJ25Skmquu02CLAgMBAAECf0uDpPDUjbyWsHCe+rCRqprGKOyc+ubQyYrrJ8o2HuCaJhLeWMrAZIJ3M1HzuvnPRAZqL3kslMtAdPq1FK0TKEhdaX5ImGXT63TCuMz3Kp1gglHVOrlSFU2Cgz3nV8aRj6UnaMbUezPUhozxI7zCFoPTX6/RZF2LPxY/MaeaG1ECQQDwqs8YumUD6BjJ0MoVzYKG2Rz0L8X5K3P2r47PGcfKvdeNTYiMemdS1DF1hn8ccmeraKYL5ZjtW7dkQwbXKyD3AkEA17OltyyuEKlH7ycy+akF54fNoJQpsXXQgeYHlsZfavE9pcDreDo/KdYn0KsUbHcSEH/1g5p4c+tfgdNuyfnsDQJAYzWGeaMc0Sd0UH2JUMOO8xe9H8wxyC1peF+WdzkhayonGVDE4WP0A+kFGnV/ILLomXhiOrVC/VW5m9Mllr1osQJAY1xosLlPMXOZJEwtSh4XDzFagmbd0dZQhxXcVxLoL04TNMBqd4Z1RCNXUeMM1G4BD0KyaL4GUHeTFi28MiQDHQJAOlxsbYirK71OQmKMHq3CGFE4STF7909d31H/3xnheIdDHVkf0WwdL/tcEbyDb6nw0GB6hYHXjsQ5Cb0zU9Le5A==";
    /**
     * 私钥解密
     *
     * @param text 待解密的文本
     * @return 解密后的文本
     */
    public static String decryptByPrivateKey(String text) throws Exception
    {
        return decryptByPrivateKey(privateKey, text);
    }

    /**
     * 公钥解密
     *
     * @param publicKeyString 公钥
     * @param text 待解密的信息
     * @return 解密后的文本
     */
    public static String decryptByPublicKey(String publicKeyString, String text) throws Exception
    {
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKeyString));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        byte[] result = cipher.doFinal(Base64.decodeBase64(text));
        return new String(result);
    }

    /**
     * 私钥加密
     *
     * @param privateKeyString 私钥
     * @param text 待加密的信息
     * @return 加密后的文本
     */
    public static String encryptByPrivateKey(String privateKeyString, String text) throws Exception
    {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKeyString));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.encodeBase64String(result);
    }

    /**
     * 私钥解密
     *
     * @param privateKeyString 私钥
     * @param text 待解密的文本
     * @return 解密后的文本
     */
    public static String decryptByPrivateKey(String privateKeyString, String text) throws Exception
    {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec5 = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKeyString));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec5);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(Base64.decodeBase64(text));
        return new String(result);
    }

    /**
     * 公钥加密
     *
     * @param text 待加密的文本
     * @return 加密后的文本
     */
    public static String encryptByPublicKey(String text) throws Exception
    {
        X509EncodedKeySpec x509EncodedKeySpec2 = new X509EncodedKeySpec(Base64.decodeBase64(publicKey));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec2);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.encodeBase64String(result);
    }

    /**
     * 构建RSA密钥对
     *
     * @return 生成后的公私钥信息
     */
    public static RsaKeyPair generateKeyPair() throws NoSuchAlgorithmException
    {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(1024);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        RSAPublicKey rsaPublicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyPair.getPrivate();
        String publicKeyString = Base64.encodeBase64String(rsaPublicKey.getEncoded());
        String privateKeyString = Base64.encodeBase64String(rsaPrivateKey.getEncoded());
        return new RsaKeyPair(publicKeyString, privateKeyString);
    }

    /**
     * RSA密钥对对象
     */
    public static class RsaKeyPair
    {
        private final String publicKey;
        private final String privateKey;

        public RsaKeyPair(String publicKey, String privateKey)
        {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }

        public String getPublicKey()
        {
            return publicKey;
        }

        public String getPrivateKey()
        {
            return privateKey;
        }

        public static void main(String[] args) {
//            try {
//                RsaKeyPair rsaKeyPair = RsaUtils.generateKeyPair();
//                System.out.println("公钥：" + rsaKeyPair.getPublicKey());
//                System.out.println("私钥：" + rsaKeyPair.getPrivateKey());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
           try {
               String string = RsaUtils.encryptByPublicKey("123456");
               System.out.println( string);

               System.out.println(RsaUtils.decryptByPrivateKey("H4tOjTnBW5l/KDyKUL3/G7AmGgY+hbVRh6W2RZXlkFMNLwEm7zkgLp9PFdPK4qwAur9Us2Z2JiygtXz83U27kAO18yhWNhkcfN1/YLASLos0hk/iI1ppomTvp4nrYGVHrmqW98qKqgLYc4OXA6tqmyTdGyApSVEm2z3q4cb4j2M="));
           }catch (Exception ex){
               ex.printStackTrace();
           }
        }
    }
}
