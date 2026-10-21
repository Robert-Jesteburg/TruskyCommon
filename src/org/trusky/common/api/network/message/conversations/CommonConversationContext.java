package org.trusky.common.api.network.message.conversations;

/**
 * A Context stores information necessary for the conversation. For example (but not limited to) the process of
 * determining the next step in the conversation may require information about the current state of the conversation,
 * the user, or other relevant data. The context can be used to store this information and make it accessible to all
 * steps in the conversation.
 *
 * <p>Not implemented in common library, as it does not know abaut any concrete conversation, this interface is
 * implemented by the concrete products. Thus, this is a marker interface.</p>
 */
public interface CommonConversationContext {
}
