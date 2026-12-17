/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.storage.sugarcrm.internal.rest.manager.v1_0;

import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectDefinitionWrapper;
import com.liferay.object.model.ObjectFieldWrapper;
import com.liferay.object.service.ObjectFieldLocalService;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class SugarCRMObjectEntryManagerImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testAppendSorts() {
		Assert.assertEquals(
			"&order_by=text_c:DESC,text_c:ASC",
			_appendSorts(
				new Sort("userId", false), new Sort("textObjectField", true),
				new Sort("objectEntryFolderId", false),
				new Sort("textObjectField", false)));
		Assert.assertEquals("", _appendSorts(new Sort("userId", false)));
	}

	private String _appendSorts(Sort... sorts) {
		StringBuilder sb = new StringBuilder();

		ReflectionTestUtil.invoke(
			new SugarCRMObjectEntryManagerImpl() {
				{
					objectFieldLocalService = Mockito.mock(
						ObjectFieldLocalService.class);

					Mockito.when(
						objectFieldLocalService.getObjectFields(
							Mockito.anyLong())
					).thenReturn(
						Collections.singletonList(
							new ObjectFieldWrapper(null) {

								@Override
								public String getExternalReferenceCode() {
									return "text_c";
								}

								@Override
								public String getName() {
									return "textObjectField";
								}

							})
					);
				}
			},
			"_appendSorts",
			new Class<?>[] {
				StringBuilder.class, ObjectDefinition.class, Sort[].class
			},
			sb,
			new ObjectDefinitionWrapper(null) {

				@Override
				public long getObjectDefinitionId() {
					return 1;
				}

			},
			sorts);

		return sb.toString();
	}

}