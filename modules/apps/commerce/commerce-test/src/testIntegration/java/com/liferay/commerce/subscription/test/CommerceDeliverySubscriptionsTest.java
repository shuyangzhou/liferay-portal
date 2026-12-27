/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.subscription.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommerceOrderPaymentConstants;
import com.liferay.commerce.constants.CommerceShipmentConstants;
import com.liferay.commerce.constants.CommerceSubscriptionEntryConstants;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.exception.CommerceShipmentItemQuantityException;
import com.liferay.commerce.inventory.model.CommerceInventoryWarehouse;
import com.liferay.commerce.inventory.model.CommerceInventoryWarehouseItem;
import com.liferay.commerce.inventory.service.CommerceInventoryWarehouseItemLocalService;
import com.liferay.commerce.inventory.service.CommerceInventoryWarehouseLocalService;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.model.CommerceShipment;
import com.liferay.commerce.model.CommerceShipmentItem;
import com.liferay.commerce.model.CommerceSubscriptionEntry;
import com.liferay.commerce.order.engine.CommerceOrderEngine;
import com.liferay.commerce.payment.engine.CommerceSubscriptionEngine;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.service.CommerceOrderItemLocalService;
import com.liferay.commerce.service.CommerceOrderLocalServiceUtil;
import com.liferay.commerce.service.CommerceShipmentItemLocalService;
import com.liferay.commerce.service.CommerceShipmentLocalService;
import com.liferay.commerce.service.CommerceSubscriptionEntryLocalService;
import com.liferay.commerce.subscription.CommerceSubscriptionEntryHelper;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.security.auth.PrincipalThreadLocal;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.BigDecimalUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.math.BigDecimal;

import java.util.Calendar;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Luca Pellizzon
 */
@RunWith(Arquillian.class)
public class CommerceDeliverySubscriptionsTest {

	@ClassRule
	@Rule
	public static AggregateTestRule aggregateTestRule = new AggregateTestRule(
		new LiferayIntegrationTestRule(),
		PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();

		_user = UserTestUtil.addUser();

		PermissionThreadLocal.setPermissionChecker(
			PermissionCheckerFactoryUtil.create(_user));

		PrincipalThreadLocal.setName(_user.getUserId());

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			_group.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			_group.getGroupId(), _commerceCurrency.getCode());

		_commerceOrder = CommerceTestUtil.addB2CCommerceOrder(
			_user.getUserId(), _commerceChannel.getGroupId(),
			_commerceCurrency.getCommerceCurrencyId());
	}

	@Test
	public void testDeliveryAndPaymentSubscription() throws Exception {
		_commerceOrder = CommerceTestUtil.addCheckoutDetailsToCommerceOrder(
			_commerceOrder, _user.getUserId(), true, true);

		_commerceOrder.setPaymentStatus(
			CommerceOrderPaymentConstants.STATUS_COMPLETED);

		_commerceOrder = CommerceOrderLocalServiceUtil.updateCommerceOrder(
			_commerceOrder);

		_commerceOrder = _commerceOrderEngine.checkoutCommerceOrder(
			_commerceOrder, _user.getUserId());

		List<CommerceSubscriptionEntry> commerceSubscriptionEntries =
			_commerceSubscriptionEntryLocalService.
				getCommerceSubscriptionEntries(
					_user.getCompanyId(), _commerceChannel.getGroupId(),
					_user.getUserId(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
					null);

		CommerceSubscriptionEntry commerceSubscriptionEntry =
			commerceSubscriptionEntries.get(0);

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_ACTIVE,
			commerceSubscriptionEntry.getSubscriptionStatus());

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_ACTIVE,
			commerceSubscriptionEntry.getDeliverySubscriptionStatus());

		// Suspend

		_commerceSubscriptionEngine.suspendRecurringPayment(
			commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		_commerceSubscriptionEngine.suspendRecurringDelivery(
			commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		commerceSubscriptionEntry =
			_commerceSubscriptionEntryLocalService.getCommerceSubscriptionEntry(
				commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_SUSPENDED,
			commerceSubscriptionEntry.getSubscriptionStatus());

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_SUSPENDED,
			commerceSubscriptionEntry.getDeliverySubscriptionStatus());

		// Re-Activate

		_commerceSubscriptionEngine.activateRecurringPayment(
			commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		_commerceSubscriptionEngine.activateRecurringDelivery(
			commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		commerceSubscriptionEntry =
			_commerceSubscriptionEntryLocalService.getCommerceSubscriptionEntry(
				commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_ACTIVE,
			commerceSubscriptionEntry.getSubscriptionStatus());

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_ACTIVE,
			commerceSubscriptionEntry.getDeliverySubscriptionStatus());

		// Cancel

		_commerceSubscriptionEngine.cancelRecurringPayment(
			commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		_commerceSubscriptionEngine.cancelRecurringDelivery(
			commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		commerceSubscriptionEntry =
			_commerceSubscriptionEntryLocalService.getCommerceSubscriptionEntry(
				commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_CANCELLED,
			commerceSubscriptionEntry.getSubscriptionStatus());

		Assert.assertEquals(
			CommerceSubscriptionEntryConstants.SUBSCRIPTION_STATUS_CANCELLED,
			commerceSubscriptionEntry.getDeliverySubscriptionStatus());

		Assert.assertEquals(
			commerceSubscriptionEntries.toString(), 1,
			commerceSubscriptionEntries.size());
	}

	@Test
	public void testDeliverySubscriptionRenew() throws Exception {
		_commerceOrder = CommerceTestUtil.addCheckoutDetailsToCommerceOrder(
			_commerceOrder, _user.getUserId(), true, true);

		_commerceOrder.setPaymentStatus(
			CommerceOrderPaymentConstants.STATUS_COMPLETED);

		_commerceOrder = CommerceOrderLocalServiceUtil.updateCommerceOrder(
			_commerceOrder);

		_commerceOrder = _commerceOrderEngine.checkoutCommerceOrder(
			_commerceOrder, _user.getUserId());

		List<CommerceSubscriptionEntry> commerceSubscriptionEntries =
			_commerceSubscriptionEntryLocalService.
				getCommerceSubscriptionEntries(
					_user.getCompanyId(), _commerceChannel.getGroupId(),
					_user.getUserId(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
					null);

		CommerceSubscriptionEntry commerceSubscriptionEntry =
			commerceSubscriptionEntries.get(0);

		boolean activateRecurringDelivery =
			_commerceSubscriptionEngine.activateRecurringDelivery(
				commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		Assert.assertTrue(activateRecurringDelivery);

		Assert.assertEquals(
			commerceSubscriptionEntries.toString(), 1,
			commerceSubscriptionEntries.size());

		// Set subscription entry to be renewable

		Calendar now = Calendar.getInstance();

		now.add(Calendar.MINUTE, -2);

		commerceSubscriptionEntry.setDeliveryNextIterationDate(now.getTime());

		_commerceSubscriptionEntryHelper.checkDeliverySubscriptionStatus(
			commerceSubscriptionEntry);

		CommerceSubscriptionEntry renewedCommerceSubscriptionEntry =
			_commerceSubscriptionEntryLocalService.getCommerceSubscriptionEntry(
				commerceSubscriptionEntry.getCommerceSubscriptionEntryId());

		Assert.assertEquals(
			commerceSubscriptionEntry.getDeliveryCurrentCycle() + 1,
			renewedCommerceSubscriptionEntry.getDeliveryCurrentCycle());

		long[] groupIds = {_commerceChannel.getGroupId()};

		List<CommerceShipment> commerceShipments =
			_commerceShipmentLocalService.getCommerceShipments(
				groupIds, QueryUtil.ALL_POS, QueryUtil.ALL_POS, null);

		Assert.assertEquals(
			commerceShipments.toString(), 1, commerceShipments.size());
	}

	@Test
	public void testDeliverySubscriptionShipments() throws Exception {
		_commerceOrder = CommerceTestUtil.addCheckoutDetailsToCommerceOrder(
			_commerceOrder, _user.getUserId(), true, true);

		_commerceOrder.setPaymentStatus(
			CommerceOrderPaymentConstants.STATUS_COMPLETED);

		_commerceOrder = CommerceOrderLocalServiceUtil.updateCommerceOrder(
			_commerceOrder);

		_commerceOrder = _commerceOrderEngine.checkoutCommerceOrder(
			_commerceOrder, _user.getUserId());

		// First delivery

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				_user.getCompanyId(), _commerceChannel.getGroupId(),
				_user.getUserId());

		CommerceShipment commerceShipment =
			_commerceShipmentLocalService.addCommerceShipment(
				_commerceOrder.getCommerceOrderId(), serviceContext);

		List<CommerceOrderItem> commerceOrderItems =
			_commerceOrder.getCommerceOrderItems();

		CommerceOrderItem commerceOrderItem = commerceOrderItems.get(0);

		List<CommerceInventoryWarehouse> commerceInventoryWarehouses =
			_commerceInventoryWarehouseLocalService.
				getCommerceInventoryWarehouses(
					_commerceOrder.getCommerceAccountId(),
					_commerceChannel.getGroupId(), commerceOrderItem.getSku());

		CommerceInventoryWarehouse commerceInventoryWarehouse =
			commerceInventoryWarehouses.get(0);

		long commerceInventoryWarehouseId =
			commerceInventoryWarehouse.getCommerceInventoryWarehouseId();

		_commerceShipmentItemLocalService.addCommerceShipmentItem(
			null, commerceShipment.getCommerceShipmentId(),
			commerceOrderItem.getCommerceOrderItemId(),
			commerceInventoryWarehouseId, commerceOrderItem.getQuantity(), null,
			true, serviceContext);

		_assertQuantities(
			commerceInventoryWarehouseId, commerceOrderItem, 4, 6);

		// Second delivery

		List<CommerceSubscriptionEntry> commerceSubscriptionEntries =
			_commerceSubscriptionEntryLocalService.
				getCommerceSubscriptionEntries(
					_user.getCompanyId(), _commerceChannel.getGroupId(),
					_user.getUserId(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
					null);

		CommerceSubscriptionEntry commerceSubscriptionEntry =
			commerceSubscriptionEntries.get(0);

		Calendar calendar = Calendar.getInstance();

		calendar.add(Calendar.MINUTE, -2);

		commerceSubscriptionEntry.setDeliveryNextIterationDate(
			calendar.getTime());

		_commerceSubscriptionEntryHelper.checkDeliverySubscriptionStatus(
			commerceSubscriptionEntry);

		CommerceShipmentItem commerceShipmentItem =
			_getUnassignedCommerceShipmentItem();

		Assert.assertTrue(
			BigDecimalUtil.eq(
				BigDecimal.ZERO, commerceShipmentItem.getQuantity()));

		long commerceShipmentItemId =
			commerceShipmentItem.getCommerceShipmentItemId();

		Assert.assertThrows(
			CommerceShipmentItemQuantityException.class,
			() -> _commerceShipmentItemLocalService.updateCommerceShipmentItem(
				commerceShipmentItemId, commerceInventoryWarehouseId,
				BigDecimal.valueOf(5), true));

		_commerceShipmentItemLocalService.updateCommerceShipmentItem(
			commerceShipmentItemId, commerceInventoryWarehouseId,
			BigDecimal.valueOf(4), true);

		_assertQuantities(
			commerceInventoryWarehouseId, commerceOrderItem, 8, 2);

		_commerceShipmentItemLocalService.updateCommerceShipmentItem(
			commerceShipmentItemId, commerceInventoryWarehouseId,
			BigDecimal.ONE, true);

		_assertQuantities(
			commerceInventoryWarehouseId, commerceOrderItem, 5, 5);

		commerceShipment = _commerceShipmentLocalService.updateStatus(
			commerceShipmentItem.getCommerceShipmentId(),
			CommerceShipmentConstants.SHIPMENT_STATUS_READY_TO_BE_SHIPPED);

		Assert.assertEquals(
			CommerceShipmentConstants.SHIPMENT_STATUS_READY_TO_BE_SHIPPED,
			commerceShipment.getStatus());
	}

	private void _assertQuantities(
			long commerceInventoryWarehouseId,
			CommerceOrderItem commerceOrderItem, long expectedShippedQuantity,
			long expectedStockQuantity)
		throws Exception {

		CommerceInventoryWarehouseItem commerceInventoryWarehouseItem =
			_commerceInventoryWarehouseItemLocalService.
				fetchCommerceInventoryWarehouseItem(
					commerceInventoryWarehouseId, commerceOrderItem.getSku(),
					commerceOrderItem.getUnitOfMeasureKey());

		Assert.assertTrue(
			BigDecimalUtil.eq(
				BigDecimal.valueOf(expectedStockQuantity),
				commerceInventoryWarehouseItem.getQuantity()));

		commerceOrderItem = _commerceOrderItemLocalService.getCommerceOrderItem(
			commerceOrderItem.getCommerceOrderItemId());

		Assert.assertTrue(
			BigDecimalUtil.eq(
				BigDecimal.valueOf(expectedShippedQuantity),
				commerceOrderItem.getShippedQuantity()));
	}

	private CommerceShipmentItem _getUnassignedCommerceShipmentItem() {
		long[] groupIds = {_commerceChannel.getGroupId()};

		for (CommerceShipment commerceShipment :
				_commerceShipmentLocalService.getCommerceShipments(
					groupIds, QueryUtil.ALL_POS, QueryUtil.ALL_POS, null)) {

			for (CommerceShipmentItem commerceShipmentItem :
					_commerceShipmentItemLocalService.getCommerceShipmentItems(
						commerceShipment.getCommerceShipmentId(),
						QueryUtil.ALL_POS, QueryUtil.ALL_POS, null)) {

				if (commerceShipmentItem.getCommerceInventoryWarehouseId() ==
						0) {

					return commerceShipmentItem;
				}
			}
		}

		throw new AssertionError();
	}

	@DeleteAfterTestRun
	private CommerceChannel _commerceChannel;

	@DeleteAfterTestRun
	private CommerceCurrency _commerceCurrency;

	@Inject
	private CommerceInventoryWarehouseItemLocalService
		_commerceInventoryWarehouseItemLocalService;

	@Inject
	private CommerceInventoryWarehouseLocalService
		_commerceInventoryWarehouseLocalService;

	@DeleteAfterTestRun
	private CommerceOrder _commerceOrder;

	@Inject
	private CommerceOrderEngine _commerceOrderEngine;

	@Inject
	private CommerceOrderItemLocalService _commerceOrderItemLocalService;

	@Inject
	private CommerceShipmentItemLocalService _commerceShipmentItemLocalService;

	@Inject
	private CommerceShipmentLocalService _commerceShipmentLocalService;

	@Inject
	private CommerceSubscriptionEngine _commerceSubscriptionEngine;

	@Inject
	private CommerceSubscriptionEntryHelper _commerceSubscriptionEntryHelper;

	@Inject
	private CommerceSubscriptionEntryLocalService
		_commerceSubscriptionEntryLocalService;

	private Group _group;
	private User _user;

}