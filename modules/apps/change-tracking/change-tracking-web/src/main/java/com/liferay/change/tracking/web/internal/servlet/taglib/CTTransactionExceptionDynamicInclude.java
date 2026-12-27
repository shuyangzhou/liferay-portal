/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.web.internal.servlet.taglib;

import com.liferay.portal.kernel.change.tracking.CTTransactionException;
import com.liferay.portal.kernel.servlet.taglib.DynamicInclude;

import java.util.Locale;

import org.osgi.service.component.annotations.Component;

/**
 * @author Samuel Trong Tran
 */
@Component(
	property = "dynamic.include.key=/html/common/themes/bottom.jsp#post",
	service = DynamicInclude.class
)
public class CTTransactionExceptionDynamicInclude
	extends BaseCTExceptionDynamicInclude {

	@Override
	protected Class<?> getExceptionClass() {
		return CTTransactionException.class;
	}

	@Override
	protected String getMessage(Locale locale) {
		return language.get(
			locale, "this-action-can-only-be-performed-in-production-mode");
	}

}