/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.price.list.internal.util;

import com.liferay.commerce.constants.CommercePriceConstants;
import com.liferay.commerce.price.list.exception.CommercePriceListMaxPriceValueException;
import com.liferay.commerce.price.list.exception.CommercePriceListMinPriceValueException;
import com.liferay.portal.kernel.exception.PortalException;

import java.math.BigDecimal;

/**
 * @author Shuyang Zhou
 */
public class CommercePriceValueUtil {

	public static void validatePrices(BigDecimal... prices)
		throws PortalException {

		for (BigDecimal price : prices) {
			if (price == null) {
				continue;
			}

			if (price.compareTo(_PRICE_VALUE_MAX) > 0) {
				throw new CommercePriceListMaxPriceValueException();
			}

			if (price.compareTo(_PRICE_VALUE_MIN) < 0) {
				throw new CommercePriceListMinPriceValueException();
			}
		}
	}

	private static final BigDecimal _PRICE_VALUE_MAX = new BigDecimal(
		CommercePriceConstants.PRICE_VALUE_MAX);

	private static final BigDecimal _PRICE_VALUE_MIN = new BigDecimal(
		CommercePriceConstants.PRICE_VALUE_MIN);

}