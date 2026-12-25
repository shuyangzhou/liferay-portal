/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.object.validation.rule;

import java.util.Map;
import java.util.Objects;

/**
 * @author Crescenzo Rega
 */
public abstract class BasePermissionObjectValidationRuleEngineImpl
	extends BaseObjectValidationRuleEngineImpl {

	protected boolean equals(
		Map<String, Object> map1, Map<String, Object> map2, String... keys) {

		for (String key : keys) {
			if (!Objects.equals(map1.get(key), map2.get(key))) {
				return false;
			}
		}

		return true;
	}

	@Override
	protected String getObjectFieldName() {
		return "permission";
	}

}