/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.service;

import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.model.CommerceShipment;
import com.liferay.commerce.model.CommerceShipmentItem;
import com.liferay.portal.kernel.aop.CheckedByMethod;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.math.BigDecimal;

import java.util.List;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for CommerceShipmentItem. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Alessio Antonio Rendina
 * @see CommerceShipmentItemServiceUtil
 * @generated
 */
@AccessControlled
@JSONWebService
@ProviderType
@Transactional(
	isolation = Isolation.PORTAL,
	rollbackFor = {PortalException.class, SystemException.class}
)
public interface CommerceShipmentItemService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.commerce.service.impl.CommerceShipmentItemServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the commerce shipment item remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link CommerceShipmentItemServiceUtil} if injection and service tracking are not available.
	 */
	public CommerceShipmentItem addCommerceShipmentItem(
			String externalReferenceCode,
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			@InCompany(model = CommerceOrderItem.class) long
				commerceOrderItemId,
			long commerceInventoryWarehouseId, BigDecimal quantity,
			String unitOfMeasureKey, boolean validateInventory,
			ServiceContext serviceContext)
		throws PortalException;

	public CommerceShipmentItem addOrUpdateCommerceShipmentItem(
			String externalReferenceCode,
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			@InCompany(model = CommerceOrderItem.class) long
				commerceOrderItemId,
			long commerceInventoryWarehouseId, BigDecimal quantity,
			String unitOfMeasureKey, boolean validateInventory,
			ServiceContext serviceContext)
		throws PortalException;

	public void deleteCommerceShipmentItem(
			@InCompany(model = CommerceShipmentItem.class) long
				commerceShipmentItemId,
			boolean restoreStockQuantity)
		throws PortalException;

	public void deleteCommerceShipmentItems(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			boolean restoreStockQuantity)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceShipmentItem fetchCommerceShipmentItem(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			@InCompany(model = CommerceOrderItem.class) long
				commerceOrderItemId,
			long commerceInventoryWarehouseId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceShipmentItem
			fetchCommerceShipmentItemByExternalReferenceCode(
				@InCompany long companyId, String externalReferenceCode)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public CommerceShipmentItem getCommerceShipmentItem(
			@InCompany(model = CommerceShipmentItem.class) long
				commerceShipmentItemId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceShipmentItem> getCommerceShipmentItems(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			int start, int end,
			OrderByComparator<CommerceShipmentItem> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<CommerceShipmentItem>
			getCommerceShipmentItemsByCommerceOrderItemId(
				@InCompany(model = CommerceOrderItem.class) long
					commerceOrderItemId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceShipmentItemsCount(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getCommerceShipmentItemsCountByCommerceOrderItemId(
			@InCompany(model = CommerceOrderItem.class) long
				commerceOrderItemId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public BigDecimal getCommerceShipmentOrderItemsQuantity(
			@InCompany(model = CommerceShipment.class) long commerceShipmentId,
			@InCompany(model = CommerceOrderItem.class) long
				commerceOrderItemId)
		throws PortalException;

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	public CommerceShipmentItem updateCommerceShipmentItem(
			@CheckedByMethod long commerceShipmentId,
			@InCompany(model = CommerceShipmentItem.class) long
				commerceShipmentItemId,
			long commerceInventoryWarehouseId, BigDecimal quantity,
			boolean validateInventory)
		throws PortalException;

	public CommerceShipmentItem updateExternalReferenceCode(
			@CheckedByMethod long commerceShipmentId,
			@InCompany(model = CommerceShipmentItem.class) long
				commerceShipmentItemId,
			String externalReferenceCode)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:-402045266