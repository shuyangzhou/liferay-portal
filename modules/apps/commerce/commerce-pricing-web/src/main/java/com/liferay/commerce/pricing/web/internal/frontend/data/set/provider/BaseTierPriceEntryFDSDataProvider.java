/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.pricing.web.internal.frontend.data.set.provider;

import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.percentage.PercentageFormatter;
import com.liferay.commerce.price.list.model.CommerceTierPriceEntry;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.util.BigDecimalUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;

import java.text.Format;

import java.util.Locale;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseTierPriceEntryFDSDataProvider<T>
	implements FDSDataProvider<T> {

	protected String getDiscountLevels(
		CommerceCurrency commerceCurrency,
		CommerceTierPriceEntry commerceTierPriceEntry, Locale locale) {

		if (commerceTierPriceEntry.isDiscountDiscovery()) {
			return StringPool.BLANK;
		}

		return StringBundler.concat(
			_formatDiscountLevel(
				commerceCurrency, commerceTierPriceEntry.getDiscountLevel1(),
				locale),
			" - ",
			_formatDiscountLevel(
				commerceCurrency, commerceTierPriceEntry.getDiscountLevel2(),
				locale),
			" - ",
			_formatDiscountLevel(
				commerceCurrency, commerceTierPriceEntry.getDiscountLevel3(),
				locale),
			" - ",
			_formatDiscountLevel(
				commerceCurrency, commerceTierPriceEntry.getDiscountLevel4(),
				locale));
	}

	protected String getEndDate(
		CommerceTierPriceEntry commerceTierPriceEntry, Format dateTimeFormat) {

		if (commerceTierPriceEntry.getExpirationDate() == null) {
			return StringPool.BLANK;
		}

		return dateTimeFormat.format(
			commerceTierPriceEntry.getExpirationDate());
	}

	protected String getOverride(
		CommerceTierPriceEntry commerceTierPriceEntry,
		HttpServletRequest httpServletRequest, Language language) {

		if (commerceTierPriceEntry.isDiscountDiscovery()) {
			return language.get(httpServletRequest, "no");
		}

		return language.get(httpServletRequest, "yes");
	}

	protected String getStartDate(
		CommerceTierPriceEntry commerceTierPriceEntry, Format dateTimeFormat) {

		if (commerceTierPriceEntry.getDisplayDate() == null) {
			return StringPool.BLANK;
		}

		return dateTimeFormat.format(commerceTierPriceEntry.getDisplayDate());
	}

	@Reference
	protected PercentageFormatter percentageFormatter;

	private String _formatDiscountLevel(
		CommerceCurrency commerceCurrency, BigDecimal discountLevel,
		Locale locale) {

		return percentageFormatter.getLocalizedPercentage(
			locale, commerceCurrency.getMaxFractionDigits(),
			commerceCurrency.getMinFractionDigits(),
			BigDecimalUtil.get(discountLevel, BigDecimal.ZERO));
	}

}