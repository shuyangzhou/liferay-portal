/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portlet.internal;

import com.liferay.portal.kernel.portlet.LiferayPortletMode;
import com.liferay.portal.kernel.portlet.LiferayWindowState;
import com.liferay.portal.kernel.util.ReleaseInfo;
import com.liferay.portal.kernel.util.SetUtil;

import jakarta.portlet.PortalContext;
import jakarta.portlet.PortletMode;
import jakarta.portlet.WindowState;

import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * @author Brian Wing Shun Chan
 */
public class PortalContextImpl implements PortalContext {

	public static boolean isSupportedWindowState(WindowState windowState) {
		return _windowStates.contains(windowState);
	}

	@Override
	public String getPortalInfo() {
		return ReleaseInfo.getServerInfo();
	}

	@Override
	public String getProperty(String name) {
		if (name == null) {
			throw new IllegalArgumentException();
		}

		return _properties.getProperty(name);
	}

	@Override
	public Enumeration<String> getPropertyNames() {
		return (Enumeration<String>)_properties.propertyNames();
	}

	@Override
	public Enumeration<PortletMode> getSupportedPortletModes() {
		return Collections.enumeration(_portletModes);
	}

	@Override
	public Enumeration<WindowState> getSupportedWindowStates() {
		return Collections.enumeration(_windowStates);
	}

	private static final List<PortletMode> _portletModes = Arrays.asList(
		PortletMode.EDIT, PortletMode.HELP, PortletMode.VIEW,
		LiferayPortletMode.ABOUT, LiferayPortletMode.CONFIG,
		LiferayPortletMode.EDIT_DEFAULTS, LiferayPortletMode.PREVIEW,
		LiferayPortletMode.PRINT);
	private static final Properties _properties = new Properties() {
		{
			setProperty(MARKUP_HEAD_ELEMENT_SUPPORT, Boolean.TRUE.toString());
		}
	};
	private static final Set<WindowState> _windowStates = SetUtil.fromArray(
		WindowState.MAXIMIZED, WindowState.MINIMIZED, WindowState.NORMAL,
		LiferayWindowState.EXCLUSIVE, LiferayWindowState.POP_UP);

}