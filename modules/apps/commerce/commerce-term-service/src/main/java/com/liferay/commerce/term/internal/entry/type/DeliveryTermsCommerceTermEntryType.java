/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.term.internal.entry.type;

import com.liferay.commerce.term.constants.CommerceTermEntryConstants;
import com.liferay.commerce.term.entry.type.CommerceTermEntryType;
import com.liferay.portal.kernel.language.Language;

import java.util.Locale;

/**
 * @author Alessio Antonio Rendina
 */
public class DeliveryTermsCommerceTermEntryType
	implements CommerceTermEntryType {

	public DeliveryTermsCommerceTermEntryType(Language language) {
		_language = language;
	}

	@Override
	public String getKey() {
		return CommerceTermEntryConstants.TYPE_DELIVERY_TERMS;
	}

	@Override
	public String getLabel(Locale locale) {
		return _language.get(
			locale, CommerceTermEntryConstants.TYPE_DELIVERY_TERMS);
	}

	private final Language _language;

}