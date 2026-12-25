/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.admin.web.internal.info.item.provider;

import com.liferay.fragment.renderer.FragmentRendererController;
import com.liferay.info.item.InfoItemFieldValues;
import com.liferay.info.item.provider.InfoItemFieldValuesProvider;
import com.liferay.layout.admin.web.internal.util.LayoutInfoItemFieldValuesProviderUtil;
import com.liferay.layout.admin.web.internal.util.SegmentsExperienceLayoutUtil;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.segments.model.SegmentsExperience;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Adolfo Pérez
 */
@Component(service = InfoItemFieldValuesProvider.class)
public class LayoutSegmentsExperienceInfoItemFieldValuesProvider
	implements InfoItemFieldValuesProvider<SegmentsExperience> {

	@Override
	public InfoItemFieldValues getInfoItemFieldValues(
		SegmentsExperience segmentsExperience) {

		return LayoutInfoItemFieldValuesProviderUtil.getInfoItemFieldValues(
			_fragmentRendererController,
			SegmentsExperienceLayoutUtil.getLayout(
				_layoutLocalService, segmentsExperience),
			segmentsExperience.getSegmentsExperienceId());
	}

	@Reference
	private FragmentRendererController _fragmentRendererController;

	@Reference
	private LayoutLocalService _layoutLocalService;

}