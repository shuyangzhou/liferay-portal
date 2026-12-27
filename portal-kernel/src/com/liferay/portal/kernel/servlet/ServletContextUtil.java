/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.servlet;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.internal.util.ContextResourcePathsUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.portlet.LiferayPortletConfig;
import com.liferay.portal.kernel.portlet.PortletBag;
import com.liferay.portal.kernel.portlet.PortletBagPool;
import com.liferay.portal.kernel.portlet.PortletIdCodec;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.URLUtil;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

import java.net.URL;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

/**
 * @author Brian Wing Shun Chan
 * @author Raymond Augé
 * @author James Lefeu
 */
public class ServletContextUtil {

	public static long getLastModified(ServletContext servletContext) {
		return getLastModified(servletContext, StringPool.SLASH);
	}

	public static long getLastModified(
		ServletContext servletContext, String path) {

		return getLastModified(servletContext, path, false);
	}

	public static long getLastModified(
		ServletContext servletContext, String path, boolean cache) {

		String lastModifiedCacheKey = null;

		if (cache) {
			lastModifiedCacheKey = ServletContextUtil.class.getName();
			lastModifiedCacheKey = StringBundler.concat(
				lastModifiedCacheKey, StringPool.PERIOD, path);

			Long lastModified = (Long)servletContext.getAttribute(
				lastModifiedCacheKey);

			if (lastModified != null) {
				return lastModified.longValue();
			}
		}

		long lastModified = _getLastModified(servletContext, path);

		if (cache) {
			servletContext.setAttribute(
				lastModifiedCacheKey, Long.valueOf(lastModified));
		}

		return lastModified;
	}

	public static ServletContext getServletContext(Class<?> clazz) {
		Snapshot<ServletContext> servletContextSnapshot =
			_servletContextSnapshotClassValue.get(clazz);

		if (servletContextSnapshot == null) {
			return null;
		}

		return servletContextSnapshot.get();
	}

	public static ServletContext getServletContext(
		HttpServletRequest httpServletRequest) {

		LiferayPortletConfig liferayPortletConfig =
			(LiferayPortletConfig)httpServletRequest.getAttribute(
				JavaConstants.JAKARTA_PORTLET_CONFIG);

		if (liferayPortletConfig == null) {
			return (ServletContext)httpServletRequest.getAttribute(WebKeys.CTX);
		}

		PortletBag portletBag = PortletBagPool.get(
			PortletIdCodec.decodePortletName(
				liferayPortletConfig.getPortletId()));

		return portletBag.getServletContext();
	}

	private static long _getLastModified(
		ServletContext servletContext, String path) {

		boolean root = StringPool.SLASH.equals(path);

		Long lastModifiedLong = null;

		if (root) {
			lastModifiedLong = (Long)servletContext.getAttribute(
				_LIFERAY_WAB_BUNDLE_RESOURCES_LAST_MODIFIED);

			if (lastModifiedLong != null) {
				return lastModifiedLong;
			}
		}

		lastModifiedLong = ContextResourcePathsUtil.visitResources(
			servletContext, path, null,
			enumeration -> {
				long lastModified = 0;

				if (enumeration == null) {
					return lastModified;
				}

				while (enumeration.hasMoreElements()) {
					URL url = enumeration.nextElement();

					String curPath = url.getPath();

					if (curPath.charAt(curPath.length() - 1) ==
							CharPool.SLASH) {

						continue;
					}

					try {
						long curLastModified = URLUtil.getLastModifiedTime(url);

						if (curLastModified > lastModified) {
							lastModified = curLastModified;
						}
					}
					catch (IOException ioException) {
						if (_log.isDebugEnabled()) {
							_log.debug(ioException);
						}
					}
				}

				return lastModified;
			});

		if (lastModifiedLong != null) {
			if (root) {
				servletContext.setAttribute(
					_LIFERAY_WAB_BUNDLE_RESOURCES_LAST_MODIFIED,
					lastModifiedLong);
			}

			return lastModifiedLong;
		}

		String curPath = null;

		long lastModified = 0;

		Queue<String> pathQueue = new LinkedList<>();

		pathQueue.offer(path);

		while ((curPath = pathQueue.poll()) != null) {
			if (curPath.charAt(curPath.length() - 1) == CharPool.SLASH) {
				Set<String> pathSet = servletContext.getResourcePaths(curPath);

				if (pathSet != null) {
					pathQueue.addAll(pathSet);
				}
			}
			else {
				long curLastModified = FileTimestampUtil.getTimestamp(
					servletContext, curPath);

				if (curLastModified > lastModified) {
					lastModified = curLastModified;
				}
			}
		}

		return lastModified;
	}

	private static final String _LIFERAY_WAB_BUNDLE_RESOURCES_LAST_MODIFIED =
		"LIFERAY_WAB_BUNDLE_RESOURCES_LAST_MODIFIED";

	private static final Log _log = LogFactoryUtil.getLog(
		ServletContextUtil.class);

	private static final ClassValue<Snapshot<ServletContext>>
		_servletContextSnapshotClassValue = new ClassValue<>() {

			@Override
			protected Snapshot<ServletContext> computeValue(Class<?> clazz) {
				Bundle bundle = FrameworkUtil.getBundle(clazz);

				if (bundle == null) {
					return null;
				}

				String symbolicName = SystemBundleUtil.escapeFilterValue(
					bundle.getSymbolicName());

				return new Snapshot<>(
					clazz, ServletContext.class,
					"(osgi.web.symbolicname=" + symbolicName + ")");
			}

		};

}