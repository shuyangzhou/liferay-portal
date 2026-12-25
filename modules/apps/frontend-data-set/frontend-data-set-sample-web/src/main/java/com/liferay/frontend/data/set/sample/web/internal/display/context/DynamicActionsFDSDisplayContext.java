/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.data.set.sample.web.internal.display.context;

/**
 * @author Juanjo Fernández
 */
public class DynamicActionsFDSDisplayContext {

	public String getRolesTasksAPIURL() {
		return "/o/headless-admin-workflow/v1.0/workflow-tasks" +
			"/assigned-to-my-roles";
	}

	public String getUserTasksAPIURL() {
		return "/o/headless-admin-workflow/v1.0/workflow-tasks/assigned-to-me";
	}

}