/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.document.library.kernel.util.comparator.VersionNumberComparator;
import com.liferay.dynamic.data.mapping.model.DDMFormInstanceVersion;

import java.util.Comparator;

/**
 * @author Leonardo Barros
 */
public class FormInstanceVersionVersionComparator
	implements Comparator<DDMFormInstanceVersion> {

	public FormInstanceVersionVersionComparator() {
		this(false);
	}

	public FormInstanceVersionVersionComparator(boolean ascending) {
		_versionNumberComparator = new VersionNumberComparator(ascending);
	}

	@Override
	public int compare(
		DDMFormInstanceVersion ddmFormInstanceVersion1,
		DDMFormInstanceVersion ddmFormInstanceVersion2) {

		return _versionNumberComparator.compare(
			ddmFormInstanceVersion1.getVersion(),
			ddmFormInstanceVersion2.getVersion());
	}

	public boolean isAscending() {
		return _versionNumberComparator.isAscending();
	}

	private final VersionNumberComparator _versionNumberComparator;

}