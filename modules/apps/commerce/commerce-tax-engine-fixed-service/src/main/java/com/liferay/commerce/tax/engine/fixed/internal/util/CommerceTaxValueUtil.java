/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.tax.engine.fixed.internal.util;

import com.liferay.commerce.tax.CommerceTaxCalculateRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author Shuyang Zhou
 */
public class CommerceTaxValueUtil {

	public static BigDecimal getTaxValue(
		CommerceTaxCalculateRequest commerceTaxCalculateRequest, double rate) {

		BigDecimal rateBigDecimal = BigDecimal.valueOf(rate);

		if (!commerceTaxCalculateRequest.isPercentage()) {
			return rateBigDecimal;
		}

		BigDecimal denominator = _ONE_HUNDRED;

		if (commerceTaxCalculateRequest.isIncludeTax()) {
			denominator = _ONE_HUNDRED.add(rateBigDecimal);
		}

		BigDecimal price = commerceTaxCalculateRequest.getPrice();

		BigDecimal taxValue = price.multiply(rateBigDecimal);

		return taxValue.divide(denominator, _SCALE, RoundingMode.HALF_EVEN);
	}

	private static final BigDecimal _ONE_HUNDRED = BigDecimal.valueOf(100);

	private static final int _SCALE = 10;

}