/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.web.internal.search;

import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.model.JournalFolder;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.dao.search.EmptyOnClickRowChecker;
import com.liferay.portal.kernel.dao.search.ResultRow;
import com.liferay.portal.kernel.portlet.LiferayPortletResponse;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Sergio González
 */
public class EntriesChecker extends EmptyOnClickRowChecker {

	public EntriesChecker(LiferayPortletResponse liferayPortletResponse) {
		super(liferayPortletResponse);
	}

	@Override
	public String getAllRowsCheckBox(HttpServletRequest httpServletRequest) {
		return null;
	}

	@Override
	public String getRowCheckBox(
		HttpServletRequest httpServletRequest, ResultRow resultRow) {

		String name = JournalFolder.class.getSimpleName();
		Object object = resultRow.getObject();

		if (object instanceof JournalArticle) {
			name = JournalArticle.class.getSimpleName();
		}

		return getRowCheckBox(
			httpServletRequest, isChecked(object), isDisabled(object),
			getRowIds() + name, resultRow.getPrimaryKey(), StringPool.BLANK,
			StringPool.BLANK, StringPool.BLANK);
	}

}