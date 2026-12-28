package org.trusky.common.impl.network.socket;

import org.trusky.common.api.network.socket.CommonServerSocket;
import org.trusky.common.api.network.socket.CommonSocket;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.SocketException;

public class CommonPlainServerSocketImpl implements CommonServerSocket {

	private final ServerSocket serverSocket;

	public CommonPlainServerSocketImpl(ServerSocket serverSocket) {
		this.serverSocket = serverSocket;
	}

	@Override
	public CommonSocket accept() throws IOException {
		return new CommonPlainSocketImpl(serverSocket.accept());
	}

	@Override
	public void setSoTimeout(int timeoutInMilliseconds) throws SocketException {
		serverSocket.setSoTimeout(timeoutInMilliseconds);
	}

	@Override
	public void close() throws IOException {
		serverSocket.close();
	}
}
