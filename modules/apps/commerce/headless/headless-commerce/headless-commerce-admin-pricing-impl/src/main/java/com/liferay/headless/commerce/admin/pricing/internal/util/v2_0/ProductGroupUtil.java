/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.pricing.internal.util.v2_0;

import com.liferay.commerce.pricing.model.CommercePricingClass;
import com.liferay.commerce.pricing.service.CommercePricingClassLocalService;
import com.liferay.petra.string.CharPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * @author Shuyang Zhou
 */
public class ProductGroupUtil {

	public static <T> List<T> filterRelsByTitle(
			Function<T, Long> commercePricingClassIdFunction,
			CommercePricingClassLocalService commercePricingClassLocalService,
			Locale locale, List<T> rels, String search)
		throws PortalException {

		List<T> filteredRels = new ArrayList<>();

		String[] keywords = StringUtil.split(
			StringUtil.removeChar(
				StringUtil.toLowerCase(search), CharPool.QUOTE),
			CharPool.SPACE);

		for (T rel : rels) {
			CommercePricingClass commercePricingClass =
				commercePricingClassLocalService.getCommercePricingClass(
					commercePricingClassIdFunction.apply(rel));

			String title = StringUtil.toLowerCase(
				commercePricingClass.getTitle(locale));

			if (!_hasKeyword(keywords, title)) {
				continue;
			}

			filteredRels.add(rel);
		}

		return filteredRels;
	}

	private static boolean _hasKeyword(String[] keywords, String title) {
		for (String keyword : keywords) {
			if (!keyword.isEmpty() && title.contains(keyword)) {
				return true;
			}
		}

		return false;
	}

}