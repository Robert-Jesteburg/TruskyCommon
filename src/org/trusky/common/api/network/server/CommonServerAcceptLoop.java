package org.trusky.common.api.network.server;

import java.net.SocketException;

public interface CommonServerAcceptLoop {

	void startLoop() throws SocketException;

	boolean isRunning();
}
