/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.opener.onedrive.web.internal.constants;

import com.liferay.document.library.opener.constants.DLOpenerMimeTypes;
import com.liferay.portal.kernel.util.SetUtil;

import java.util.Set;

/**
 * @author Cristina González
 */
public class DLOpenerOneDriveMimeTypes {

	/**
	 * Returns {@code true} if a MIME type is supported.
	 *
	 * @param  mimeType the MIME type
	 * @return {@code true} if the MIME type is supported; {@code false}
	 *         otherwise
	 * @review
	 */
	public static boolean isOffice365MimeTypeSupported(String mimeType) {
		return _office365MimeTypes.contains(mimeType);
	}

	private static final Set<String> _office365MimeTypes = SetUtil.fromArray(
		DLOpenerMimeTypes.APPLICATION_VND_DOCX,
		DLOpenerMimeTypes.APPLICATION_VND_PPTX,
		DLOpenerMimeTypes.APPLICATION_VND_XLSX);

}