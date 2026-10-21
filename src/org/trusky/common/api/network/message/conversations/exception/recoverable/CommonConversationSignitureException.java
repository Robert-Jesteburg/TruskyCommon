package org.trusky.common.api.network.message.conversations.exception.recoverable;

/**
 * If the data isn't signed or if the data was signed with the wrong key, this exception will be thrown.
 */
public class CommonConversationSignitureException extends CommonRecoverableConversationException {

	public CommonConversationSignitureException(String message, Throwable cause) {
		super(message, cause);
	}
}
