package org.trusky.common.impl.network.socket;

import org.trusky.common.api.network.client.CommonSSLSocketFactory;
import org.trusky.common.api.network.server.CommonSSLServerSocketFactory;
import org.trusky.common.api.network.socket.CommonKeymanagerFactoryWrapper;
import org.trusky.common.api.network.socket.CommonSSLContext;
import org.trusky.common.impl.network.server.CommonSSLServerSocketFactoryImpl;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import java.security.KeyManagementException;

public class CommonSSLContextImpl implements CommonSSLContext {

	private final SSLContext sslContext;

	public CommonSSLContextImpl(SSLContext sslContext) {
		this.sslContext = sslContext;
	}

	@Override
	public void initForServer(CommonKeymanagerFactoryWrapper keyManagerFactory) throws KeyManagementException {
		if (keyManagerFactory == null) {
			throw new IllegalArgumentException("The key manager factory must not be null.");
		}

		initForServer(keyManagerFactory.getKeyManagers());
	}

	@Override
	public void initForServer(KeyManager[] keyManagers) throws KeyManagementException {
		if (keyManagers == null || keyManagers.length == 0) {
			throw new IllegalArgumentException("At least one server key manager is required for TLS.");
		}
		sslContext.init(keyManagers.clone(), null, null);
	}

	@Override
	public CommonSSLSocketFactory getSocketFactory() {

		// FIXME Client code (später) implementieren, siehe Beispiel
		return null;

	}

	@Override
	public CommonSSLServerSocketFactory getServerSocketFactory() {
		return new CommonSSLServerSocketFactoryImpl(sslContext.getServerSocketFactory());
	}
}
