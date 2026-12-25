/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.tax.internal.model.listener;

import com.liferay.commerce.tax.model.CommerceTaxCategoryMapping;
import com.liferay.commerce.tax.model.CommerceTaxCategoryMappingTable;
import com.liferay.commerce.tax.model.CommerceTaxMethod;
import com.liferay.commerce.tax.service.CommerceTaxCategoryMappingLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CommerceTaxMethodModelListener
	extends BaseModelListener<CommerceTaxMethod> {

	@Override
	public void onBeforeRemove(CommerceTaxMethod commerceTaxMethod) {
		List<CommerceTaxCategoryMapping> commerceTaxCategoryMappings =
			_commerceTaxCategoryMappingLocalService.dslQuery(
				DSLQueryFactoryUtil.select(
					CommerceTaxCategoryMappingTable.INSTANCE
				).from(
					CommerceTaxCategoryMappingTable.INSTANCE
				).where(
					CommerceTaxCategoryMappingTable.INSTANCE.
						commerceTaxMethodId.eq(
							commerceTaxMethod.getCommerceTaxMethodId())
				));

		for (CommerceTaxCategoryMapping commerceTaxCategoryMapping :
				commerceTaxCategoryMappings) {

			_commerceTaxCategoryMappingLocalService.
				deleteCommerceTaxCategoryMapping(commerceTaxCategoryMapping);
		}
	}

	@Reference
	private CommerceTaxCategoryMappingLocalService
		_commerceTaxCategoryMappingLocalService;

}