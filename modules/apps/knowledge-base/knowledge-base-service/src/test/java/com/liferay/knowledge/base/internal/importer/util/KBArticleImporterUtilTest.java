/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.importer.util;

import com.liferay.knowledge.base.configuration.KBGroupServiceConfiguration;
import com.liferay.knowledge.base.model.KBArticle;
import com.liferay.portal.configuration.module.configuration.ConfigurationProviderUtil;
import com.liferay.portal.kernel.settings.SettingsLocator;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class KBArticleImporterUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testAddImageFileEntryWithUnsupportedFileExtension()
		throws Exception {

		KBGroupServiceConfiguration kbGroupServiceConfiguration = Mockito.mock(
			KBGroupServiceConfiguration.class);

		Mockito.when(
			kbGroupServiceConfiguration.markdownImporterImageFileExtensions()
		).thenReturn(
			new String[] {".jpg"}
		);

		try (MockedStatic<ConfigurationProviderUtil>
				configurationProviderUtilMockedStatic = Mockito.mockStatic(
					ConfigurationProviderUtil.class);
			LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				KBArticleImporterUtil.class.getName(), LoggerTestUtil.OFF)) {

			configurationProviderUtilMockedStatic.when(
				() -> ConfigurationProviderUtil.getConfiguration(
					Mockito.eq(KBGroupServiceConfiguration.class),
					Mockito.any(SettingsLocator.class))
			).thenReturn(
				kbGroupServiceConfiguration
			);

			Assert.assertNull(
				KBArticleImporterUtil.addImageFileEntry(
					RandomTestUtil.randomString() + ".svg",
					RandomTestUtil.randomLong(), Mockito.mock(KBArticle.class),
					null, null));
		}
	}

}