package org.trusky.common.impl.network.server;

import org.trusky.common.api.network.server.CommonServerSocketFactory;
import org.trusky.common.api.network.socket.CommonServerSocket;
import org.trusky.common.impl.network.socket.CommonPlainServerSocketImpl;

import java.io.IOException;
import java.net.ServerSocket;

public class CommonPlainServerSocketFactoryImpl implements CommonServerSocketFactory {

	@Override
	public CommonServerSocket createServerSocket(int port) throws IOException {
		return new CommonPlainServerSocketImpl(new ServerSocket(port));
	}
}
