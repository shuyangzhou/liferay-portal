/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.shipment.web.internal.frontend.data.set.provider;

import com.liferay.commerce.constants.CommerceOrderConstants;
import com.liferay.commerce.constants.CommerceShipmentFDSNames;
import com.liferay.commerce.frontend.model.Icon;
import com.liferay.commerce.frontend.model.OrderItem;
import com.liferay.commerce.inventory.engine.CommerceInventoryEngine;
import com.liferay.commerce.model.CommerceAddress;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.model.CommerceOrderItemTable;
import com.liferay.commerce.model.CommerceOrderTable;
import com.liferay.commerce.model.CommerceShipment;
import com.liferay.commerce.model.CommerceShipmentItemTable;
import com.liferay.commerce.model.CommerceShippingEngine;
import com.liferay.commerce.model.CommerceShippingMethod;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.service.CommerceAddressLocalService;
import com.liferay.commerce.service.CommerceOrderItemLocalService;
import com.liferay.commerce.service.CommerceShipmentService;
import com.liferay.commerce.util.CommerceShippingEngineRegistry;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.frontend.data.set.provider.search.FDSKeywords;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.petra.sql.dsl.expression.Predicate;
import com.liferay.petra.sql.dsl.query.FromStep;
import com.liferay.petra.sql.dsl.query.JoinStep;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Alec Sloan
 */
@Component(
	property = "fds.data.provider.key=" + CommerceShipmentFDSNames.SHIPPABLE_ORDER_ITEMS,
	service = FDSDataProvider.class
)
public class CommerceShippableOrderItemsFDSDataProvider
	implements FDSDataProvider<OrderItem> {

	@Override
	public List<OrderItem> getItems(
			FDSKeywords fdsKeywords, FDSPagination fdsPagination,
			HttpServletRequest httpServletRequest, Sort sort)
		throws PortalException {

		long commerceShipmentId = ParamUtil.getLong(
			httpServletRequest, "commerceShipmentId");

		CommerceShipment commerceShipment =
			_commerceShipmentService.getCommerceShipment(commerceShipmentId);

		Map<Long, Icon> icons = new HashMap<>();
		Map<Long, String> shippingMethodAndOptionNames = new HashMap<>();

		return TransformUtil.transform(
			_commerceOrderItemLocalService.<List<CommerceOrderItem>>dslQuery(
				_getJoinStep(
					DSLQueryFactoryUtil.select(CommerceOrderItemTable.INSTANCE)
				).where(
					_getPredicate(commerceShipment)
				).orderBy(
					CommerceOrderItemTable.INSTANCE.sku.ascending(),
					CommerceOrderItemTable.INSTANCE.commerceOrderId.ascending()
				).limit(
					fdsPagination.getStartPosition(),
					fdsPagination.getEndPosition()
				)),
			commerceOrderItem -> {
				CommerceOrder commerceOrder =
					commerceOrderItem.getCommerceOrder();

				long commerceOrderId = commerceOrder.getCommerceOrderId();

				Icon icon = icons.get(commerceOrderId);

				if (icon == null) {
					icon = new Icon(
						_getAddressMatchIcon(commerceShipment, commerceOrder));

					icons.put(commerceOrderId, icon);

					shippingMethodAndOptionNames.put(
						commerceOrderId,
						_getShippingMethodAndOptionName(
							commerceOrder, httpServletRequest));
				}

				long commerceCatalogGroupId = 0;

				CPDefinition cpDefinition = commerceOrderItem.getCPDefinition();

				if (cpDefinition != null) {
					commerceCatalogGroupId = cpDefinition.getGroupId();
				}

				BigDecimal quantity = commerceOrderItem.getQuantity();

				return new OrderItem(
					_commerceInventoryEngine.getStockQuantity(
						commerceOrderItem.getCompanyId(),
						commerceOrder.getCommerceAccountId(),
						commerceCatalogGroupId, commerceOrderItem.getGroupId(),
						commerceOrderItem.getSku(),
						commerceOrderItem.getUnitOfMeasureKey()),
					icon, commerceOrderId,
					commerceOrderItem.getCommerceOrderItemId(),
					quantity.subtract(commerceOrderItem.getShippedQuantity()),
					shippingMethodAndOptionNames.get(commerceOrderId),
					commerceOrderItem.getSku(),
					commerceOrderItem.getUnitOfMeasureKey());
			});
	}

	@Override
	public int getItemsCount(
			FDSKeywords fdsKeywords, HttpServletRequest httpServletRequest)
		throws PortalException {

		long commerceShipmentId = ParamUtil.getLong(
			httpServletRequest, "commerceShipmentId");

		return _commerceOrderItemLocalService.dslQueryCount(
			_getJoinStep(
				DSLQueryFactoryUtil.count()
			).where(
				_getPredicate(
					_commerceShipmentService.getCommerceShipment(
						commerceShipmentId))
			));
	}

	protected Integer[] orderStatuses = {
		CommerceOrderConstants.ORDER_STATUS_PROCESSING,
		CommerceOrderConstants.ORDER_STATUS_PARTIALLY_SHIPPED
	};

	private String _getAddressMatchIcon(
			CommerceShipment commerceShipment, CommerceOrder commerceOrder)
		throws PortalException {

		CommerceAddress commerceOrderShippingCommerceAddress =
			_commerceAddressLocalService.fetchCommerceAddress(
				commerceOrder.getShippingAddressId());
		CommerceAddress commerceShipmentCommerceAddress =
			_commerceAddressLocalService.fetchCommerceAddress(
				commerceShipment.getCommerceAddressId());

		if ((commerceOrderShippingCommerceAddress != null) &&
			(commerceShipmentCommerceAddress != null) &&
			commerceShipmentCommerceAddress.isSameAddress(
				commerceOrderShippingCommerceAddress)) {

			return "check";
		}

		return StringPool.BLANK;
	}

	private JoinStep _getJoinStep(FromStep fromStep) {
		return fromStep.from(
			CommerceOrderItemTable.INSTANCE
		).innerJoinON(
			CommerceOrderTable.INSTANCE,
			CommerceOrderTable.INSTANCE.commerceOrderId.eq(
				CommerceOrderItemTable.INSTANCE.commerceOrderId)
		);
	}

	private Predicate _getPredicate(CommerceShipment commerceShipment) {
		return CommerceOrderItemTable.INSTANCE.groupId.eq(
			commerceShipment.getGroupId()
		).and(
			CommerceOrderItemTable.INSTANCE.shippable.eq(true)
		).and(
			CommerceOrderItemTable.INSTANCE.shippedQuantity.lt(
				CommerceOrderItemTable.INSTANCE.quantity)
		).and(
			CommerceOrderTable.INSTANCE.commerceAccountId.eq(
				commerceShipment.getCommerceAccountId())
		).and(
			CommerceOrderTable.INSTANCE.orderStatus.in(orderStatuses)
		).and(
			CommerceOrderItemTable.INSTANCE.commerceOrderItemId.notIn(
				DSLQueryFactoryUtil.select(
					CommerceShipmentItemTable.INSTANCE.commerceOrderItemId
				).from(
					CommerceShipmentItemTable.INSTANCE
				).where(
					CommerceShipmentItemTable.INSTANCE.commerceShipmentId.eq(
						commerceShipment.getCommerceShipmentId())
				))
		);
	}

	private String _getShippingMethodAndOptionName(
			CommerceOrder commerceOrder, HttpServletRequest httpServletRequest)
		throws PortalException {

		CommerceShippingMethod commerceShippingMethod =
			commerceOrder.getCommerceShippingMethod();

		if (commerceShippingMethod == null) {
			return StringPool.BLANK;
		}

		CommerceShippingEngine commerceShippingEngine =
			_commerceShippingEngineRegistry.getCommerceShippingEngine(
				commerceShippingMethod.getEngineKey());

		if (commerceShippingEngine == null) {
			return StringPool.BLANK;
		}

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		String commerceShippingOptionLabel =
			commerceShippingEngine.getCommerceShippingOptionLabel(
				commerceOrder.getShippingOptionName(),
				themeDisplay.getLocale());

		if (Validator.isNull(commerceShippingOptionLabel)) {
			return StringPool.BLANK;
		}

		return commerceShippingMethod.getName(themeDisplay.getLocale()) +
			" - " + commerceShippingOptionLabel;
	}

	@Reference
	private CommerceAddressLocalService _commerceAddressLocalService;

	@Reference
	private CommerceInventoryEngine _commerceInventoryEngine;

	@Reference
	private CommerceOrderItemLocalService _commerceOrderItemLocalService;

	@Reference
	private CommerceShipmentService _commerceShipmentService;

	@Reference
	private CommerceShippingEngineRegistry _commerceShippingEngineRegistry;

}