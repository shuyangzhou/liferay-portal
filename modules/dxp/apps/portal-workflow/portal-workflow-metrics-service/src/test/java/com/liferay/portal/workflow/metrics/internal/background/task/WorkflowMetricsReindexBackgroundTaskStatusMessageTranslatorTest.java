/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.metrics.internal.background.task;

import com.liferay.portal.kernel.backgroundtask.BackgroundTaskStatus;
import com.liferay.portal.kernel.messaging.Message;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.workflow.metrics.internal.background.task.constants.WorkflowMetricsReindexBackgroundTaskConstants;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class WorkflowMetricsReindexBackgroundTaskStatusMessageTranslatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testTranslate() {
		BackgroundTaskStatus backgroundTaskStatus = new BackgroundTaskStatus();

		_translate(backgroundTaskStatus, 0, 2);

		Assert.assertEquals(0, backgroundTaskStatus.getAttribute("percentage"));

		_translate(backgroundTaskStatus, 1, 2);

		Assert.assertEquals(
			50, backgroundTaskStatus.getAttribute("percentage"));

		_translate(backgroundTaskStatus, 2, 2);

		Assert.assertEquals(
			100, backgroundTaskStatus.getAttribute("percentage"));
	}

	private void _translate(
		BackgroundTaskStatus backgroundTaskStatus, long count, long total) {

		Message message = new Message();

		message.put(WorkflowMetricsReindexBackgroundTaskConstants.COUNT, count);
		message.put(WorkflowMetricsReindexBackgroundTaskConstants.TOTAL, total);

		_workflowMetricsReindexBackgroundTaskStatusMessageTranslator.translate(
			backgroundTaskStatus, message);
	}

	private final WorkflowMetricsReindexBackgroundTaskStatusMessageTranslator
		_workflowMetricsReindexBackgroundTaskStatusMessageTranslator =
			new WorkflowMetricsReindexBackgroundTaskStatusMessageTranslator();

}