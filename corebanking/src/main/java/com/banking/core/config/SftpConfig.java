package com.banking.core.config;

import org.apache.sshd.sftp.client.SftpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.expression.common.LiteralExpression;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.file.remote.session.CachingSessionFactory;
import org.springframework.integration.file.remote.session.SessionFactory;
import org.springframework.integration.sftp.outbound.SftpMessageHandler;
import org.springframework.integration.sftp.session.DefaultSftpSessionFactory;
import org.springframework.messaging.MessageHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class SftpConfig {

    @Bean
    public SessionFactory<SftpClient.DirEntry> sftpSessionFactory(
            @Value("${sftp.host:localhost}") String host,
            @Value("${sftp.port:22}") int port,
            @Value("${sftp.user:test}") String user,
            @Value("${sftp.private-key:}") String privateKey,
            @Value("${sftp.password:}") String password) {

        DefaultSftpSessionFactory factory = new DefaultSftpSessionFactory(true);
        factory.setHost(host);
        factory.setPort(port);
        factory.setUser(user);

        if (privateKey != null && !privateKey.isEmpty()) {
            factory.setPrivateKey(new ByteArrayResource(privateKey.getBytes()));
        } else {
            factory.setPassword(password);
        }

        factory.setAllowUnknownKeys(true);
        return new CachingSessionFactory<>(factory);
    }

    @Bean
    @ServiceActivator(inputChannel = "sftpOutboundChannel")
    public MessageHandler sftpOutboundHandler(SessionFactory<SftpClient.DirEntry> sf) {
        SftpMessageHandler handler = new SftpMessageHandler(sf);
        handler.setRemoteDirectoryExpression(new LiteralExpression("/inbox"));
        handler.setFileNameGenerator(message -> {
            String type = (String) message.getHeaders().get("messageType");
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            return String.format("%s_%s.xml", type, timestamp);
        });
        return handler;
    }
}
