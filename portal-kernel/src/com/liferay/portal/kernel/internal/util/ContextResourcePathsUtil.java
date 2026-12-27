/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.internal.util;

import jakarta.portlet.PortletContext;

import jakarta.servlet.ServletContext;

import java.net.URL;

import java.util.Enumeration;
import java.util.function.Function;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;

/**
 * @author Shuyang Zhou
 */
public class ContextResourcePathsUtil {

	public static <T> T visitResources(
		PortletContext portletContext, String path, String filePattern,
		Function<Enumeration<URL>, T> function) {

		return _visitResources(
			(BundleContext)portletContext.getAttribute("osgi-bundlecontext"),
			path, filePattern, function);
	}

	public static <T> T visitResources(
		ServletContext servletContext, String path, String filePattern,
		Function<Enumeration<URL>, T> function) {

		return _visitResources(
			(BundleContext)servletContext.getAttribute("osgi-bundlecontext"),
			path, filePattern, function);
	}

	private static <T> T _visitResources(
		BundleContext bundleContext, String path, String filePattern,
		Function<Enumeration<URL>, T> function) {

		if (bundleContext == null) {
			return null;
		}

		Enumeration<URL> enumeration = null;

		try {
			Bundle bundle = bundleContext.getBundle();

			enumeration = bundle.findEntries(path, filePattern, true);
		}
		catch (IllegalStateException illegalStateException) {
			return null;
		}

		return function.apply(enumeration);
	}

}