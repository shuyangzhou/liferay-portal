/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.dynamic.data.mapping.model.DDMStructureLayout;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * @author Gabriel Albuquerque
 */
public class StructureLayoutModifiedDateComparator
	extends StagedModelModifiedDateComparator<DDMStructureLayout> {

	public StructureLayoutModifiedDateComparator() {
		this(false);
	}

	public StructureLayoutModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(
		DDMStructureLayout ddmStructureLayout1,
		DDMStructureLayout ddmStructureLayout2) {

		int value = DateUtil.compareTo(
			ddmStructureLayout1.getModifiedDate(),
			ddmStructureLayout2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				ddmStructureLayout1.getStructureLayoutId(),
				ddmStructureLayout2.getStructureLayoutId());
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
		"DDMStructureLayout.modifiedDate ASC, " +
			"DDMStructureLayout.structureLayoutId ASC";

	private static final String _ORDER_BY_DESC =
		"DDMStructureLayout.modifiedDate DESC, " +
			"DDMStructureLayout.structureLayoutId DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "structureLayoutId"
	};

}