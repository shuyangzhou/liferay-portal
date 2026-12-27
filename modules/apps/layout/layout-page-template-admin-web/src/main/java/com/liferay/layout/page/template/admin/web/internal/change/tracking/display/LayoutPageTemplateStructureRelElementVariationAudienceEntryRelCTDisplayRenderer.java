/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.page.template.admin.web.internal.change.tracking.display;

import com.liferay.audiences.model.AudiencesEntry;
import com.liferay.audiences.service.AudiencesEntryLocalService;
import com.liferay.change.tracking.spi.display.BaseCTDisplayRenderer;
import com.liferay.change.tracking.spi.display.CTDisplayRenderer;
import com.liferay.layout.page.template.model.LayoutPageTemplateStructureRelElementVariation;
import com.liferay.layout.page.template.model.LayoutPageTemplateStructureRelElementVariationAudienceEntryRel;
import com.liferay.layout.page.template.service.LayoutPageTemplateStructureRelElementVariationLocalService;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.util.Portal;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Cheryl Tang
 */
@Component(service = CTDisplayRenderer.class)
public class
	LayoutPageTemplateStructureRelElementVariationAudienceEntryRelCTDisplayRenderer
		extends BaseCTDisplayRenderer
			<LayoutPageTemplateStructureRelElementVariationAudienceEntryRel> {

	@Override
	public String getEditURL(
			HttpServletRequest httpServletRequest,
			LayoutPageTemplateStructureRelElementVariationAudienceEntryRel
				layoutPageTemplateStructureRelElementVariationAudienceEntryRel)
		throws PortalException {

		LayoutPageTemplateStructureRelElementVariation
			layoutPageTemplateStructureRelElementVariation =
				_layoutPageTemplateStructureRelElementVariationLocalService.
					fetchLayoutPageTemplateStructureRelElementVariationByExternalReferenceCode(
						layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
							getLayoutPageTemplateStructureRelElementVariationERC(),
						layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
							getGroupId());

		if (layoutPageTemplateStructureRelElementVariation == null) {
			return null;
		}

		return EditURLUtil.getEditURL(
			httpServletRequest, _layoutLocalService,
			layoutPageTemplateStructureRelElementVariation.getPlid(), _portal);
	}

	@Override
	public Class<LayoutPageTemplateStructureRelElementVariationAudienceEntryRel>
		getModelClass() {

		return LayoutPageTemplateStructureRelElementVariationAudienceEntryRel.
			class;
	}

	@Override
	public String getTitle(
		Locale locale,
		LayoutPageTemplateStructureRelElementVariationAudienceEntryRel
			layoutPageTemplateStructureRelElementVariationAudienceEntryRel) {

		LayoutPageTemplateStructureRelElementVariation
			layoutPageTemplateStructureRelElementVariation =
				_layoutPageTemplateStructureRelElementVariationLocalService.
					fetchLayoutPageTemplateStructureRelElementVariationByExternalReferenceCode(
						layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
							getLayoutPageTemplateStructureRelElementVariationERC(),
						layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
							getGroupId());

		String layoutPageTemplateStructureRelElementVariationName =
			layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
				getLayoutPageTemplateStructureRelElementVariationERC();

		if (layoutPageTemplateStructureRelElementVariation != null) {
			layoutPageTemplateStructureRelElementVariationName =
				layoutPageTemplateStructureRelElementVariation.getName();
		}

		AudiencesEntry audiencesEntry =
			_audiencesEntryLocalService.
				fetchAudiencesEntryByExternalReferenceCode(
					layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
						getAudienceEntryERC(),
					layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
						getCompanyId());

		String audiencesEntryName =
			layoutPageTemplateStructureRelElementVariationAudienceEntryRel.
				getAudienceEntryERC();

		if (audiencesEntry != null) {
			audiencesEntryName = audiencesEntry.getName();
		}

		return StringBundler.concat(
			layoutPageTemplateStructureRelElementVariationName, " - ",
			audiencesEntryName);
	}

	@Reference
	private AudiencesEntryLocalService _audiencesEntryLocalService;

	@Reference
	private LayoutLocalService _layoutLocalService;

	@Reference
	private LayoutPageTemplateStructureRelElementVariationLocalService
		_layoutPageTemplateStructureRelElementVariationLocalService;

	@Reference
	private Portal _portal;

}