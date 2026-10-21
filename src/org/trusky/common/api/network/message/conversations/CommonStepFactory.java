package org.trusky.common.api.network.message.conversations;

import java.util.NoSuchElementException;

/**
 * A factory for creating conversation steps. This is used to create the steps for a conversation.
 *
 * <p>Not implemented in common library, as it does not know about any concrete conversation, this interface is
 * implemented by the concrete products.
 * </p>
 */
public interface CommonStepFactory {

	/**
	 * Returns the step for the given step ID.
	 *
	 * @param stepID The step ID.
	 * @return The step for the given step ID.
	 * @throws NoSuchElementException If the step ID does not exist.
	 */
	CommonConversationStep getStep(CommonConversationStepID stepID) throws NoSuchElementException;
}
