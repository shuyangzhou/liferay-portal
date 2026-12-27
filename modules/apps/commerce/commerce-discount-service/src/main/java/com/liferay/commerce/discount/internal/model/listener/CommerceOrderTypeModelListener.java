/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.discount.internal.model.listener;

import com.liferay.commerce.discount.model.CommerceDiscountOrderTypeRel;
import com.liferay.commerce.discount.model.CommerceDiscountOrderTypeRelTable;
import com.liferay.commerce.discount.service.CommerceDiscountOrderTypeRelLocalService;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CommerceOrderTypeModelListener
	extends BaseModelListener<CommerceOrderType> {

	@Override
	public void onBeforeRemove(CommerceOrderType commerceOrderType)
		throws ModelListenerException {

		try {
			List<CommerceDiscountOrderTypeRel> commerceDiscountOrderTypeRels =
				_commerceDiscountOrderTypeRelLocalService.dslQuery(
					DSLQueryFactoryUtil.select(
						CommerceDiscountOrderTypeRelTable.INSTANCE
					).from(
						CommerceDiscountOrderTypeRelTable.INSTANCE
					).where(
						CommerceDiscountOrderTypeRelTable.INSTANCE.
							commerceOrderTypeId.eq(
								commerceOrderType.getCommerceOrderTypeId())
					));

			for (CommerceDiscountOrderTypeRel commerceDiscountOrderTypeRel :
					commerceDiscountOrderTypeRels) {

				_commerceDiscountOrderTypeRelLocalService.
					deleteCommerceDiscountOrderTypeRel(
						commerceDiscountOrderTypeRel);
			}
		}
		catch (PortalException portalException) {
			throw new ModelListenerException(portalException);
		}
	}

	@Reference
	private CommerceDiscountOrderTypeRelLocalService
		_commerceDiscountOrderTypeRelLocalService;

}