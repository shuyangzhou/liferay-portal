/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.payment.method.paypal.internal.frontend.taglib.servlet.taglib;

import com.liferay.commerce.payment.method.paypal.internal.PayPalCommercePaymentMethod;
import com.liferay.commerce.payment.method.paypal.internal.constants.PayPalCommercePaymentMethodConstants;
import com.liferay.frontend.taglib.servlet.taglib.ScreenNavigationEntry;

import org.osgi.service.component.annotations.Component;

/**
 * @author Luca Pellizzon
 */
@Component(
	property = "screen.navigation.entry.order:Integer=20",
	service = ScreenNavigationEntry.class
)
public class PayPalCommercePaymentMethodConfigurationScreenNavigationEntry
	extends BasePayPalConfigurationScreenNavigationEntry {

	@Override
	protected String getJSPPath() {
		return "/configuration.jsp";
	}

	@Override
	protected String getPaymentIntegrationKey() {
		return PayPalCommercePaymentMethod.KEY;
	}

	@Override
	protected String getSettingsId() {
		return PayPalCommercePaymentMethodConstants.
			COMMERCE_PAYMENT_ENGINE_SERVICE_NAME;
	}

}