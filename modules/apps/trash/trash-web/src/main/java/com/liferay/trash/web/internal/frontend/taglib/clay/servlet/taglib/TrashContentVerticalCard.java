/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.trash.web.internal.frontend.taglib.clay.servlet.taglib;

import com.liferay.frontend.taglib.clay.servlet.taglib.VerticalCard;
import com.liferay.portal.kernel.model.TrashedModel;
import com.liferay.portal.kernel.portlet.LiferayPortletResponse;
import com.liferay.portal.kernel.security.permission.ResourceActionsUtil;
import com.liferay.portal.kernel.trash.TrashRenderer;

import jakarta.portlet.RenderRequest;

/**
 * @author Pavel Savinov
 */
public class TrashContentVerticalCard
	extends BaseTrashContentCard implements VerticalCard {

	public TrashContentVerticalCard(
		TrashedModel trashedModel, TrashRenderer trashRenderer,
		LiferayPortletResponse liferayPortletResponse,
		RenderRequest renderRequest, String viewContentURL) {

		super(
			trashedModel, trashRenderer, liferayPortletResponse, renderRequest,
			viewContentURL);
	}

	@Override
	public String getSubtitle() {
		return ResourceActionsUtil.getModelResource(
			themeDisplay.getLocale(), trashRenderer.getClassName());
	}

}