/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.shipment.web.internal.util;

import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.service.CommerceShipmentItemService;
import com.liferay.portal.kernel.exception.PortalException;

import java.math.BigDecimal;

/**
 * @author Shuyang Zhou
 */
public class CommerceShipmentQuantityUtil {

	public static BigDecimal getOutstandingQuantity(
			CommerceOrderItem commerceOrderItem, long commerceShipmentId,
			CommerceShipmentItemService commerceShipmentItemService)
		throws PortalException {

		BigDecimal quantity = commerceOrderItem.getQuantity();

		if (commerceOrderItem.getDeliverySubscriptionLength() > 0) {
			return quantity.subtract(
				commerceShipmentItemService.
					getCommerceShipmentOrderItemsQuantity(
						commerceShipmentId,
						commerceOrderItem.getCommerceOrderItemId()));
		}

		return quantity.subtract(commerceOrderItem.getShippedQuantity());
	}

}