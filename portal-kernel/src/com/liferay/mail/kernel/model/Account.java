/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.mail.kernel.model;

import com.liferay.portal.kernel.util.Validator;

import java.io.Serializable;

/**
 * @author Thiago Moreira
 */
public abstract class Account implements Serializable {

	public static final int PORT_SMTP = 25;

	public static final String PROTOCOL_POP = "pop3";

	public static final String PROTOCOL_POPS = "pop3s";

	public static final String PROTOCOL_SMTP = "smtp";

	public static final String PROTOCOL_SMTPS = "smtps";

	public static Account getInstance(String protocol, int port) {
		boolean secure = protocol.endsWith("s");

		if (protocol.startsWith("imap")) {
			return new IMAPAccount(
				protocol, secure, _getPort(143, 993, port, secure));
		}

		if (protocol.startsWith(PROTOCOL_POP)) {
			return new POPAccount(
				protocol, secure, _getPort(110, 995, port, secure));
		}

		return new SMTPAccount(
			protocol, secure, _getPort(PORT_SMTP, 465, port, secure));
	}

	public String getHost() {
		return _host;
	}

	public String getPassword() {
		return _password;
	}

	public int getPort() {
		return _port;
	}

	public String getProtocol() {
		return _protocol;
	}

	public String getUser() {
		return _user;
	}

	public boolean isRequiresAuthentication() {
		if (Validator.isNotNull(_user) && Validator.isNotNull(_password)) {
			return true;
		}

		return false;
	}

	public boolean isSecure() {
		return _secure;
	}

	public void setHost(String host) {
		_host = host;
	}

	public void setPassword(String password) {
		_password = password;
	}

	public void setPort(int port) {
		_port = port;
	}

	public void setUser(String user) {
		_user = user;
	}

	protected Account(String protocol, boolean secure, int port) {
		_protocol = protocol;
		_secure = secure;
		_port = port;
	}

	private static int _getPort(
		int defaultPort, int defaultSecurePort, int port, boolean secure) {

		if (port > 0) {
			return port;
		}

		if (secure) {
			return defaultSecurePort;
		}

		return defaultPort;
	}

	private String _host;
	private String _password;
	private int _port;
	private final String _protocol;
	private final boolean _secure;
	private String _user;

}