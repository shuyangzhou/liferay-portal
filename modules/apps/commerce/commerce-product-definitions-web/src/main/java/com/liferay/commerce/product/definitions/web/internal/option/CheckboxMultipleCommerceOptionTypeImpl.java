/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.option;

import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.model.CPDefinitionOptionRel;
import com.liferay.commerce.product.model.CPDefinitionOptionValueRel;
import com.liferay.commerce.product.option.CommerceOptionType;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.ListUtil;

import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;

/**
 * @author Alessio Antonio Rendina
 */
@Component(
	property = {
		"commerce.option.type.display.order:Integer=400",
		"commerce.option.type.key=" + CPConstants.PRODUCT_OPTION_CHECKBOX_MULTIPLE_KEY
	},
	service = CommerceOptionType.class
)
public class CheckboxMultipleCommerceOptionTypeImpl
	extends BaseProductOptionCommerceOptionTypeImpl {

	@Override
	public String getKey() {
		return CPConstants.PRODUCT_OPTION_CHECKBOX_MULTIPLE_KEY;
	}

	@Override
	public String getLabel(Locale locale) {
		return language.get(locale, "checkbox-multiple-field-type-label");
	}

	@Override
	public boolean hasValues() {
		return true;
	}

	@Override
	public boolean isValid(
		CPDefinitionOptionRel cpDefinitionOptionRel, String[] values) {

		if (ArrayUtil.isEmpty(values)) {
			return true;
		}

		List<String> valuesList = ListUtil.fromArray(values);

		for (CPDefinitionOptionValueRel cpDefinitionOptionValueRel :
				cpDefinitionOptionRel.getCPDefinitionOptionValueRels()) {

			valuesList.remove(cpDefinitionOptionValueRel.getKey());

			if (valuesList.isEmpty()) {
				return true;
			}
		}

		return false;
	}

	@Override
	protected String getModule() {
		return "{ProductOptionCheckboxMultiple} from commerce-frontend-js";
	}

}