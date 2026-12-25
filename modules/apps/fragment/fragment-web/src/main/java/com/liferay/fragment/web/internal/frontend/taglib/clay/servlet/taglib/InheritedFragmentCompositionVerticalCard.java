/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.web.internal.frontend.taglib.clay.servlet.taglib;

import com.liferay.fragment.model.FragmentComposition;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemListBuilder;
import com.liferay.portal.kernel.dao.search.RowChecker;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.util.PortalUtil;

import jakarta.portlet.RenderRequest;
import jakarta.portlet.RenderResponse;
import jakarta.portlet.ResourceURL;

import java.util.List;

/**
 * @author Shuyang Zhou
 */
public class InheritedFragmentCompositionVerticalCard
	extends BasicFragmentCompositionVerticalCard {

	public InheritedFragmentCompositionVerticalCard(
		FragmentComposition fragmentComposition, RenderRequest renderRequest,
		RenderResponse renderResponse, RowChecker rowChecker) {

		super(fragmentComposition, renderRequest, renderResponse, rowChecker);

		_fragmentComposition = fragmentComposition;
		_renderRequest = renderRequest;
		_renderResponse = renderResponse;
	}

	@Override
	public List<DropdownItem> getActionDropdownItems() {
		ResourceURL exportFragmentCompositionURL =
			_renderResponse.createResourceURL();

		exportFragmentCompositionURL.setParameter(
			"fragmentCompositionId",
			String.valueOf(_fragmentComposition.getFragmentCompositionId()));
		exportFragmentCompositionURL.setResourceID(
			"/fragment/export_fragment_compositions_and_fragment_entries");

		return DropdownItemListBuilder.add(
			() -> !_fragmentComposition.isMarketplace(),
			dropdownItem -> {
				dropdownItem.setHref(exportFragmentCompositionURL);
				dropdownItem.setIcon("export");
				dropdownItem.setLabel(
					LanguageUtil.get(
						PortalUtil.getHttpServletRequest(_renderRequest),
						"export"));
			}
		).build();
	}

	private final FragmentComposition _fragmentComposition;
	private final RenderRequest _renderRequest;
	private final RenderResponse _renderResponse;

}