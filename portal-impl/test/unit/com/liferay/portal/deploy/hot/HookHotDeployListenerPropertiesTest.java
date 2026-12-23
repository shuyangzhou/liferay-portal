/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.deploy.hot;

import com.liferay.petra.string.CharPool;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.PropsValues;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

/**
 * @author Dante Wang
 */
public class HookHotDeployListenerPropertiesTest {

	@ClassRule
	public static LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testPropsValuesProperties() throws Exception {
		String[] propsKeysEvents = ReflectionTestUtil.getFieldValue(
			HookHotDeployListener.class, "_PROPS_KEYS_EVENTS");

		for (Field field : HookHotDeployListener.class.getDeclaredFields()) {
			String fieldName = field.getName();

			if (!fieldName.startsWith("_PROPS_VALUES_") ||
				fieldName.equals("_PROPS_VALUES_OBSOLETE")) {

				continue;
			}

			field.setAccessible(true);

			for (String propertyName : (String[])field.get(null)) {
				String propsValuesFieldName = StringUtil.replace(
					StringUtil.toUpperCase(propertyName), CharPool.PERIOD,
					CharPool.UNDERLINE);

				Field propsValuesField = PropsValues.class.getField(
					propsValuesFieldName);

				Assert.assertTrue(
					ArrayUtil.contains(propsKeysEvents, propertyName) ||
					!Modifier.isFinal(propsValuesField.getModifiers()));
			}
		}
	}

	@Test
	public void testSupportedProperties() {
		List<String> obsoleteProperties = new ArrayList<>();

		for (String supportedProperty :
				HookHotDeployListener.SUPPORTED_PROPERTIES) {

			String propertyName = supportedProperty;

			int index = propertyName.indexOf(".*");

			if (index > 0) {
				propertyName = propertyName.substring(0, index);
			}

			String fieldName = StringUtil.replace(
				StringUtil.toUpperCase(propertyName), CharPool.PERIOD,
				CharPool.UNDERLINE);

			try {
				HookHotDeployListener.class.getField(fieldName);
			}
			catch (NoSuchFieldException noSuchFieldException) {
				obsoleteProperties.add(supportedProperty);
			}
		}

		Assert.assertTrue(
			obsoleteProperties.toString(), obsoleteProperties.isEmpty());
	}

}