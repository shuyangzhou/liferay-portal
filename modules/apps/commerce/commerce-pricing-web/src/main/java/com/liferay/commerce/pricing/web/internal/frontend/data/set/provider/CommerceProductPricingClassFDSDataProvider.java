/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.pricing.web.internal.frontend.data.set.provider;

import com.liferay.commerce.pricing.model.CommercePricingClass;
import com.liferay.commerce.pricing.service.CommercePricingClassCPDefinitionRelService;
import com.liferay.commerce.pricing.service.CommercePricingClassService;
import com.liferay.commerce.pricing.web.internal.constants.CommercePricingFDSNames;
import com.liferay.commerce.pricing.web.internal.model.ProductPricingClass;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.frontend.data.set.provider.search.FDSKeywords;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.CharPool;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Riccardo Alberti
 */
@Component(
	property = "fds.data.provider.key=" + CommercePricingFDSNames.PRODUCT_PRICING_CLASSES,
	service = FDSDataProvider.class
)
public class CommerceProductPricingClassFDSDataProvider
	implements FDSDataProvider<ProductPricingClass> {

	@Override
	public List<ProductPricingClass> getItems(
			FDSKeywords fdsKeywords, FDSPagination fdsPagination,
			HttpServletRequest httpServletRequest, Sort sort)
		throws PortalException {

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		long cpDefinitionId = ParamUtil.getLong(
			httpServletRequest, "cpDefinitionId");

		return TransformUtil.transform(
			_getCommercePricingClasses(
				cpDefinitionId, fdsKeywords.getKeywords(),
				themeDisplay.getLocale(), fdsPagination.getStartPosition(),
				fdsPagination.getEndPosition()),
			commercePricingClass -> new ProductPricingClass(
				cpDefinitionId,
				commercePricingClass.getCommercePricingClassId(),
				commercePricingClass.getTitle(themeDisplay.getLocale()),
				_commercePricingClassCPDefinitionRelService.
					getCommercePricingClassCPDefinitionRelsCount(
						commercePricingClass.getCommercePricingClassId())));
	}

	@Override
	public int getItemsCount(
			FDSKeywords fdsKeywords, HttpServletRequest httpServletRequest)
		throws PortalException {

		long cpDefinitionId = ParamUtil.getLong(
			httpServletRequest, "cpDefinitionId");

		String keywords = fdsKeywords.getKeywords();

		if (Validator.isNull(keywords)) {
			return _commercePricingClassService.getCommercePricingClassesCount(
				cpDefinitionId, null);
		}

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		List<CommercePricingClass> commercePricingClasses =
			_getCommercePricingClasses(
				cpDefinitionId, keywords, themeDisplay.getLocale(),
				QueryUtil.ALL_POS, QueryUtil.ALL_POS);

		return commercePricingClasses.size();
	}

	private List<CommercePricingClass> _getCommercePricingClasses(
			long cpDefinitionId, String keywords, Locale locale, int start,
			int end)
		throws PortalException {

		if (Validator.isNull(keywords)) {
			return _commercePricingClassService.searchByCPDefinitionId(
				cpDefinitionId, null, start, end);
		}

		String[] lowerCaseKeywords = StringUtil.split(
			StringUtil.removeChar(
				StringUtil.toLowerCase(keywords), CharPool.QUOTE),
			CharPool.SPACE);

		return ListUtil.subList(
			ListUtil.filter(
				_commercePricingClassService.searchByCPDefinitionId(
					cpDefinitionId, null, QueryUtil.ALL_POS, QueryUtil.ALL_POS),
				commercePricingClass -> _hasKeyword(
					lowerCaseKeywords,
					StringUtil.toLowerCase(
						commercePricingClass.getTitle(locale)))),
			start, end);
	}

	private boolean _hasKeyword(String[] keywords, String title) {
		for (String keyword : keywords) {
			if (!keyword.isEmpty() && title.contains(keyword)) {
				return true;
			}
		}

		return false;
	}

	@Reference
	private CommercePricingClassCPDefinitionRelService
		_commercePricingClassCPDefinitionRelService;

	@Reference
	private CommercePricingClassService _commercePricingClassService;

}