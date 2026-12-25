/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.asset.taglib.internal.util;

import com.liferay.asset.kernel.model.AssetCategory;
import com.liferay.asset.kernel.service.AssetCategoryLocalServiceUtil;
import com.liferay.depot.constants.DepotConstants;
import com.liferay.depot.model.DepotEntry;
import com.liferay.depot.service.DepotEntryLocalServiceUtil;
import com.liferay.depot.util.SiteConnectedGroupGroupProviderUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.GroupLocalServiceUtil;
import com.liferay.portal.kernel.theme.PortletDisplay;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portlet.asset.service.permission.AssetCategoryPermission;

import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author Eudaldo Alonso
 */
public class AssetCategoryUtil {

	public static final String CATEGORY_SEPARATOR = "_CATEGORY_";

	public static void addPortletBreadcrumbEntries(
			long assetCategoryId, long[] groupIds,
			HttpServletRequest httpServletRequest, PortletURL portletURL)
		throws Exception {

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		PortletDisplay portletDisplay = themeDisplay.getPortletDisplay();

		boolean portletBreadcrumbEntry = false;

		if (Validator.isNotNull(portletDisplay.getId()) &&
			!portletDisplay.isFocused()) {

			portletBreadcrumbEntry = true;
		}

		addPortletBreadcrumbEntries(
			assetCategoryId, groupIds, httpServletRequest, portletURL,
			portletBreadcrumbEntry);
	}

	public static void addPortletBreadcrumbEntries(
			long assetCategoryId, long[] groupIds,
			HttpServletRequest httpServletRequest, PortletURL portletURL,
			boolean portletBreadcrumbEntry)
		throws Exception {

		AssetCategory assetCategory =
			AssetCategoryLocalServiceUtil.fetchAssetCategory(assetCategoryId);

		if (assetCategory == null) {
			return;
		}

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		if (!isViewable(assetCategory, groupIds, themeDisplay)) {
			return;
		}

		List<AssetCategory> ancestorAssetCategories =
			assetCategory.getAncestors();

		for (AssetCategory ancestorAssetCategory :
				ancestorAssetCategories.reversed()) {

			portletURL.setParameter(
				"categoryId",
				String.valueOf(ancestorAssetCategory.getCategoryId()));

			PortalUtil.addPortletBreadcrumbEntry(
				httpServletRequest,
				ancestorAssetCategory.getTitle(themeDisplay.getLocale()),
				portletURL.toString(), null, portletBreadcrumbEntry);
		}

		portletURL.setParameter("categoryId", String.valueOf(assetCategoryId));

		PortalUtil.addPortletBreadcrumbEntry(
			httpServletRequest,
			assetCategory.getTitle(themeDisplay.getLocale()),
			portletURL.toString(), null, portletBreadcrumbEntry);
	}

	public static String[] getCategoryIdsTitles(
		String categoryIds, String categoryNames, long vocabularyId,
		ThemeDisplay themeDisplay) {

		if (Validator.isNull(categoryIds)) {
			return new String[] {categoryIds, categoryNames};
		}

		List<AssetCategory> assetCategories = TransformUtil.transformToList(
			GetterUtil.getLongValues(StringUtil.split(categoryIds)),
			categoryId -> {
				AssetCategory assetCategory =
					AssetCategoryLocalServiceUtil.fetchCategory(categoryId);

				if ((assetCategory == null) ||
					(assetCategory.getVocabularyId() != vocabularyId)) {

					return null;
				}

				return assetCategory;
			});

		return new String[] {
			ListUtil.toString(
				assetCategories, AssetCategory.CATEGORY_ID_ACCESSOR),
			ListUtil.toString(
				assetCategories,
				assetCategory -> assetCategory.getTitle(
					themeDisplay.getLocale()),
				CATEGORY_SEPARATOR)
		};
	}

	public static boolean isViewable(
			AssetCategory assetCategory, long[] groupIds,
			ThemeDisplay themeDisplay)
		throws PortalException {

		if (ArrayUtil.contains(
				_getAssetCategoryGroupIds(groupIds, themeDisplay),
				assetCategory.getGroupId()) &&
			AssetCategoryPermission.contains(
				themeDisplay.getPermissionChecker(), assetCategory,
				ActionKeys.VIEW)) {

			return true;
		}

		return false;
	}

	private static long[] _getAssetCategoryGroupIds(
			long[] groupIds, ThemeDisplay themeDisplay)
		throws PortalException {

		long[] assetCategoryGroupIds =
			SiteConnectedGroupGroupProviderUtil.
				getCurrentAndAncestorSiteAndDepotGroupIds(
					ArrayUtil.append(groupIds, themeDisplay.getSiteGroupId()));

		for (long assetCategoryGroupId : assetCategoryGroupIds) {
			DepotEntry depotEntry =
				DepotEntryLocalServiceUtil.fetchGroupDepotEntry(
					assetCategoryGroupId);

			if ((depotEntry == null) ||
				(depotEntry.getType() != DepotConstants.TYPE_SPACE)) {

				continue;
			}

			Group cmsGroup = GroupLocalServiceUtil.fetchGroup(
				depotEntry.getCompanyId(), GroupConstants.CMS);

			if (cmsGroup == null) {
				break;
			}

			return ArrayUtil.append(
				assetCategoryGroupIds, cmsGroup.getGroupId());
		}

		return assetCategoryGroupIds;
	}

}