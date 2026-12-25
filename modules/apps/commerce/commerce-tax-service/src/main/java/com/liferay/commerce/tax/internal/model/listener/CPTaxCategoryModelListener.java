/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.tax.internal.model.listener;

import com.liferay.commerce.product.model.CPTaxCategory;
import com.liferay.commerce.tax.model.CommerceTaxCategoryMapping;
import com.liferay.commerce.tax.model.CommerceTaxCategoryMappingTable;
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
public class CPTaxCategoryModelListener
	extends BaseModelListener<CPTaxCategory> {

	@Override
	public void onBeforeRemove(CPTaxCategory cpTaxCategory) {
		List<CommerceTaxCategoryMapping> commerceTaxCategoryMappings =
			_commerceTaxCategoryMappingLocalService.dslQuery(
				DSLQueryFactoryUtil.select(
					CommerceTaxCategoryMappingTable.INSTANCE
				).from(
					CommerceTaxCategoryMappingTable.INSTANCE
				).where(
					CommerceTaxCategoryMappingTable.INSTANCE.CPTaxCategoryId.eq(
						cpTaxCategory.getCPTaxCategoryId())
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