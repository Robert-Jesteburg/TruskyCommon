/**
 * Conversations consists of multiple messages that are related to each other and that have a specific order. An
 * example ist the registration process, wher a new user gains access to the data of another user. As a first step,
 * certificates must be exchanged to establish a secure connection afterwards. Then, the user must be put into the
 * database of the server.
 *
 * <p>There may be different paths the conversations takes: For example, the registereing user may or may not
 * already have a homebase server (that is, it requires a new user ID and the actual server will become the home
 * base server). Thus, there must be a way to determine the next communication step.</p>
 */
package org.trusky.common.api.network.message.conversations;