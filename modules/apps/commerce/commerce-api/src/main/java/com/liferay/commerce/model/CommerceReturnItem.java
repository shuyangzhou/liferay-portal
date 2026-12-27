/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.model;

import com.liferay.object.model.ObjectEntry;
import com.liferay.portal.kernel.util.GetterUtil;

import java.io.Serializable;

import java.math.BigDecimal;

import java.util.Map;

/**
 * @author Alessio Antonio Rendina
 */
public class CommerceReturnItem {

	public CommerceReturnItem(ObjectEntry objectEntry) {
		Map<String, Serializable> objectEntryValues = objectEntry.getValues();

		_id = objectEntry.getPrimaryKey();

		_authorized = new BigDecimal(
			String.valueOf(objectEntryValues.get("authorized")));
		_authorizeReturnWithoutReturningProducts = GetterUtil.getBoolean(
			String.valueOf(
				objectEntryValues.get(
					"authorizeReturnWithoutReturningProducts")));
		_commerceOrderItemId = (long)objectEntryValues.get(
			"r_commerceOrderItemToCommerceReturnItems_commerceOrderItemId");
		_quantity = new BigDecimal(
			String.valueOf(objectEntryValues.get("quantity")));
		_received = new BigDecimal(
			String.valueOf(objectEntryValues.get("received")));
		_returnItemStatus = (String)objectEntryValues.get("returnItemStatus");
		_returnReason = (String)objectEntryValues.get("returnReason");
		_returnResolutionMethod = (String)objectEntryValues.get(
			"returnResolutionMethod");
	}

	public BigDecimal getAuthorized() {
		return _authorized;
	}

	public long getCommerceOrderItemId() {
		return _commerceOrderItemId;
	}

	public long getId() {
		return _id;
	}

	public BigDecimal getQuantity() {
		return _quantity;
	}

	public BigDecimal getReceived() {
		return _received;
	}

	public String getReturnItemStatus() {
		return _returnItemStatus;
	}

	public String getReturnReason() {
		return _returnReason;
	}

	public String getReturnResolutionMethod() {
		return _returnResolutionMethod;
	}

	public Boolean isAuthorizeReturnWithoutReturningProducts() {
		return _authorizeReturnWithoutReturningProducts;
	}

	private final Boolean _authorizeReturnWithoutReturningProducts;
	private final BigDecimal _authorized;
	private final long _commerceOrderItemId;
	private final long _id;
	private final BigDecimal _quantity;
	private final BigDecimal _received;
	private final String _returnItemStatus;
	private final String _returnReason;
	private final String _returnResolutionMethod;

}