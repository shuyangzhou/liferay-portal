/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.increment;

/**
 * @author Zsolt Berentey
 */
public class NumberIncrement implements Increment<Number> {

	public NumberIncrement(Number value) {
		_value = value;
	}

	@Override
	public Number getValue() {
		return _value;
	}

	@Override
	public Increment<Number> increaseForNew(Number delta) {
		return new NumberIncrement(add(delta));
	}

	protected Number add(Number delta) {
		if (delta instanceof Double) {
			return addAsDouble(delta);
		}
		else if (delta instanceof Integer) {
			return addAsInteger(delta);
		}
		else if (delta instanceof Long) {
			return addAsLong(delta);
		}

		return _value;
	}

	protected Number addAsDouble(Number delta) {
		if (delta == null) {
			return _value;
		}

		return _value.doubleValue() + delta.doubleValue();
	}

	protected Number addAsInteger(Number delta) {
		if (delta == null) {
			return _value;
		}

		return _value.intValue() + delta.intValue();
	}

	protected Number addAsLong(Number delta) {
		if (delta == null) {
			return _value;
		}

		return _value.longValue() + delta.longValue();
	}

	private final Number _value;

}