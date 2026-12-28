package org.trusky.common.api.configuration;

public interface ServerPortConfiguration extends Configuration {

	/**
	 * @return the TLS listener port, or zero when that listener is disabled
	 */
	int getConnectionPort();

	/**
	 * @return the unencrypted listener port, or zero when that listener is disabled
	 */
	int getUnsecuredConnectionPort();

	/**
	 * @return TRUE if a shutdown port has been specified
	 */
	boolean hasSpecificShutdownPort();

	/**
	 * @return the shutdown port
	 */
	int getShutdownPort();
}
