/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.security.ldap.internal.exportimport;

import com.liferay.expando.kernel.model.ExpandoBridge;
import com.liferay.expando.kernel.model.ExpandoColumnConstants;
import com.liferay.expando.util.ExpandoConverterUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.model.impl.ContactImpl;
import com.liferay.portal.model.impl.UserImpl;
import com.liferay.portal.security.ldap.exportimport.Modifications;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.Serializable;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.naming.directory.Attribute;
import javax.naming.directory.ModificationItem;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class DefaultPortalToLDAPConverterTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetLDAPContactModifications() throws Exception {
		Date date = RandomTestUtil.nextDate();

		_testGetLDAPContactModifications(
			Collections.singletonList(
				ExpandoConverterUtil.getStringFromAttribute(
					ExpandoColumnConstants.DATE, date)),
			ExpandoColumnConstants.DATE_ARRAY, new Date[] {date});

		_testGetLDAPContactModifications(
			Arrays.asList("1", "2"), ExpandoColumnConstants.INTEGER_ARRAY,
			new int[] {1, 2});
		_testGetLDAPContactModifications(
			Arrays.asList("red", "blue"), ExpandoColumnConstants.STRING_ARRAY,
			new String[] {"red", StringPool.BLANK, "blue"});
	}

	@Test
	public void testGetLDAPUserModifications() throws Exception {
		String fullName = RandomTestUtil.randomString();

		User user = new UserImpl() {

			@Override
			public ExpandoBridge getExpandoBridge() {
				return null;
			}

			@Override
			public String getFullName() {
				return fullName;
			}

		};

		String emailAddress = RandomTestUtil.randomString();

		user.setEmailAddress(emailAddress);

		int status = RandomTestUtil.randomInt();

		user.setStatus(status);

		Properties userMappings = new Properties();

		userMappings.put("emailAddress", "mail");
		userMappings.put("fullName", "cn");
		userMappings.put("status", "status");
		userMappings.put("unknown", RandomTestUtil.randomString());

		Modifications modifications =
			_defaultPortalToLDAPConverter.getLDAPUserModifications(
				user, null, userMappings, new Properties());

		Map<String, Object> values = new HashMap<>();

		for (ModificationItem modificationItem : modifications.getItems()) {
			Attribute attribute = modificationItem.getAttribute();

			values.put(attribute.getID(), attribute.get());
		}

		Assert.assertEquals(
			HashMapBuilder.<String, Object>put(
				"cn", fullName
			).put(
				"mail", emailAddress
			).put(
				"status", String.valueOf(status)
			).build(),
			values);
	}

	private void _testGetLDAPContactModifications(
			List<String> attributeValues, int expandoAttributeType,
			Serializable expandoAttributeValue)
		throws Exception {

		String expandoAttributeName = RandomTestUtil.randomString();
		ExpandoBridge expandoBridge = Mockito.mock(ExpandoBridge.class);

		Mockito.when(
			expandoBridge.getAttributeType(expandoAttributeName)
		).thenReturn(
			expandoAttributeType
		);

		Properties contactExpandoMappings = new Properties();

		contactExpandoMappings.put(
			expandoAttributeName, RandomTestUtil.randomString());

		Modifications modifications =
			_defaultPortalToLDAPConverter.getLDAPContactModifications(
				new ContactImpl() {

					@Override
					public ExpandoBridge getExpandoBridge() {
						return expandoBridge;
					}

				},
				Collections.singletonMap(
					expandoAttributeName, expandoAttributeValue),
				new Properties(), contactExpandoMappings);

		ModificationItem[] modificationItems = modifications.getItems();

		Attribute attribute = modificationItems[0].getAttribute();

		Assert.assertEquals(
			attributeValues, Collections.list(attribute.getAll()));
	}

	private final DefaultPortalToLDAPConverter _defaultPortalToLDAPConverter =
		new DefaultPortalToLDAPConverter();

}