package org.trusky.common.api.network.message.conversations;

import org.trusky.common.api.network.message.type.CommonMessage;

/**
 * <p>Not implemented in common library, as it does not know abaut any concrete conversation, this interface is
 * implemented by the concrete products. Thus, this is a marker interface.</p>
 */
public interface CommonConversationNextStepDecider {

	CommonConversationStepID getNextStepID(CommonConversationStepID currentStepID, CommonConversationContext context,
										   CommonMessage message);
}
