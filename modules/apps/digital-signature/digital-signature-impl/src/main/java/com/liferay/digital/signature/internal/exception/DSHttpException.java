/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.signature.internal.exception;

import com.liferay.portal.kernel.exception.SystemException;

/**
 * @author Shuyang Zhou
 */
public class DSHttpException extends SystemException {

	public DSHttpException(String errorCode, String message) {
		super(message);

		_errorCode = errorCode;
	}

	public String getErrorCode() {
		return _errorCode;
	}

	private final String _errorCode;

}