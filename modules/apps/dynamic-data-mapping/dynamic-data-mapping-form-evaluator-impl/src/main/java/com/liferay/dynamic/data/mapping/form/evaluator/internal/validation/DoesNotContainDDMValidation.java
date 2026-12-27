/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.evaluator.internal.validation;

import com.liferay.dynamic.data.mapping.form.validation.DDMValidation;

import org.osgi.service.component.annotations.Component;

/**
 * @author Marcela Cunha
 */
@Component(
	property = {
		"ddm.validation.data.type=string", "ddm.validation.ranking:Float=2"
	},
	service = DDMValidation.class
)
public class DoesNotContainDDMValidation extends BaseDDMValidation {

	public DoesNotContainDDMValidation() {
		super(
			"does-not-contain", "notContains", "text",
			"NOT(contains({name}, \"{parameter}\"))");
	}

}