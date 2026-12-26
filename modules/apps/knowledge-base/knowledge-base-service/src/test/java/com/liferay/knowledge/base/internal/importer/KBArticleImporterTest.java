/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.importer;

import com.liferay.knowledge.base.constants.KBArticleConstants;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class KBArticleImporterTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetKBArchiveResourcePriority() {
		Assert.assertEquals(
			5.0, _getKBArchiveResourcePriority("05-a.markdown"), 0);
		Assert.assertEquals(5.0, _getKBArchiveResourcePriority("05-x"), 0);
		Assert.assertEquals(
			5.0, _getKBArchiveResourcePriority("x/05-a.markdown"), 0);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				KBArticleImporter.class.getName(), LoggerTestUtil.WARN)) {

			Assert.assertEquals(
				KBArticleConstants.DEFAULT_PRIORITY,
				_getKBArchiveResourcePriority("/"), 0);
			Assert.assertEquals(
				KBArticleConstants.DEFAULT_PRIORITY,
				_getKBArchiveResourcePriority("a.markdown"), 0);
			Assert.assertEquals(
				KBArticleConstants.DEFAULT_PRIORITY,
				_getKBArchiveResourcePriority("x/a.markdown"), 0);

			List<LogEntry> logEntries = logCapture.getLogEntries();

			Assert.assertEquals(logEntries.toString(), 0, logEntries.size());
		}
	}

	private double _getKBArchiveResourcePriority(String name) {
		KBArchive.Resource kbArchiveResource = () -> name;

		return ReflectionTestUtil.invoke(
			new KBArticleImporter(null, null, null, null, null),
			"_getKBArchiveResourcePriority",
			new Class<?>[] {KBArchive.Resource.class}, kbArchiveResource);
	}

}