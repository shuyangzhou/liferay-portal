/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.internal.util;

import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.exportimport.kernel.lar.PortletDataHandlerKeys;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.ClassedModel;
import com.liferay.portal.kernel.model.LayoutSet;
import com.liferay.portal.kernel.model.LayoutSetBranch;
import com.liferay.portal.kernel.model.Theme;
import com.liferay.portal.kernel.model.adapter.StagedTheme;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.model.adapter.util.ModelAdapterUtil;

/**
 * @author Máté Thurzó
 */
public class ThemeExporterUtil {

	public static void exportTheme(
			PortletDataContext portletDataContext, LayoutSet layoutSet)
		throws Exception {

		if (!_isExportThemeSettings(portletDataContext)) {
			return;
		}

		Theme theme = layoutSet.getTheme();

		if (theme == null) {
			if (_log.isWarnEnabled()) {
				_log.warn("Unable to export theme " + layoutSet.getThemeId());
			}

			return;
		}

		_exportTheme(
			layoutSet, layoutSet.getColorSchemeId(), layoutSet.getCss(),
			portletDataContext, theme);
	}

	public static void exportTheme(
			PortletDataContext portletDataContext,
			LayoutSetBranch layoutSetBranch)
		throws Exception {

		if (!_isExportThemeSettings(portletDataContext)) {
			return;
		}

		_exportTheme(
			layoutSetBranch, layoutSetBranch.getColorSchemeId(),
			layoutSetBranch.getCss(), portletDataContext,
			layoutSetBranch.getTheme());
	}

	private static void _exportTheme(
			ClassedModel classedModel, String colorSchemeId, String css,
			PortletDataContext portletDataContext, Theme theme)
		throws Exception {

		StagedTheme stagedTheme = ModelAdapterUtil.adapt(
			theme, Theme.class, StagedTheme.class);

		if (!portletDataContext.isPerformDirectBinaryImport()) {
			portletDataContext.addReferenceElement(
				classedModel,
				portletDataContext.getExportDataElement(classedModel),
				stagedTheme, PortletDataContext.REFERENCE_TYPE_DEPENDENCY,
				true);
		}

		Element exportDataRootElement =
			portletDataContext.getExportDataRootElement();

		Element headerElement = exportDataRootElement.element("header");

		headerElement.addAttribute("theme-id", stagedTheme.getThemeId());
		headerElement.addAttribute("color-scheme-id", colorSchemeId);

		Element cssElement = headerElement.addElement("css");

		cssElement.addCDATA(css);
	}

	private static boolean _isExportThemeSettings(
		PortletDataContext portletDataContext) {

		boolean exportThemeSettings = MapUtil.getBoolean(
			portletDataContext.getParameterMap(),
			PortletDataHandlerKeys.THEME_REFERENCE);

		if (_log.isDebugEnabled()) {
			_log.debug("Export theme settings " + exportThemeSettings);
		}

		return exportThemeSettings;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		ThemeExporterUtil.class);

}