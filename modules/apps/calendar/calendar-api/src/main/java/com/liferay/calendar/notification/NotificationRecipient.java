/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.calendar.notification;

import com.liferay.portal.kernel.model.User;

/**
 * @author Eduardo Lundgren
 */
public class NotificationRecipient {

	public NotificationRecipient(User user) {
		_user = user;

		_emailAddress = user.getEmailAddress();

		_name = user.getFullName();
	}

	public String getEmailAddress() {
		return _emailAddress;
	}

	public String getName() {
		return _name;
	}

	public User getUser() {
		return _user;
	}

	private final String _emailAddress;
	private final String _name;
	private final User _user;

}