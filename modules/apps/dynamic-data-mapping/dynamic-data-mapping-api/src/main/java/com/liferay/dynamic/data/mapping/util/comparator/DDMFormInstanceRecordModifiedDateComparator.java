/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.dynamic.data.mapping.model.DDMFormInstanceRecord;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * @author Leonardo Barros
 */
public class DDMFormInstanceRecordModifiedDateComparator
	extends StagedModelModifiedDateComparator<DDMFormInstanceRecord> {

	public DDMFormInstanceRecordModifiedDateComparator() {
		this(false);
	}

	public DDMFormInstanceRecordModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(
		DDMFormInstanceRecord ddmFormInstanceRecord1,
		DDMFormInstanceRecord ddmFormInstanceRecord2) {

		int value = DateUtil.compareTo(
			ddmFormInstanceRecord1.getModifiedDate(),
			ddmFormInstanceRecord2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				ddmFormInstanceRecord1.getFormInstanceRecordId(),
				ddmFormInstanceRecord2.getFormInstanceRecordId());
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
		"DDMFormInstanceRecord.modifiedDate ASC, " +
			"DDMFormInstanceRecord.formInstanceRecordId ASC";

	private static final String _ORDER_BY_DESC =
		"DDMFormInstanceRecord.modifiedDate DESC, " +
			"DDMFormInstanceRecord.formInstanceRecordId DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "formInstanceRecordId"
	};

}