package org.trusky.common.impl.network.socket;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import org.trusky.common.api.network.socket.CommonFlagContainer;
import org.trusky.common.api.network.socket.CommonSSLContext;
import org.trusky.common.impl.network.socket.CommonFlagContainerImpl;
import org.trusky.common.impl.network.socket.factory.CommonNetworkFactoryModule;

import javax.inject.Singleton;
import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;

public class CommonNetworkSocketModule extends AbstractModule {

	@Override
	protected void configure() {
		super.configure();

		install(new CommonNetworkFactoryModule());
		bind(CommonFlagContainer.class).to(CommonFlagContainerImpl.class).in(Singleton.class);
	}

	@Provides
	@Singleton
	CommonSSLContext provideCommonSSLContext() throws NoSuchAlgorithmException {
		return new CommonSSLContextImpl(SSLContext.getInstance("TLS"));
	}
}
