/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.inventory.internal.type;

import com.liferay.commerce.inventory.constants.CommerceInventoryConstants;
import com.liferay.commerce.inventory.type.constants.CommerceInventoryAuditTypeConstants;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.util.Validator;

import java.math.BigDecimal;

import java.util.Locale;

/**
 * @author Luca Pellizzon
 */
public class UpdateWarehouseItemCommerceInventoryAuditTypeImpl
	extends BaseCommerceInventoryAuditTypeImpl {

	public UpdateWarehouseItemCommerceInventoryAuditTypeImpl(
		JSONFactory jsonFactory, Language language,
		UserLocalService userLocalService) {

		super(jsonFactory, language, userLocalService);
	}

	@Override
	public String formatLog(long userId, String context, Locale locale)
		throws Exception {

		String userFullName = getUserFullName(locale, userId);

		if (JSONUtil.isJSONObject(context)) {
			String commerceInventoryWarehouseName =
				getCommerceInventoryWarehouseName(
					jsonFactory.createJSONObject(context),
					CommerceInventoryAuditTypeConstants.WAREHOUSE, locale);

			if (Validator.isNotNull(commerceInventoryWarehouseName)) {
				return language.format(
					locale, "x-updated-the-quantity-on-hand-in-x",
					new Object[] {
						userFullName, commerceInventoryWarehouseName
					});
			}
		}

		return language.format(
			locale, "x-updated-the-quantity-on-hand", userFullName);
	}

	@Override
	public String formatQuantity(BigDecimal quantity, Locale locale) {
		return language.format(locale, "set-to-x", quantity);
	}

	@Override
	public String getType() {
		return CommerceInventoryConstants.AUDIT_TYPE_UPDATE_WAREHOUSE_ITEM;
	}

}