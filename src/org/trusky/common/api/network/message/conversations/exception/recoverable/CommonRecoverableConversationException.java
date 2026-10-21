package org.trusky.common.api.network.message.conversations.exception.recoverable;

import org.trusky.common.api.network.message.conversations.exception.CommonConversationException;

/**
 * Subclasses of this exceptions lead to a retry message and the connection being kept alive.
 *
 */
public class CommonRecoverableConversationException extends CommonConversationException {

	public CommonRecoverableConversationException(String message) {
		super(message);
	}

	public CommonRecoverableConversationException(String message, Throwable cause) {
		super(message, cause);
	}
}
