/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.frontend.data.set;

import com.liferay.frontend.data.set.SystemFDSEntry;
import com.liferay.site.cms.site.initializer.internal.constants.CMSSiteInitializerFDSNames;

import org.osgi.service.component.annotations.Component;

/**
 * @author Veronica Gonzalez
 */
@Component(
	property = "frontend.data.set.name=" + CMSSiteInitializerFDSNames.MISSING_REQUIRED_FIELDS_SECTION,
	service = SystemFDSEntry.class
)
public class ViewMissingRequiredFieldsSectionSystemFDSEntry
	extends BaseDashboardSectionSystemFDSEntry {

	@Override
	public String getDescription() {
		return "CMS Missing Required Fields Section";
	}

	@Override
	public String getName() {
		return CMSSiteInitializerFDSNames.MISSING_REQUIRED_FIELDS_SECTION;
	}

	@Override
	public String getPropsTransformer() {
		return "{MissingRequiredFieldsFDSPropsTransformer} from " +
			"site-cms-site-initializer";
	}

	@Override
	public String getRESTEndpoint() {
		return "/v1.0/missing-required-fields-assets";
	}

	@Override
	public String getRESTSchema() {
		return "MissingRequiredFieldsAsset";
	}

	@Override
	public String getSymbol() {
		return "custom-field";
	}

	@Override
	public String getTitle() {
		return "Missing Required Fields Section";
	}

}