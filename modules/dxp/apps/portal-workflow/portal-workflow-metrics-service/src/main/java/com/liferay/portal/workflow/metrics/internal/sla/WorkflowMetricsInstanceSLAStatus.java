/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.metrics.internal.sla;

/**
 * @author Rafael Praxedes
 */
public enum WorkflowMetricsInstanceSLAStatus {

	ON_TIME("OnTime"), OVERDUE("Overdue"), UNTRACKED("Untracked");

	public String getValue() {
		return _value;
	}

	private WorkflowMetricsInstanceSLAStatus(String value) {
		_value = value;
	}

	private final String _value;

}