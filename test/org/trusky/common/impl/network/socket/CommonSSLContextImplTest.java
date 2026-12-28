package org.trusky.common.impl.network.socket;

import org.junit.jupiter.api.Test;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.X509KeyManager;
import java.net.Socket;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommonSSLContextImplTest {

	@Test
	void initializesServerContextFromRuntimeKeyManager() throws Exception {
		X509KeyManager runtimeKeyManager = new X509KeyManager() {
			@Override
			public String[] getClientAliases(String keyType, Principal[] issuers) {
				return new String[0];
			}

			@Override
			public String chooseClientAlias(String[] keyType, Principal[] issuers, Socket socket) {
				return null;
			}

			@Override
			public String[] getServerAliases(String keyType, Principal[] issuers) {
				return new String[0];
			}

			@Override
			public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
				return null;
			}

			@Override
			public X509Certificate[] getCertificateChain(String alias) {
				return new X509Certificate[0];
			}

			@Override
			public PrivateKey getPrivateKey(String alias) {
				return null;
			}
		};
		CommonSSLContextImpl context = new CommonSSLContextImpl(SSLContext.getInstance("TLS"));

		context.initForServer(new KeyManager[]{runtimeKeyManager});

		assertNotNull(context.getServerSocketFactory());
	}

	@Test
	void rejectsMissingServerKeyManagers() throws Exception {
		CommonSSLContextImpl context = new CommonSSLContextImpl(SSLContext.getInstance("TLS"));

		assertThrows(IllegalArgumentException.class, () -> context.initForServer(new KeyManager[0]));
	}
}
