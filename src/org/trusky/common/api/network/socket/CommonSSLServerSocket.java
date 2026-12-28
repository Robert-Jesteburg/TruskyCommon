package org.trusky.common.api.network.socket;

import java.io.IOException;

public interface CommonSSLServerSocket extends CommonServerSocket {

	@Override
	CommonSSLSocket accept() throws IOException;
}
