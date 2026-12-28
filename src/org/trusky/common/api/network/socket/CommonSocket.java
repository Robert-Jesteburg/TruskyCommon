package org.trusky.common.api.network.socket;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.SocketException;

public interface CommonSocket extends AutoCloseable {

	InputStream getInputStream() throws IOException;

	OutputStream getOutputStream() throws IOException;

	InetAddress getInetAddress() throws IOException;

	void setSoTimeout(int timeoutInMilliseconds) throws SocketException;

	boolean isSecure();

	@Override
	void close() throws IOException;
}
