package org.trusky.common.impl.network.server;

import org.trusky.common.api.network.server.CommonClientConnectionHandlerFactory;
import org.trusky.common.api.network.server.CommonClientSSLConnectionHandler;
import org.trusky.common.api.network.server.CommonSSLServerAcceptLoop;
import org.trusky.common.api.network.server.RunnableExecutor;
import org.trusky.common.api.network.socket.CommonFlagContainer;
import org.trusky.common.api.network.socket.CommonSSLServerSocket;
import org.trusky.common.api.network.socket.CommonSSLSocket;

import java.net.SocketException;
import java.net.SocketTimeoutException;

public class CommonSSLServerAcceptLoopImpl implements CommonSSLServerAcceptLoop {

	private static final System.Logger LOGGER = System.getLogger(CommonSSLServerAcceptLoopImpl.class.getName());
	private volatile boolean isRunning = false;

	private final CommonSSLServerSocket sslServerSocket;
	private final CommonClientConnectionHandlerFactory connectionHandlerFactory;
	private final CommonFlagContainer shutdownFlag;
	private final RunnableExecutor runnableExecutor;

	CommonSSLServerAcceptLoopImpl(CommonSSLServerSocket sslServerSocket,
								  CommonClientConnectionHandlerFactory connectionHandlerFactory,
								  CommonFlagContainer shutdownFlag, RunnableExecutor runnableExecutor) {
		this.sslServerSocket = sslServerSocket;
		this.connectionHandlerFactory = connectionHandlerFactory;
		this.shutdownFlag = shutdownFlag;
		this.runnableExecutor = runnableExecutor;
	}

	@Override
	public void startLoop() throws SocketException {

		sslServerSocket.setSoTimeout(1000);

		isRunning = true;
		try {
			while (!shutdownFlag.getFlag()) {
				CommonSSLSocket clientSocket;
				try {
					clientSocket = sslServerSocket.accept();
				} catch (SocketTimeoutException ignored) {
					continue;
				} catch (java.io.IOException exception) {
					if (shutdownFlag.getFlag()) {
						break;
					}
					throw asSocketException("TLS accept loop failed", exception);
				} catch (RuntimeException exception) {
					if (shutdownFlag.getFlag()) {
						break;
					}
					throw asSocketException("TLS accept loop failed", exception);
				}

				try {
					CommonClientSSLConnectionHandler handler =
							connectionHandlerFactory.createClientConnectionHandler(clientSocket, shutdownFlag);
					runnableExecutor.execute(() -> handleConnection(clientSocket, handler));
				} catch (RuntimeException exception) {
					try {
						clientSocket.close();
					} catch (java.io.IOException closeException) {
						exception.addSuppressed(closeException);
					}
					throw asSocketException("Unable to dispatch TLS client connection", exception);
				}
			}
		} finally {
			isRunning = false;
		}
	}

	private void handleConnection(CommonSSLSocket clientSocket, CommonClientSSLConnectionHandler handler) {
		try (clientSocket) { // Closes clientSocket after call to handleCommunication() returns (with or without
			// exception)
			handler.handleCommunication();
		} catch (java.io.IOException | RuntimeException exception) {
			LOGGER.log(System.Logger.Level.WARNING, "TLS client connection handler failed", exception);
		}
	}

	private SocketException asSocketException(String message, Exception cause) {
		SocketException exception = new SocketException(message);
		exception.initCause(cause);
		return exception;
	}

	@Override
	public boolean isRunning() {
		return isRunning;
	}
}
