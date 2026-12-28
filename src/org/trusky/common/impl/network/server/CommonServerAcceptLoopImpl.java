package org.trusky.common.impl.network.server;

import org.trusky.common.api.network.server.CommonConnectionCheck;
import org.trusky.common.api.network.server.CommonConnectionHandler;
import org.trusky.common.api.network.server.CommonConnectionHandlerFactory;
import org.trusky.common.api.network.server.CommonServerAcceptLoop;
import org.trusky.common.api.network.server.RunnableExecutor;
import org.trusky.common.api.network.socket.CommonFlagContainer;
import org.trusky.common.api.network.socket.CommonServerSocket;
import org.trusky.common.api.network.socket.CommonSocket;

import java.io.IOException;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public class CommonServerAcceptLoopImpl implements CommonServerAcceptLoop {

	private static final System.Logger LOGGER = System.getLogger(CommonServerAcceptLoopImpl.class.getName());
	private static final int ACCEPT_TIMEOUT_MILLISECONDS = 1000;

	private final CommonServerSocket serverSocket;
	private final CommonConnectionHandlerFactory handlerFactory;
	private final CommonConnectionCheck connectionCheck;
	private final CommonFlagContainer shutdownFlag;
	private final RunnableExecutor runnableExecutor;
	private final boolean secureListener;

	private volatile boolean running;

	public CommonServerAcceptLoopImpl(CommonServerSocket serverSocket,
									  CommonConnectionHandlerFactory handlerFactory,
									  CommonConnectionCheck connectionCheck,
									  CommonFlagContainer shutdownFlag,
									  RunnableExecutor runnableExecutor,
									  boolean secureListener) {
		this.serverSocket = serverSocket;
		this.handlerFactory = handlerFactory;
		this.connectionCheck = connectionCheck;
		this.shutdownFlag = shutdownFlag;
		this.runnableExecutor = runnableExecutor;
		this.secureListener = secureListener;
	}

	@Override
	public void startLoop() throws SocketException {
		serverSocket.setSoTimeout(ACCEPT_TIMEOUT_MILLISECONDS);
		running = true;
		try {
			while (!shutdownFlag.getFlag()) {
				try {
					acceptAndDispatch();
				} catch (SocketTimeoutException ignored) {
					// Polling permits a clean shutdown without closing the listening socket from another thread.
				} catch (IOException exception) {
					if (shutdownFlag.getFlag()) {
						break;
					}
					throw asSocketException("Accept loop failed", exception);
				} catch (RuntimeException exception) {
					if (shutdownFlag.getFlag()) {
						break;
					}
					throw asSocketException("Accept loop failed", exception);
				}
			}
		} finally {
			running = false;
		}
	}

	private void acceptAndDispatch() throws IOException {
		CommonSocket socket = serverSocket.accept();
		try {
			connectionCheck.check(socket, secureListener);
		} catch (IOException exception) {
			closeAfterFailure(socket, exception);
			LOGGER.log(System.Logger.Level.WARNING,
					"Rejected client connection: " + exception.getMessage());
			return;
		} catch (RuntimeException exception) {
			closeAfterFailure(socket, exception);
			throw asSocketException("Connection check failed", exception);
		}

		try {
			CommonConnectionHandler handler = handlerFactory.createConnectionHandler(socket, shutdownFlag);
			runnableExecutor.execute(() -> handleConnection(socket, handler));
		} catch (IOException exception) {
			closeAfterFailure(socket, exception);
			throw exception;
		} catch (RuntimeException exception) {
			closeAfterFailure(socket, exception);
			throw asSocketException("Unable to dispatch client connection", exception);
		}
	}

	private void handleConnection(CommonSocket socket, CommonConnectionHandler handler) {
		try (socket) {
			handler.handleCommunication();
		} catch (IOException | RuntimeException exception) {
			LOGGER.log(System.Logger.Level.WARNING, "Client connection handler failed", exception);
		}
	}

	private void closeAfterFailure(CommonSocket socket, Exception failure) {
		try {
			socket.close();
		} catch (IOException closeException) {
			failure.addSuppressed(closeException);
		}
	}

	private SocketException asSocketException(String message, Exception cause) {
		SocketException exception = new SocketException(message);
		exception.initCause(cause);
		return exception;
	}

	@Override
	public boolean isRunning() {
		return running;
	}
}
