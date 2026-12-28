package org.trusky.common.api.network.socket;

public interface CommonSSLSocket extends CommonSocket {

	@Override
	default boolean isSecure() {
		return true;
	}
}
