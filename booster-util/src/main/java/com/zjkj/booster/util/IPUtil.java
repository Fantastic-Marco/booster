package com.zjkj.booster.util;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.*;
import java.util.Enumeration;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/30 下午2:12
 */
@UtilityClass
@Slf4j
public class IPUtil {
    private static final Pattern IP_PATTERN = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3,5}$");
    private static final Pattern LOCAL_IP_PATTERN = Pattern.compile("127(\\.\\d{1,3}){3}$");
    private static final String LOCALHOST = "127.0.0.1";

    private static final String ANY_HOST = "0.0.0.0";

    public String getLocalHostForAddresses(final String addresses) {
        String host = null;

        try {
            host = InetAddress.getLocalHost().getHostAddress();

        } catch (UnknownHostException exception) {
            log.warn(exception.getMessage(), exception);
        }
        if (isInvalidLocalHost(host)) {
            String[] addressList = Objects.nonNull(addresses)
                    ? addresses.split(",") : new String[0];
            for (String address : addressList) {
                try (Socket socket = new Socket()) {

                    String[] entry = address.split(":");

                    // 忽略非法 ip
                    if (entry.length < 2 || !entry[1].matches("^\\d+$")) {
                        continue;
                    }
                    String ip = entry[0];
                    int port = Integer.parseInt(entry[1]);
                    SocketAddress addr = new InetSocketAddress(ip, port);
                    socket.connect(addr, 1000);
                    host = socket.getLocalAddress().getHostAddress();
                    break;
                } catch (IOException exception) {
                    log.warn(exception.getMessage(), exception);
                }
            }
        }

        if (isInvalidLocalHost(host)) {
            host = getLocalHost0();
        }

        return host;
    }



    /**
     * 迭代所有网卡获取可用的 ip
     * <p>
     * 如果后续需要改为 ipv6 , 需要做一个映射,
     * nacos 的配置容纳不了那么长的 key
     *
     * @return 可用的 ip 地址
     */
    @SneakyThrows
    public String getLocalHost0() {
        Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
        while (networkInterfaces.hasMoreElements()) {
            NetworkInterface networkInterface = networkInterfaces.nextElement();

            // 把环回网卡 / 虚拟网卡以及没有提供服务的网卡过滤掉
            // 但是对于部分 VPN 生成的虚拟网卡依然没法过滤, 比如没有设置 virtual 标记
            // 参考文章为: https://dubbo.apache.org/zh-cn/blog/dubbo-network-interfaces.html
            // 同样地, 考虑到通用性( 尤其是在 windows 系统下启动 ), 同样不建议使用 network interface name 作为判断标准
            if (networkInterface.isLoopback() || networkInterface.isVirtual() || !networkInterface.isUp()) {
                continue;
            }
            Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress address = addresses.nextElement();
                if (isValidAddress(address)) {
                    return address.getHostAddress();
                }
            }
        }
        return LOCALHOST;
    }

    private boolean isInvalidLocalHost(String host) {
        return Objects.isNull(host)
                || host.length() == 0
                || "localhost".equalsIgnoreCase(host)
                || "0.0.0.0".equals(host)
                || LOCAL_IP_PATTERN.matcher(host).matches();
    }

    private boolean isValidAddress(InetAddress address) {
        if (Objects.isNull(address) || address.isLoopbackAddress()) {
            return false;
        }
        String name = address.getHostAddress();
        return (Objects.nonNull(name)
                && !ANY_HOST.equals(name)
                && !LOCALHOST.equals(name)
                && IP_PATTERN.matcher(name).matches());
    }
}
