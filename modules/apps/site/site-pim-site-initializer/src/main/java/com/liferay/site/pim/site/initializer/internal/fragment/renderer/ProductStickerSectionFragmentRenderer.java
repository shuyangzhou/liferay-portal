/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.pim.site.initializer.internal.fragment.renderer;

import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.site.pim.site.initializer.internal.display.context.ProductStickerDisplayContext;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Tancredi Covioli
 */
public class ProductStickerSectionFragmentRenderer
	extends BaseJSPSectionFragmentRenderer<ProductStickerDisplayContext> {

	public ProductStickerSectionFragmentRenderer(
		Language language, ServletContext servletContext) {

		super(language, servletContext);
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
	protected ProductStickerDisplayContext getDisplayContext(
		HttpServletRequest httpServletRequest) {

		return new ProductStickerDisplayContext(httpServletRequest);
	}

	@Override
	protected String getJSPPath() {
		return "/product_sticker.jsp";
	}

	@Override
	protected String getLabelKey() {
		return "product-image";
	}

}