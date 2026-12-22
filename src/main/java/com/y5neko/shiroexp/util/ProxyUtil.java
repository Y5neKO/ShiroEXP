package com.y5neko.shiroexp.util;

import java.net.InetSocketAddress;
import java.net.Proxy;

/**
 * 代理配置解析工具
 * 默认使用 HTTP 代理（兼容 Burp Suite / Yakit 等常见抓包工具）
 * 支持 socks5:// 或 socks:// 前缀显式指定 SOCKS 代理
 */
public class ProxyUtil {

    private ProxyUtil() {
    }

    /**
     * 解析代理字符串
     * @param proxyStr 代理地址，格式：ip:port，可选 http://、socks5:// 前缀
     * @return Proxy 对象；当 proxyStr 为空时返回 null
     * @throws IllegalArgumentException 代理格式非法
     */
    public static Proxy parse(String proxyStr) {
        if (proxyStr == null || proxyStr.trim().isEmpty()) {
            return null;
        }

        String value = proxyStr.trim();
        Proxy.Type type = Proxy.Type.HTTP;

        String lower = value.toLowerCase();
        if (lower.startsWith("socks5://") || lower.startsWith("socks://")) {
            type = Proxy.Type.SOCKS;
            value = value.substring(value.indexOf("://") + 3);
        } else if (lower.startsWith("http://")) {
            value = value.substring("http://".length());
        }

        // 去掉可能存在的路径
        int slash = value.indexOf('/');
        if (slash != -1) {
            value = value.substring(0, slash);
        }

        // 使用最后一个冒号，兼容 IPv6 形式 [::1]:8080
        int colon = value.lastIndexOf(':');
        if (colon <= 0 || colon == value.length() - 1) {
            throw new IllegalArgumentException("代理格式错误，应为 ip:port，例如 127.0.0.1:8080");
        }

        String host = value.substring(0, colon);
        if (host.startsWith("[") && host.endsWith("]")) {
            host = host.substring(1, host.length() - 1);
        }
        if (host.isEmpty()) {
            throw new IllegalArgumentException("代理地址不能为空");
        }

        int port;
        try {
            port = Integer.parseInt(value.substring(colon + 1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("代理端口格式错误: " + value.substring(colon + 1));
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("代理端口超出范围(1-65535): " + port);
        }

        return new Proxy(type, new InetSocketAddress(host, port));
    }
}
