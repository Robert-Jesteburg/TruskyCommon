package org.trusky.common.api.network.server;

import org.trusky.common.api.network.socket.CommonServerSocket;

import java.io.IOException;

public interface CommonServerSocketFactory {

	CommonServerSocket createServerSocket(int port) throws IOException;
}
