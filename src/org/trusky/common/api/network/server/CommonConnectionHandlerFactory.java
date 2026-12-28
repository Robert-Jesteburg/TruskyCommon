package org.trusky.common.api.network.server;

import org.trusky.common.api.network.socket.CommonFlagContainer;
import org.trusky.common.api.network.socket.CommonSocket;

import java.io.IOException;

public interface CommonConnectionHandlerFactory {

	CommonConnectionHandler createConnectionHandler(CommonSocket socket, CommonFlagContainer shutdownFlag)
			throws IOException;
}
