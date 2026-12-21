/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.servlet.context.helper.order;

import com.liferay.portal.kernel.util.ArrayUtil;

import java.util.EnumMap;

/**
 * @author Vernon Singleton
 * @author Juan González
 */
public class Order {

	public static final String OTHERS = Order.class.getName() + "#OTHERS";

	public Order() {
		_routes = new EnumMap<>(Path.class);

		_routes.put(Path.BEFORE, new String[0]);
		_routes.put(Path.AFTER, new String[0]);
	}

	public EnumMap<Path, String[]> getRoutes() {
		return _routes;
	}

	public boolean isAfter(String name) {
		return ArrayUtil.contains(_routes.get(Path.AFTER), name);
	}

	public boolean isAfterOthers() {
		boolean value = false;

		if ((_routes.get(Path.AFTER) != null) &&
			ArrayUtil.contains(_routes.get(Path.AFTER), Order.OTHERS)) {

			value = true;
		}

		return value;
	}

	public boolean isBefore(String name) {
		return ArrayUtil.contains(_routes.get(Path.BEFORE), name);
	}

	public boolean isBeforeOthers() {
		boolean value = false;

		if ((_routes.get(Path.BEFORE) != null) &&
			ArrayUtil.contains(_routes.get(Path.BEFORE), Order.OTHERS)) {

			value = true;
		}

		return value;
	}

	public boolean isOrdered() {
		if (ArrayUtil.isNotEmpty(_routes.get(Path.AFTER)) ||
			ArrayUtil.isNotEmpty(_routes.get(Path.BEFORE))) {

			return true;
		}

		return false;
	}

	public void setRoutes(EnumMap<Path, String[]> routes) {
		_routes = routes;
	}

	public enum Path {

		AFTER, BEFORE

	}

	private EnumMap<Path, String[]> _routes;

}