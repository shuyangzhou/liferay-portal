/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.sharepoint;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.configuration.Filter;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.util.HttpComponentsUtil;
import com.liferay.portal.kernel.util.InstancePool;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.PropsUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.webdav.WebDAVException;
import com.liferay.portal.kernel.webdav.WebDAVUtil;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Bruno Farache
 */
public class SharepointUtil {

	public static final String VEERMER_URLENCODED =
		"application/x-vermeer-urlencoded";

	public static final String VERSION = "6.0.2.8117";

	public static long getGroupId(String path) {
		long groupId = 0;

		long companyId = CompanyThreadLocal.getCompanyId();

		try {
			groupId = WebDAVUtil.getGroupId(companyId, path);
		}
		catch (WebDAVException webDAVException) {
			if (_log.isWarnEnabled()) {
				_log.warn(
					"Unable to get groupId for path " + path, webDAVException);
			}
		}

		return groupId;
	}

	public static String[] getPathArray(String path) {
		path = HttpComponentsUtil.fixPath(path, true, true);

		return StringUtil.split(path, CharPool.SLASH);
	}

	public static SharepointStorage getStorage(String path) {
		if (path == null) {
			return null;
		}

		String storageClass = null;

		String[] pathArray = getPathArray(path);

		if (pathArray.length == 0) {
			storageClass = CompanySharepointStorageImpl.class.getName();
		}
		else if (pathArray.length == 1) {
			storageClass = GroupSharepointStorageImpl.class.getName();
		}
		else if (pathArray.length >= 2) {
			storageClass = getStorageClass(pathArray[1]);
		}

		if (_log.isInfoEnabled()) {
			_log.info(
				StringBundler.concat(
					"Storage class for path ", path, " is ", storageClass));
		}

		return (SharepointStorage)InstancePool.get(storageClass);
	}

	public static String getStorageClass(String token) {
		for (Map.Entry<String, String> entry : _storageMap.entrySet()) {
			String value = entry.getValue();

			if (value.equals(token)) {
				return entry.getKey();
			}
		}

		return null;
	}

	public static Collection<String> getStorageTokens() {
		return _storageMap.values();
	}

	public static String replaceBackSlashes(String value) {
		return StringUtil.replace(value, '\\', StringPool.BLANK);
	}

	public static String stripService(String url, boolean trailingSlash) {
		url = _stripService(url, "sharepoint", trailingSlash);

		return _stripService(url, "webdav", trailingSlash);
	}

	private static Map<String, String> _createStorageMap() {
		Map<String, String> storageMap = new HashMap<>();

		String[] tokens = PropsUtil.getArray(
			PropsKeys.SHAREPOINT_STORAGE_TOKENS);

		for (String token : tokens) {
			Filter filter = new Filter(token);

			String className = PropsUtil.get(
				PropsKeys.SHAREPOINT_STORAGE_CLASS, filter);

			if (Validator.isNull(className)) {
				continue;
			}

			storageMap.put(className, token);
		}

		return storageMap;
	}

	private static String _stripService(
		String url, String service, boolean trailingSlash) {

		if (trailingSlash) {
			service = service + StringPool.SLASH;
		}
		else {
			service = StringPool.SLASH + service;
		}

		int pos = url.lastIndexOf(service);

		if (pos != -1) {
			url = url.substring(pos + service.length());
		}

		return url;
	}

	private static final Log _log = LogFactoryUtil.getLog(SharepointUtil.class);

	private static final Map<String, String> _storageMap = _createStorageMap();

}