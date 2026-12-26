/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.launch.web.internal.model;

/**
 * @author Alejandro Tardín
 */
public class LaunchSet {

	public LaunchSet(long launchSetId) {
		_launchSetId = launchSetId;
	}

	public long getLaunchSetId() {
		return _launchSetId;
	}

	private final long _launchSetId;

}