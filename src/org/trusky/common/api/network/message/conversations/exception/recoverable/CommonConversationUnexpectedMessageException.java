package org.trusky.common.api.network.message.conversations.exception.recoverable;

/**
 * Thrown if the messages isn't expected (that is, it does not belong to the conversation, at least not in the
 * current state).
 */
public class CommonConversationUnexpectedMessageException extends CommonConversationRecoverableException {

	public CommonConversationUnexpectedMessageException(String message) {
		super(message);
	}

	public CommonConversationUnexpectedMessageException(String message, Throwable cause) {
		super(message, cause);
	}
}
