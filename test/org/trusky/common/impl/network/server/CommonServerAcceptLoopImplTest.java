package org.trusky.common.impl.network.server;

import org.junit.jupiter.api.Test;
import org.trusky.common.api.network.server.CommonConnectionHandler;
import org.trusky.common.api.network.server.CommonServerAcceptLoop;
import org.trusky.common.api.network.socket.CommonFlagContainer;
import org.trusky.common.api.network.socket.CommonServerSocket;
import org.trusky.common.api.network.socket.CommonSocket;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommonServerAcceptLoopImplTest {

	@Test
	void checksTransportAndClosesRejectedConnection() throws Exception {
		TestFlag shutdownFlag = new TestFlag();
		TestSocket socket = new TestSocket(false, shutdownFlag);
		CommonServerAcceptLoop loop = new CommonServerAcceptLoopImpl(
				new TestServerSocket(socket, shutdownFlag),
				(accepted, flag) -> {
					throw new AssertionError("A rejected connection must not be dispatched.");
				},
				new CommonTransportConnectionCheck(), shutdownFlag, Runnable::run, true);

		loop.startLoop();

		assertTrue(socket.closed);
		assertFalse(loop.isRunning());
	}

	@Test
	void dispatchesHandlerAndClosesConnectionAfterHandlerReturns() throws Exception {
		TestFlag shutdownFlag = new TestFlag();
		TestSocket socket = new TestSocket(false, shutdownFlag);
		AtomicBoolean handled = new AtomicBoolean();
		AtomicReference<Runnable> dispatched = new AtomicReference<>();
		CommonServerAcceptLoop loop = new CommonServerAcceptLoopImpl(
				new TestServerSocket(socket, shutdownFlag),
				(accepted, flag) -> (CommonConnectionHandler) () -> handled.set(true),
				new CommonTransportConnectionCheck(), shutdownFlag, dispatched::set, false);

		loop.startLoop();
		assertFalse(handled.get());
		dispatched.get().run();

		assertTrue(handled.get());
		assertTrue(socket.closed);
	}

	@Test
	void threadExecutorRunsConnectionsOffTheAcceptingThread() throws Exception {
		Thread acceptingThread = Thread.currentThread();
		AtomicReference<Thread> handlerThread = new AtomicReference<>();
		CountDownLatch completed = new CountDownLatch(1);

		new ThreadRunnableExecutor().execute(() -> {
			handlerThread.set(Thread.currentThread());
			completed.countDown();
		});

		assertTrue(completed.await(2, TimeUnit.SECONDS));
		assertNotSame(acceptingThread, handlerThread.get());
	}

	private static final class TestFlag implements CommonFlagContainer {
		private volatile boolean value;

		@Override
		public boolean getFlag() {
			return value;
		}

		@Override
		public void setFlag(boolean flagValue) {
			value = flagValue;
		}
	}

	private static final class TestServerSocket implements CommonServerSocket {
		private final TestSocket acceptedSocket;
		private final TestFlag shutdownFlag;
		private boolean accepted;

		private TestServerSocket(TestSocket acceptedSocket, TestFlag shutdownFlag) {
			this.acceptedSocket = acceptedSocket;
			this.shutdownFlag = shutdownFlag;
		}

		@Override
		public CommonSocket accept() throws IOException {
			if (!accepted) {
				accepted = true;
				return acceptedSocket;
			}
			shutdownFlag.setFlag(true);
			throw new SocketTimeoutException();
		}

		@Override
		public void setSoTimeout(int timeoutInMilliseconds) {
		}

		@Override
		public void close() {
		}
	}

	private static final class TestSocket implements CommonSocket {
		private final boolean secure;
		private final TestFlag shutdownFlag;
		private boolean closed;

		private TestSocket(boolean secure, TestFlag shutdownFlag) {
			this.secure = secure;
			this.shutdownFlag = shutdownFlag;
		}

		@Override
		public InputStream getInputStream() {
			return InputStream.nullInputStream();
		}

		@Override
		public OutputStream getOutputStream() {
			return OutputStream.nullOutputStream();
		}

		@Override
		public InetAddress getInetAddress() {
			return InetAddress.getLoopbackAddress();
		}

		@Override
		public void setSoTimeout(int timeoutInMilliseconds) throws SocketException {
		}

		@Override
		public boolean isSecure() {
			return secure;
		}

		@Override
		public void close() {
			closed = true;
			shutdownFlag.setFlag(true);
		}
	}
}
