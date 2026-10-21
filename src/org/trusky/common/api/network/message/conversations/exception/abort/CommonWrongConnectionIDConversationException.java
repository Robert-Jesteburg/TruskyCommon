package org.trusky.common.api.network.message.conversations.exception.abort;

public class CommonWrongConnectionIDConversationException extends CommonTerminatingConversationException {
	
	public CommonWrongConnectionIDConversationException(String message) {
		super(message);
	}

	public CommonWrongConnectionIDConversationException(String message, Throwable cause) {
		super(message, cause);
	}
}
