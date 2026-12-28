package org.trusky.common.impl.network.server;

import org.trusky.common.api.injection.InjectorFactory;
import org.trusky.common.api.logging.CommonLogger;
import org.trusky.common.api.logging.CommonLoggerFactory;
import org.trusky.common.api.network.server.CommonSSLServerSocketFactory;
import org.trusky.common.api.network.server.CommonSSLServerSocketFactoryFactory;
import org.trusky.common.api.network.socket.CommonSSLContext;

import javax.inject.Inject;
import javax.net.ssl.KeyManager;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

public class CommonSSLServerSocketFactoryFactoryImpl implements CommonSSLServerSocketFactoryFactory {

	private final CommonLogger LOGGER;

	@Inject
	public CommonSSLServerSocketFactoryFactoryImpl() {

		CommonLoggerFactory clf = InjectorFactory.getInstance(CommonLoggerFactory.class);
		LOGGER = clf.getLogger(CommonSSLServerSocketFactoryFactoryImpl.class);
	}

	@Override
	public CommonSSLServerSocketFactory prepareSSLServerSocketFactory(KeyManager[] keyManagers)
			throws KeyManagementException, NoSuchAlgorithmException {
		if (keyManagers == null || keyManagers.length == 0) {
			throw new IllegalArgumentException("At least one server key manager is required for TLS.");
		}
		CommonSSLContext sslContext = InjectorFactory.getInstance(CommonSSLContext.class);
		try {
			sslContext.initForServer(keyManagers);
		} catch (KeyManagementException e) {
			LOGGER.error("Unable to initialize the SSL context.", e);
			throw e;
		}

		CommonSSLServerSocketFactory serverSocketFactory = sslContext.getServerSocketFactory();
		return serverSocketFactory;
	}
}
