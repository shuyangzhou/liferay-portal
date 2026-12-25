/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.lists.util.comparator;

import com.liferay.dynamic.data.lists.model.DDLRecordSet;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * Used to order record sets according to their modified date during search
 * operations. The order can be ascending or descending and is defined by the
 * value specified in the class constructor.
 *
 * @author Rafael Praxedes
 * @see    com.liferay.dynamic.data.lists.service.DDLRecordSetService#search(
 *         long, long, String, int, int, int, OrderByComparator)
 */
public class DDLRecordSetModifiedDateComparator
	extends StagedModelModifiedDateComparator<DDLRecordSet> {

	public DDLRecordSetModifiedDateComparator() {
		this(false);
	}

	public DDLRecordSetModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(DDLRecordSet ddlRecordSet1, DDLRecordSet ddlRecordSet2) {
		int value = DateUtil.compareTo(
			ddlRecordSet1.getModifiedDate(), ddlRecordSet2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				ddlRecordSet1.getRecordSetId(), ddlRecordSet2.getRecordSetId());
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
		"DDLRecordSet.modifiedDate ASC, DDLRecordSet.recordSetId ASC";

	private static final String _ORDER_BY_DESC =
		"DDLRecordSet.modifiedDate DESC, DDLRecordSet.recordSetId DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "recordSetId"
	};

}