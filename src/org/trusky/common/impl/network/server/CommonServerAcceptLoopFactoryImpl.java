package org.trusky.common.impl.network.server;

import org.trusky.common.api.network.server.CommonConnectionCheck;
import org.trusky.common.api.network.server.CommonConnectionHandlerFactory;
import org.trusky.common.api.network.server.CommonServerAcceptLoop;
import org.trusky.common.api.network.server.CommonServerAcceptLoopFactory;
import org.trusky.common.api.network.server.RunnableExecutor;
import org.trusky.common.api.network.socket.CommonFlagContainer;
import org.trusky.common.api.network.socket.CommonServerSocket;

public class CommonServerAcceptLoopFactoryImpl implements CommonServerAcceptLoopFactory {

	@Override
	public CommonServerAcceptLoop createServerAcceptLoop(CommonServerSocket serverSocket,
														 CommonConnectionHandlerFactory handlerFactory,
														 CommonConnectionCheck connectionCheck,
														 CommonFlagContainer shutdownFlag,
														 RunnableExecutor runnableExecutor,
														 boolean secureListener) {
		return new CommonServerAcceptLoopImpl(serverSocket, handlerFactory, connectionCheck, shutdownFlag,
				runnableExecutor, secureListener);
	}
}
