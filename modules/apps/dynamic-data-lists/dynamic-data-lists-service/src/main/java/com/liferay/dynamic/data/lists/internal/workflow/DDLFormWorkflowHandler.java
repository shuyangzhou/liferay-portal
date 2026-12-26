/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.lists.internal.workflow;

import com.liferay.dynamic.data.lists.model.DDLFormRecord;
import com.liferay.dynamic.data.lists.model.impl.DDLFormRecordImpl;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.workflow.WorkflowHandler;

import java.io.Serializable;

import java.util.Map;

import org.osgi.service.component.annotations.Component;

/**
 * @author Leonardo Barros
 */
@Component(
	property = "model.class.name=com.liferay.dynamic.data.lists.model.DDLFormRecord",
	service = WorkflowHandler.class
)
public class DDLFormWorkflowHandler
	extends BaseDDLRecordWorkflowHandler<DDLFormRecord> {

	@Override
	public String getClassName() {
		return DDLFormRecord.class.getName();
	}

	@Override
	public DDLFormRecord updateStatus(
			int status, Map<String, Serializable> workflowContext)
		throws PortalException {

		return new DDLFormRecordImpl(
			updateDDLRecordStatus(status, workflowContext));
	}

}