package org.trusky.common.api.network.message.conversations.exception.abort;

import org.trusky.common.api.network.message.conversations.exception.CommonConversationException;

public class CommonTerminatingConversationException extends CommonConversationException {

	public CommonTerminatingConversationException(String message) {
		super(message);
	}

	public CommonTerminatingConversationException(String message, Throwable cause) {
		super(message, cause);
	}
}
