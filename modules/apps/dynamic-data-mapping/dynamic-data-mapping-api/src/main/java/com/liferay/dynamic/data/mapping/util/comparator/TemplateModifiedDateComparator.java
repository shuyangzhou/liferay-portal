/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.dynamic.data.mapping.model.DDMTemplate;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * @author Eduardo García
 */
public class TemplateModifiedDateComparator
	extends StagedModelModifiedDateComparator<DDMTemplate> {

	public TemplateModifiedDateComparator() {
		this(false);
	}

	public TemplateModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(DDMTemplate ddmTemplate1, DDMTemplate ddmTemplate2) {
		int value = DateUtil.compareTo(
			ddmTemplate1.getModifiedDate(), ddmTemplate2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				ddmTemplate1.getTemplateId(), ddmTemplate2.getTemplateId());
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
		"DDMTemplate.modifiedDate ASC, DDMTemplate.templateId ASC";

	private static final String _ORDER_BY_DESC =
		"DDMTemplate.modifiedDate DESC, DDMTemplate.templateId DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "templateId"
	};

}