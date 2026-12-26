/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.dynamic.data.mapping.model.DDMFormInstance;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * @author Rafael Praxedes
 */
public class DDMFormInstanceModifiedDateComparator
	extends StagedModelModifiedDateComparator<DDMFormInstance> {

	public DDMFormInstanceModifiedDateComparator() {
		this(false);
	}

	public DDMFormInstanceModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(
		DDMFormInstance ddmFormInstance1, DDMFormInstance ddmFormInstance2) {

		int value = DateUtil.compareTo(
			ddmFormInstance1.getModifiedDate(),
			ddmFormInstance2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				ddmFormInstance1.getFormInstanceId(),
				ddmFormInstance2.getFormInstanceId());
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
		"DDMFormInstance.modifiedDate ASC, DDMFormInstance.formInstanceId ASC";

	private static final String _ORDER_BY_DESC =
		"DDMFormInstance.modifiedDate DESC, DDMFormInstance.formInstanceId " +
			"DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "formInstanceId"
	};

}