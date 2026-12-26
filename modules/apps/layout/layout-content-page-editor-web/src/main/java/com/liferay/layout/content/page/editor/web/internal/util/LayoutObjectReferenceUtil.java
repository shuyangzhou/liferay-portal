/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.content.page.editor.web.internal.util;

import com.liferay.info.exception.NoSuchInfoItemException;
import com.liferay.info.item.ClassPKInfoItemIdentifier;
import com.liferay.info.item.ERCInfoItemIdentifier;
import com.liferay.info.item.InfoItemIdentifier;
import com.liferay.info.item.InfoItemReference;
import com.liferay.info.item.InfoItemServiceRegistry;
import com.liferay.info.item.provider.InfoItemObjectProvider;
import com.liferay.info.pagination.Pagination;
import com.liferay.layout.list.retriever.DefaultLayoutListRetrieverContext;
import com.liferay.layout.list.retriever.LayoutListRetriever;
import com.liferay.layout.list.retriever.LayoutListRetrieverContext;
import com.liferay.layout.list.retriever.ListObjectReference;
import com.liferay.layout.list.retriever.SegmentsEntryLayoutListRetriever;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.segments.constants.SegmentsEntryConstants;
import com.liferay.segments.model.SegmentsExperience;
import com.liferay.segments.service.SegmentsExperienceLocalServiceUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Jürgen Kappler
 */
public class LayoutObjectReferenceUtil {

	public static LayoutListRetrieverContext getLayoutListRetrieverContext(
		HttpServletRequest httpServletRequest,
		InfoItemServiceRegistry infoItemServiceRegistry,
		LayoutListRetriever<?, ListObjectReference> layoutListRetriever,
		JSONObject layoutObjectReferenceJSONObject,
		ListObjectReference listObjectReference, Pagination pagination,
		long scopeGroupId, long segmentsExperienceId) {

		DefaultLayoutListRetrieverContext defaultLayoutListRetrieverContext =
			new DefaultLayoutListRetrieverContext();

		defaultLayoutListRetrieverContext.setConfiguration(
			_getConfigurationMap(layoutObjectReferenceJSONObject));
		defaultLayoutListRetrieverContext.setContextObject(
			_getInfoItem(
				httpServletRequest, infoItemServiceRegistry, scopeGroupId));
		defaultLayoutListRetrieverContext.setPagination(pagination);
		defaultLayoutListRetrieverContext.setScopeGroupId(scopeGroupId);
		defaultLayoutListRetrieverContext.setSegmentsEntryIds(
			_filterSegmentsEntryIds(
				layoutListRetriever, listObjectReference,
				segmentsExperienceId));

		return defaultLayoutListRetrieverContext;
	}

	private static long[] _filterSegmentsEntryIds(
		LayoutListRetriever<?, ListObjectReference> layoutListRetriever,
		ListObjectReference listObjectReference, long segmentsExperienceId) {

		long segmentsEntryId = SegmentsEntryConstants.ID_DEFAULT;

		SegmentsExperience segmentsExperience =
			SegmentsExperienceLocalServiceUtil.fetchSegmentsExperience(
				segmentsExperienceId);

		if (segmentsExperience != null) {
			segmentsEntryId = segmentsExperience.getSegmentsEntryId();
		}

		if (segmentsEntryId == SegmentsEntryConstants.ID_MISSING) {
			return new long[0];
		}

		if (!(layoutListRetriever instanceof
				SegmentsEntryLayoutListRetriever)) {

			return new long[] {segmentsEntryId};
		}

		SegmentsEntryLayoutListRetriever<ListObjectReference>
			segmentsEntryLayoutListRetriever =
				(SegmentsEntryLayoutListRetriever<ListObjectReference>)
					layoutListRetriever;

		if (segmentsEntryLayoutListRetriever.hasSegmentsEntryVariation(
				listObjectReference, segmentsEntryId)) {

			return new long[] {segmentsEntryId};
		}

		return new long[] {
			segmentsEntryLayoutListRetriever.getDefaultVariationSegmentsEntryId(
				listObjectReference)
		};
	}

	private static Map<String, String[]> _getConfigurationMap(
		JSONObject layoutObjectReferenceJSONObject) {

		Map<String, String[]> configuration = new HashMap<>();

		String fieldName = layoutObjectReferenceJSONObject.getString(
			"fieldName");

		if (Validator.isNotNull(fieldName)) {
			configuration.put("fieldNames", new String[] {fieldName});
		}

		JSONObject configurationJSONObject =
			layoutObjectReferenceJSONObject.getJSONObject("config");

		if (configurationJSONObject == null) {
			return configuration;
		}

		for (String key : configurationJSONObject.keySet()) {
			List<String> values = new ArrayList<>();

			Object object = configurationJSONObject.get(key);

			if (object instanceof JSONArray) {
				JSONArray jsonArray = configurationJSONObject.getJSONArray(key);

				for (int i = 0; i < jsonArray.length(); i++) {
					values.add(jsonArray.getString(i));
				}
			}
			else {
				values.add(String.valueOf(object));
			}

			configuration.put(key, values.toArray(new String[0]));
		}

		return configuration;
	}

	private static Object _getInfoItem(
		HttpServletRequest httpServletRequest,
		InfoItemServiceRegistry infoItemServiceRegistry, long scopeGroupId) {

		String className = PortalUtil.fetchClassName(
			ParamUtil.getLong(httpServletRequest, "classNameId"));

		long classPK = ParamUtil.getLong(httpServletRequest, "classPK");
		String externalReferenceCode = ParamUtil.getString(
			httpServletRequest, "externalReferenceCode");

		if (Validator.isNull(className) ||
			((classPK <= 0) && Validator.isNull(externalReferenceCode))) {

			return null;
		}

		InfoItemIdentifier infoItemIdentifier = null;
		InfoItemObjectProvider<Object> infoItemObjectProvider = null;

		if (classPK > 0) {
			infoItemIdentifier = new ClassPKInfoItemIdentifier(classPK);
			infoItemObjectProvider =
				(InfoItemObjectProvider<Object>)
					infoItemServiceRegistry.getFirstInfoItemService(
						InfoItemObjectProvider.class, className,
						ClassPKInfoItemIdentifier.INFO_ITEM_SERVICE_FILTER);
		}

		if ((infoItemObjectProvider == null) &&
			Validator.isNotNull(externalReferenceCode)) {

			infoItemIdentifier = new ERCInfoItemIdentifier(
				externalReferenceCode,
				ParamUtil.getString(
					httpServletRequest, "scopeExternalReferenceCode", null));
			infoItemObjectProvider =
				(InfoItemObjectProvider<Object>)
					infoItemServiceRegistry.getFirstInfoItemService(
						InfoItemObjectProvider.class, className,
						ERCInfoItemIdentifier.INFO_ITEM_SERVICE_FILTER);
		}

		if (infoItemObjectProvider == null) {
			return null;
		}

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		if (!InfoItemPermissionUtil.hasViewPermission(
				new InfoItemReference(className, infoItemIdentifier),
				infoItemServiceRegistry, themeDisplay.getPermissionChecker())) {

			return null;
		}

		try {
			return infoItemObjectProvider.getInfoItem(
				scopeGroupId, infoItemIdentifier);
		}
		catch (NoSuchInfoItemException noSuchInfoItemException) {
			if (_log.isDebugEnabled()) {
				_log.debug(noSuchInfoItemException);
			}
		}

		return null;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		LayoutObjectReferenceUtil.class);

}