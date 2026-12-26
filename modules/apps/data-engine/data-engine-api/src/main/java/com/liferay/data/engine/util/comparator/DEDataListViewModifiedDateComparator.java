/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.data.engine.util.comparator;

import com.liferay.data.engine.model.DEDataListView;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * @author Gabriel Albuquerque
 */
public class DEDataListViewModifiedDateComparator
	extends StagedModelModifiedDateComparator<DEDataListView> {

	public DEDataListViewModifiedDateComparator() {
		this(false);
	}

	public DEDataListViewModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(
		DEDataListView deDataListView1, DEDataListView deDataListView2) {

		int value = DateUtil.compareTo(
			deDataListView1.getModifiedDate(),
			deDataListView2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				deDataListView1.getDeDataListViewId(),
				deDataListView2.getDeDataListViewId());
		}

		if (isAscending()) {
			return value;
		}

		return -value;
	}

	@Override
	public String getOrderBy() {
		if (isAscending()) {
			return _ORDER_BY_ASC;
		}

		return _ORDER_BY_DESC;
	}

	@Override
	public String[] getOrderByFields() {
		return _ORDER_BY_FIELDS;
	}

	private static final String _ORDER_BY_ASC =
		"DEDataListView.modifiedDate ASC, DEDataListView.deDataListViewId ASC";

	private static final String _ORDER_BY_DESC =
		"DEDataListView.modifiedDate DESC, DEDataListView.deDataListViewId " +
			"DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "deDataListViewId"
	};

}