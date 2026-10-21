package org.trusky.common.api.network.message.conversations.exception;

public class CommonConversationException extends Exception {

	public CommonConversationException(String message) {
		super(message);
	}

	public CommonConversationException(String message, Throwable cause) {
		super(message, cause);
	}
}
