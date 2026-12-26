/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.style.book.web.internal.portlet.action;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.style.book.exception.NoSuchEntryException;
import com.liferay.style.book.model.StyleBookEntry;
import com.liferay.style.book.service.StyleBookEntryLocalService;

/**
 * @author Shuyang Zhou
 */
public class DraftStyleBookEntryUtil {

	public static long getDraftStyleBookEntryId(
			long styleBookEntryId,
			StyleBookEntryLocalService styleBookEntryLocalService)
		throws PortalException {

		StyleBookEntry styleBookEntry =
			styleBookEntryLocalService.fetchStyleBookEntry(styleBookEntryId);

		if (styleBookEntry == null) {
			throw new NoSuchEntryException();
		}

		if (styleBookEntry.isHead()) {
			StyleBookEntry draftStyleBookEntry =
				styleBookEntryLocalService.getDraft(styleBookEntryId);

			return draftStyleBookEntry.getStyleBookEntryId();
		}

		return styleBookEntryId;
	}

}