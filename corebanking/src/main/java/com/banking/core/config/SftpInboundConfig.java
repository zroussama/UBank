package com.banking.core.config;

import org.apache.sshd.sftp.client.SftpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.InboundChannelAdapter;
import org.springframework.integration.annotation.Poller;
import org.springframework.integration.core.MessageSource;
import org.springframework.integration.file.remote.session.SessionFactory;
import org.springframework.integration.sftp.filters.SftpSimplePatternFileListFilter;
import org.springframework.integration.sftp.inbound.SftpInboundFileSynchronizer;
import org.springframework.integration.sftp.inbound.SftpInboundFileSynchronizingMessageSource;

import java.io.File;

@Configuration
public class SftpInboundConfig {

    @Bean
    public SftpInboundFileSynchronizer sftpInboundFileSynchronizer(
            SessionFactory<SftpClient.DirEntry> sftpSessionFactory) {
        SftpInboundFileSynchronizer synchronizer = new SftpInboundFileSynchronizer(sftpSessionFactory);
        synchronizer.setDeleteRemoteFiles(false);
        synchronizer.setRemoteDirectory("/outbox");
        synchronizer.setFilter(new SftpSimplePatternFileListFilter("*.xml"));
        return synchronizer;
    }

    @Bean
    @InboundChannelAdapter(channel = "sftpInboundChannel", poller = @Poller(fixedDelay = "5000"))
    public MessageSource<File> sftpMessageSource(SftpInboundFileSynchronizer sftpInboundFileSynchronizer) {
        SftpInboundFileSynchronizingMessageSource source = new SftpInboundFileSynchronizingMessageSource(
                sftpInboundFileSynchronizer);
        source.setLocalDirectory(new File("sftp-inbound"));
        source.setAutoCreateLocalDirectory(true);
        return source;
    }
}
