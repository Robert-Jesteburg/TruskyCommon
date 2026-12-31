open module org.trusky.common {

	requires com.google.guice;
	requires javafx.graphics;
	requires javax.inject;
	requires com.google.common;
	requires org.apache.logging.log4j;
	requires org.jetbrains.annotations;
	requires static org.bouncycastle.provider;
	requires java.sql;

	exports org.trusky.common.api.application;
	exports org.trusky.common.api.injection;
	exports org.trusky.common.api.startparameters;
	exports org.trusky.common.api.startparameters.builder;
	exports org.trusky.common.api.startparameters.builder.module;
	exports org.trusky.common.api.startparameters.exceptions;
	exports org.trusky.common.api.logging;
	exports org.trusky.common.api.startparameters.module;
	exports org.trusky.common.api.startparameters.optionvalue;
	exports org.trusky.common.api.startparameters.parser;
	// exports org.trusky.common.api.startparameters.util; // Currently no classes inside it
	exports org.trusky.common.api.util;
	exports org.trusky.common.api.configuration;
	exports org.trusky.common.api.database;
	exports org.trusky.common.api.crypto.pake;
	exports org.trusky.common.api.network.message.conversations;
	exports org.trusky.common.api.network.message.conversations.exception;
	exports org.trusky.common.api.network.message.conversations.exception.abort;
	exports org.trusky.common.api.network.message.type;
	exports org.trusky.common.api.network.server;
	exports org.trusky.common.api.network.socket;
	exports org.trusky.common.api.network.implementators;
	exports org.trusky.common.api.network.implementators.factory;
	exports org.trusky.common.api.network.socket.factory;
	exports org.trusky.common.impl.network;

}