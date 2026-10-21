package org.trusky.common.impl.database;

import org.trusky.common.api.database.CommonDbInformationProvider;

public class CommonDbInformationProviderImpl implements CommonDbInformationProvider {

	private final String host;
	private final int port;
	private final String database;

	CommonDbInformationProviderImpl(String host, int port, String database) {
		this.host = host;
		this.port = port;
		this.database = database;
	}

	@Override
	public String getHost() {
		return this.host;
	}

	@Override
	public int getPort() {
		return this.port;
	}

	@Override
	public String getDatabaseName() {
		return this.database;
	}
}
