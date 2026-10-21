package org.trusky.common.api.network.message.conversations.exception.abort;

public class CommonTerminatingConversationException extends CommonConversationAbortException {

	public CommonTerminatingConversationException(String message) {
		super(message);
	}

	public CommonTerminatingConversationException(String message, Throwable cause) {
		super(message, cause);
	}
}
