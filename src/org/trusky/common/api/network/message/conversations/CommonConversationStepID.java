package org.trusky.common.api.network.message.conversations;

/**
 * To guaratee step id's to be unique, they have the name of the conversation with the number of the step. This is to
 * avoid collisions between different conversations.
 */
public interface CommonConversationStepID {

	String getConversationName();

	long getStepID();
}
