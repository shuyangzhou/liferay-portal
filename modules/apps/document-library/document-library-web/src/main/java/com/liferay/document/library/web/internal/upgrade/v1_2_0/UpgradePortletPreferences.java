/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.web.internal.upgrade.v1_2_0;

import com.liferay.document.library.constants.DLPortletKeys;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.RepositoryLocalService;

/**
 * @author Marco Galluzzi
 */
public class UpgradePortletPreferences
	extends com.liferay.document.library.web.internal.upgrade.v1_1_0.
				UpgradePortletPreferences {

	public UpgradePortletPreferences(
		DLAppLocalService dlAppLocalService,
		GroupLocalService groupLocalService,
		RepositoryLocalService repositoryLocalService) {

		super(dlAppLocalService, groupLocalService, repositoryLocalService);
	}

	@Override
	protected String[] getPortletIds() {
		return new String[] {
			DLPortletKeys.MEDIA_GALLERY_DISPLAY + "_INSTANCE_%"
		};
	}

}