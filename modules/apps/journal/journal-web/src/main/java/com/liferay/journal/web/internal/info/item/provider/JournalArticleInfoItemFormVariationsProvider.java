/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.web.internal.info.item.provider;

import com.liferay.depot.util.SiteConnectedGroupGroupProviderUtil;
import com.liferay.dynamic.data.mapping.info.item.provider.DDMStructureInfoItemFormVariationsProvider;
import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.dynamic.data.mapping.service.DDMStructureLocalService;
import com.liferay.info.item.InfoItemFormVariation;
import com.liferay.info.item.provider.InfoItemFormVariationsProvider;
import com.liferay.info.localized.InfoLocalizedValue;
import com.liferay.journal.model.JournalArticle;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Localization;
import com.liferay.portal.kernel.util.Portal;

import java.util.Collection;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Jorge Ferrer
 */
@Component(service = InfoItemFormVariationsProvider.class)
public class JournalArticleInfoItemFormVariationsProvider
	implements DDMStructureInfoItemFormVariationsProvider<JournalArticle> {

	@Override
	public long getDDMStructureId(String formVariationKey) {
		return GetterUtil.getLong(formVariationKey);
	}

	@Override
	public InfoItemFormVariation getInfoItemFormVariation(
		long groupId, String formVariationKey) {

		DDMStructure ddmStructure = _ddmStructureLocalService.fetchStructure(
			groupId, _portal.getClassNameId(JournalArticle.class.getName()),
			formVariationKey);

		if (ddmStructure == null) {
			ddmStructure = _ddmStructureLocalService.fetchStructure(
				GetterUtil.getLong(formVariationKey));
		}

		if (ddmStructure == null) {
			return null;
		}

		return _toInfoItemFormVariation(
			ddmStructure, ddmStructure.getStructureKey(), groupId);
	}

	@Override
	public InfoItemFormVariation
		getInfoItemFormVariationByExternalReferenceCode(
			String externalReferenceCode, long groupId) {

		DDMStructure ddmStructure = _ddmStructureLocalService.fetchStructure(
			groupId, _portal.getClassNameId(JournalArticle.class.getName()),
			externalReferenceCode, true);

		if (ddmStructure == null) {
			return null;
		}

		return _toInfoItemFormVariation(
			ddmStructure, externalReferenceCode, groupId);
	}

	@Override
	public String getInfoItemFormVariationClassName() {
		return DDMStructure.class.getName();
	}

	@Override
	public Collection<InfoItemFormVariation> getInfoItemFormVariations(
		long groupId) {

		try {
			return getInfoItemFormVariations(
				_getCurrentAndAncestorSiteGroupIds(groupId));
		}
		catch (PortalException portalException) {
			throw new RuntimeException(
				"An unexpected error occurred", portalException);
		}
	}

	@Override
	public Collection<InfoItemFormVariation> getInfoItemFormVariations(
		long[] groupIds) {

		return TransformUtil.transform(
			_ddmStructureLocalService.getStructures(
				groupIds,
				_portal.getClassNameId(JournalArticle.class.getName())),
			ddmStructure -> _toInfoItemFormVariation(
				ddmStructure, ddmStructure.getStructureKey(),
				ddmStructure.getGroupId()));
	}

	@Override
	public Collection<InfoItemFormVariation>
		getInfoItemFormVariationsByCompanyId(long companyId) {

		return TransformUtil.transform(
			_ddmStructureLocalService.getClassStructures(
				companyId,
				_portal.getClassNameId(JournalArticle.class.getName())),
			ddmStructure -> _toInfoItemFormVariation(
				ddmStructure, ddmStructure.getStructureKey(),
				ddmStructure.getGroupId()));
	}

	private long[] _getCurrentAndAncestorSiteGroupIds(long groupId)
		throws PortalException {

		return SiteConnectedGroupGroupProviderUtil.
			getCurrentAndAncestorSiteAndDepotGroupIds(groupId, false, true);
	}

	private InfoItemFormVariation _toInfoItemFormVariation(
		DDMStructure ddmStructure, String externalReferenceCode, long groupId) {

		return new InfoItemFormVariation(
			externalReferenceCode, groupId,
			String.valueOf(ddmStructure.getStructureId()),
			InfoLocalizedValue.<String>builder(
			).defaultLocale(
				LocaleUtil.fromLanguageId(ddmStructure.getDefaultLanguageId())
			).values(
				_localization.getLocalizationMap(ddmStructure.getName(), true)
			).build());
	}

	@Reference
	private DDMStructureLocalService _ddmStructureLocalService;

	@Reference
	private Localization _localization;

	@Reference
	private Portal _portal;

}