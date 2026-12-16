/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.service;

import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceShipment;
import com.liferay.commerce.model.CommerceShippingMethod;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.model.Address;
import com.liferay.portal.kernel.model.Country;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Region;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.util.List;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for CommerceShipment. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Alessio Antonio Rendina
 * @see CommerceShipmentServiceUtil
 * @generated
 */
@AccessControlled
@JSONWebService
@ProviderType
@Transactional(
	isolation = Isolation.PORTAL,
	rollbackFor = {PortalException.class, SystemException.class}
)
public interface CommerceShipmentService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.commerce.service.impl.CommerceShipmentServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the commerce shipment remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link CommerceShipmentServiceUtil} if injection and service tracking are not available.
	 */
	public CommerceShipment addCommerceShipment(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			ServiceContext serviceContext)
		throws PortalException;

	public CommerceShipment addCommerceShipment(
			String externalReferenceCode,
			@GroupScope @InCompany(model = Group.class) long groupId,
			long commerceAccountId,
			@InCompany(model = Address.class) long commerceAddressId,
			@InGroup(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			String commerceShippingOptionName, ServiceContext serviceContext)
		throws PortalException;

	public void deleteCommerceShipment(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			boolean restoreStockQuantity)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceShipment fetchCommerceShipmentByExternalReferenceCode(
			@InCompany long companyId, String externalReferenceCode)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceShipment getCommerceShipment(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceShipment getCommerceShipment(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = CommerceShipment.class) long commerceShipmentId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceShipment> getCommerceShipments(
			@InCompany long companyId, int status, int start, int end,
			OrderByComparator<CommerceShipment> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceShipment> getCommerceShipments(
			@InCompany long companyId, int start, int end,
			OrderByComparator<CommerceShipment> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceShipment> getCommerceShipments(
			@InCompany long companyId,
			@InCompany(model = Address.class) long commerceAddressId, int start,
			int end, OrderByComparator<CommerceShipment> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceShipment> getCommerceShipments(
			@InCompany long companyId, long[] groupIds,
			long[] commerceAccountIds, String keywords, int[] shipmentStatuses,
			boolean excludeShipmentStatus, int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceShipment> getCommerceShipmentsByOrderId(
			@InCompany(model = CommerceOrder.class) long commerceOrderId,
			int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceShipmentsCount(@InCompany long companyId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceShipmentsCount(@InCompany long companyId, int status)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceShipmentsCount(
			@InCompany long companyId,
			@InCompany(model = Address.class) long commerceAddressId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceShipmentsCount(
			@InCompany long companyId, long[] groupIds,
			long[] commerceAccountIds, String keywords, int[] shipmentStatuses,
			boolean excludeShipmentStatus)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceShipmentsCountByOrderId(
			@InCompany(model = CommerceOrder.class) long commerceOrderId)
		throws PortalException;

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	public CommerceShipment reprocessCommerceShipment(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId)
		throws PortalException;

	public CommerceShipment updateAddress(
			String externalReferenceCode,
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			String name, String description, String street1, String street2,
			String street3, String city, String zip,
			@InCompany(model = Region.class) long regionId,
			@InCompany(model = Country.class) long countryId,
			String phoneNumber, ServiceContext serviceContext)
		throws PortalException;

	public CommerceShipment updateCarrierDetails(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			@InCompany(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			String carrier, String trackingNumber, String trackingURL)
		throws PortalException;

	public CommerceShipment updateCommerceShipment(
			CommerceShipment commerceShipment)
		throws PortalException;

	public CommerceShipment updateCommerceShipment(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			@InCompany(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			String carrier, int expectedDateMonth, int expectedDateDay,
			int expectedDateYear, int expectedDateHour, int expectedDateMinute,
			int shippingDateMonth, int shippingDateDay, int shippingDateYear,
			int shippingDateHour, int shippingDateMinute, String trackingNumber,
			String trackingURL, int status, ServiceContext serviceContext)
		throws PortalException;

	public CommerceShipment updateCommerceShipment(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			@InCompany(model = CommerceShippingMethod.class) long
				commerceShippingMethodId,
			String carrier, int expectedDateMonth, int expectedDateDay,
			int expectedDateYear, int expectedDateHour, int expectedDateMinute,
			int shippingDateMonth, int shippingDateDay, int shippingDateYear,
			int shippingDateHour, int shippingDateMinute, String trackingNumber,
			String trackingURL, int status, String name, String description,
			String street1, String street2, String street3, String city,
			String zip, @InCompany(model = Region.class) long regionId,
			@InCompany(model = Country.class) long countryId,
			String phoneNumber, ServiceContext serviceContext)
		throws PortalException;

	public CommerceShipment updateExpectedDate(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			int expectedDateMonth, int expectedDateDay, int expectedDateYear,
			int expectedDateHour, int expectedDateMinute)
		throws PortalException;

	public CommerceShipment updateExternalReferenceCode(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			String externalReferenceCode)
		throws PortalException;

	public CommerceShipment updateShippingDate(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			int shippingDateMonth, int shippingDateDay, int shippingDateYear,
			int shippingDateHour, int shippingDateMinute)
		throws PortalException;

	public CommerceShipment updateStatus(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			int status)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:-1544741527