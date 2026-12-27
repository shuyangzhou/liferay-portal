/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.wish.list.internal.model.listener;

import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.wish.list.model.CommerceWishListItemTable;
import com.liferay.commerce.wish.list.service.CommerceWishListItemLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Andrea Di Giorgi
 */
@Component(service = ModelListener.class)
public class CProductModelListener extends BaseModelListener<CProduct> {

	@Override
	public void onBeforeRemove(CProduct cProduct) {
		int count = _commerceWishListItemLocalService.dslQueryCount(
			DSLQueryFactoryUtil.count(
			).from(
				CommerceWishListItemTable.INSTANCE
			).where(
				CommerceWishListItemTable.INSTANCE.CProductId.eq(
					cProduct.getCProductId())
			));

		if (count > 0) {
			_commerceWishListItemLocalService.
				deleteCommerceWishListItemsByCProductId(
					cProduct.getCProductId());
		}
	}

	@Reference
	private CommerceWishListItemLocalService _commerceWishListItemLocalService;

}