/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.renderer.react.internal.util;

import com.liferay.fragment.model.FragmentEntryLink;
import com.liferay.frontend.js.loader.modules.extender.npm.JSModule;
import com.liferay.frontend.js.loader.modules.extender.npm.JSPackage;
import com.liferay.frontend.js.loader.modules.extender.npm.ModuleNameUtil;
import com.liferay.frontend.js.loader.modules.extender.npm.NPMRegistryUpdate;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.DigesterUtil;
import com.liferay.portal.kernel.util.StringUtil;

import java.util.Collections;
import java.util.List;

/**
 * @author Víctor Galán
 */
public class FragmentEntryFragmentRendererReactUtil {

	public static String getModuleName(FragmentEntryLink fragmentEntryLink) {
		return StringBundler.concat(
			"fragmentEntryLink/", fragmentEntryLink.getFragmentEntryLinkId(),
			StringPool.DASH,
			DigesterUtil.digestHex(
				DigesterUtil.SHA_256, fragmentEntryLink.getJs()));
	}

	public static void registerJSModule(
		FragmentEntryLink fragmentEntryLink, JSPackage jsPackage,
		NPMRegistryUpdate npmRegistryUpdate) {

		String moduleName = getModuleName(fragmentEntryLink);

		if (jsPackage.getJSModule(moduleName) == null) {
			npmRegistryUpdate.registerJSModule(
				jsPackage, moduleName, _dependencies,
				_getJs(fragmentEntryLink, jsPackage), null);
		}
	}

	public static void unregisterJSModule(
		FragmentEntryLink fragmentEntryLink, JSPackage jsPackage,
		NPMRegistryUpdate npmRegistryUpdate) {

		JSModule jsModule = jsPackage.getJSModule(
			getModuleName(fragmentEntryLink));

		if (jsModule != null) {
			npmRegistryUpdate.unregisterJSModule(jsModule);
		}
	}

	private static String _getJs(
		FragmentEntryLink fragmentEntryLink, JSPackage jsPackage) {

		return StringUtil.replace(
			fragmentEntryLink.getJs(),
			new String[] {
				"'__FRAGMENT_MODULE_NAME__'", "'__REACT_PROVIDER__$react'",
				"'frontend-js-react-web$react'"
			},
			new String[] {
				StringBundler.concat(
					StringPool.APOSTROPHE,
					ModuleNameUtil.getModuleResolvedId(
						jsPackage, getModuleName(fragmentEntryLink)),
					StringPool.APOSTROPHE),
				StringBundler.concat(
					StringPool.APOSTROPHE, _DEPENDENCY_PORTAL_REACT,
					StringPool.APOSTROPHE),
				StringBundler.concat(
					StringPool.APOSTROPHE, _DEPENDENCY_PORTAL_REACT,
					StringPool.APOSTROPHE)
			});
	}

	private static final String _DEPENDENCY_PORTAL_REACT =
		"liferay!frontend-js-react-web$react";

	private static final List<String> _dependencies = Collections.singletonList(
		_DEPENDENCY_PORTAL_REACT);

}