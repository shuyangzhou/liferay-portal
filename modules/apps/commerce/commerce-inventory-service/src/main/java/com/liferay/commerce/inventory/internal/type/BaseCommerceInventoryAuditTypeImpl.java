/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.inventory.internal.type;

import com.liferay.commerce.inventory.type.CommerceInventoryAuditType;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.LocalizationUtil;

import java.util.Locale;
import java.util.Map;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseCommerceInventoryAuditTypeImpl
	implements CommerceInventoryAuditType {

	public BaseCommerceInventoryAuditTypeImpl(
		JSONFactory jsonFactory, Language language,
		UserLocalService userLocalService) {

		this.jsonFactory = jsonFactory;
		this.language = language;

		_userLocalService = userLocalService;
	}

	@Override
	public String getLog(Map<String, String> context) {
		JSONObject jsonObject = jsonFactory.createJSONObject();

		for (Map.Entry<String, String> entry : context.entrySet()) {
			jsonObject.put(entry.getKey(), entry.getValue());
		}

		return jsonObject.toString();
	}

	protected String getCommerceInventoryWarehouseName(
		JSONObject jsonObject, String key, Locale locale) {

		return LocalizationUtil.getLocalization(
			jsonObject.getString(key), LocaleUtil.toLanguageId(locale));
	}

	protected String getUserFullName(Locale locale, long userId) {
		User user = _userLocalService.fetchUser(userId);

		if (user == null) {
			return language.get(locale, "deleted-user");
		}

		return user.getFullName();
	}

	protected final JSONFactory jsonFactory;
	protected final Language language;

	private final UserLocalService _userLocalService;

}