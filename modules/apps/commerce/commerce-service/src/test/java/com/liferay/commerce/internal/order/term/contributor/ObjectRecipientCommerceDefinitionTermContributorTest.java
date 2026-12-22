/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.order.term.contributor;

import com.liferay.object.model.ObjectEntry;
import com.liferay.object.model.ObjectEntryWrapper;
import com.liferay.object.model.ObjectField;
import com.liferay.object.model.ObjectFieldWrapper;
import com.liferay.object.service.ObjectFieldLocalService;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.Serializable;

import java.util.Collections;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ObjectRecipientCommerceDefinitionTermContributorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetFilledTerm() throws Exception {
		ObjectRecipientCommerceDefinitionTermContributor
			objectRecipientCommerceDefinitionTermContributor =
				new ObjectRecipientCommerceDefinitionTermContributor(
					RandomTestUtil.randomLong(), _objectFieldLocalService, null,
					null);

		Assert.assertEquals(
			"test@liferay.com",
			objectRecipientCommerceDefinitionTermContributor.getFilledTerm(
				"[%EMAIL%]", _objectEntry, LocaleUtil.US));
		Assert.assertEquals(
			"[%UNKNOWN%]",
			objectRecipientCommerceDefinitionTermContributor.getFilledTerm(
				"[%UNKNOWN%]", _objectEntry, LocaleUtil.US));
	}

	private static final long _OBJECT_ENTRY_ID = RandomTestUtil.randomLong();

	private static final long _OBJECT_FIELD_ID = RandomTestUtil.randomLong();

	private final ObjectEntry _objectEntry = new ObjectEntryWrapper(null) {

		@Override
		public long getObjectEntryId() {
			return _OBJECT_ENTRY_ID;
		}

		@Override
		public Map<String, Serializable> getValues() {
			return HashMapBuilder.<String, Serializable>put(
				"email", "test@liferay.com"
			).build();
		}

	};

	private final ObjectField _objectField = new ObjectFieldWrapper(null) {

		@Override
		public String getName() {
			return "email";
		}

		@Override
		public long getObjectFieldId() {
			return _OBJECT_FIELD_ID;
		}

	};

	private final ObjectFieldLocalService _objectFieldLocalService =
		(ObjectFieldLocalService)ProxyUtil.newProxyInstance(
			ObjectFieldLocalService.class.getClassLoader(),
			new Class<?>[] {ObjectFieldLocalService.class},
			(proxy, method, args) -> {
				String name = method.getName();

				if (name.equals("fetchObjectField")) {
					if ((Long)args[0] == _OBJECT_FIELD_ID) {
						return _objectField;
					}

					return null;
				}

				if (name.equals("getObjectFields")) {
					return Collections.singletonList(_objectField);
				}

				throw new UnsupportedOperationException(name);
			});

}