/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util.comparator;

import com.liferay.document.library.kernel.util.comparator.VersionNumberComparator;
import com.liferay.dynamic.data.mapping.model.DDMTemplateVersion;

import java.util.Comparator;

/**
 * @author Marcellus Tavares
 */
public class TemplateVersionVersionComparator
	implements Comparator<DDMTemplateVersion> {

	public TemplateVersionVersionComparator() {
		this(false);
	}

	public TemplateVersionVersionComparator(boolean ascending) {
		_versionNumberComparator = new VersionNumberComparator(ascending);
	}

	@Override
	public int compare(
		DDMTemplateVersion templateVersion1,
		DDMTemplateVersion templateVersion2) {

		return _versionNumberComparator.compare(
			templateVersion1.getVersion(), templateVersion2.getVersion());
	}

	public boolean isAscending() {
		return _versionNumberComparator.isAscending();
	}

	private final VersionNumberComparator _versionNumberComparator;

}