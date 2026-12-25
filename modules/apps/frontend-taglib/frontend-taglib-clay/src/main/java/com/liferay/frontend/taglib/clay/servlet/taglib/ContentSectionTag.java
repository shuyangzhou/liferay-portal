/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.taglib.clay.servlet.taglib;

import com.liferay.frontend.taglib.clay.internal.servlet.taglib.BaseContainerTag;

import java.util.Set;

/**
 * @author Chema Balsas
 */
public class ContentSectionTag extends BaseContainerTag {

	@Override
	protected String processCssClasses(Set<String> cssClasses) {
		cssClasses.add("autofit-section");

		return super.processCssClasses(cssClasses);
	}

}