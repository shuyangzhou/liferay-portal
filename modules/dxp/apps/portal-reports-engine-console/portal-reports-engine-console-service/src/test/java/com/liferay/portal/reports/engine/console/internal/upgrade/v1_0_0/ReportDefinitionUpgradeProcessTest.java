/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.reports.engine.console.internal.upgrade.v1_0_0;

import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ReportDefinitionUpgradeProcessTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@BeforeClass
	public static void setUpClass() {
		JSONFactoryUtil jsonFactoryUtil = new JSONFactoryUtil();

		jsonFactoryUtil.setJSONFactory(new JSONFactoryImpl());
	}

	@Test
	public void testUpdateReportParameters() {
		Assert.assertEquals(
			JSONUtil.putAll(
				JSONUtil.put(
					"key", "a"
				).put(
					"type", "text"
				).put(
					"value", ""
				),
				JSONUtil.put(
					"key", "b"
				).put(
					"type", "text"
				).put(
					"value", "c=d"
				)
			).toString(),
			ReflectionTestUtil.invoke(
				new ReportDefinitionUpgradeProcess(), "_updateReportParameters",
				new Class<?>[] {String.class}, "a==text,b=c=d=text"));
	}

}