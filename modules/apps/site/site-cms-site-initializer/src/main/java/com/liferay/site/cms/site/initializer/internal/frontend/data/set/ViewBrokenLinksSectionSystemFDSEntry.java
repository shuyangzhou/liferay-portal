/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.frontend.data.set;

import com.liferay.frontend.data.set.SystemFDSEntry;
import com.liferay.site.cms.site.initializer.internal.constants.CMSSiteInitializerFDSNames;

import org.osgi.service.component.annotations.Component;

/**
 * @author Jürgen Kappler
 */
@Component(
	property = "frontend.data.set.name=" + CMSSiteInitializerFDSNames.BROKEN_LINKS_SECTION,
	service = SystemFDSEntry.class
)
public class ViewBrokenLinksSectionSystemFDSEntry
	extends BaseDashboardSectionSystemFDSEntry {

	@Override
	public String getDescription() {
		return "CMS Broken Links Section";
	}

	@Override
	public String getName() {
		return CMSSiteInitializerFDSNames.BROKEN_LINKS_SECTION;
	}

	@Override
	public String getPropsTransformer() {
		return "{BrokenLinksFDSPropsTransformer} from " +
			"site-cms-site-initializer";
	}

	@Override
	public String getRESTEndpoint() {
		return "/v1.0/broken-link-assets";
	}

	@Override
	public String getRESTSchema() {
		return "BrokenLinkAsset";
	}

	@Override
	public String getSymbol() {
		return "link";
	}

	@Override
	public String getTitle() {
		return "Broken Links Section";
	}

}