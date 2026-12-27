/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.forms.util.comparator;

import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;
import com.liferay.portal.workflow.kaleo.forms.model.KaleoProcess;

/**
 * Orders Kaleo processes according to their modified dates during listing
 * operations. The order can be ascending or descending and is defined by the
 * value specified in the class constructor.
 *
 * @author Inácio Nery
 * @see    com.liferay.portal.workflow.kaleo.forms.service.KaleoProcessLocalService#getKaleoProcesses(
 *         long, int, int, OrderByComparator)
 */
public class KaleoProcessModifiedDateComparator
	extends StagedModelModifiedDateComparator<KaleoProcess> {

	public KaleoProcessModifiedDateComparator() {
		this(false);
	}

	public KaleoProcessModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(KaleoProcess kaleoProcess1, KaleoProcess kaleoProcess2) {
		int value = DateUtil.compareTo(
			kaleoProcess1.getModifiedDate(), kaleoProcess2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(
				kaleoProcess1.getKaleoProcessId(),
				kaleoProcess2.getKaleoProcessId());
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
		"KaleoProcess.modifiedDate ASC, KaleoProcess.kaleoProcessId ASC";

	private static final String _ORDER_BY_DESC =
		"KaleoProcess.modifiedDate DESC, KaleoProcess.kaleoProcessId DESC";

	private static final String[] _ORDER_BY_FIELDS = {
		"modifiedDate", "kaleoProcessId"
	};

}