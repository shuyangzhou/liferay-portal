/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.scheduler;

import java.util.Date;

/**
 * @author Preston Crary
 */
public class ScheduledPublishInfo {

	public ScheduledPublishInfo(Date startDate, long userId) {
		_startDate = startDate;
		_userId = userId;
	}

	public Date getStartDate() {
		return _startDate;
	}

	public long getUserId() {
		return _userId;
	}

	private final Date _startDate;
	private final long _userId;

}