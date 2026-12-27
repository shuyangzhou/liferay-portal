/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.inventory.internal.type;

import com.liferay.commerce.inventory.constants.CommerceInventoryConstants;
import com.liferay.commerce.inventory.type.constants.CommerceInventoryAuditTypeConstants;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.service.UserLocalService;

import java.math.BigDecimal;

import java.util.Locale;

/**
 * @author Alec Sloan
 * @author Luca Pellizzon
 */
public class RestoreQuantityCommerceInventoryAuditTypeImpl
	extends BaseCommerceInventoryAuditTypeImpl {

	public RestoreQuantityCommerceInventoryAuditTypeImpl(
		JSONFactory jsonFactory, Language language,
		UserLocalService userLocalService) {

		super(jsonFactory, language, userLocalService);
	}

	@Override
	public String formatLog(long userId, String context, Locale locale)
		throws Exception {

		JSONObject jsonObject = jsonFactory.createJSONObject(context);

		return language.format(
			locale, "x-restocked-the-quantity-from-shipment-x",
			new Object[] {
				getUserFullName(locale, userId),
				jsonObject.get(CommerceInventoryAuditTypeConstants.SHIPMENT_ID)
			});
	}

	@Override
	public String formatQuantity(BigDecimal quantity, Locale locale) {
		return StringPool.PLUS + StringPool.SPACE + quantity;
	}

	@Override
	public String getType() {
		return CommerceInventoryConstants.AUDIT_TYPE_RESTORE_QUANTITY;
	}

}