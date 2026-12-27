/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.data.set.sample.web.internal.fragment.renderer;

import com.liferay.fragment.renderer.FragmentRenderer;

import java.util.Locale;

import org.osgi.service.component.annotations.Component;

/**
 * @author Marko Cikos
 */
@Component(service = FragmentRenderer.class)
public class AdvancedFiltersFDSFragmentRenderer
	extends BaseFDSFragmentRenderer {

	@Override
	public String getIcon() {
		return "filter";
	}

	@Override
	public String getKey() {
		return "advanced-filters-fds-sample";
	}

	@Override
	public String getLabel(Locale locale) {
		return "Advanced FDS Filters";
	}

	@Override
	protected String getModule() {
		return "{AdvancedFilters} from frontend-data-set-sample-web";
	}

}