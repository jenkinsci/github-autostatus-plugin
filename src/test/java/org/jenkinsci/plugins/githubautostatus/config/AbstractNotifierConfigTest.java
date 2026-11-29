package org.jenkinsci.plugins.githubautostatus.config;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class AbstractNotifierConfigTest {

    private AbstractNotifierConfig notifierConfig;

    @BeforeEach
    public void setUp() {
        notifierConfig = Mockito.mock(AbstractNotifierConfig.class, Mockito.CALLS_REAL_METHODS);
    }

    @Test
    public void testGetHttpClient()
            throws IOException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
        try (CloseableHttpClient httpClient = notifierConfig.getHttpClient(false)) {
            assertNotNull(httpClient);
        }
    }

    @Test
    public void testGetHttpClientWarnsWhenSSLVerificationIsDisabled()
            throws IOException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
        Logger logger = Logger.getLogger(AbstractNotifierConfig.class.getName());
        List<LogRecord> records = new ArrayList<>();
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                records.add(record);
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
        };
        logger.addHandler(handler);
        CloseableHttpClient defaultHttpClient = Mockito.mock(CloseableHttpClient.class);
        try (MockedStatic<HttpClients> httpClients = Mockito.mockStatic(HttpClients.class)) {
            httpClients.when(HttpClients::createDefault).thenReturn(defaultHttpClient);
            try (CloseableHttpClient httpClient = notifierConfig.getHttpClient(true)) {
                assertSame(defaultHttpClient, httpClient);
                assertTrue(records.stream()
                        .anyMatch(record -> record.getMessage().contains("verification remain enabled")));
            }
            httpClients.verify(HttpClients::createDefault);
        } finally {
            logger.removeHandler(handler);
        }
    }
}
