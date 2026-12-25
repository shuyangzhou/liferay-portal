/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.site.provider;

import com.liferay.asset.kernel.model.AssetCategory;
import com.liferay.asset.kernel.model.AssetCategoryTable;
import com.liferay.asset.kernel.model.AssetVocabulary;
import com.liferay.asset.kernel.model.AssetVocabularyConstants;
import com.liferay.asset.kernel.model.AssetVocabularyTable;
import com.liferay.asset.kernel.service.AssetCategoryLocalService;
import com.liferay.asset.kernel.service.AssetCategoryService;
import com.liferay.asset.kernel.service.AssetVocabularyService;
import com.liferay.commerce.product.constants.CPPortletKeys;
import com.liferay.commerce.product.url.CPFriendlyURL;
import com.liferay.friendly.url.model.FriendlyURLEntryUrlTitles;
import com.liferay.friendly.url.service.FriendlyURLEntryLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutSet;
import com.liferay.portal.kernel.model.LayoutTypeController;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.UnicodeProperties;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.util.LayoutTypeControllerTracker;
import com.liferay.site.configuration.manager.SitemapConfigurationManager;
import com.liferay.site.manager.SitemapManager;
import com.liferay.site.provider.SitemapURLProvider;
import com.liferay.site.provider.helper.SitemapURLProviderHelper;

import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Alec Sloan
 */
@Component(
	property = "model.class.name=com.liferay.asset.kernel.model.AssetCategory",
	service = SitemapURLProvider.class
)
public class AssetCategorySitemapURLProvider implements SitemapURLProvider {

	@Override
	public String getClassName() {
		return AssetCategory.class.getName();
	}

	@Override
	public Date getModifiedDate(long companyId, long groupId)
		throws PortalException {

		Company company = _companyLocalService.getCompany(companyId);

		List<Date> modifiedDates = _assetCategoryLocalService.dslQuery(
			DSLQueryFactoryUtil.select(
				AssetCategoryTable.INSTANCE.modifiedDate
			).from(
				AssetCategoryTable.INSTANCE
			).innerJoinON(
				AssetVocabularyTable.INSTANCE,
				AssetVocabularyTable.INSTANCE.vocabularyId.eq(
					AssetCategoryTable.INSTANCE.vocabularyId)
			).where(
				AssetVocabularyTable.INSTANCE.groupId.eq(
					company.getGroupId()
				).and(
					AssetVocabularyTable.INSTANCE.visibilityType.neq(
						AssetVocabularyConstants.VISIBILITY_TYPE_INTERNAL)
				).and(
					AssetCategoryTable.INSTANCE.modifiedDate.isNotNull()
				)
			).orderBy(
				AssetCategoryTable.INSTANCE.modifiedDate.descending()
			).limit(
				0, 1
			));

		if (modifiedDates.isEmpty()) {
			return null;
		}

		return modifiedDates.get(0);
	}

	@Override
	public boolean isInclude(long companyId, long groupId)
		throws PortalException {

		return _sitemapConfigurationManager.includeCategoriesGroupEnabled(
			companyId, groupId);
	}

	@Override
	public void visitLayout(
			Element element, String layoutUuid, LayoutSet layoutSet,
			ThemeDisplay themeDisplay)
		throws PortalException {

		Layout layout = _layoutLocalService.fetchLayoutByUuidAndGroupId(
			layoutUuid, layoutSet.getGroupId(), layoutSet.isPrivateLayout());

		if ((layout == null) || !_isInclude(layout)) {
			return;
		}

		_visitAssetCategories(element, layout, themeDisplay);
	}

	@Override
	public void visitLayoutSet(
			Element element, LayoutSet layoutSet, ThemeDisplay themeDisplay)
		throws PortalException {

		Map<String, LayoutTypeController> layoutTypeControllers =
			LayoutTypeControllerTracker.getLayoutTypeControllers();

		for (Map.Entry<String, LayoutTypeController> entry :
				layoutTypeControllers.entrySet()) {

			LayoutTypeController layoutTypeController = entry.getValue();

			if (!layoutTypeController.isSitemapable()) {
				continue;
			}

			List<Layout> layouts = _layoutLocalService.getAllLayouts(
				layoutSet.getGroupId(), layoutSet.isPrivateLayout(),
				entry.getKey());

			for (Layout layout : layouts) {
				if (!_isInclude(layout)) {
					continue;
				}

				_visitAssetCategories(element, layout, themeDisplay);

				return;
			}
		}
	}

	private boolean _isInclude(Layout layout) {
		if (layout.isSystem() ||
			_sitemapURLProviderHelper.isExcludeLayoutFromSitemap(layout) ||
			!SitemapURLProviderUtil.hasPortletId(
				layout, CPPortletKeys.CP_CATEGORY_CONTENT_WEB)) {

			return false;
		}

		return true;
	}

	private void _visitAssetCategories(
			Element element, Layout layout, ThemeDisplay themeDisplay)
		throws PortalException {

		Company company = _companyLocalService.getCompany(
			layout.getCompanyId());

		List<AssetVocabulary> assetVocabularies =
			_assetVocabularyService.getGroupVocabularies(
				company.getGroupId(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
				null);

		Set<Locale> availableLocales = _language.getAvailableLocales(
			layout.getGroupId());
		long classNameId = _portal.getClassNameId(AssetCategory.class);
		String currentSiteURL = _portal.getGroupFriendlyURL(
			layout.getLayoutSet(), themeDisplay, false, false);
		UnicodeProperties typeSettingsUnicodeProperties =
			layout.getTypeSettingsProperties();
		String urlSeparator = _cpFriendlyURL.getAssetCategoryURLSeparator(
			themeDisplay.getCompanyId());

		for (AssetVocabulary assetVocabulary : assetVocabularies) {
			if (assetVocabulary.getVisibilityType() ==
					AssetVocabularyConstants.VISIBILITY_TYPE_INTERNAL) {

				continue;
			}

			List<AssetCategory> assetCategories =
				_assetCategoryService.getVocabularyCategories(
					assetVocabulary.getVocabularyId(), QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null);

			Map<Long, FriendlyURLEntryUrlTitles> friendlyURLEntryUrlTitlesMap =
				_friendlyURLEntryLocalService.
					getMainFriendlyURLEntryUrlTitlesMap(
						classNameId,
						ListUtil.toLongArray(
							assetCategories,
							AssetCategory.CATEGORY_ID_ACCESSOR));

			for (AssetCategory assetCategory : assetCategories) {
				FriendlyURLEntryUrlTitles friendlyURLEntryUrlTitles =
					friendlyURLEntryUrlTitlesMap.get(
						assetCategory.getCategoryId());

				if (friendlyURLEntryUrlTitles == null) {
					continue;
				}

				_visitAssetCategory(
					availableLocales, currentSiteURL, element,
					friendlyURLEntryUrlTitles, layout,
					assetCategory.getModifiedDate(), themeDisplay,
					typeSettingsUnicodeProperties, urlSeparator);
			}
		}
	}

	private void _visitAssetCategory(
			Set<Locale> availableLocales, String currentSiteURL,
			Element element,
			FriendlyURLEntryUrlTitles friendlyURLEntryUrlTitles, Layout layout,
			Date modifiedDate, ThemeDisplay themeDisplay,
			UnicodeProperties typeSettingsUnicodeProperties,
			String urlSeparator)
		throws PortalException {

		Map<String, String> languageIdToUrlTitleMap =
			friendlyURLEntryUrlTitles.getLanguageIdToUrlTitleMap();

		Map<Locale, String> alternateFriendlyURLs =
			SitemapURLProviderUtil.getAlternateFriendlyURLs(
				_portal.getAlternateURLs(
					currentSiteURL + urlSeparator +
						friendlyURLEntryUrlTitles.getUrlTitle(StringPool.BLANK),
					themeDisplay, layout, availableLocales),
				languageIdToUrlTitleMap.keySet());

		String categoryFriendlyURL = alternateFriendlyURLs.get(
			_portal.getLocale(themeDisplay.getRequest()));

		for (String alternateFriendlyURL : alternateFriendlyURLs.values()) {
			_sitemapManager.addURLElement(
				element, alternateFriendlyURL, typeSettingsUnicodeProperties,
				modifiedDate, categoryFriendlyURL, alternateFriendlyURLs,
				layout.getGroupId());
		}
	}

	@Reference
	private AssetCategoryLocalService _assetCategoryLocalService;

	@Reference
	private AssetCategoryService _assetCategoryService;

	@Reference
	private AssetVocabularyService _assetVocabularyService;

	@Reference
	private CompanyLocalService _companyLocalService;

	@Reference
	private CPFriendlyURL _cpFriendlyURL;

	@Reference
	private FriendlyURLEntryLocalService _friendlyURLEntryLocalService;

	@Reference
	private Language _language;

	@Reference
	private LayoutLocalService _layoutLocalService;

	@Reference
	private Portal _portal;

	@Reference
	private SitemapConfigurationManager _sitemapConfigurationManager;

	@Reference
	private SitemapManager _sitemapManager;

	@Reference
	private SitemapURLProviderHelper _sitemapURLProviderHelper;

}