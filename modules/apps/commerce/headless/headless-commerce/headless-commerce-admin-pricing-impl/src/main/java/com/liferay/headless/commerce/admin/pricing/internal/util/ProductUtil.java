/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.pricing.internal.util;

import com.liferay.commerce.product.exception.NoSuchCPDefinitionException;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.portal.kernel.exception.PortalException;

/**
 * @author Shuyang Zhou
 */
public class ProductUtil {

	public static long getCPDefinitionId(
			CProduct cProduct, CPDefinitionService cpDefinitionService)
		throws PortalException {

		if (cProduct.getPublishedCPDefinitionId() > 0) {
			return cProduct.getPublishedCPDefinitionId();
		}

		CPDefinition cpDefinition =
			cpDefinitionService.fetchCPDefinitionByCProductId(
				cProduct.getCProductId(), false);

		if (cpDefinition == null) {
			throw new NoSuchCPDefinitionException(
				"Unable to find product with ID " + cProduct.getCProductId());
		}

		return cpDefinition.getCPDefinitionId();
	}

}