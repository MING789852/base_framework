package com.xm.util.http;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class IpUtil {
    private final static String UNKNOWN = "unknown";
    private final static int MAX_LENGTH = 15;

    private final ServletWebServerApplicationContext webServerAppCtxt;

    private static IpUtil instance;

    // 本机IP缓存
    private static String cachedLocalIp;
    private static Set<String> cachedLocalIps = new HashSet<>();

    @PostConstruct
    public void init() {
        instance = this;
        // 预加载本机IP
        getServerLocalIpAddress();
        getServerAllLocalIpAddresses();
    }


    public static Integer getServerLocalPort() {
        if (instance != null && instance.webServerAppCtxt != null) {
            try {
                return instance.webServerAppCtxt.getWebServer().getPort();
            } catch (Exception e) {
                log.warn("获取服务器端口失败", e);
            }
        }
        return null;
    }

    /**
     * 获取本机IPv4地址（优先获取非回环地址）
     */
    public static String getServerLocalIpAddress() {
        if (cachedLocalIp != null) {
            return cachedLocalIp;
        }

        try {
            // 尝试获取非回环地址
            String ip = getServerLocalIpAddress(false);
            if (isValidIP(ip)) {
                cachedLocalIp = ip;
                return ip;
            }

            // 如果获取不到非回环地址，则获取本机地址
            ip = InetAddress.getLocalHost().getHostAddress();
            if (isValidIP(ip)) {
                cachedLocalIp = ip;
                return ip;
            }
        } catch (Exception e) {
            log.warn("获取本机IP地址失败", e);
        }

        // 最后尝试获取回环地址
        cachedLocalIp = "127.0.0.1";
        return cachedLocalIp;
    }

    /**
     * 获取本机IP地址
     *
     * @param includeLoopback 是否包含回环地址
     */
    public static String getServerLocalIpAddress(boolean includeLoopback) {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();

                // 跳过非活动接口和虚拟接口
                if (!networkInterface.isUp() ||
                        networkInterface.isLoopback() ||
                        networkInterface.isVirtual()) {
                    continue;
                }

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();

                    // 检查是否是IPv4地址
                    if (address instanceof Inet4Address) {
                        String ip = address.getHostAddress();
                        if (includeLoopback || !address.isLoopbackAddress()) {
                            if (isValidIP(ip)) {
                                return ip;
                            }
                        }
                    }
                }
            }
        } catch (SocketException e) {
            log.warn("获取网络接口失败", e);
        }

        return null;
    }

    /**
     * 获取本机所有IPv4地址
     */
    public static Set<String> getServerAllLocalIpAddresses() {
        if (!cachedLocalIps.isEmpty()) {
            return cachedLocalIps;
        }

        Set<String> ipSet = new HashSet<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();

                // 跳过非活动接口
                if (!networkInterface.isUp()) {
                    continue;
                }

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();

                    // 只收集IPv4地址
                    if (address instanceof Inet4Address) {
                        String ip = address.getHostAddress();
                        if (isValidIP(ip)) {
                            ipSet.add(ip);
                        }
                    }
                }
            }
        } catch (SocketException e) {
            log.warn("获取所有网络接口失败", e);
        }

        cachedLocalIps = ipSet;
        return ipSet;
    }

    /**
     * 获取IP地址
     * 使用Nginx等反向代理软件， 则不能通过request.getRemoteAddr()获取IP地址
     * 如果使用了多级反向代理的话，X-Forwarded-For的值并不止一个，而是一串IP地址，X-Forwarded-For中第一个非unknown的有效IP字符串，则为真实IP地址
     */
    public static String getRequestIp() {
        HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
        String ip = null;
        try {
            ip = request.getHeader("x-forwarded-for");
            if (StrUtil.isEmpty(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (StrUtil.isEmpty(ip) || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            if (StrUtil.isEmpty(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_CLIENT_IP");
            }
            if (StrUtil.isEmpty(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_X_FORWARDED_FOR");
            }
            if (StrUtil.isEmpty(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
        } catch (Exception e) {
            log.error("IPUtils ERROR ", e);
        }
        // 使用代理，则获取第一个IP地址
        if (!StrUtil.isEmpty(ip) && ip.length() > MAX_LENGTH) {
            if (ip.indexOf(StrUtil.COMMA) > 0) {
                ip = ip.substring(0, ip.indexOf(StrUtil.COMMA));
            }
        }
        return ip;
    }

    public static boolean isValidIP(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            int i = Integer.parseInt(part);
            if (i < 0 || i > 255) {
                return false;
            }
            if (part.length() > 1 && part.startsWith("0")) {
                return false;
            }
        }
        return true;
    }
}