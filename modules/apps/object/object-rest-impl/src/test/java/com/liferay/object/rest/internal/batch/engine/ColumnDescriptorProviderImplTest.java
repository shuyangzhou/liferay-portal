/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.rest.internal.batch.engine;

import com.liferay.batch.engine.csv.ColumnDescriptor;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.rest.dto.v1_0.ObjectEntry;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.object.service.ObjectFieldLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ObjectValuePair;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class ColumnDescriptorProviderImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() throws Exception {
		ObjectDefinitionLocalService objectDefinitionLocalService =
			Mockito.mock(ObjectDefinitionLocalService.class);

		Mockito.when(
			objectDefinitionLocalService.getObjectDefinition(
				Mockito.anyLong(), Mockito.anyString())
		).thenReturn(
			Mockito.mock(ObjectDefinition.class)
		);

		ReflectionTestUtil.setFieldValue(
			_columnDescriptorProviderImpl, "_objectDefinitionLocalService",
			objectDefinitionLocalService);

		ReflectionTestUtil.setFieldValue(
			_columnDescriptorProviderImpl, "_objectFieldLocalService",
			Mockito.mock(ObjectFieldLocalService.class));
	}

	@Test
	public void testGetColumnDescriptorsWithoutObjectField() throws Exception {
		_assertValue("", null);
		_assertValue("ABC", "ABC");
		_assertValue(
			"en_US:\"Hello, world\"",
			Collections.singletonMap("en_US", "Hello, world"));
	}

	private void _assertValue(Object expectedValue, Object propertyValue)
		throws Exception {

		String fieldName = RandomTestUtil.randomString();

		ColumnDescriptor[] columnDescriptors =
			_columnDescriptorProviderImpl.getColumnDescriptors(
				RandomTestUtil.randomLong(), fieldName,
				RandomTestUtil.randomInt(),
				Collections.singletonMap(
					"properties",
					new ObjectValuePair<>(
						null, ObjectEntry.class.getMethod("getProperties"))),
				RandomTestUtil.randomString());

		ColumnDescriptor columnDescriptor = columnDescriptors[0];

		Assert.assertEquals(fieldName, columnDescriptor.getHeader());

		ObjectEntry objectEntry = new ObjectEntry();

		objectEntry.setProperties(
			Collections.singletonMap(fieldName, propertyValue));

		Assert.assertEquals(
			expectedValue, columnDescriptor.getValue(objectEntry));

		Assert.assertEquals(
			columnDescriptors.toString(), 1, columnDescriptors.length);
	}

	private final ColumnDescriptorProviderImpl _columnDescriptorProviderImpl =
		new ColumnDescriptorProviderImpl();

}