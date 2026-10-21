package org.trusky.common.api.network.message.conversations.exception.abort;

import org.trusky.common.api.network.message.conversations.exception.CommonConversationException;

public class CommonConversationAbortException extends CommonConversationException {

	public CommonConversationAbortException(String message) {
		super(message);
	}

	public CommonConversationAbortException(String message, Throwable cause) {
		super(message, cause);
	}
}
