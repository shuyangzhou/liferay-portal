/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.frontend.internal.cart.model;

import com.liferay.commerce.frontend.model.PriceModel;
import com.liferay.commerce.frontend.model.ProductSettingsModel;
import com.liferay.portal.kernel.util.KeyValuePair;

import java.util.List;

/**
 * @author Alessio Antonio Rendina
 */
public class Product {

	public Product(
		long id, long parentProductId, long cpInstanceId, String name,
		PriceModel priceModel, ProductSettingsModel productSettingsModel,
		int quantity, String sku, String thumbnail, String unitOfMeasureKey,
		String[] errorMessages) {

		_id = id;
		_parentProductId = parentProductId;
		_cpInstanceId = cpInstanceId;
		_name = name;
		_priceModel = priceModel;
		_productSettingsModel = productSettingsModel;
		_quantity = quantity;
		_sku = sku;
		_thumbnail = thumbnail;
		_unitOfMeasureKey = unitOfMeasureKey;
		_errorMessages = errorMessages;
	}

	public long getCPInstanceId() {
		return _cpInstanceId;
	}

	public List<Product> getChildItems() {
		return _childItems;
	}

	public String[] getErrorMessages() {
		return _errorMessages;
	}

	public long getId() {
		return _id;
	}

	public String getName() {
		return _name;
	}

	public List<KeyValuePair> getOptions() {
		return _options;
	}

	public long getParentProductId() {
		return _parentProductId;
	}

	public PriceModel getPriceModel() {
		return _priceModel;
	}

	public ProductSettingsModel getProductSettingsModel() {
		return _productSettingsModel;
	}

	public int getQuantity() {
		return _quantity;
	}

	public String getSku() {
		return _sku;
	}

	public String getThumbnail() {
		return _thumbnail;
	}

	public String getUnitOfMeasureKey() {
		return _unitOfMeasureKey;
	}

	public void setChildItems(List<Product> childItems) {
		_childItems = childItems;
	}

	public void setOptions(List<KeyValuePair> options) {
		_options = options;
	}

	private List<Product> _childItems;
	private final long _cpInstanceId;
	private final String[] _errorMessages;
	private final long _id;
	private final String _name;
	private List<KeyValuePair> _options;
	private final long _parentProductId;
	private final PriceModel _priceModel;
	private final ProductSettingsModel _productSettingsModel;
	private final int _quantity;
	private final String _sku;
	private final String _thumbnail;
	private final String _unitOfMeasureKey;

}