/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.definition.internal.parser;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.workflow.kaleo.definition.Assignment;
import com.liferay.portal.workflow.kaleo.definition.AssignmentType;
import com.liferay.portal.workflow.kaleo.definition.State;
import com.liferay.portal.workflow.kaleo.definition.Task;
import com.liferay.portal.workflow.kaleo.definition.TaskForm;
import com.liferay.portal.workflow.kaleo.definition.TaskFormReference;
import com.liferay.portal.workflow.kaleo.definition.Transition;

import java.util.Collections;

import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class TaskNodeValidatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testValidate() throws Exception {
		TaskForm formDefinitionTaskForm = new TaskForm(
			RandomTestUtil.randomString(), RandomTestUtil.randomInt());

		formDefinitionTaskForm.setFormDefinition(RandomTestUtil.randomString());

		TaskForm formReferenceTaskForm = new TaskForm(
			RandomTestUtil.randomString(), RandomTestUtil.randomInt());

		formReferenceTaskForm.setTaskFormReference(new TaskFormReference());

		Task task = new Task(RandomTestUtil.randomString(), null);

		task.addTaskForm(formDefinitionTaskForm);
		task.addTaskForm(formReferenceTaskForm);

		task.setAssignments(
			Collections.singleton(new Assignment(AssignmentType.USER)));
		task.setLabelMap(Collections.emptyMap());

		State state = new State(RandomTestUtil.randomString(), null, true);

		Transition transition = new Transition(
			true, Collections.emptyMap(), RandomTestUtil.randomString(), state,
			task);

		task.addIncomingTransition(transition);
		task.addOutgoingTransition(transition);

		TaskNodeValidator taskNodeValidator = new TaskNodeValidator();

		taskNodeValidator.validate(null, task);
	}

}