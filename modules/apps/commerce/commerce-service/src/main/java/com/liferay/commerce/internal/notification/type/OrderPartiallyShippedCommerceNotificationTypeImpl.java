/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.notification.type;

import com.liferay.commerce.constants.CommerceOrderConstants;
import com.liferay.commerce.notification.type.CommerceNotificationType;

import org.osgi.service.component.annotations.Component;

/**
 * @author Luca Pellizzon
 */
@Component(
	property = {
		"commerce.notification.type.key=" + CommerceOrderConstants.ORDER_NOTIFICATION_PARTIALLY_SHIPPED,
		"commerce.notification.type.order:Integer=60"
	},
	service = CommerceNotificationType.class
)
public class OrderPartiallyShippedCommerceNotificationTypeImpl
	extends BaseOrderCommerceNotificationTypeImpl {

	@Override
	public String getKey() {
		return CommerceOrderConstants.ORDER_NOTIFICATION_PARTIALLY_SHIPPED;
	}

}