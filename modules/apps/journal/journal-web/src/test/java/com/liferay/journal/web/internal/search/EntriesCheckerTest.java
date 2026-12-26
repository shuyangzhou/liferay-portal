/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.web.internal.search;

import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.model.JournalFolder;
import com.liferay.portal.kernel.dao.search.ResultRow;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.portlet.LiferayPortletResponse;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Jan Brychta
 */
public class EntriesCheckerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		LanguageUtil languageUtil = new LanguageUtil();

		languageUtil.setLanguage(Mockito.mock(Language.class));
	}

	@Test
	public void testGetRowCheckBox() {
		String primaryKey = String.valueOf(RandomTestUtil.randomLong());

		_testGetRowCheckBox(JournalArticle.class, primaryKey);
		_testGetRowCheckBox(JournalFolder.class, primaryKey);
	}

	private void _testGetRowCheckBox(Class<?> clazz, String primaryKey) {
		ResultRow resultRow = Mockito.mock(ResultRow.class);

		Mockito.when(
			resultRow.getObject()
		).thenReturn(
			Mockito.mock(clazz)
		);

		Mockito.when(
			resultRow.getPrimaryKey()
		).thenReturn(
			primaryKey
		);

		EntriesChecker entriesChecker = new EntriesChecker(
			Mockito.mock(LiferayPortletResponse.class));

		String rowCheckBox = entriesChecker.getRowCheckBox(
			Mockito.mock(HttpServletRequest.class), resultRow);

		Assert.assertTrue(
			rowCheckBox.contains(
				entriesChecker.getRowIds() + clazz.getSimpleName()));
	}

}