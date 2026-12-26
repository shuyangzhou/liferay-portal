/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.discount.internal.validator;

import com.liferay.commerce.context.CommerceContext;
import com.liferay.commerce.discount.model.CommerceDiscount;
import com.liferay.commerce.discount.model.CommerceDiscountOrderTypeRel;
import com.liferay.commerce.discount.service.CommerceDiscountLocalService;
import com.liferay.commerce.discount.service.CommerceDiscountOrderTypeRelLocalService;
import com.liferay.commerce.discount.validator.CommerceDiscountValidator;
import com.liferay.commerce.discount.validator.CommerceDiscountValidatorResult;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.util.CommerceUtil;
import com.liferay.portal.kernel.exception.PortalException;

import java.util.List;

/**
 * @author Riccardo Alberti
 */
public class QualifiersCommerceDiscountValidator
	implements CommerceDiscountValidator {

	public static final String KEY = "qualifiers";

	public QualifiersCommerceDiscountValidator(
		CommerceDiscountLocalService commerceDiscountLocalService,
		CommerceDiscountOrderTypeRelLocalService
			commerceDiscountOrderTypeRelLocalService) {

		_commerceDiscountLocalService = commerceDiscountLocalService;
		_commerceDiscountOrderTypeRelLocalService =
			commerceDiscountOrderTypeRelLocalService;
	}

	@Override
	public CommerceDiscountValidatorResult validate(
			CommerceContext commerceContext, CommerceDiscount commerceDiscount)
		throws PortalException {

		int validCommerceDiscountsCount =
			_commerceDiscountLocalService.getValidCommerceDiscountsCount(
				CommerceUtil.getCommerceAccountId(commerceContext),
				commerceContext.getCommerceAccountGroupIds(),
				commerceContext.getCommerceChannelId(),
				commerceDiscount.getCommerceDiscountId());

		if ((validCommerceDiscountsCount == 0) ||
			!_isValidCommerceOrderType(
				commerceDiscount.getCommerceDiscountId(),
				commerceContext.getCommerceOrder())) {

			return new CommerceDiscountValidatorResult(
				commerceDiscount.getCommerceDiscountId(), false,
				"the-account-is-not-qualified-to-use-the-discount");
		}

		return new CommerceDiscountValidatorResult(true);
	}

	private boolean _isValidCommerceOrderType(
		long commerceDiscountId, CommerceOrder commerceOrder) {

		List<CommerceDiscountOrderTypeRel> commerceDiscountOrderTypeRels =
			_commerceDiscountOrderTypeRelLocalService.
				getCommerceDiscountOrderTypeRels(commerceDiscountId);

		if (commerceDiscountOrderTypeRels.isEmpty()) {
			return true;
		}

		for (CommerceDiscountOrderTypeRel commerceDiscountOrderTypeRel :
				commerceDiscountOrderTypeRels) {

			if (commerceDiscountOrderTypeRel.getCommerceOrderTypeId() ==
					commerceOrder.getCommerceOrderTypeId()) {

				return true;
			}
		}

		return false;
	}

	private final CommerceDiscountLocalService _commerceDiscountLocalService;
	private final CommerceDiscountOrderTypeRelLocalService
		_commerceDiscountOrderTypeRelLocalService;

}