/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.metrics.rest.internal.dto.v1_0.util;

import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.LocaleThreadLocal;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.search.document.Document;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.workflow.metrics.rest.dto.v1_0.Task;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class TaskUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_defaultLocale = LocaleThreadLocal.getDefaultLocale();

		LocaleThreadLocal.setDefaultLocale(LocaleUtil.US);

		LanguageUtil languageUtil = new LanguageUtil();

		languageUtil.setLanguage(
			(Language)ProxyUtil.newProxyInstance(
				TaskUtilTest.class.getClassLoader(),
				new Class<?>[] {Language.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("isAvailableLocale")) {
						return true;
					}

					return null;
				}));
	}

	@After
	public void tearDown() {
		LocaleThreadLocal.setDefaultLocale(_defaultLocale);
	}

	@Test
	public void testToTask() {
		Document document = new Document();

		document.setFieldValues(
			"assetTitle_en_US", Collections.singletonList("Title"));
		document.setFieldValues(
			"assetTitle_en_US_sortable",
			Collections.singletonList(RandomTestUtil.randomString()));
		document.setFieldValues(
			"assetType_en_US", Collections.singletonList("Type"));

		Task task = TaskUtil.toTask(
			document, null, LocaleUtil.US, null, null, null);

		Assert.assertEquals("Title", task.getAssetTitle());

		Map<String, String> assetTitleMap = task.getAssetTitle_i18n();

		Assert.assertEquals("Title", assetTitleMap.get("en-US"));
		Assert.assertEquals(assetTitleMap.toString(), 1, assetTitleMap.size());

		Assert.assertEquals("Type", task.getAssetType());
	}

	private Locale _defaultLocale;

}