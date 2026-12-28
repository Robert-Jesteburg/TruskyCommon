package org.trusky.common.api.network.socket;

import java.io.IOException;
import java.net.SocketException;

public interface CommonServerSocket extends AutoCloseable {

	CommonSocket accept() throws IOException;

	void setSoTimeout(int timeoutInMilliseconds) throws SocketException;

	@Override
	void close() throws IOException;
}
