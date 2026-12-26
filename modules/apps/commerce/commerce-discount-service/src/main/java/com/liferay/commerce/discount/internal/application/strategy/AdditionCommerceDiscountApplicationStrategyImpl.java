/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.discount.internal.application.strategy;

import com.liferay.commerce.discount.application.strategy.CommerceDiscountApplicationStrategy;
import com.liferay.commerce.pricing.constants.CommercePricingConstants;
import com.liferay.portal.kernel.exception.PortalException;

import java.math.BigDecimal;

/**
 * @author Riccardo Alberti
 */
public class AdditionCommerceDiscountApplicationStrategyImpl
	implements CommerceDiscountApplicationStrategy {

	@Override
	public BigDecimal applyCommerceDiscounts(
			BigDecimal commercePrice, BigDecimal[] commerceDiscountLevels)
		throws PortalException {

		BigDecimal totalDiscount = BigDecimal.ZERO;

		for (BigDecimal commerceDiscountLevel : commerceDiscountLevels) {
			if (commerceDiscountLevel == null) {
				continue;
			}

			totalDiscount = totalDiscount.add(commerceDiscountLevel);
		}

		BigDecimal discountAmount = commercePrice.multiply(
			totalDiscount.min(_ONE_HUNDRED));

		discountAmount = discountAmount.divide(_ONE_HUNDRED);

		return commercePrice.subtract(discountAmount);
	}

	@Override
	public String getCommerceDiscountApplicationStrategyKey() {
		return CommercePricingConstants.DISCOUNT_ADDITION_METHOD;
	}

	private static final BigDecimal _ONE_HUNDRED = BigDecimal.valueOf(100);

}