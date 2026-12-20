/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.price.list.internal.model.listener;

import com.liferay.account.model.AccountGroup;
import com.liferay.commerce.price.list.model.CommercePriceListCommerceAccountGroupRelTable;
import com.liferay.commerce.price.list.service.CommercePriceListCommerceAccountGroupRelLocalService;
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
public class AccountGroupModelListener extends BaseModelListener<AccountGroup> {

	@Override
	public void onBeforeRemove(AccountGroup accountGroup) {
		for (Long commercePriceListCommerceAccountGroupRelId :
				(List<Long>)
					_commercePriceListCommerceAccountGroupRelLocalService.
						dslQuery(
							DSLQueryFactoryUtil.select(
								CommercePriceListCommerceAccountGroupRelTable.
									INSTANCE.commercePriceListCommerceAccountGroupRelId
							).from(
								CommercePriceListCommerceAccountGroupRelTable.
									INSTANCE
							).where(
								CommercePriceListCommerceAccountGroupRelTable.
									INSTANCE.commerceAccountGroupId.eq(
										accountGroup.getAccountGroupId())
							))) {

			try {
				_commercePriceListCommerceAccountGroupRelLocalService.
					deleteCommercePriceListCommerceAccountGroupRel(
						commercePriceListCommerceAccountGroupRelId);
			}
			catch (PortalException portalException) {
				throw new ModelListenerException(portalException);
			}
		}
	}

	@Reference
	private CommercePriceListCommerceAccountGroupRelLocalService
		_commercePriceListCommerceAccountGroupRelLocalService;

}