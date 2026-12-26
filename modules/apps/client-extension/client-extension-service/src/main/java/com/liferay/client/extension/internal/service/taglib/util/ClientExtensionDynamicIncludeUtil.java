/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.client.extension.internal.service.taglib.util;

import com.liferay.client.extension.model.ClientExtensionEntryRel;
import com.liferay.client.extension.service.ClientExtensionEntryRelLocalServiceUtil;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutSet;
import com.liferay.portal.kernel.service.LayoutLocalServiceUtil;
import com.liferay.portal.kernel.util.PortalUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Eudaldo Alonso
 */
public class ClientExtensionDynamicIncludeUtil {

	public static List<ClientExtensionEntryRel> getClientExtensionEntryRels(
		Layout layout, String type) {

		Map<String, ClientExtensionEntryRel> clientExtensionEntryRels =
			new LinkedHashMap<>();

		LayoutSet layoutSet = layout.getLayoutSet();

		_addClientExtensionEntryRels(
			LayoutSet.class, layoutSet.getLayoutSetId(),
			clientExtensionEntryRels, type);

		long masterLayoutPlid = layout.getMasterLayoutPlid();

		if (masterLayoutPlid > 0) {
			Layout masterLayout = LayoutLocalServiceUtil.fetchLayout(
				masterLayoutPlid);

			if (masterLayout != null) {
				_addClientExtensionEntryRels(
					Layout.class, masterLayoutPlid, clientExtensionEntryRels,
					type);
			}
		}

		_addClientExtensionEntryRels(
			Layout.class, layout.getPlid(), clientExtensionEntryRels, type);

		return new ArrayList<>(clientExtensionEntryRels.values());
	}

	private static void _addClientExtensionEntryRels(
		Class<?> clazz, long classPK,
		Map<String, ClientExtensionEntryRel> clientExtensionEntryRels,
		String type) {

		for (ClientExtensionEntryRel clientExtensionEntryRel :
				ClientExtensionEntryRelLocalServiceUtil.
					getClientExtensionEntryRels(
						PortalUtil.getClassNameId(clazz), classPK, type)) {

			clientExtensionEntryRels.putIfAbsent(
				clientExtensionEntryRel.getCETExternalReferenceCode(),
				clientExtensionEntryRel);
		}
	}

}