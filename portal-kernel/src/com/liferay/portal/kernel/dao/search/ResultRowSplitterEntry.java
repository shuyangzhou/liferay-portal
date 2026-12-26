/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.dao.search;

import java.util.List;

/**
 * @author Eudaldo Alonso
 */
public class ResultRowSplitterEntry {

	public ResultRowSplitterEntry(String title, List<ResultRow> resultRows) {
		_title = title;
		_resultRows = resultRows;
	}

	public List<ResultRow> getResultRows() {
		return _resultRows;
	}

	public String getTitle() {
		return _title;
	}

	private final List<ResultRow> _resultRows;
	private final String _title;

}