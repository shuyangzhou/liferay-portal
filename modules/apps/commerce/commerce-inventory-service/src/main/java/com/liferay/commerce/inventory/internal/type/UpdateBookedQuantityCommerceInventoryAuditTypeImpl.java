/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.inventory.internal.type;

import com.liferay.commerce.inventory.constants.CommerceInventoryConstants;
import com.liferay.commerce.inventory.type.constants.CommerceInventoryAuditTypeConstants;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.service.UserLocalService;

import java.math.BigDecimal;

import java.util.Locale;

/**
 * @author Luca Pellizzon
 */
public class UpdateBookedQuantityCommerceInventoryAuditTypeImpl
	extends BaseCommerceInventoryAuditTypeImpl {

	public UpdateBookedQuantityCommerceInventoryAuditTypeImpl(
		JSONFactory jsonFactory, Language language,
		UserLocalService userLocalService) {

		super(jsonFactory, language, userLocalService);
	}

	@Override
	public String formatLog(long userId, String context, Locale locale)
		throws Exception {

		JSONObject jsonObject = jsonFactory.createJSONObject(context);

		return language.format(
			locale, "x-updated-quantities-on-order-x",
			new Object[] {
				getUserFullName(locale, userId),
				jsonObject.get(CommerceInventoryAuditTypeConstants.ORDER_ID)
			});
	}

	@Override
	public String formatQuantity(BigDecimal quantity, Locale locale) {
		return language.format(locale, "set-to-x", quantity);
	}

	@Override
	public String getType() {
		return CommerceInventoryConstants.AUDIT_TYPE_UPDATE_BOOKED_QUANTITY;
	}

}