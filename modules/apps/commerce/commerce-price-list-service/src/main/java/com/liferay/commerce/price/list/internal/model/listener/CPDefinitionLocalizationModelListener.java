/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.price.list.internal.model.listener;

import com.liferay.commerce.product.model.CPDefinitionLocalization;
import com.liferay.portal.kernel.model.ModelListener;

import java.util.Objects;

import org.osgi.service.component.annotations.Component;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CPDefinitionLocalizationModelListener
	extends BaseReindexCommercePriceEntriesModelListener
		<CPDefinitionLocalization> {

	@Override
	public void onAfterCreate(
		CPDefinitionLocalization cpDefinitionLocalization) {

		reindexCommercePriceEntries(
			cpDefinitionLocalization.getCPDefinitionId());
	}

	@Override
	public void onAfterUpdate(
		CPDefinitionLocalization originalCPDefinitionLocalization,
		CPDefinitionLocalization cpDefinitionLocalization) {

		if (!Objects.equals(
				originalCPDefinitionLocalization.getName(),
				cpDefinitionLocalization.getName())) {

			reindexCommercePriceEntries(
				cpDefinitionLocalization.getCPDefinitionId());
		}
	}

}