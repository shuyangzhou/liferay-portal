/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.discount.internal.model.listener;

import com.liferay.commerce.discount.service.CommerceDiscountRelLocalService;
import com.liferay.commerce.pricing.model.CommercePricingClass;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CommercePricingClassModelListener
	extends BaseModelListener<CommercePricingClass> {

	@Override
	public void onBeforeRemove(CommercePricingClass commercePricingClass) {
		try {
			_commerceDiscountRelLocalService.deleteCommerceDiscountRels(
				commercePricingClass.getModelClassName(),
				commercePricingClass.getCommercePricingClassId());
		}
		catch (PortalException portalException) {
			throw new ModelListenerException(portalException);
		}
	}

	@Reference
	private CommerceDiscountRelLocalService _commerceDiscountRelLocalService;

}