/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.evaluator.internal.function.factory;

import com.liferay.dynamic.data.mapping.expression.DDMExpressionFunction;
import com.liferay.dynamic.data.mapping.expression.DDMExpressionFunctionFactory;
import com.liferay.dynamic.data.mapping.form.evaluator.internal.function.GetListTypeEntriesFunction;
import com.liferay.list.type.service.ListTypeEntryLocalService;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Mateus Santana
 */
@Component(
	property = "name=" + GetListTypeEntriesFunction.NAME,
	service = DDMExpressionFunctionFactory.class
)
public class GetListTypeEntriesFunctionFactory
	implements DDMExpressionFunctionFactory {

	@Override
	public DDMExpressionFunction create() {
		return new GetListTypeEntriesFunction(_listTypeEntryLocalService);
	}

	@Reference
	private ListTypeEntryLocalService _listTypeEntryLocalService;

}