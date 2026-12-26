/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.option;

import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.model.CPDefinitionOptionRel;
import com.liferay.commerce.product.option.CommerceOptionType;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.Locale;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;

/**
 * @author Alessio Antonio Rendina
 */
@Component(
	property = {
		"commerce.option.type.display.order:Integer=700",
		"commerce.option.type.key=" + CPConstants.PRODUCT_OPTION_CHECKBOX_KEY
	},
	service = CommerceOptionType.class
)
public class CheckboxCommerceOptionTypeImpl
	extends BaseProductOptionCommerceOptionTypeImpl {

	@Override
	public String getKey() {
		return CPConstants.PRODUCT_OPTION_CHECKBOX_KEY;
	}

	@Override
	public String getLabel(Locale locale) {
		return language.get(locale, "boolean");
	}

	@Override
	public boolean hasValues() {
		return false;
	}

	@Override
	public boolean isValid(
		CPDefinitionOptionRel cpDefinitionOptionRel, String[] values) {

		if (ArrayUtil.isEmpty(values) || Validator.isBlank(values[0])) {
			return true;
		}

		return Objects.equals(values[0], cpDefinitionOptionRel.getKey());
	}

	@Override
	protected String getModule() {
		return "{ProductOptionCheckbox} from commerce-frontend-js";
	}

}