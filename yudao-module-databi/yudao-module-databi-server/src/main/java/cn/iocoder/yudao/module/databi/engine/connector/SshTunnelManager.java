package cn.iocoder.yudao.module.databi.engine.connector;

import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SSH 隧道管理器 — 管理 SSH 会话与本地端口转发
 */
@Component
@Slf4j
public class SshTunnelManager {

    /** 数据源 ID → SSH 会话 */
    private final ConcurrentHashMap<Long, Session> sessions = new ConcurrentHashMap<>();
    /** 数据源 ID → 本地转发端口 */
    private final ConcurrentHashMap<Long, Integer> localPorts = new ConcurrentHashMap<>();

    /**
     * 打开 SSH 隧道，建立本地端口转发
     *
     * @param ds 数据源配置
     * @return 本地转发端口
     */
    public synchronized int openTunnel(DatasourceDO ds) {
        // 如果已有活跃会话，直接返回已映射端口
        Session existingSession = sessions.get(ds.getId());
        if (existingSession != null && existingSession.isConnected()) {
            Integer existingPort = localPorts.get(ds.getId());
            if (existingPort != null) {
                return existingPort;
            }
        }

        try {
            JSch jsch = new JSch();

            // 支持私钥认证
            if (ds.getSshKey() != null && !ds.getSshKey().isBlank()) {
                jsch.addIdentity("databi-ssh-" + ds.getId(), ds.getSshKey().getBytes(), null, null);
            }

            int sshPort = ds.getSshPort() != null ? ds.getSshPort() : 22;
            Session session = jsch.getSession(ds.getSshUsername(), ds.getSshHost(), sshPort);

            // 密码认证
            if (ds.getSshPassword() != null && !ds.getSshPassword().isBlank()) {
                session.setPassword(ds.getSshPassword());
            }

            // 禁用 host key 检查（生产环境建议配置 known_hosts）
            session.setConfig("StrictHostKeyChecking", "no");
            session.setConfig("ServerAliveInterval", "30");
            session.setConfig("ServerAliveCountMax", "3");
            session.setTimeout(30_000);

            session.connect();

            // 找一个空闲本地端口并建立转发
            int localPort = findFreePort();
            session.setPortForwardingL(localPort, ds.getHost(), ds.getPort());

            sessions.put(ds.getId(), session);
            localPorts.put(ds.getId(), localPort);

            log.info("[DataBI] SSH tunnel opened: localhost:{} -> {}:{} via {}@{}:{}",
                    localPort, ds.getHost(), ds.getPort(),
                    ds.getSshUsername(), ds.getSshHost(), sshPort);

            return localPort;
        } catch (JSchException e) {
            throw new RuntimeException("SSH 隧道连接失败: " + e.getMessage(), e);
        }
    }

    /**
     * 关闭指定数据源的 SSH 隧道
     */
    public void closeTunnel(Long datasourceId) {
        localPorts.remove(datasourceId);
        Session session = sessions.remove(datasourceId);
        if (session != null && session.isConnected()) {
            session.disconnect();
            log.info("[DataBI] SSH tunnel closed for datasource id={}", datasourceId);
        }
    }

    /**
     * 关闭全部 SSH 隧道
     */
    public void closeAll() {
        log.info("[DataBI] Closing all SSH tunnels, count={}", sessions.size());
        sessions.forEach((id, session) -> {
            if (session.isConnected()) {
                session.disconnect();
            }
        });
        sessions.clear();
        localPorts.clear();
    }

    /**
     * 查找一个可用的本地端口
     */
    private int findFreePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            socket.setReuseAddress(true);
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new RuntimeException("无法找到可用的本地端口", e);
        }
    }

}
