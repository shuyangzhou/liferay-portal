/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.dashboard.document.library.internal.item.filter;

import com.liferay.content.dashboard.document.library.internal.constants.ContentDashboardConstants;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemBuilder;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemListBuilder;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.search.filter.Filter;
import com.liferay.portal.kernel.search.filter.TermsFilter;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Portal;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Locale;

/**
 * @author Mikel Lorza
 */
public class FileAspectRatioContentDashboardItemFilter
	extends BaseContentDashboardItemFilter {

	public FileAspectRatioContentDashboardItemFilter(
		HttpServletRequest httpServletRequest, Language language,
		Portal portal) {

		super(httpServletRequest, language, portal);
	}

	@Override
	public DropdownItem getDropdownItem() {
		return DropdownItemBuilder.setDropdownItems(
			DropdownItemListBuilder.add(
				_getDropdownItem(ContentDashboardConstants.AspectRatio.WIDE)
			).add(
				_getDropdownItem(ContentDashboardConstants.AspectRatio.TALL)
			).add(
				_getDropdownItem(ContentDashboardConstants.AspectRatio.SQUARE)
			).build()
		).setLabel(
			language.get(httpServletRequest, "content-dashboard-aspect-ratio")
		).setType(
			"contextual"
		).build();
	}

	@Override
	public Filter getFilter() {
		List<String> parameterValues = getParameterValues();

		if (ListUtil.isEmpty(parameterValues)) {
			return null;
		}

		TermsFilter termsFilter = new TermsFilter("aspectRatio");

		if (ListUtil.isEmpty(parameterValues)) {
			return termsFilter;
		}

		ContentDashboardConstants.AspectRatio aspectRatio =
			ContentDashboardConstants.AspectRatio.parse(parameterValues.get(0));

		if (aspectRatio != null) {
			termsFilter.addValue(aspectRatio.getType());
		}

		return termsFilter;
	}

	@Override
	public String getLabel(Locale locale) {
		return language.get(locale, "filter-by-aspect-ratio");
	}

	@Override
	public String getName() {
		return "aspect-ratio";
	}

	@Override
	public String getParameterLabel(Locale locale) {
		return language.get(locale, "content-dashboard-aspect-ratio");
	}

	@Override
	public String getParameterName() {
		return "aspectRatio";
	}

	private DropdownItem _getDropdownItem(
		ContentDashboardConstants.AspectRatio aspectRatio) {

		return getDropdownItem(
			language.get(httpServletRequest, aspectRatio.getType()),
			aspectRatio.getType());
	}

}