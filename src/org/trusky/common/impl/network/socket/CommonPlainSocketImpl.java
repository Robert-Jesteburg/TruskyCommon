package org.trusky.common.impl.network.socket;

import org.trusky.common.api.network.socket.CommonSocket;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;

public class CommonPlainSocketImpl implements CommonSocket {

	private final Socket socket;

	public CommonPlainSocketImpl(Socket socket) {
		this.socket = socket;
	}

	@Override
	public InputStream getInputStream() throws IOException {
		return socket.getInputStream();
	}

	@Override
	public OutputStream getOutputStream() throws IOException {
		return socket.getOutputStream();
	}

	@Override
	public InetAddress getInetAddress() throws IOException {
		return socket.getInetAddress();
	}

	@Override
	public void setSoTimeout(int timeoutInMilliseconds) throws SocketException {
		socket.setSoTimeout(timeoutInMilliseconds);
	}

	@Override
	public boolean isSecure() {
		return false;
	}

	@Override
	public void close() throws IOException {
		socket.close();
	}
}
