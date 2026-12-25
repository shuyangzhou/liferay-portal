/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.object.action.executor;

import com.liferay.account.model.AccountEntry;
import com.liferay.commerce.constants.CommerceObjectActionExecutorConstants;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.inventory.model.CommerceInventoryBookedQuantity;
import com.liferay.commerce.inventory.service.CommerceInventoryBookedQuantityLocalService;
import com.liferay.commerce.inventory.type.constants.CommerceInventoryAuditTypeConstants;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.service.CommerceOrderItemLocalService;
import com.liferay.commerce.service.CommerceOrderLocalService;
import com.liferay.counter.kernel.service.CounterLocalService;
import com.liferay.object.action.executor.ObjectActionExecutor;
import com.liferay.object.scope.ObjectDefinitionScoped;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.transaction.TransactionCallbackUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.UnicodeProperties;
import com.liferay.portal.kernel.uuid.PortalUUIDUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Crescenzo Rega
 */
@Component(service = ObjectActionExecutor.class)
public class SplitCommerceOrderByCatalogObjectActionExecutorImpl
	implements ObjectActionExecutor, ObjectDefinitionScoped {

	@Override
	public void execute(
			long companyId, long objectActionId,
			UnicodeProperties parametersUnicodeProperties,
			JSONObject payloadJSONObject, long userId)
		throws Exception {

		TransactionCallbackUtil.registerCommitCallback(
			() -> {
				long commerceOrderId = payloadJSONObject.getLong("classPK");

				CommerceOrder customerCommerceOrder =
					_commerceOrderLocalService.getCommerceOrder(
						commerceOrderId);

				if (_isSplitted(customerCommerceOrder)) {
					return null;
				}

				Map<CommerceCatalog, List<CommerceOrderItem>>
					commerceCatalogCommerceOrderItemsMap =
						_getCommerceCatalogCommerceOrderItemMap(
							customerCommerceOrder.getCommerceOrderItems());

				int numberCatalogByOrderItem =
					commerceCatalogCommerceOrderItemsMap.size();

				if (numberCatalogByOrderItem == 1) {
					Set<Map.Entry<CommerceCatalog, List<CommerceOrderItem>>>
						entries =
							commerceCatalogCommerceOrderItemsMap.entrySet();

					Iterator
						<Map.Entry<CommerceCatalog, List<CommerceOrderItem>>>
							iterator = entries.iterator();

					if (iterator.hasNext()) {
						Map.Entry<CommerceCatalog, List<CommerceOrderItem>>
							commerceCatalogCommerceOrderItems = iterator.next();

						CommerceCatalog commerceCatalog =
							commerceCatalogCommerceOrderItems.getKey();

						long accountEntryId =
							commerceCatalog.getAccountEntryId();

						if (accountEntryId > 0) {
							List<CommerceChannel> commerceChannels =
								_commerceChannelLocalService.
									getCommerceChannelsByAccountEntryId(
										accountEntryId);

							if (ListUtil.isNotEmpty(commerceChannels)) {
								CommerceCurrency commerceCurrency =
									customerCommerceOrder.getCommerceCurrency();

								RoundingMode roundingMode =
									RoundingMode.valueOf(
										commerceCurrency.getRoundingMode());

								_createSupplierOrder(
									customerCommerceOrder,
									commerceCatalogCommerceOrderItems.
										getValue(),
									commerceChannels.get(0), roundingMode);
							}
						}
					}

					_handleBookedQuantity(commerceOrderId);
				}
				else if (numberCatalogByOrderItem > 1) {
					_createSupplierOrders(
						customerCommerceOrder,
						commerceCatalogCommerceOrderItemsMap);
					_handleBookedQuantity(commerceOrderId);
				}

				return null;
			});
	}

	@Override
	public List<String> getAllowedObjectDefinitionNames() {
		return Arrays.asList("CommerceOrder");
	}

	@Override
	public String getKey() {
		return CommerceObjectActionExecutorConstants.
			KEY_SPLIT_COMMERCE_ORDER_BY_CATALOG;
	}

	private void _addSupplierBookedQuantity(List<Long> supplierCommerceOrderIds)
		throws Exception {

		for (Long supplierCommerceOrderId : supplierCommerceOrderIds) {
			CommerceOrder supplierCommerceOrder =
				_commerceOrderLocalService.getCommerceOrder(
					supplierCommerceOrderId);

			List<CommerceOrderItem> supplierCommerceOrderItems =
				supplierCommerceOrder.getCommerceOrderItems();

			AccountEntry accountEntry = supplierCommerceOrder.getAccountEntry();

			for (CommerceOrderItem commerceOrderItem :
					supplierCommerceOrderItems) {

				CommerceInventoryBookedQuantity
					commerceInventoryBookedQuantity =
						_commerceInventoryBookedQuantityLocalService.
							addCommerceInventoryBookedQuantity(
								commerceOrderItem.getUserId(), null,
								commerceOrderItem.getQuantity(),
								commerceOrderItem.getSku(), StringPool.BLANK,
								HashMapBuilder.put(
									CommerceInventoryAuditTypeConstants.
										ACCOUNT_NAME,
									accountEntry.getName()
								).put(
									CommerceInventoryAuditTypeConstants.
										ORDER_ID,
									String.valueOf(
										commerceOrderItem.getCommerceOrderId())
								).put(
									CommerceInventoryAuditTypeConstants.
										ORDER_ITEM_ID,
									String.valueOf(
										commerceOrderItem.
											getCommerceOrderItemId())
								).build());

				_commerceOrderItemLocalService.updateCommerceOrderItem(
					commerceOrderItem.getCommerceOrderItemId(),
					commerceInventoryBookedQuantity.
						getCommerceInventoryBookedQuantityId());
			}
		}
	}

	private BigDecimal _calculateDiscountAmount(
		BigDecimal customerAmount, BigDecimal customerDiscountAmount,
		RoundingMode roundingMode, BigDecimal supplierAmount) {

		if (customerDiscountAmount.signum() <= 0) {
			return BigDecimal.ZERO;
		}

		BigDecimal discountAmount = customerDiscountAmount.multiply(
			supplierAmount);

		return discountAmount.divide(customerAmount, roundingMode);
	}

	private void _createSupplierOrder(
		CommerceOrder customerCommerceOrder,
		List<CommerceOrderItem> commerceOrderItems,
		CommerceChannel commerceChannel, RoundingMode roundingMode) {

		CommerceOrder supplierCommerceOrder =
			customerCommerceOrder.cloneWithOriginalValues();

		supplierCommerceOrder.setUuid(PortalUUIDUtil.generate());
		supplierCommerceOrder.setExternalReferenceCode(
			PortalUUIDUtil.generate());

		long newCommerceOrderId = _counterLocalService.increment();

		supplierCommerceOrder.setCommerceOrderId(newCommerceOrderId);

		if (commerceChannel != null) {
			supplierCommerceOrder.setGroupId(commerceChannel.getGroupId());
		}

		supplierCommerceOrder.setManuallyAdjusted(true);
		supplierCommerceOrder.setShippingAmount(BigDecimal.ZERO);
		supplierCommerceOrder.setShippingDiscountAmount(BigDecimal.ZERO);
		supplierCommerceOrder.setShippingDiscountWithTaxAmount(BigDecimal.ZERO);
		supplierCommerceOrder.setShippingWithTaxAmount(BigDecimal.ZERO);

		BigDecimal subtotal = BigDecimal.ZERO;
		BigDecimal subtotalWithTaxAmount = BigDecimal.ZERO;

		for (CommerceOrderItem commerceOrderItem : commerceOrderItems) {
			CommerceOrderItem newCommerceOrderItem =
				commerceOrderItem.cloneWithOriginalValues();

			newCommerceOrderItem.setUuid(PortalUUIDUtil.generate());
			newCommerceOrderItem.setExternalReferenceCode(
				PortalUUIDUtil.generate());
			newCommerceOrderItem.setCommerceOrderItemId(
				_counterLocalService.increment());

			if (commerceChannel != null) {
				newCommerceOrderItem.setGroupId(commerceChannel.getGroupId());
			}

			newCommerceOrderItem.setCommerceInventoryBookedQuantityId(0);
			newCommerceOrderItem.setCommerceOrderId(newCommerceOrderId);
			newCommerceOrderItem.setCustomerCommerceOrderItemId(
				commerceOrderItem.getCommerceOrderItemId());
			newCommerceOrderItem.setParentCommerceOrderItemId(0);
			newCommerceOrderItem.setDiscountManuallyAdjusted(true);
			newCommerceOrderItem.setManuallyAdjusted(true);
			newCommerceOrderItem.setPriceManuallyAdjusted(true);
			newCommerceOrderItem.setUnitOfMeasureIncrementalOrderQuantity(
				commerceOrderItem.getUnitOfMeasureIncrementalOrderQuantity());
			newCommerceOrderItem.setUnitOfMeasureKey(
				commerceOrderItem.getUnitOfMeasureKey());

			_commerceOrderItemLocalService.addCommerceOrderItem(
				newCommerceOrderItem);

			subtotal = subtotal.add(newCommerceOrderItem.getFinalPrice());
			subtotalWithTaxAmount = subtotalWithTaxAmount.add(
				newCommerceOrderItem.getFinalPriceWithTaxAmount());
		}

		supplierCommerceOrder.setSubtotal(subtotal);

		BigDecimal newSubtotalDiscountAmount = _calculateDiscountAmount(
			customerCommerceOrder.getSubtotal(),
			customerCommerceOrder.getSubtotalDiscountAmount(), roundingMode,
			subtotal);

		supplierCommerceOrder.setSubtotalDiscountAmount(
			newSubtotalDiscountAmount);

		supplierCommerceOrder.setSubtotalDiscountWithTaxAmount(
			_calculateDiscountAmount(
				customerCommerceOrder.getSubtotalWithTaxAmount(),
				customerCommerceOrder.getSubtotalDiscountWithTaxAmount(),
				roundingMode, subtotalWithTaxAmount));
		supplierCommerceOrder.setSubtotalWithTaxAmount(subtotalWithTaxAmount);

		BigDecimal taxAmount = subtotalWithTaxAmount.subtract(subtotal);

		taxAmount = taxAmount.subtract(
			_calculateDiscountAmount(
				customerCommerceOrder.getSubtotal(),
				customerCommerceOrder.getSubtotalDiscountAmount(), roundingMode,
				taxAmount));

		supplierCommerceOrder.setTaxAmount(taxAmount);

		BigDecimal supplierTotal = subtotal.add(taxAmount);

		supplierTotal = supplierTotal.subtract(newSubtotalDiscountAmount);

		BigDecimal customerTotal = customerCommerceOrder.getTotal();
		BigDecimal customerTotalDiscountAmount =
			customerCommerceOrder.getTotalDiscountAmount();

		BigDecimal newTotalDiscountAmount = _calculateDiscountAmount(
			customerTotal.add(customerTotalDiscountAmount),
			customerTotalDiscountAmount, roundingMode, supplierTotal);

		supplierCommerceOrder.setTotalDiscountAmount(newTotalDiscountAmount);
		supplierCommerceOrder.setTotalDiscountWithTaxAmount(
			newTotalDiscountAmount);

		supplierTotal = supplierTotal.subtract(newTotalDiscountAmount);

		supplierCommerceOrder.setTotal(supplierTotal);
		supplierCommerceOrder.setTotalWithTaxAmount(supplierTotal);

		_commerceOrderLocalService.addCommerceOrder(supplierCommerceOrder);
	}

	private void _createSupplierOrders(
			CommerceOrder customerCommerceOrder,
			Map<CommerceCatalog, List<CommerceOrderItem>>
				commerceCatalogCommerceOrderItemsMap)
		throws Exception {

		CommerceCurrency commerceCurrency =
			customerCommerceOrder.getCommerceCurrency();

		RoundingMode roundingMode = RoundingMode.valueOf(
			commerceCurrency.getRoundingMode());

		commerceCatalogCommerceOrderItemsMap.forEach(
			(commerceCatalog, commerceOrderItems) -> {
				long accountEntryId = commerceCatalog.getAccountEntryId();

				CommerceChannel commerceChannel = null;

				if (accountEntryId > 0) {
					List<CommerceChannel> commerceChannels =
						_commerceChannelLocalService.
							getCommerceChannelsByAccountEntryId(accountEntryId);

					if (ListUtil.isNotEmpty(commerceChannels)) {
						commerceChannel = commerceChannels.get(0);
					}
				}

				_createSupplierOrder(
					customerCommerceOrder, commerceOrderItems, commerceChannel,
					roundingMode);
			});
	}

	private Map<CommerceCatalog, List<CommerceOrderItem>>
		_getCommerceCatalogCommerceOrderItemMap(
			List<CommerceOrderItem> commerceOrderItems) {

		Map<CommerceCatalog, List<CommerceOrderItem>>
			commerceCatalogCommerceOrderItemsMap = new HashMap<>();

		ListUtil.isNotEmptyForEach(
			commerceOrderItems,
			commerceOrderItem -> {
				try {
					CPDefinition cpDefinition =
						commerceOrderItem.getCPDefinition();

					List<CommerceOrderItem> splitCommerceOrderItems =
						commerceCatalogCommerceOrderItemsMap.computeIfAbsent(
							cpDefinition.getCommerceCatalog(),
							key -> new ArrayList<>());

					splitCommerceOrderItems.add(commerceOrderItem);
				}
				catch (Exception exception) {
					throw new RuntimeException(exception);
				}
			});

		return commerceCatalogCommerceOrderItemsMap;
	}

	private void _handleBookedQuantity(long commerceOrderId) throws Exception {
		CommerceOrder customerCommerceOrder =
			_commerceOrderLocalService.getCommerceOrder(commerceOrderId);

		_releaseCustomerBookedQuantity(
			customerCommerceOrder.getCommerceOrderItems());

		_addSupplierBookedQuantity(
			customerCommerceOrder.getSupplierCommerceOrderIds());
	}

	private boolean _isSplitted(CommerceOrder customerCommerceOrder) {
		int supplierCommerceOrderIdsCount =
			customerCommerceOrder.getSupplierCommerceOrderIdsCount();

		int customerCommerceOrderIdsCount =
			customerCommerceOrder.getCustomerCommerceOrderIdsCount();

		if ((supplierCommerceOrderIdsCount > 0) ||
			(customerCommerceOrderIdsCount > 0)) {

			return true;
		}

		return false;
	}

	private void _releaseCustomerBookedQuantity(
			List<CommerceOrderItem> commerceOrderItems)
		throws Exception {

		for (CommerceOrderItem commerceOrderItem : commerceOrderItems) {
			_commerceInventoryBookedQuantityLocalService.
				deleteCommerceInventoryBookedQuantity(
					commerceOrderItem.getCommerceInventoryBookedQuantityId());

			commerceOrderItem.setCommerceInventoryBookedQuantityId(0);

			_commerceOrderItemLocalService.updateCommerceOrderItem(
				commerceOrderItem);
		}
	}

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference
	private CommerceInventoryBookedQuantityLocalService
		_commerceInventoryBookedQuantityLocalService;

	@Reference
	private CommerceOrderItemLocalService _commerceOrderItemLocalService;

	@Reference
	private CommerceOrderLocalService _commerceOrderLocalService;

	@Reference
	private CounterLocalService _counterLocalService;

}