/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.price.list.internal.model.listener;

import com.liferay.commerce.product.model.CProduct;
import com.liferay.portal.kernel.model.ModelListener;

import org.osgi.service.component.annotations.Component;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CProductModelListener
	extends BaseReindexCommercePriceEntriesModelListener<CProduct> {

	@Override
	public void onAfterUpdate(CProduct originalCProduct, CProduct cProduct) {
		if (originalCProduct.getPublishedCPDefinitionId() !=
				cProduct.getPublishedCPDefinitionId()) {

			reindexCommercePriceEntries(cProduct.getPublishedCPDefinitionId());
		}
	}

}