/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.service;

import com.liferay.commerce.context.CommerceContext;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.model.CommerceShippingMethod;
import com.liferay.portal.kernel.aop.CheckedByMethod;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.model.Country;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Region;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.io.InputStream;

import java.math.BigDecimal;

import java.util.List;
import java.util.Locale;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for CommerceOrder. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Alessio Antonio Rendina
 * @see CommerceOrderServiceUtil
 * @generated
 */
@AccessControlled
@JSONWebService
@ProviderType
@Transactional(
	isolation = Isolation.PORTAL,
	rollbackFor = {PortalException.class, SystemException.class}
)
public interface CommerceOrderService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.commerce.service.impl.CommerceOrderServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the commerce order remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link CommerceOrderServiceUtil} if injection and service tracking are not available.
	 */
	public FileEntry addAttachmentFileEntry(
			String externalReferenceCode,
			@InCompany(model = User.class) long userId,
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			String fileName, InputStream inputStream)
		throws PortalException;

	public CommerceOrder addCommerceOrder(
			@InCompany(model = Group.class) long groupId,
			long commerceAccountId, String commerceCurrencyCode,
			@InCompany(model = CommerceOrderType.class) long
				commerceOrderTypeId)
		throws PortalException;

	public CommerceOrder addOrUpdateCommerceOrder(
			String externalReferenceCode,
			@GroupScope @InCompany(model = Group.class) long groupId,
			long billingAddressId, long commerceAccountId,
			String commerceCurrencyCode,
			@InCompany(model = CommerceOrderType.class) long
				commerceOrderTypeId,
			@InGroup(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			long shippingAddressId, String advanceStatus,
			String commercePaymentMethodKey, String name, int orderDateMonth,
			int orderDateDay, int orderDateYear, int orderDateHour,
			int orderDateMinute, int orderStatus, int paymentStatus,
			String purchaseOrderNumber, BigDecimal shippingAmount,
			String shippingOptionName, BigDecimal shippingWithTaxAmount,
			BigDecimal subtotal, BigDecimal subtotalWithTaxAmount,
			BigDecimal taxAmount, BigDecimal total,
			BigDecimal totalWithTaxAmount, CommerceContext commerceContext,
			ServiceContext serviceContext)
		throws PortalException;

	public CommerceOrder addOrUpdateCommerceOrder(
			String externalReferenceCode,
			@GroupScope @InCompany(model = Group.class) long groupId,
			long billingAddressId, long commerceAccountId,
			String commerceCurrencyCode,
			@InCompany(model = CommerceOrderType.class) long
				commerceOrderTypeId,
			@InGroup(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			long shippingAddressId, String advanceStatus,
			String commercePaymentMethodKey, String name, int orderStatus,
			int paymentStatus, String purchaseOrderNumber,
			BigDecimal shippingAmount, String shippingOptionName,
			BigDecimal shippingWithTaxAmount, BigDecimal subtotal,
			BigDecimal subtotalWithTaxAmount, BigDecimal taxAmount,
			BigDecimal total, BigDecimal totalWithTaxAmount,
			CommerceContext commerceContext, ServiceContext serviceContext)
		throws PortalException;

	public CommerceOrder applyCouponCode(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			String couponCode, CommerceContext commerceContext)
		throws PortalException;

	public void deleteAttachmentFileEntry(
			long attachmentFileEntryId,
			@InCompany(model = CommerceOrder.class) long commerceOrderId)
		throws PortalException;

	public void deleteCommerceOrder(
			@InCompany(model = CommerceOrder.class) long commerceOrderId)
		throws PortalException;

	public CommerceOrder executeWorkflowTransition(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			long workflowTaskId, String transitionName, String comment)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceOrder fetchCommerceOrder(
			@InCompany(model = CommerceOrder.class) long commerceOrderId)
		throws PortalException;

	/**
	 * @deprecated As of Athanasius (7.3.x)
	 */
	@Deprecated
	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceOrder fetchCommerceOrder(
			long commerceAccountId,
			@InCompany(model = Group.class) long groupId, int orderStatus)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceOrder fetchCommerceOrder(
			long commerceAccountId,
			@InCompany(model = Group.class) long groupId,
			@InCompany(model = User.class) long userId, int orderStatus)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceOrder fetchCommerceOrder(
			String uuid, @InCompany(model = Group.class) long groupId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceOrder fetchCommerceOrderByExternalReferenceCode(
			String externalReferenceCode, @InCompany long companyId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceOrder getCommerceOrder(
			@InCompany(model = CommerceOrder.class) long commerceOrderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceOrder getCommerceOrderByUuidAndGroupId(
			String uuid, @InCompany(model = Group.class) long groupId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getCommerceOrders(
			@InCompany(model = Group.class) long groupId, int start, int end,
			OrderByComparator<CommerceOrder> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getCommerceOrders(
			@InCompany(model = Group.class) long groupId, int[] orderStatuses)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getCommerceOrders(
			@InCompany(model = Group.class) long groupId, int[] orderStatuses,
			int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getCommerceOrders(
			@InCompany(model = Group.class) long groupId,
			long commerceAccountId, int start, int end,
			OrderByComparator<CommerceOrder> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceOrdersCount(
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceOrdersCount(
			@InCompany(model = Group.class) long groupId,
			long commerceAccountId)
		throws PortalException;

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getPendingCommerceOrders(
			@InCompany(model = Group.class) long groupId,
			long commerceAccountId, String keywords, int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public long getPendingCommerceOrdersCount(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getPendingCommerceOrdersCount(
			@InCompany(model = Group.class) long groupId,
			long commerceAccountId, String keywords)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getPlacedCommerceOrders(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getPlacedCommerceOrders(
			@InCompany(model = Group.class) long groupId,
			long commerceAccountId, String keywords, int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public long getPlacedCommerceOrdersCount(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getPlacedCommerceOrdersCount(
			@InCompany(model = Group.class) long groupId,
			long commerceAccountId, String keywords)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getUserCommerceOrders(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords,
			int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public long getUserCommerceOrdersCount(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getUserOpenCommerceOrders(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords,
			int start, int end, Sort sort)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getUserPendingCommerceOrders(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords,
			int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public long getUserPendingCommerceOrdersCount(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getUserPlacedCommerceOrders(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords,
			int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceOrder> getUserPlacedCommerceOrders(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords,
			int start, int end, Sort sort)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public long getUserPlacedCommerceOrdersCount(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId, String keywords)
		throws PortalException;

	public CommerceOrder recalculatePrice(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			CommerceContext commerceContext)
		throws PortalException;

	public CommerceOrder reorderCommerceOrder(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			CommerceContext commerceContext)
		throws PortalException;

	public CommerceOrder resetCommerceOrderAddresses(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			boolean billingAddress, boolean shippingAddress)
		throws PortalException;

	public CommerceOrder resetTermsAndConditions(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			boolean deliveryCommerceTermEntry, boolean paymentCommerceTermEntry)
		throws PortalException;

	public CommerceOrder updateBillingAddress(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			long billingAddressId)
		throws PortalException;

	public CommerceOrder updateBillingAddress(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			@InCompany(model = Country.class) long countryId,
			@InCompany(model = Region.class) long regionId, String city,
			String description, String name, String street1, String street2,
			String street3, String subtype, String phoneNumber, String zip,
			ServiceContext serviceContext)
		throws PortalException;

	public CommerceOrder updateCommerceOrder(CommerceOrder commerceOrder)
		throws PortalException;

	public CommerceOrder updateCommerceOrder(
			String externalReferenceCode,
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			long billingAddressId,
			@InCompany(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			long shippingAddressId, String advanceStatus,
			String commercePaymentMethodKey, String name,
			String purchaseOrderNumber, BigDecimal shippingAmount,
			String shippingOptionName, BigDecimal subtotal, BigDecimal total)
		throws PortalException;

	public CommerceOrder updateCommerceOrder(
			String externalReferenceCode,
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			long billingAddressId,
			@InCompany(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			long shippingAddressId, String advanceStatus,
			String commercePaymentMethodKey, String name,
			String purchaseOrderNumber, BigDecimal shippingAmount,
			String shippingOptionName, BigDecimal shippingWithTaxAmount,
			BigDecimal subtotal, BigDecimal subtotalWithTaxAmount,
			BigDecimal taxAmount, BigDecimal total,
			BigDecimal totalDiscountAmount, BigDecimal totalWithTaxAmount)
		throws PortalException;

	public CommerceOrder updateCommerceOrderExternalReferenceCode(
			String externalReferenceCode,
			@InCompany(model = CommerceOrder.class) long commerceOrderId)
		throws PortalException;

	public CommerceOrder updateCommerceOrderPrices(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			BigDecimal shippingAmount, BigDecimal shippingDiscountAmount,
			BigDecimal shippingDiscountPercentageLevel1,
			BigDecimal shippingDiscountPercentageLevel2,
			BigDecimal shippingDiscountPercentageLevel3,
			BigDecimal shippingDiscountPercentageLevel4, BigDecimal subtotal,
			BigDecimal subtotalDiscountAmount,
			BigDecimal subtotalDiscountPercentageLevel1,
			BigDecimal subtotalDiscountPercentageLevel2,
			BigDecimal subtotalDiscountPercentageLevel3,
			BigDecimal subtotalDiscountPercentageLevel4, BigDecimal taxAmount,
			BigDecimal total, BigDecimal totalDiscountAmount,
			BigDecimal totalDiscountPercentageLevel1,
			BigDecimal totalDiscountPercentageLevel2,
			BigDecimal totalDiscountPercentageLevel3,
			BigDecimal totalDiscountPercentageLevel4)
		throws PortalException;

	public CommerceOrder updateCommerceOrderPrices(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			BigDecimal shippingAmount, BigDecimal shippingDiscountAmount,
			BigDecimal shippingDiscountPercentageLevel1,
			BigDecimal shippingDiscountPercentageLevel2,
			BigDecimal shippingDiscountPercentageLevel3,
			BigDecimal shippingDiscountPercentageLevel4,
			BigDecimal shippingDiscountPercentageLevel1WithTaxAmount,
			BigDecimal shippingDiscountPercentageLevel2WithTaxAmount,
			BigDecimal shippingDiscountPercentageLevel3WithTaxAmount,
			BigDecimal shippingDiscountPercentageLevel4WithTaxAmount,
			BigDecimal shippingDiscountWithTaxAmount,
			BigDecimal shippingWithTaxAmount, BigDecimal subtotal,
			BigDecimal subtotalDiscountAmount,
			BigDecimal subtotalDiscountPercentageLevel1,
			BigDecimal subtotalDiscountPercentageLevel2,
			BigDecimal subtotalDiscountPercentageLevel3,
			BigDecimal subtotalDiscountPercentageLevel4,
			BigDecimal subtotalDiscountPercentageLevel1WithTaxAmount,
			BigDecimal subtotalDiscountPercentageLevel2WithTaxAmount,
			BigDecimal subtotalDiscountPercentageLevel3WithTaxAmount,
			BigDecimal subtotalDiscountPercentageLevel4WithTaxAmount,
			BigDecimal subtotalDiscountWithTaxAmount,
			BigDecimal subtotalWithTaxAmount, BigDecimal taxAmount,
			BigDecimal total, BigDecimal totalDiscountAmount,
			BigDecimal totalDiscountPercentageLevel1,
			BigDecimal totalDiscountPercentageLevel2,
			BigDecimal totalDiscountPercentageLevel3,
			BigDecimal totalDiscountPercentageLevel4,
			BigDecimal totalDiscountPercentageLevel1WithTaxAmount,
			BigDecimal totalDiscountPercentageLevel2WithTaxAmount,
			BigDecimal totalDiscountPercentageLevel3WithTaxAmount,
			BigDecimal totalDiscountPercentageLevel4WithTaxAmount,
			BigDecimal totalDiscountWithTaxAmount,
			BigDecimal totalWithTaxAmount)
		throws PortalException;

	public CommerceOrder updateCommercePaymentMethodKey(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			String commercePaymentMethodKey)
		throws PortalException;

	public CommerceOrder updateCommerceShippingMethod(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			@InCompany(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			String commerceShippingOptionName, CommerceContext commerceContext,
			Locale locale)
		throws PortalException;

	public CommerceOrder updateInfo(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			String printedNote, int requestedDeliveryDateMonth,
			int requestedDeliveryDateDay, int requestedDeliveryDateYear,
			int requestedDeliveryDateHour, int requestedDeliveryDateMinute,
			ServiceContext serviceContext)
		throws PortalException;

	public CommerceOrder updateOrderDate(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			int orderDateMonth, int orderDateDay, int orderDateYear,
			int orderDateHour, int orderDateMinute,
			ServiceContext serviceContext)
		throws PortalException;

	/**
	 * @deprecated As of Athanasius (7.3.x), with no direct replacement.
	 See CommercePaymentEngine.updateOrderPaymentStatus.
	 */
	@Deprecated
	public CommerceOrder updatePaymentStatus(
			@CheckedByMethod long commerceOrderId, int paymentStatus)
		throws PortalException;

	/**
	 * @deprecated As of Athanasius (7.3.x), with no direct replacement.
	 See CommercePaymentEngine.updateOrderPaymentStatus.
	 */
	@Deprecated
	public CommerceOrder updatePaymentStatusAndTransactionId(
			@CheckedByMethod long commerceOrderId, int paymentStatus,
			String transactionId)
		throws PortalException;

	public CommerceOrder updatePrintedNote(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			String printedNote)
		throws PortalException;

	public CommerceOrder updatePurchaseOrderNumber(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			String purchaseOrderNumber)
		throws PortalException;

	public CommerceOrder updateShippingAddress(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			long shippingAddressId)
		throws PortalException;

	public CommerceOrder updateShippingAddress(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			@InCompany(model = Country.class) long countryId,
			@InCompany(model = Region.class) long regionId, String city,
			String description, String name, String phoneNumber, String street1,
			String street2, String street3, String subtype, String zip,
			ServiceContext serviceContext)
		throws PortalException;

	public CommerceOrder updateTermsAndConditions(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			long deliveryCommerceTermEntryId, long paymentCommerceTermEntryId,
			String languageId)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:-1295026310