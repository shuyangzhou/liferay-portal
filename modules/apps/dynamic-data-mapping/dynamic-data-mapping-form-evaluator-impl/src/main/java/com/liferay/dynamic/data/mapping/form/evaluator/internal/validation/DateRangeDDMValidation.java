/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.evaluator.internal.validation;

import com.liferay.dynamic.data.mapping.form.validation.DDMValidation;

import org.osgi.service.component.annotations.Component;

/**
 * @author Carolina Barbosa
 */
@Component(
	property = {
		"ddm.validation.data.type=date", "ddm.validation.ranking:Float=3"
	},
	service = DDMValidation.class
)
public class DateRangeDDMValidation extends BaseDDMValidation {

	public DateRangeDDMValidation() {
		super(
			"range", "dateRange", null,
			"futureDates({name}, \"{parameter}\") AND pastDates({name}, " +
				"\"{parameter}\")");
	}

}