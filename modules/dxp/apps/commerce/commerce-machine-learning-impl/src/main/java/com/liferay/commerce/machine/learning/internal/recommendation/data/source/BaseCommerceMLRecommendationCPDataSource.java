/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.machine.learning.internal.recommendation.data.source;

import com.liferay.commerce.helper.CommerceAccountHelper;
import com.liferay.commerce.product.data.source.CPDataSource;
import com.liferay.commerce.product.helper.CPDefinitionHelper;
import com.liferay.portal.kernel.util.Portal;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Riccardo Ferrari
 */
public abstract class BaseCommerceMLRecommendationCPDataSource
	implements CPDataSource {

	@Reference(unbind = "-")
	protected CommerceAccountHelper commerceAccountHelper;

	@Reference(unbind = "-")
	protected CPDefinitionHelper cpDefinitionHelper;

	@Reference(unbind = "-")
	protected Portal portal;

}