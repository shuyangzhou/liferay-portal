/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.runtime.integration.internal.util;

import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.workflow.WorkflowTaskAssignee;
import com.liferay.portal.workflow.kaleo.model.KaleoTaskAssignmentInstance;
import com.liferay.portal.workflow.kaleo.model.KaleoTaskInstanceToken;
import com.liferay.portal.workflow.kaleo.service.KaleoTaskAssignmentInstanceLocalService;

import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;

/**
 * @author Inácio Nery
 */
public class LazyWorkflowTaskAssigneeList
	extends AbstractList<WorkflowTaskAssignee> {

	public static List<WorkflowTaskAssignee> getWorkflowTaskAssignees(
		KaleoTaskInstanceToken kaleoTaskInstanceToken) {

		return TransformUtil.transform(
			kaleoTaskInstanceToken.getKaleoTaskAssignmentInstances(),
			LazyWorkflowTaskAssigneeList::_toWorkflowTaskAssignee);
	}

	public LazyWorkflowTaskAssigneeList(
		KaleoTaskInstanceToken kaleoTaskInstanceToken,
		KaleoTaskAssignmentInstanceLocalService
			kaleoTaskAssignmentInstanceLocalService) {

		_kaleoTaskInstanceToken = kaleoTaskInstanceToken;
		_kaleoTaskAssignmentInstanceLocalService =
			kaleoTaskAssignmentInstanceLocalService;
	}

	@Override
	public WorkflowTaskAssignee get(int index) {
		if ((index == 0) && (_workflowTaskAssignees == null)) {
			KaleoTaskAssignmentInstance kaleoTaskAssignmentInstance =
				_kaleoTaskInstanceToken.getFirstKaleoTaskAssignmentInstance();

			if (kaleoTaskAssignmentInstance == null) {
				throw new IndexOutOfBoundsException();
			}

			return _toWorkflowTaskAssignee(kaleoTaskAssignmentInstance);
		}

		initWorkflowTaskAssignees();

		return _workflowTaskAssignees.get(index);
	}

	@Override
	public Iterator<WorkflowTaskAssignee> iterator() {
		initWorkflowTaskAssignees();

		return _workflowTaskAssignees.iterator();
	}

	@Override
	public int size() {
		if (_workflowTaskAssignees != null) {
			return _workflowTaskAssignees.size();
		}

		return _kaleoTaskAssignmentInstanceLocalService.
			getKaleoTaskAssignmentInstancesCount(
				_kaleoTaskInstanceToken.getKaleoTaskInstanceTokenId());
	}

	protected void initWorkflowTaskAssignees() {
		if (_workflowTaskAssignees == null) {
			_workflowTaskAssignees = getWorkflowTaskAssignees(
				_kaleoTaskInstanceToken);
		}
	}

	private static WorkflowTaskAssignee _toWorkflowTaskAssignee(
		KaleoTaskAssignmentInstance kaleoTaskAssignmentInstance) {

		return new WorkflowTaskAssignee(
			kaleoTaskAssignmentInstance.getAssigneeClassName(),
			kaleoTaskAssignmentInstance.getAssigneeClassPK());
	}

	private final KaleoTaskAssignmentInstanceLocalService
		_kaleoTaskAssignmentInstanceLocalService;
	private final KaleoTaskInstanceToken _kaleoTaskInstanceToken;
	private List<WorkflowTaskAssignee> _workflowTaskAssignees;

}