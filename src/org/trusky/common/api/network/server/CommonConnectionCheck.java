package org.trusky.common.api.network.server;

import org.trusky.common.api.network.socket.CommonSocket;

import java.io.IOException;

public interface CommonConnectionCheck {

	void check(CommonSocket socket, boolean secureListener) throws IOException;
}
