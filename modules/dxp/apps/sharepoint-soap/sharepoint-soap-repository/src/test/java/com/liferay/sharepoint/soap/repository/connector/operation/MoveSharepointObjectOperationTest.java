/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.sharepoint.soap.repository.connector.operation;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.sharepoint.soap.repository.connector.SharepointObject;
import com.liferay.sharepoint.soap.repository.connector.schema.batch.Batch;

import java.util.Collections;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class MoveSharepointObjectOperationTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testExecute() throws Exception {
		_testExecute("2023.Q2", true, "/2023.Q2", "/2023.Q1");
		_testExecute("new", false, "/new.txt", "/old.txt");
	}

	private void _testExecute(
			String expectedBaseName, boolean folder, String newPath,
			String path)
		throws Exception {

		GetSharepointObjectByPathOperation getSharepointObjectByPathOperation =
			Mockito.mock(GetSharepointObjectByPathOperation.class);

		Mockito.when(
			getSharepointObjectByPathOperation.execute(path)
		).thenReturn(
			new SharepointObject(
				null, null, null, folder, null, path, Collections.emptySet(),
				RandomTestUtil.randomLong(), 0, null)
		);

		MoveSharepointObjectOperation moveSharepointObjectOperation =
			new MoveSharepointObjectOperation();

		BatchOperation batchOperation = Mockito.mock(BatchOperation.class);

		moveSharepointObjectOperation.setOperations(
			HashMapBuilder.<Class<? extends Operation>, Operation>put(
				BatchOperation.class, batchOperation
			).put(
				GetSharepointObjectByPathOperation.class,
				getSharepointObjectByPathOperation
			).build());

		moveSharepointObjectOperation.afterPropertiesSet();

		moveSharepointObjectOperation.execute(path, newPath);

		ArgumentCaptor<Batch> argumentCaptor = ArgumentCaptor.forClass(
			Batch.class);

		Mockito.verify(
			batchOperation
		).execute(
			argumentCaptor.capture()
		);

		Batch batch = argumentCaptor.getValue();

		String xmlString = batch.toXmlString();

		Assert.assertTrue(
			xmlString.contains(
				"<Field Name=\"BaseName\">" + expectedBaseName + "</Field>"));
	}

}