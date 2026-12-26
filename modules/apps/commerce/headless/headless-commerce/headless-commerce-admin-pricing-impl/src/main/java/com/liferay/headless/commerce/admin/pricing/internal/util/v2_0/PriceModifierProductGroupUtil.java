/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.pricing.internal.util.v2_0;

import com.liferay.commerce.pricing.exception.NoSuchPricingClassException;
import com.liferay.commerce.pricing.model.CommercePriceModifier;
import com.liferay.commerce.pricing.model.CommercePriceModifierRel;
import com.liferay.commerce.pricing.model.CommercePricingClass;
import com.liferay.commerce.pricing.service.CommercePriceModifierRelService;
import com.liferay.commerce.pricing.service.CommercePricingClassLocalService;
import com.liferay.commerce.pricing.service.CommercePricingClassService;
import com.liferay.headless.commerce.admin.pricing.dto.v2_0.PriceModifierProductGroup;
import com.liferay.headless.commerce.core.helper.ServiceContextHelper;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.lazy.referencing.LazyReferencingThreadLocal;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.List;
import java.util.Locale;

/**
 * @author Riccardo Alberti
 */
public class PriceModifierProductGroupUtil {

	public static CommercePriceModifierRel addCommercePriceModifierRel(
			CommercePricingClassService commercePricingClassService,
			CommercePriceModifierRelService commercePriceModifierRelService,
			PriceModifierProductGroup priceModifierProductGroup,
			CommercePriceModifier commercePriceModifier,
			ServiceContextHelper serviceContextHelper)
		throws PortalException {

		ServiceContext serviceContext =
			serviceContextHelper.getServiceContext();

		CommercePricingClass commercePricingClass = _getCommercePricingClass(
			commercePricingClassService, priceModifierProductGroup,
			serviceContext);

		CommercePriceModifierRel commercePriceModifierRel =
			commercePriceModifierRelService.fetchCommercePriceModifierRel(
				commercePriceModifier.getCommercePriceModifierId(),
				CommercePricingClass.class.getName(),
				commercePricingClass.getCommercePricingClassId());

		if (commercePriceModifierRel != null) {
			return commercePriceModifierRel;
		}

		return commercePriceModifierRelService.addCommercePriceModifierRel(
			commercePriceModifier.getCommercePriceModifierId(),
			CommercePricingClass.class.getName(),
			commercePricingClass.getCommercePricingClassId(), serviceContext);
	}

	public static List<CommercePriceModifierRel> getCommercePriceModifierRels(
			long commercePriceModifierId,
			CommercePriceModifierRelService commercePriceModifierRelService,
			CommercePricingClassLocalService commercePricingClassLocalService,
			Locale locale, String search, int start, int end)
		throws PortalException {

		if (Validator.isNull(search)) {
			return commercePriceModifierRelService.
				getCommercePricingClassesCommercePriceModifierRels(
					commercePriceModifierId, null, start, end);
		}

		return ListUtil.subList(
			ProductGroupUtil.filterRelsByTitle(
				CommercePriceModifierRel::getClassPK,
				commercePricingClassLocalService, locale,
				commercePriceModifierRelService.
					getCommercePricingClassesCommercePriceModifierRels(
						commercePriceModifierId, null, QueryUtil.ALL_POS,
						QueryUtil.ALL_POS),
				search),
			start, end);
	}

	public static int getCommercePriceModifierRelsCount(
			long commercePriceModifierId,
			CommercePriceModifierRelService commercePriceModifierRelService,
			CommercePricingClassLocalService commercePricingClassLocalService,
			Locale locale, String search)
		throws PortalException {

		if (Validator.isNull(search)) {
			return commercePriceModifierRelService.
				getCommercePricingClassesCommercePriceModifierRelsCount(
					commercePriceModifierId, null);
		}

		List<CommercePriceModifierRel> commercePriceModifierRels =
			getCommercePriceModifierRels(
				commercePriceModifierId, commercePriceModifierRelService,
				commercePricingClassLocalService, locale, search,
				QueryUtil.ALL_POS, QueryUtil.ALL_POS);

		return commercePriceModifierRels.size();
	}

	private static CommercePricingClass _getCommercePricingClass(
			CommercePricingClassService commercePricingClassService,
			PriceModifierProductGroup priceModifierProductGroup,
			ServiceContext serviceContext)
		throws PortalException {

		String productGroupExternalReferenceCode =
			priceModifierProductGroup.getProductGroupExternalReferenceCode();

		if (Validator.isNull(productGroupExternalReferenceCode)) {
			return commercePricingClassService.getCommercePricingClass(
				GetterUtil.getLong(
					priceModifierProductGroup.getProductGroupId()));
		}

		CommercePricingClass commercePricingClass =
			commercePricingClassService.
				fetchCommercePricingClassByExternalReferenceCode(
					productGroupExternalReferenceCode,
					serviceContext.getCompanyId());

		if (commercePricingClass != null) {
			return commercePricingClass;
		}

		long productGroupId = GetterUtil.getLong(
			priceModifierProductGroup.getProductGroupId());

		if ((productGroupId > 0) && !LazyReferencingThreadLocal.isEnabled()) {
			commercePricingClass =
				commercePricingClassService.fetchCommercePricingClass(
					productGroupId);

			if ((commercePricingClass != null) &&
				(commercePricingClass.getCompanyId() ==
					serviceContext.getCompanyId())) {

				return commercePricingClass;
			}
		}

		if (!LazyReferencingThreadLocal.isEnabled()) {
			throw new NoSuchPricingClassException(
				"Unable to find product group with external reference code " +
					productGroupExternalReferenceCode);
		}

		return commercePricingClassService.getOrAddEmptyCommercePricingClass(
			productGroupExternalReferenceCode);
	}

}