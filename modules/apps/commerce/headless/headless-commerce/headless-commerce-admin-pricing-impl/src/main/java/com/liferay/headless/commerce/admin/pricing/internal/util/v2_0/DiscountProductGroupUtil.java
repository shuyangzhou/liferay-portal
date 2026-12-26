/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.pricing.internal.util.v2_0;

import com.liferay.commerce.discount.model.CommerceDiscount;
import com.liferay.commerce.discount.model.CommerceDiscountRel;
import com.liferay.commerce.discount.service.CommerceDiscountRelService;
import com.liferay.commerce.pricing.exception.NoSuchPricingClassException;
import com.liferay.commerce.pricing.model.CommercePricingClass;
import com.liferay.commerce.pricing.service.CommercePricingClassLocalService;
import com.liferay.commerce.pricing.service.CommercePricingClassService;
import com.liferay.headless.commerce.admin.pricing.dto.v2_0.DiscountProductGroup;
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
 * @author Alessio Antonio Rendina
 */
public class DiscountProductGroupUtil {

	public static CommerceDiscountRel addCommerceDiscountRel(
			CommercePricingClassService commercePricingClassService,
			CommerceDiscountRelService commerceDiscountRelService,
			DiscountProductGroup discountProductGroup,
			CommerceDiscount commerceDiscount,
			ServiceContextHelper serviceContextHelper)
		throws PortalException {

		ServiceContext serviceContext =
			serviceContextHelper.getServiceContext();

		CommercePricingClass commercePricingClass = _getCommercePricingClass(
			commercePricingClassService, discountProductGroup, serviceContext);

		CommerceDiscountRel commerceDiscountRel =
			commerceDiscountRelService.fetchCommerceDiscountRel(
				commerceDiscount.getCommerceDiscountId(),
				CommercePricingClass.class.getName(),
				commercePricingClass.getCommercePricingClassId());

		if (commerceDiscountRel != null) {
			return commerceDiscountRel;
		}

		return commerceDiscountRelService.addCommerceDiscountRel(
			commerceDiscount.getCommerceDiscountId(),
			CommercePricingClass.class.getName(),
			commercePricingClass.getCommercePricingClassId(), null,
			serviceContext);
	}

	public static List<CommerceDiscountRel> getCommerceDiscountRels(
			long commerceDiscountId,
			CommerceDiscountRelService commerceDiscountRelService,
			CommercePricingClassLocalService commercePricingClassLocalService,
			Locale locale, String search, int start, int end)
		throws PortalException {

		if (Validator.isNull(search)) {
			return commerceDiscountRelService.
				getCommercePricingClassesByCommerceDiscountId(
					commerceDiscountId, null, start, end);
		}

		return ListUtil.subList(
			ProductGroupUtil.filterRelsByTitle(
				CommerceDiscountRel::getClassPK,
				commercePricingClassLocalService, locale,
				commerceDiscountRelService.
					getCommercePricingClassesByCommerceDiscountId(
						commerceDiscountId, null, QueryUtil.ALL_POS,
						QueryUtil.ALL_POS),
				search),
			start, end);
	}

	public static int getCommerceDiscountRelsCount(
			long commerceDiscountId,
			CommerceDiscountRelService commerceDiscountRelService,
			CommercePricingClassLocalService commercePricingClassLocalService,
			Locale locale, String search)
		throws PortalException {

		if (Validator.isNull(search)) {
			return commerceDiscountRelService.
				getCommercePricingClassesByCommerceDiscountIdCount(
					commerceDiscountId, null);
		}

		List<CommerceDiscountRel> commerceDiscountRels =
			getCommerceDiscountRels(
				commerceDiscountId, commerceDiscountRelService,
				commercePricingClassLocalService, locale, search,
				QueryUtil.ALL_POS, QueryUtil.ALL_POS);

		return commerceDiscountRels.size();
	}

	private static CommercePricingClass _getCommercePricingClass(
			CommercePricingClassService commercePricingClassService,
			DiscountProductGroup discountProductGroup,
			ServiceContext serviceContext)
		throws PortalException {

		String productGroupExternalReferenceCode =
			discountProductGroup.getProductGroupExternalReferenceCode();

		if (Validator.isNull(productGroupExternalReferenceCode)) {
			return commercePricingClassService.getCommercePricingClass(
				GetterUtil.getLong(discountProductGroup.getProductGroupId()));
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
			discountProductGroup.getProductGroupId());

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