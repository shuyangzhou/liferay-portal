/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.analytics.machine.learning.internal.batch.engine.v1_0;

import com.liferay.analytics.dxp.entity.rest.dto.v1_0.AnalyticsMostViewedContentRecommendation;
import com.liferay.analytics.machine.learning.content.MostViewedContentRecommendation;
import com.liferay.analytics.machine.learning.content.MostViewedContentRecommendationManager;
import com.liferay.batch.engine.BatchEngineTaskItemDelegate;
import com.liferay.portal.kernel.util.ArrayUtil;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Riccardo Ferrari
 */
@Component(
	scope = ServiceScope.PROTOTYPE, service = BatchEngineTaskItemDelegate.class
)
public class AnalyticsMostViewedContentRecommendationBatchEngineTaskItemDelegate
	extends BaseRecommendationBatchEngineTaskItemDelegate
		<AnalyticsMostViewedContentRecommendation> {

	@Override
	public Class<AnalyticsMostViewedContentRecommendation> getItemClass() {
		return AnalyticsMostViewedContentRecommendation.class;
	}

	@Override
	protected void doCreateItem(
			AnalyticsMostViewedContentRecommendation
				analyticsMostViewedContentRecommendation)
		throws Exception {

		MostViewedContentRecommendation mostViewedContentRecommendation =
			new MostViewedContentRecommendation();

		Long[] assetCategoryIds =
			analyticsMostViewedContentRecommendation.getAssetCategoryIds();

		if (assetCategoryIds != null) {
			mostViewedContentRecommendation.setAssetCategoryIds(
				ArrayUtil.toArray(assetCategoryIds));
		}

		mostViewedContentRecommendation.setCompanyId(
			contextCompany.getCompanyId());
		mostViewedContentRecommendation.setCreateDate(
			analyticsMostViewedContentRecommendation.getCreateDate());
		mostViewedContentRecommendation.setJobId(
			analyticsMostViewedContentRecommendation.getJobId());
		mostViewedContentRecommendation.setRecommendedEntryClassPK(
			analyticsMostViewedContentRecommendation.
				getRecommendedAssetEntryId());
		mostViewedContentRecommendation.setScore(
			analyticsMostViewedContentRecommendation.getScore());

		_mostViewedContentRecommendationManager.
			addMostViewedContentRecommendation(mostViewedContentRecommendation);
	}

	@Reference
	private MostViewedContentRecommendationManager
		_mostViewedContentRecommendationManager;

}