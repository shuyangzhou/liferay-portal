/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.page.template.admin.web.internal.design.library.resource.type;

import com.liferay.frontend.data.set.model.FDSActionDropdownItem;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ListUtil;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class FDSActionDropdownItemUtil {

	public static FDSActionDropdownItem getCopyMenuFDSActionDropdownItem(
		HttpServletRequest httpServletRequest, String label,
		String labelWithPermissions) {

		FDSActionDropdownItem copyMenuFDSActionDropdownItem =
			new FDSActionDropdownItem();

		copyMenuFDSActionDropdownItem.setFDSActionDropdownItems(
			ListUtil.fromArray(
				new FDSActionDropdownItem(
					"{actions.copy.href}", null, "copy",
					LanguageUtil.get(httpServletRequest, label), "post", "copy",
					"async"),
				new FDSActionDropdownItem(
					"{actions.copyWithPermission.href}", null,
					"copyWithPermission",
					LanguageUtil.get(httpServletRequest, labelWithPermissions),
					"post", "copyWithPermission", "async")));
		copyMenuFDSActionDropdownItem.setIcon("copy");
		copyMenuFDSActionDropdownItem.setId("copyMenu");
		copyMenuFDSActionDropdownItem.setLabel(
			LanguageUtil.get(httpServletRequest, "make-a-copy"));
		copyMenuFDSActionDropdownItem.setType("contextual");

		return copyMenuFDSActionDropdownItem;
	}

	public static FDSActionDropdownItem getRenameFDSActionDropdownItem(
		HttpServletRequest httpServletRequest, String title) {

		FDSActionDropdownItem renameFDSActionDropdownItem =
			new FDSActionDropdownItem(
				null, null, "rename",
				LanguageUtil.get(httpServletRequest, "rename"), null, "update",
				null);

		renameFDSActionDropdownItem.putData(
			"module",
			"{RenameLayoutPageTemplateEntryDesignLibraryModalContent} from " +
				"layout-page-template-admin-web");
		renameFDSActionDropdownItem.putData(
			"moduleProps",
			HashMapBuilder.<String, Object>put(
				"title", LanguageUtil.get(httpServletRequest, title)
			).build());

		return renameFDSActionDropdownItem;
	}

}