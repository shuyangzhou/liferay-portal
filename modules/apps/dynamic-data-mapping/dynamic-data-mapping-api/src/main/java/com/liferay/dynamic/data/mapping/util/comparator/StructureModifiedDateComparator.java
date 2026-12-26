/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * @author Eduardo García
 */
public class StructureModifiedDateComparator
	extends StagedModelModifiedDateComparator<DDMStructure> {

	public StructureModifiedDateComparator() {
		this(false);
	}

	public StructureModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(DDMStructure ddmStructure1, DDMStructure ddmStructure2) {
		int value = DateUtil.compareTo(
			ddmStructure1.getModifiedDate(), ddmStructure2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				ddmStructure1.getStructureId(), ddmStructure2.getStructureId());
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
		"DDMStructure.modifiedDate ASC, DDMStructure.structureId ASC";

	private static final String _ORDER_BY_DESC =
		"DDMStructure.modifiedDate DESC, DDMStructure.structureId DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "structureId"
	};

}