/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.option;

import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.option.CommerceOptionType;

import java.util.Locale;

import org.osgi.service.component.annotations.Component;

/**
 * @author Alessio Antonio Rendina
 */
@Component(
	property = {
		"commerce.option.type.display.order:Integer=200",
		"commerce.option.type.key=" + CPConstants.PRODUCT_OPTION_TEXT_KEY
	},
	service = CommerceOptionType.class
)
public class TextCommerceOptionTypeImpl
	extends BaseProductOptionCommerceOptionTypeImpl {

	@Override
	public String getKey() {
		return CPConstants.PRODUCT_OPTION_TEXT_KEY;
	}

	@Override
	public String getLabel(Locale locale) {
		return language.get(locale, CPConstants.PRODUCT_OPTION_TEXT_KEY);
	}

	@Override
	public boolean hasValues() {
		return false;
	}

	@Override
	protected String getModule() {
		return "{ProductOptionText} from commerce-frontend-js";
	}

}