package org.trusky.common.impl.network.server;

import org.trusky.common.api.network.server.CommonConnectionCheck;
import org.trusky.common.api.network.socket.CommonSocket;

import java.io.IOException;

public class CommonTransportConnectionCheck implements CommonConnectionCheck {

	@Override
	public void check(CommonSocket socket, boolean secureListener) throws IOException {
		if (socket.isSecure() != secureListener) {
			throw new IOException("Accepted connection does not match the listener's transport security.");
		}
	}
}
