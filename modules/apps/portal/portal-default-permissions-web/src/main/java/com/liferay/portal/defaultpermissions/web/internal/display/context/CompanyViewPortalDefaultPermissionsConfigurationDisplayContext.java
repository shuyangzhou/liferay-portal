/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.defaultpermissions.web.internal.display.context;

import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemListBuilder;
import com.liferay.portal.configuration.metatype.annotations.ExtendedObjectClassDefinition;
import com.liferay.portal.defaultpermissions.web.internal.search.PortalDefaultPermissionsSearchEntry;
import com.liferay.portal.kernel.defaultpermissions.resource.PortalDefaultPermissionsModelResourceRegistry;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.language.LanguageUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author Stefano Motta
 */
public class CompanyViewPortalDefaultPermissionsConfigurationDisplayContext
	extends BaseViewPortalDefaultPermissionsConfigurationDisplayContext {

	public CompanyViewPortalDefaultPermissionsConfigurationDisplayContext(
		HttpServletRequest httpServletRequest, Language language,
		PortalDefaultPermissionsModelResourceRegistry
			portalDefaultPermissionsModelResourceRegistry) {

		super(
			httpServletRequest, language,
			portalDefaultPermissionsModelResourceRegistry,
			ExtendedObjectClassDefinition.Scope.COMPANY);
	}

	@Override
	public List<DropdownItem> getActionDropdownItems(
		PortalDefaultPermissionsSearchEntry
			portalDefaultPermissionsSearchEntry) {

		return DropdownItemListBuilder.add(
			dropdownItem -> {
				dropdownItem.putData("action", "editDefaultPermissions");
				dropdownItem.putData(
					"editDefaultPermissionsURL",
					getEditURL(
						portalDefaultPermissionsSearchEntry.getClassName()));
				dropdownItem.setLabel(
					LanguageUtil.get(httpServletRequest, "edit"));
				dropdownItem.setTarget("modal-permissions");
			}
		).build();
	}

}