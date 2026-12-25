/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.video.internal.util;

import com.liferay.document.library.display.context.DLUIItemKeys;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.SetUtil;

import java.util.List;
import java.util.Set;

/**
 * @author Iván Zaera
 * @author Alejandro Tardín
 */
public class DLVideoExternalShortcutUIItemsUtil {

	public static void processDropdownItems(List<DropdownItem> dropdownItems) {
		if (ListUtil.isEmpty(dropdownItems)) {
			return;
		}

		dropdownItems.removeIf(
			dropdownItem -> _keys.contains(dropdownItem.get("key")));
	}

	private static final Set<String> _keys = SetUtil.fromArray(
		DLUIItemKeys.CANCEL_CHECKOUT, DLUIItemKeys.CHECKIN,
		DLUIItemKeys.CHECKOUT, DLUIItemKeys.DOWNLOAD,
		DLUIItemKeys.OPEN_IN_MS_OFFICE);

}