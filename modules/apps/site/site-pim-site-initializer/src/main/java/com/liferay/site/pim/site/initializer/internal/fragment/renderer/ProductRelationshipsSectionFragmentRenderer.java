/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.pim.site.initializer.internal.fragment.renderer;

import com.liferay.frontend.data.set.serializer.FDSSerializer;
import com.liferay.info.constants.InfoDisplayWebKeys;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectEntryLocalService;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.site.pim.site.initializer.internal.display.context.ProductRelationshipsDisplayContext;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Stefano Motta
 */
public class ProductRelationshipsSectionFragmentRenderer
	extends BaseJSPSectionFragmentRenderer<ProductRelationshipsDisplayContext> {

	public ProductRelationshipsSectionFragmentRenderer(
		FDSSerializer fdsSerializer, Language language,
		ObjectEntryLocalService objectEntryLocalService,
		ServletContext servletContext) {

		super(language, servletContext);

		_fdsSerializer = fdsSerializer;
		_objectEntryLocalService = objectEntryLocalService;
	}

	@Override
	public String getCollectionKey() {
		return "pim";
	}

	@Override
	public boolean isSelectable(HttpServletRequest httpServletRequest) {
		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		return FeatureFlagManagerUtil.isEnabled(
			themeDisplay.getCompanyId(), "LPD-96666");
	}

	@Override
	protected ProductRelationshipsDisplayContext getDisplayContext(
		HttpServletRequest httpServletRequest) {

		Object infoItem = httpServletRequest.getAttribute(
			InfoDisplayWebKeys.INFO_ITEM);

		if (!(infoItem instanceof ObjectEntry)) {
			return null;
		}

		return new ProductRelationshipsDisplayContext(
			_fdsSerializer, httpServletRequest, _objectEntryLocalService);
	}

	@Override
	protected String getLabelKey() {
		return "product-relationships";
	}

	private final FDSSerializer _fdsSerializer;
	private final ObjectEntryLocalService _objectEntryLocalService;

}