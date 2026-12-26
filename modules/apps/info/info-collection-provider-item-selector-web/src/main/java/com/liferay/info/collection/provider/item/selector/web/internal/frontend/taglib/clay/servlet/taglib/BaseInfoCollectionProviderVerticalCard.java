/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.info.collection.provider.item.selector.web.internal.frontend.taglib.clay.servlet.taglib;

import com.liferay.frontend.taglib.clay.servlet.taglib.BaseVerticalCard;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.LabelItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.LabelItemListBuilder;
import com.liferay.info.collection.provider.BetaInfoCollectionProvider;
import com.liferay.info.collection.provider.DeprecatedInfoCollectionProvider;
import com.liferay.info.collection.provider.FilteredInfoCollectionProvider;
import com.liferay.info.collection.provider.InfoCollectionProvider;
import com.liferay.portal.kernel.dao.search.RowChecker;
import com.liferay.portal.kernel.language.LanguageUtil;

import jakarta.portlet.RenderRequest;

import java.util.List;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseInfoCollectionProviderVerticalCard
	extends BaseVerticalCard {

	public BaseInfoCollectionProviderVerticalCard(
		InfoCollectionProvider<?> infoCollectionProvider,
		RenderRequest renderRequest, RowChecker rowChecker) {

		super(null, renderRequest, rowChecker);

		this.infoCollectionProvider = infoCollectionProvider;
	}

	@Override
	public String getCssClass() {
		return "card-interactive card-interactive-secondary";
	}

	@Override
	public String getIcon() {
		return "list";
	}

	@Override
	public String getInputValue() {
		return null;
	}

	@Override
	public List<LabelItem> getLabels() {
		if (infoCollectionProvider instanceof BetaInfoCollectionProvider) {
			return LabelItemListBuilder.add(
				labelItem -> {
					labelItem.setDisplayType("info");
					labelItem.setLabel(
						LanguageUtil.get(themeDisplay.getLocale(), "beta"));
				}
			).build();
		}

		if (infoCollectionProvider instanceof
				DeprecatedInfoCollectionProvider<?>) {

			return LabelItemListBuilder.add(
				labelItem -> {
					labelItem.setDisplayType("warning");
					labelItem.setLabel(
						LanguageUtil.get(
							themeDisplay.getLocale(), "deprecated"));
				}
			).build();
		}

		return super.getLabels();
	}

	@Override
	public String getStickerIcon() {
		if (infoCollectionProvider instanceof FilteredInfoCollectionProvider) {
			return "filter";
		}

		return super.getStickerIcon();
	}

	@Override
	public Boolean isFlushHorizontal() {
		return true;
	}

	protected final InfoCollectionProvider<?> infoCollectionProvider;

}