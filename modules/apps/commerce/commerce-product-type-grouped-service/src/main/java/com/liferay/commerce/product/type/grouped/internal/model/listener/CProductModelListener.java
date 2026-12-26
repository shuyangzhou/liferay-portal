/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.type.grouped.internal.model.listener;

import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.type.grouped.model.CPDefinitionGroupedEntryTable;
import com.liferay.commerce.product.type.grouped.service.CPDefinitionGroupedEntryLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Andrea Sbarra
 */
@Component(service = ModelListener.class)
public class CProductModelListener extends BaseModelListener<CProduct> {

	@Override
	public void onBeforeRemove(CProduct cProduct) {
		int count = _cpDefinitionGroupedEntryLocalService.dslQueryCount(
			DSLQueryFactoryUtil.count(
			).from(
				CPDefinitionGroupedEntryTable.INSTANCE
			).where(
				CPDefinitionGroupedEntryTable.INSTANCE.entryCProductId.eq(
					cProduct.getCProductId())
			));

		if (count > 0) {
			_cpDefinitionGroupedEntryLocalService.
				deleteCPDefinitionGroupedEntriesByEntryCProductId(
					cProduct.getCProductId());
		}
	}

	@Reference
	private CPDefinitionGroupedEntryLocalService
		_cpDefinitionGroupedEntryLocalService;

}