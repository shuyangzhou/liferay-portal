/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.lists.util.comparator;

import com.liferay.dynamic.data.lists.model.DDLRecord;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * Used to order records according to their modified dates during listing
 * operations. The order can be ascending or descending and is defined by the
 * value specified in the class constructor.
 *
 * @author Leonardo Barros
 * @see    com.liferay.dynamic.data.lists.service.DDLRecordLocalService#getRecords(
 *         long, int, int, int, OrderByComparator)
 */
public class DDLRecordModifiedDateComparator
	extends StagedModelModifiedDateComparator<DDLRecord> {

	public DDLRecordModifiedDateComparator() {
		this(false);
	}

	public DDLRecordModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(DDLRecord ddlRecord1, DDLRecord ddlRecord2) {
		int value = DateUtil.compareTo(
			ddlRecord1.getModifiedDate(), ddlRecord2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				ddlRecord1.getRecordId(), ddlRecord2.getRecordId());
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
		"DDLRecord.modifiedDate ASC, DDLRecord.recordId ASC";

	private static final String _ORDER_BY_DESC =
		"DDLRecord.modifiedDate DESC, DDLRecord.recordId DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "recordId"
	};

}