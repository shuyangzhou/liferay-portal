/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.web.internal.info.item.provider;

import com.liferay.object.model.ObjectEntry;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.translation.info.item.provider.InfoItemLanguagesProvider;

/**
 * @author Carolina Barbosa
 */
public class ObjectEntryInfoItemLanguagesProvider
	implements InfoItemLanguagesProvider<ObjectEntry> {

	@Override
	public String[] getAvailableLanguageIds(ObjectEntry objectEntry) {
		return LocaleUtil.toLanguageIds(LanguageUtil.getAvailableLocales());
	}

	@Override
	public String getDefaultLanguageId(ObjectEntry objectEntry) {
		return objectEntry.getDefaultLanguageId();
	}

}