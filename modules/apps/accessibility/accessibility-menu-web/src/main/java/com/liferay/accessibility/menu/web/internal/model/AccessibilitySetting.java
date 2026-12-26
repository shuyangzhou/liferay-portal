/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.accessibility.menu.web.internal.model;

/**
 * @author Evan Thibodeau
 */
public class AccessibilitySetting {

	public AccessibilitySetting(
		String cssClass, boolean defaultValue, String description, String key,
		String label, Boolean sessionClicksValue) {

		this(
			null, null, cssClass, defaultValue, description, key, label,
			sessionClicksValue);
	}

	public AccessibilitySetting(
		String attributeName, String attributeValue, String cssClass,
		boolean defaultValue, String description, String key, String label,
		Boolean sessionClicksValue) {

		_attributeName = attributeName;
		_attributeValue = attributeValue;
		_cssClass = cssClass;
		_defaultValue = defaultValue;
		_description = description;
		_key = key;
		_label = label;
		_sessionClicksValue = sessionClicksValue;
	}

	public String getAttributeName() {
		return _attributeName;
	}

	public String getAttributeValue() {
		return _attributeValue;
	}

	public String getCssClass() {
		return _cssClass;
	}

	public boolean getDefaultValue() {
		return _defaultValue;
	}

	public String getDescription() {
		return _description;
	}

	public String getKey() {
		return _key;
	}

	public String getLabel() {
		return _label;
	}

	public Boolean getSessionClicksValue() {
		return _sessionClicksValue;
	}

	private final String _attributeName;
	private final String _attributeValue;
	private final String _cssClass;
	private final boolean _defaultValue;
	private final String _description;
	private final String _key;
	private final String _label;
	private final Boolean _sessionClicksValue;

}