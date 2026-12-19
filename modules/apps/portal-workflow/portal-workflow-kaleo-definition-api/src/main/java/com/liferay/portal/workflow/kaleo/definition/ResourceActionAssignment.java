/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.definition;

/**
 * @author Marcellus Tavares
 */
public class ResourceActionAssignment extends Assignment {

	public ResourceActionAssignment(String actionId) {
		super(AssignmentType.RESOURCE_ACTION);

		_actionId = actionId;
	}

	public String getActionId() {
		return _actionId;
	}

	private final String _actionId;

}