package org.trusky.common.api.network.server;

import org.trusky.common.api.network.socket.CommonFlagContainer;
import org.trusky.common.api.network.socket.CommonServerSocket;

public interface CommonServerAcceptLoopFactory {

	CommonServerAcceptLoop createServerAcceptLoop(CommonServerSocket serverSocket,
												  CommonConnectionHandlerFactory handlerFactory,
												  CommonConnectionCheck connectionCheck,
												  CommonFlagContainer shutdownFlag,
												  RunnableExecutor runnableExecutor,
												  boolean secureListener);
}
