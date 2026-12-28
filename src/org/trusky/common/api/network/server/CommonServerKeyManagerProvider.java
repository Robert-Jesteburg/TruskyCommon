package org.trusky.common.api.network.server;

import org.trusky.common.api.configuration.KeystoreConfiguration;

import javax.net.ssl.KeyManager;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;

/**
 * Supplies the server's TLS identity at runtime. Implementations may load it from a keystore
 * or provide key managers backed by another source.
 */
public interface CommonServerKeyManagerProvider {

	KeyManager[] getKeyManagers(KeystoreConfiguration configuration)
			throws KeyManagementException, KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException;
}
