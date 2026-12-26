/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.util.v1_0;

import com.liferay.commerce.exception.NoSuchAvailabilityEstimateException;
import com.liferay.commerce.model.CPDAvailabilityEstimate;
import com.liferay.commerce.model.CPDefinitionInventory;
import com.liferay.commerce.model.CommerceAvailabilityEstimate;
import com.liferay.commerce.product.model.CPConfigurationEntry;
import com.liferay.commerce.product.service.CPConfigurationEntryService;
import com.liferay.commerce.service.CPDAvailabilityEstimateService;
import com.liferay.commerce.service.CPDefinitionInventoryService;
import com.liferay.commerce.service.CommerceAvailabilityEstimateService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductConfiguration;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductShippingConfiguration;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductTaxConfiguration;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.lazy.referencing.LazyReferencingThreadLocal;
import com.liferay.portal.kernel.util.BigDecimalUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.math.BigDecimal;

/**
 * @author Alessio Antonio Rendina
 * @author Igor Beslic
 */
public class ProductConfigurationUtil {

	public static String getAllowedOrderQuantities(
		BigDecimal[] allowedOrderQuantities,
		String defaultAllowedOrderQuantities) {

		if (allowedOrderQuantities != null) {
			return StringUtil.merge(allowedOrderQuantities, StringPool.SPACE);
		}

		if (Validator.isNull(defaultAllowedOrderQuantities)) {
			return null;
		}

		return defaultAllowedOrderQuantities;
	}

	public static long getCommerceAvailabilityEstimateId(
			CommerceAvailabilityEstimateService
				commerceAvailabilityEstimateService,
			long companyId, long defaultCommerceAvailabilityEstimateId,
			ProductConfiguration productConfiguration)
		throws PortalException {

		String externalReferenceCode =
			productConfiguration.getAvailabilityEstimateExternalReferenceCode();

		if (Validator.isNull(externalReferenceCode)) {
			return GetterUtil.getLong(
				productConfiguration.getAvailabilityEstimateId(),
				defaultCommerceAvailabilityEstimateId);
		}

		if (!LazyReferencingThreadLocal.isEnabled()) {
			CommerceAvailabilityEstimate commerceAvailabilityEstimate =
				commerceAvailabilityEstimateService.
					fetchCommerceAvailabilityEstimateByExternalReferenceCode(
						externalReferenceCode, companyId);

			if (commerceAvailabilityEstimate == null) {
				throw new NoSuchAvailabilityEstimateException(
					"Unable to find availability estimate with external " +
						"reference code " + externalReferenceCode);
			}

			return commerceAvailabilityEstimate.
				getCommerceAvailabilityEstimateId();
		}

		CommerceAvailabilityEstimate commerceAvailabilityEstimate =
			commerceAvailabilityEstimateService.
				getOrAddEmptyCommerceAvailabilityEstimate(
					externalReferenceCode,
					LanguageUtils.getLocalizedMap(
						productConfiguration.getAvailabilityEstimateName()));

		return commerceAvailabilityEstimate.getCommerceAvailabilityEstimateId();
	}

	public static ProductShippingConfiguration getProductShippingConfiguration(
		ProductConfiguration productConfiguration) {

		ProductShippingConfiguration productShippingConfiguration =
			productConfiguration.getProductShippingConfiguration();

		if (productShippingConfiguration == null) {
			return new ProductShippingConfiguration();
		}

		return productShippingConfiguration;
	}

	public static ProductTaxConfiguration getProductTaxConfiguration(
		ProductConfiguration productConfiguration) {

		ProductTaxConfiguration productTaxConfiguration =
			productConfiguration.getProductTaxConfiguration();

		if (productTaxConfiguration == null) {
			return new ProductTaxConfiguration();
		}

		return productTaxConfiguration;
	}

	public static CPConfigurationEntry updateCPConfigurationEntry(
			CommerceAvailabilityEstimateService
				commerceAvailabilityEstimateService,
			long companyId, CPConfigurationEntry cpConfigurationEntry,
			CPConfigurationEntryService cpConfigurationEntryService,
			ProductConfiguration productConfiguration)
		throws PortalException {

		ProductShippingConfiguration productShippingConfiguration =
			getProductShippingConfiguration(productConfiguration);

		ProductTaxConfiguration productTaxConfiguration =
			getProductTaxConfiguration(productConfiguration);

		return cpConfigurationEntryService.updateCPConfigurationEntry(
			GetterUtil.getString(
				productConfiguration.getExternalReferenceCode(),
				cpConfigurationEntry.getExternalReferenceCode()),
			cpConfigurationEntry.getCPConfigurationEntryId(),
			GetterUtil.getLong(
				productTaxConfiguration.getId(),
				cpConfigurationEntry.getCPTaxCategoryId()),
			getAllowedOrderQuantities(
				productConfiguration.getAllowedOrderQuantities(),
				cpConfigurationEntry.getAllowedOrderQuantities()),
			GetterUtil.getBoolean(
				productConfiguration.getAllowBackOrder(),
				cpConfigurationEntry.isBackOrders()),
			getCommerceAvailabilityEstimateId(
				commerceAvailabilityEstimateService, companyId,
				cpConfigurationEntry.getCommerceAvailabilityEstimateId(),
				productConfiguration),
			GetterUtil.getString(
				productConfiguration.getInventoryEngine(),
				cpConfigurationEntry.getCPDefinitionInventoryEngine()),
			GetterUtil.getDouble(
				productShippingConfiguration.getDepth(),
				cpConfigurationEntry.getDepth()),
			GetterUtil.getBoolean(
				productConfiguration.getDisplayAvailability(),
				cpConfigurationEntry.isDisplayAvailability()),
			GetterUtil.getBoolean(
				productConfiguration.getDisplayStockQuantity(),
				cpConfigurationEntry.isDisplayStockQuantity()),
			GetterUtil.getBoolean(
				productShippingConfiguration.getFreeShipping(),
				cpConfigurationEntry.isFreeShipping()),
			GetterUtil.getDouble(
				productShippingConfiguration.getHeight(),
				cpConfigurationEntry.getHeight()),
			GetterUtil.getString(
				productConfiguration.getLowStockAction(),
				cpConfigurationEntry.getLowStockActivity()),
			BigDecimalUtil.get(
				productConfiguration.getMaxOrderQuantity(),
				cpConfigurationEntry.getMaxOrderQuantity()),
			BigDecimalUtil.get(
				productConfiguration.getMinOrderQuantity(),
				cpConfigurationEntry.getMinOrderQuantity()),
			BigDecimalUtil.get(
				productConfiguration.getMinStockQuantity(),
				cpConfigurationEntry.getMinStockQuantity()),
			BigDecimalUtil.get(
				productConfiguration.getMultipleOrderQuantity(),
				cpConfigurationEntry.getMultipleOrderQuantity()),
			GetterUtil.getBoolean(
				productConfiguration.getPurchasable(),
				cpConfigurationEntry.isPurchasable()),
			GetterUtil.getBoolean(
				productShippingConfiguration.getShippable(),
				cpConfigurationEntry.isShippable()),
			GetterUtil.getDouble(
				productShippingConfiguration.getShippingExtraPrice(),
				cpConfigurationEntry.getShippingExtraPrice()),
			GetterUtil.getBoolean(
				productShippingConfiguration.getShippingSeparately(),
				cpConfigurationEntry.isShipSeparately()),
			GetterUtil.getBoolean(
				!_isTaxable(productTaxConfiguration),
				cpConfigurationEntry.isTaxExempt()),
			GetterUtil.getDouble(
				productShippingConfiguration.getWeight(),
				cpConfigurationEntry.getWeight()),
			GetterUtil.getDouble(
				productShippingConfiguration.getWidth(),
				cpConfigurationEntry.getWidth()));
	}

	public static void updateCPDAvailabilityEstimate(
			CommerceAvailabilityEstimateService
				commerceAvailabilityEstimateService,
			long companyId,
			CPDAvailabilityEstimateService cpdAvailabilityEstimateService,
			ProductConfiguration productConfiguration, long cpDefinitionId)
		throws PortalException {

		long commerceAvailabilityEstimateId = 0;

		CPDAvailabilityEstimate cpdAvailabilityEstimate =
			cpdAvailabilityEstimateService.
				fetchCPDAvailabilityEstimateByCPDefinitionId(cpDefinitionId);

		if (cpdAvailabilityEstimate != null) {
			commerceAvailabilityEstimateId =
				cpdAvailabilityEstimate.getCommerceAvailabilityEstimateId();
		}

		cpdAvailabilityEstimateService.updateCPDAvailabilityEstimate(
			0, cpDefinitionId,
			getCommerceAvailabilityEstimateId(
				commerceAvailabilityEstimateService, companyId,
				commerceAvailabilityEstimateId, productConfiguration));
	}

	public static CPDefinitionInventory updateCPDefinitionInventory(
			CPDefinitionInventoryService cpDefinitionInventoryService,
			ProductConfiguration productConfiguration, long cpDefinitionId)
		throws PortalException {

		CPDefinitionInventory cpDefinitionInventory =
			cpDefinitionInventoryService.
				fetchCPDefinitionInventoryByCPDefinitionId(cpDefinitionId);

		return cpDefinitionInventoryService.updateCPDefinitionInventory(
			cpDefinitionInventory.getCPDefinitionInventoryId(),
			GetterUtil.get(
				productConfiguration.getInventoryEngine(),
				cpDefinitionInventory.getCPDefinitionInventoryEngine()),
			GetterUtil.get(
				productConfiguration.getLowStockAction(),
				cpDefinitionInventory.getLowStockActivity()),
			GetterUtil.get(
				productConfiguration.getDisplayAvailability(),
				cpDefinitionInventory.isDisplayAvailability()),
			GetterUtil.get(
				productConfiguration.getDisplayStockQuantity(),
				cpDefinitionInventory.isDisplayStockQuantity()),
			BigDecimalUtil.get(
				productConfiguration.getMinStockQuantity(),
				cpDefinitionInventory.getMinStockQuantity()),
			GetterUtil.get(
				productConfiguration.getAllowBackOrder(),
				cpDefinitionInventory.isBackOrders()),
			BigDecimalUtil.get(
				productConfiguration.getMinOrderQuantity(),
				cpDefinitionInventory.getMinOrderQuantity()),
			BigDecimalUtil.get(
				productConfiguration.getMaxOrderQuantity(),
				cpDefinitionInventory.getMaxOrderQuantity()),
			getAllowedOrderQuantities(
				productConfiguration.getAllowedOrderQuantities(),
				cpDefinitionInventory.getAllowedOrderQuantities()),
			BigDecimalUtil.get(
				productConfiguration.getMultipleOrderQuantity(),
				cpDefinitionInventory.getMultipleOrderQuantity()));
	}

	private static boolean _isTaxable(
		ProductTaxConfiguration productTaxConfiguration) {

		if (productTaxConfiguration.getTaxable() == null) {
			return true;
		}

		return productTaxConfiguration.getTaxable();
	}

}