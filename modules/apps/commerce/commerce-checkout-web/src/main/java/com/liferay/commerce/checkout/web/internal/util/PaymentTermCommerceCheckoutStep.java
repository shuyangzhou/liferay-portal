/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.checkout.web.internal.util;

import com.liferay.commerce.constants.CommerceOrderActionKeys;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.util.CommerceCheckoutStep;
import com.liferay.portal.kernel.util.ParamUtil;

import jakarta.portlet.ActionRequest;

import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;

/**
 * @author Luca Pellizzon
 */
@Component(
	property = {
		"commerce.checkout.step.name=" + PaymentTermCommerceCheckoutStep.NAME,
		"commerce.checkout.step.order:Integer=50"
	},
	service = CommerceCheckoutStep.class
)
public class PaymentTermCommerceCheckoutStep
	extends BaseTermCommerceCheckoutStep {

	public static final String NAME = "payment-terms";

	@Override
	public String getName() {
		return NAME;
	}

	@Override
	protected String getActionKey() {
		return CommerceOrderActionKeys.MANAGE_COMMERCE_ORDER_PAYMENT_TERMS;
	}

	@Override
	protected String getJspPath() {
		return "/checkout_step/payment_term.jsp";
	}

	@Override
	protected boolean isActive(
			CommerceOrder commerceOrder, HttpServletRequest httpServletRequest,
			String languageId)
		throws Exception {

		return commerceCheckoutStepHttpHelper.
			isActivePaymentTermCommerceCheckoutStep(
				commerceOrder, httpServletRequest, languageId);
	}

	@Override
	protected CommerceOrder updateTermsAndConditions(
			ActionRequest actionRequest, CommerceOrder commerceOrder,
			String languageId)
		throws Exception {

		long paymentCommerceTermEntryId = ParamUtil.getLong(
			actionRequest, "paymentCommerceTermEntryId",
			commerceOrder.getPaymentCommerceTermEntryId());

		return commerceOrderLocalService.updateTermsAndConditions(
			commerceOrder.getCommerceOrderId(), 0, paymentCommerceTermEntryId,
			languageId);
	}

}