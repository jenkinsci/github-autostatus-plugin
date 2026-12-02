package org.jenkinsci.plugins.githubautostatus.config;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

public abstract class AbstractNotifierConfig {

    private static final Logger LOGGER = Logger.getLogger(AbstractNotifierConfig.class.getName());
    private static final AtomicBoolean SSL_WARNING_LOGGED = new AtomicBoolean();

    /**
     * Gets an HTTP client that can be used to make requests.
     * The legacy option to ignore SSL verification is ignored; certificate and hostname verification are always enabled.
     *
     * @param ignoreSSL ignored; SSL verification is always enabled
     * @return HTTP client
     */
    public CloseableHttpClient getHttpClient(boolean ignoreSSL)
            throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {
        if (ignoreSSL && SSL_WARNING_LOGGED.compareAndSet(false, true)) {
            LOGGER.warning(
                    "The legacy configuration requests disabled SSL verification; this setting is ignored and certificate and hostname verification remain enabled.");
        }
        return HttpClients.createDefault();
    }
}
