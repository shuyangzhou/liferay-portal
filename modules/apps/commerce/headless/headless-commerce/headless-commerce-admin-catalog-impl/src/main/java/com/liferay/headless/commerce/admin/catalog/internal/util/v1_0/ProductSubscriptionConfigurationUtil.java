/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.util.v1_0;

import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductSubscriptionConfiguration;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.UnicodeProperties;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;

import java.util.Map;

/**
 * @author Alessio Antonio Rendina
 */
public class ProductSubscriptionConfigurationUtil {

	public static CPDefinition updateCPDefinitionSubscriptionInfo(
			CPDefinitionService cpDefinitionService,
			ProductSubscriptionConfiguration productSubscriptionConfiguration,
			CPDefinition cpDefinition)
		throws PortalException {

		return cpDefinitionService.updateSubscriptionInfo(
			cpDefinition.getCPDefinitionId(),
			GetterUtil.get(
				productSubscriptionConfiguration.getEnable(),
				cpDefinition.isSubscriptionEnabled()),
			GetterUtil.get(
				productSubscriptionConfiguration.getLength(),
				cpDefinition.getSubscriptionLength()),
			GetterUtil.getString(
				productSubscriptionConfiguration.getSubscriptionTypeAsString(),
				cpDefinition.getSubscriptionType()),
			_getUnicodeProperties(
				cpDefinition.getSubscriptionTypeSettingsUnicodeProperties(),
				productSubscriptionConfiguration.getSubscriptionTypeSettings()),
			GetterUtil.get(
				productSubscriptionConfiguration.getNumberOfLength(),
				cpDefinition.getMaxSubscriptionCycles()),
			GetterUtil.get(
				productSubscriptionConfiguration.
					getDeliverySubscriptionEnable(),
				cpDefinition.isDeliverySubscriptionEnabled()),
			GetterUtil.get(
				productSubscriptionConfiguration.
					getDeliverySubscriptionLength(),
				cpDefinition.getDeliverySubscriptionLength()),
			GetterUtil.getString(
				productSubscriptionConfiguration.
					getDeliverySubscriptionTypeAsString(),
				cpDefinition.getDeliverySubscriptionType()),
			_getUnicodeProperties(
				cpDefinition.
					getDeliverySubscriptionTypeSettingsUnicodeProperties(),
				productSubscriptionConfiguration.
					getDeliverySubscriptionTypeSettings()),
			GetterUtil.get(
				productSubscriptionConfiguration.
					getDeliverySubscriptionNumberOfLength(),
				cpDefinition.getDeliveryMaxSubscriptionCycles()));
	}

	private static UnicodeProperties _getUnicodeProperties(
		UnicodeProperties defaultUnicodeProperties, Map<String, String> map) {

		if (map == null) {
			return defaultUnicodeProperties;
		}

		return UnicodePropertiesBuilder.create(
			map, true
		).build();
	}

}