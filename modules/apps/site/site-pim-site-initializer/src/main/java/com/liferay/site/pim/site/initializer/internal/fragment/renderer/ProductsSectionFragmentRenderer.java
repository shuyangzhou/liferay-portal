/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.pim.site.initializer.internal.fragment.renderer;

import com.liferay.portal.kernel.language.Language;
import com.liferay.site.pim.site.initializer.internal.display.context.ProductsSectionDisplayContext;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Stefano Motta
 */
public class ProductsSectionFragmentRenderer
	extends BaseJSPSectionFragmentRenderer<ProductsSectionDisplayContext> {

	public ProductsSectionFragmentRenderer(
		Language language, ServletContext servletContext) {

		super(language, servletContext);
	}

	@Override
	public String getCollectionKey() {
		return "pim";
	}

	@Override
	protected ProductsSectionDisplayContext getDisplayContext(
		HttpServletRequest httpServletRequest) {

		return new ProductsSectionDisplayContext(httpServletRequest);
	}

	@Override
	protected String getLabelKey() {
		return "products";
	}

}