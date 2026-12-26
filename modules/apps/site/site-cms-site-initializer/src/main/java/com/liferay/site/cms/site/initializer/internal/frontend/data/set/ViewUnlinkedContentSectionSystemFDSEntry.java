/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.frontend.data.set;

import com.liferay.frontend.data.set.SystemFDSEntry;
import com.liferay.site.cms.site.initializer.internal.constants.CMSSiteInitializerFDSNames;

import org.osgi.service.component.annotations.Component;

/**
 * @author Mikel Lorza
 */
@Component(
	property = "frontend.data.set.name=" + CMSSiteInitializerFDSNames.UNLINKED_CONTENT_SECTION,
	service = SystemFDSEntry.class
)
public class ViewUnlinkedContentSectionSystemFDSEntry
	extends BaseDashboardSectionSystemFDSEntry {

	@Override
	public String getDescription() {
		return "CMS Unlinked Content Section";
	}

	@Override
	public String getName() {
		return CMSSiteInitializerFDSNames.UNLINKED_CONTENT_SECTION;
	}

	@Override
	public String getPropsTransformer() {
		return "{UnlinkedContentFDSPropsTransformer} from " +
			"site-cms-site-initializer";
	}

	@Override
	public String getRESTEndpoint() {
		return "/v1.0/unlinked-assets";
	}

	@Override
	public String getRESTSchema() {
		return "UnlinkedAsset";
	}

	@Override
	public String getSymbol() {
		return "chain-broken";
	}

	@Override
	public String getTitle() {
		return "Unlinked Content Section";
	}

}