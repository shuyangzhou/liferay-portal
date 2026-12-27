/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.evaluator.internal.function;

import com.liferay.dynamic.data.mapping.expression.DDMExpressionFunction;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.util.Validator;

import java.math.BigDecimal;

import java.util.Collections;
import java.util.List;

/**
 * @author Leonardo Barros
 */
public class MaxFunction
	implements DDMExpressionFunction.Function1<Object[], BigDecimal> {

	public static final String NAME = "MAX";

	@Override
	public BigDecimal apply(Object[] values) {
		List<BigDecimal> bigDecimals = TransformUtil.transformToList(
			values,
			value -> {
				if ((value == null) || Validator.isNull(value.toString())) {
					return null;
				}

				return new BigDecimal(value.toString());
			});

		if (bigDecimals.isEmpty()) {
			return BigDecimal.ZERO;
		}

		return Collections.max(bigDecimals);
	}

	@Override
	public String getName() {
		return NAME;
	}

}