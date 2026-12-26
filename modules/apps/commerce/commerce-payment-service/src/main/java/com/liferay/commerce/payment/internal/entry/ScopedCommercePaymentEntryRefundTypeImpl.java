/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.payment.internal.entry;

import com.liferay.commerce.payment.entry.CommercePaymentEntryRefundType;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;

/**
 * @author Shuyang Zhou
 */
@Component(
	configurationPid = "com.liferay.commerce.payment.configuration.CommercePaymentEntryRefundTypeConfiguration.scoped",
	configurationPolicy = ConfigurationPolicy.REQUIRE,
	service = CommercePaymentEntryRefundType.class
)
public class ScopedCommercePaymentEntryRefundTypeImpl
	extends CommercePaymentEntryRefundTypeImpl {
}