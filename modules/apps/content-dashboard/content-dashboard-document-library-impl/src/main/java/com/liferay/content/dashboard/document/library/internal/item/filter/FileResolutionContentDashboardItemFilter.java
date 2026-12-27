/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.dashboard.document.library.internal.item.filter;

import com.liferay.content.dashboard.document.library.internal.constants.ContentDashboardConstants;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemBuilder;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemListBuilder;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.search.filter.Filter;
import com.liferay.portal.kernel.search.filter.TermsFilter;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.StringUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Locale;

/**
 * @author Mikel Lorza
 */
public class FileResolutionContentDashboardItemFilter
	extends BaseContentDashboardItemFilter {

	public FileResolutionContentDashboardItemFilter(
		HttpServletRequest httpServletRequest, Language language,
		Portal portal) {

		super(httpServletRequest, language, portal);
	}

	@Override
	public DropdownItem getDropdownItem() {
		return DropdownItemBuilder.setDropdownItems(
			DropdownItemListBuilder.add(
				_getDropdownItem(ContentDashboardConstants.Resolution.SMALL)
			).add(
				_getDropdownItem(ContentDashboardConstants.Resolution.MEDIUM)
			).add(
				_getDropdownItem(ContentDashboardConstants.Resolution.LARGE)
			).build()
		).setLabel(
			language.get(httpServletRequest, "resolution")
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

		TermsFilter termsFilter = new TermsFilter("resolution");

		if (ListUtil.isEmpty(parameterValues)) {
			return termsFilter;
		}

		ContentDashboardConstants.Resolution resolution =
			ContentDashboardConstants.Resolution.parse(parameterValues.get(0));

		if (resolution != null) {
			termsFilter.addValue(resolution.getType());
		}

		return termsFilter;
	}

	@Override
	public String getLabel(Locale locale) {
		return language.get(locale, "filter-by-resolution");
	}

	@Override
	public String getName() {
		return "resolution";
	}

	@Override
	public String getParameterLabel(Locale locale) {
		return language.get(locale, "resolution");
	}

	@Override
	public String getParameterName() {
		return "resolution";
	}

	private DropdownItem _getDropdownItem(
		ContentDashboardConstants.Resolution resolution) {

		return getDropdownItem(_getLabel(resolution), resolution.getType());
	}

	private String _getLabel(ContentDashboardConstants.Resolution resolution) {
		StringBundler sb = new StringBundler(5);

		sb.append(language.get(httpServletRequest, resolution.getType()));
		sb.append(StringPool.SPACE);
		sb.append(StringPool.OPEN_PARENTHESIS);

		if (resolution == ContentDashboardConstants.Resolution.LARGE) {
			sb.append(
				StringUtil.toLowerCase(
					language.format(
						httpServletRequest, "from-x",
						new Object[] {
							_getResolutionLabel(
								resolution.getStartLengthValue(),
								resolution.getStartWidthValue())
						})));
		}
		else if (resolution == ContentDashboardConstants.Resolution.MEDIUM) {
			sb.append(
				StringUtil.toLowerCase(
					language.format(
						httpServletRequest, "from-x-to-x",
						new Object[] {
							_getResolutionLabel(
								resolution.getStartLengthValue(),
								resolution.getStartWidthValue()),
							_getResolutionLabel(
								resolution.getEndLengthValue(),
								resolution.getEndWidthValue())
						})));
		}
		else if (resolution == ContentDashboardConstants.Resolution.SMALL) {
			sb.append(
				StringUtil.toLowerCase(
					language.format(
						httpServletRequest, "up-to-x",
						new Object[] {
							_getResolutionLabel(
								resolution.getEndLengthValue(),
								resolution.getEndWidthValue())
						})));
		}

		sb.append(StringPool.CLOSE_PARENTHESIS);

		return sb.toString();
	}

	private String _getResolutionLabel(long length, long width) {
		StringBundler sb = new StringBundler(3);

		sb.append(width);
		sb.append("x");
		sb.append(length);

		return sb.toString();
	}

}