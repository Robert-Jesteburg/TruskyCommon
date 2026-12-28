package org.trusky.common.api.network.server;

import javax.net.ssl.KeyManager;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

/**
 * Factory interface for creating CommonSSLServerSocketFactory instances
 * based on the provided key managers. Hides all the technical steps required to create the factory.
 */
public interface CommonSSLServerSocketFactoryFactory {

	CommonSSLServerSocketFactory prepareSSLServerSocketFactory(KeyManager[] keyManagers)
			throws KeyManagementException, NoSuchAlgorithmException;
}
