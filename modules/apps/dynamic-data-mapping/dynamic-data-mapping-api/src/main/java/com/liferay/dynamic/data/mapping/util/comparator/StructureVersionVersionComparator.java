/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.document.library.kernel.util.comparator.VersionNumberComparator;
import com.liferay.dynamic.data.mapping.model.DDMStructureVersion;

import java.util.Comparator;

/**
 * @author Marcellus Tavares
 */
public class StructureVersionVersionComparator
	implements Comparator<DDMStructureVersion> {

	public StructureVersionVersionComparator() {
		this(false);
	}

	public StructureVersionVersionComparator(boolean ascending) {
		_versionNumberComparator = new VersionNumberComparator(ascending);
	}

	@Override
	public int compare(
		DDMStructureVersion structureVersion1,
		DDMStructureVersion structureVersion2) {

		return _versionNumberComparator.compare(
			structureVersion1.getVersion(), structureVersion2.getVersion());
	}

	public boolean isAscending() {
		return _versionNumberComparator.isAscending();
	}

	private final VersionNumberComparator _versionNumberComparator;

}