/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.data.set.taglib.internal.servlet;

import com.liferay.frontend.data.set.renderer.FDSRenderer;
import com.liferay.frontend.data.set.serializer.FDSSerializer;
import com.liferay.portal.kernel.module.service.Snapshot;

import jakarta.servlet.ServletContext;

/**
 * @author Chema Balsas
 * @author Marko Cikos
 */
public class ServletContextUtil {

	public static FDSRenderer getFDSRenderer() {
		return _fdsRendererSnapshot.get();
	}

	public static FDSSerializer getFDSSerializer() {
		return _fdsSerializerSnapshot.get();
	}

	public static ServletContext getServletContext() {
		return _servletContextSnapshot.get();
	}

	private static final Snapshot<FDSRenderer> _fdsRendererSnapshot =
		new Snapshot<>(ServletContextUtil.class, FDSRenderer.class);
	private static final Snapshot<FDSSerializer> _fdsSerializerSnapshot =
		new Snapshot<>(ServletContextUtil.class, FDSSerializer.class);
	private static final Snapshot<ServletContext> _servletContextSnapshot =
		new Snapshot<>(
			ServletContextUtil.class, ServletContext.class,
			"(osgi.web.symbolicname=com.liferay.frontend.data.set.taglib)");

}