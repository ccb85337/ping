//package com.ciric.sm2;
//
//import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
//import org.bouncycastle.crypto.params.ECPublicKeyParameters;
//
//import java.io.UnsupportedEncodingException;
//import java.security.PrivateKey;
//import java.security.PublicKey;
//
//import cn.hutool.core.util.HexUtil;
//import cn.hutool.core.util.StrUtil;
//import cn.hutool.crypto.BCUtil;
//import cn.hutool.crypto.SmUtil;
//import cn.hutool.crypto.asymmetric.KeyType;
//import cn.hutool.crypto.asymmetric.SM2;
//
//public class Hutool {
//
//    /**
//     * SM2加密算法
//     * @param publicKey     公钥
//     * @param text          数据
//     * @return
//     */
//    public static String encrypt(String publicKey, String text) {
//        ECPublicKeyParameters ecPublicKeyParameters = null;
//        //这里需要根据公钥的长度进行加工
//        if (publicKey.length() == 130) {
//            //这里需要去掉开始第一个字节 第一个字节表示标记
//            publicKey = publicKey.substring(2);
//            String xhex = publicKey.substring(0, 64);
//            String yhex = publicKey.substring(64, 128);
//            ecPublicKeyParameters = BCUtil.toSm2Params(xhex, yhex);
//        } else {
//            PublicKey p = BCUtil.decodeECPoint(publicKey, SmUtil.SM2_CURVE_NAME);
//            ecPublicKeyParameters = BCUtil.toParams(p);
//        }
//        //创建sm2 对象
//        SM2 sm2 = new SM2(null, ecPublicKeyParameters);
//        // 公钥加密
//        return sm2.encryptBcd(text, KeyType.PublicKey);
//    }
//
//
//    private static String bytesToHexString(byte[] bytes) {
//        StringBuilder sb = new StringBuilder(bytes.length);
//        byte[] var3 = bytes;
//        int var4 = bytes.length;
//
//        for(int var5 = 0; var5 < var4; ++var5) {
//            byte aByte = var3[var5];
//            String temp = Integer.toHexString(255 & aByte);
//            if (temp.length() < 2) {
//                sb.append(0);
//            }
//
//            sb.append(temp);
//        }
//
//        return sb.toString();
//    }
//
//    /**
//     * SM2加密算法
//     * @param publicKey     公钥
//     * @param text          明文数据
//     * @return
//     */
//    public static String encrypt(PublicKey publicKey, String text) {
//        ECPublicKeyParameters ecPublicKeyParameters = BCUtil.toParams(publicKey);
//        //创建sm2 对象
//        SM2 sm2 = new SM2(null, ecPublicKeyParameters);
//        // 公钥加密
//        return sm2.encryptBcd(text, KeyType.PublicKey);
//    }
//
//    /**
//     * SM2解密算法
//     * @param privateKey    私钥
//     * @param cipherData    密文数据
//     * @return
//     */
//    public static String decrypt(String privateKey, String cipherData) {
//        ECPrivateKeyParameters ecPrivateKeyParameters = BCUtil.toSm2Params(privateKey);
//        //创建sm2 对象
//        SM2 sm2 = new SM2(ecPrivateKeyParameters, null);
//        // 私钥解密
//        return StrUtil.utf8Str(sm2.decryptFromBcd(cipherData, KeyType.PrivateKey));
//    }
//
//    /**
//     * SM2解密算法
//     * @param privateKey        私钥
//     * @param cipherData        密文数据
//     * @return
//     */
//    public static String decrypt(PrivateKey privateKey, String cipherData) {
//        ECPrivateKeyParameters ecPrivateKeyParameters = BCUtil.toParams(privateKey);
//        //创建sm2 对象
//        SM2 sm2 = new SM2(ecPrivateKeyParameters, null);
//        // 私钥解密
//        return StrUtil.utf8Str(sm2.decryptFromBcd(cipherData, KeyType.PrivateKey));
//    }
//
//    /**
//     * 私钥签名
//     * @param privateKey    私钥
//     * @param content       待签名内容
//     * @return
//     */
//    public static String sign(String privateKey, String content) {
//        ECPrivateKeyParameters ecPrivateKeyParameters = BCUtil.toSm2Params(privateKey);
//        //创建sm2 对象
//        SM2 sm2 = new SM2(ecPrivateKeyParameters, null);
//        String sign = sm2.signHex(HexUtil.encodeHexStr(content));
//        return sign;
//    }
//
//    /**
//     * 验证签名
//     * @param publicKey     公钥
//     * @param content       待签名内容
//     * @param sign          签名值
//     * @return
//     */
//    public static boolean verify(String publicKey, String content, String sign) {
//        ECPublicKeyParameters ecPublicKeyParameters = null;
//        //这里需要根据公钥的长度进行加工
//        if (publicKey.length() == 130) {
//            //这里需要去掉开始第一个字节 第一个字节表示标记
//            publicKey = publicKey.substring(2);
//            String xhex = publicKey.substring(0, 64);
//            String yhex = publicKey.substring(64, 128);
//            ecPublicKeyParameters = BCUtil.toSm2Params(xhex, yhex);
//        } else {
//            PublicKey p = BCUtil.decodeECPoint(publicKey, SmUtil.SM2_CURVE_NAME);
//            ecPublicKeyParameters = BCUtil.toParams(p);
//        }
//        //创建sm2 对象
//        SM2 sm2 = new SM2(null, ecPublicKeyParameters);
//
//        boolean verify = sm2.verifyHex(HexUtil.encodeHexStr(content), sign);
//        return verify;
//    }
//}
