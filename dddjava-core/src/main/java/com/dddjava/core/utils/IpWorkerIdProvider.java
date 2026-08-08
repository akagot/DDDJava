package com.dddjava.core.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.Enumeration;

/**
 * 基于 IP 的 WorkerId 提供者（IpWorkerIdProvider）。
 *
 * <p>IpWorkerIdProvider 是 {@link WorkerIdProvider} 的默认实现，通过本机 IP 地址派生
 * workerId，无需依赖任何外部服务（如 Redis、Zookeeper），适合<b>单机房、节点数较少且
 * IP 相对稳定</b>的部署场景。</p>
 *
 * <p><b>派生算法：</b></p>
 * <p>取本机 IPv4 地址的最后两个字节，按 {@code (ip[2] ^ ip[3]) & 0x1F} 将信息压缩到
 * 5 bit 范围 {@code [0, 31]} 内。该方法在多数场景下能为不同 IP 分配不同 workerId，
 * 但<b>无法保证绝对唯一</b>（5 bit 最多 32 个值，超过 32 个节点必然冲突）。</p>
 *
 * <p><b>适用与局限：</b></p>
 * <ul>
 *   <li><b>适用：</b>节点数 ≤ 32 的中小规模集群、IP 固定的容器/物理机部署。</li>
 *   <li><b>局限：</b>节点数超过 32 时必然冲突；DHCP 动态 IP 环境下 workerId 可能漂移；
 *       多网卡环境需确保取到正确的网卡 IP。</li>
 *   <li><b>推荐：</b>大规模或动态扩缩容场景应使用 {@link RedisWorkerIdProvider}。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * WorkerIdProvider provider = new IpWorkerIdProvider();
 * long workerId = provider.getWorkerId();
 * SnowflakeIdGenerator generator = new SnowflakeIdGenerator(workerId, 1);
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see WorkerIdProvider
 * @see RedisWorkerIdProvider
 */
public class IpWorkerIdProvider implements WorkerIdProvider {

    private static final Logger log = LoggerFactory.getLogger(IpWorkerIdProvider.class);

    /**
     * 缓存的 workerId，避免重复计算。
     *
     * <p>使用 {@code volatile} 保证多线程下的可见性。计算完成后不再变化。</p>
     */
    private volatile Long cachedWorkerId;

    /**
     * 获取基于本机 IP 派生的 workerId。
     *
     * <p>首次调用时解析本机 IP 并计算 workerId，结果缓存供后续调用复用。</p>
     *
     * @return workerId，取值范围 {@code [0, 31]}
     */
    @Override
    public long getWorkerId() {
        Long id = cachedWorkerId;
        if (id != null) {
            return id;
        }
        synchronized (this) {
            if (cachedWorkerId == null) {
                cachedWorkerId = resolveWorkerId();
            }
            return cachedWorkerId;
        }
    }

    /**
     * 解析本机 IP 并派生 workerId。
     *
     * <p>优先遍历网卡获取非回环 IP，回退到 {@link InetAddress#getLocalHost()}。
     * 若全部失败，回退为默认值 1。</p>
     *
     * @return workerId
     */
    private long resolveWorkerId() {
        byte[] ipBytes = resolveLocalIpBytes();
        long workerId;
        if (ipBytes != null && ipBytes.length >= 4) {
            // 将最后两个字节的比特位异或后压缩到 5 bit 范围
            long b3 = ipBytes[2] & 0xFF;
            long b4 = ipBytes[3] & 0xFF;
            workerId = (b3 ^ b4) & MAX_WORKER_ID;
        } else {
            log.warn("无法解析本机 IP，workerId 回退为默认值 1");
            workerId = 1L;
        }
        log.info("IpWorkerIdProvider 解析 workerId={}", workerId);
        return workerId;
    }

    /**
     * 获取本机 IPv4 的字节数组。
     *
     * <p>优先遍历所有网卡，选取第一个非回环、非 link-local 的 IPv4 地址。
     * 遍历失败时回退到 {@link InetAddress#getLocalHost()}。</p>
     *
     * @return IPv4 字节数组，解析失败返回 {@code null}
     */
    private byte[] resolveLocalIpBytes() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces != null) {
                while (interfaces.hasMoreElements()) {
                    NetworkInterface ni = interfaces.nextElement();
                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress addr = addresses.nextElement();
                        if (!addr.isLoopbackAddress() && addr.getAddress().length == 4) {
                            return addr.getAddress();
                        }
                    }
                }
            }
            // 回退方案
            return InetAddress.getLocalHost().getAddress();
        } catch (UnknownHostException e) {
            log.warn("解析本机 IP 失败: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.warn("遍历网卡失败: {}", e.getMessage());
            return null;
        }
    }
}
