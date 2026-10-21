package org.trusky.common.api.network.message.conversations.exception.recoverable;

import org.trusky.common.api.network.message.conversations.exception.CommonConversationException;

public class CommonConversationRecoverableException extends CommonConversationException {

	public CommonConversationRecoverableException(String message) {
		super(message);
	}

	public CommonConversationRecoverableException(String message, Throwable cause) {
		super(message, cause);
	}
}
