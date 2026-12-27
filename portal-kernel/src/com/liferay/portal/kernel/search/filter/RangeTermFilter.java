/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.search.filter;

import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;

/**
 * @author Michael C. Han
 */
public class RangeTermFilter implements Filter {

	public RangeTermFilter(
		String field, boolean includesLower, boolean includesUpper) {

		this(field, includesLower, includesUpper, null, null);
	}

	public RangeTermFilter(
		String field, boolean includesLower, boolean includesUpper,
		String lowerBound, String upperBound) {

		_field = field;
		_includesLower = includesLower;
		_includesUpper = includesUpper;
		_lowerBound = lowerBound;
		_upperBound = upperBound;
	}

	@Override
	public <T> T accept(FilterVisitor<T> filterVisitor) {
		return filterVisitor.visit(this);
	}

	public String getField() {
		return _field;
	}

	public String getLowerBound() {
		return _lowerBound;
	}

	@Override
	public int getSortOrder() {
		return 20;
	}

	public String getUpperBound() {
		return _upperBound;
	}

	public boolean isIncludesLower() {
		return _includesLower;
	}

	public boolean isIncludesUpper() {
		return _includesUpper;
	}

	@Override
	public String toString() {
		String lowerBoundOperator = StringPool.GREATER_THAN;

		if (_includesLower) {
			lowerBoundOperator = StringPool.GREATER_THAN_OR_EQUAL;
		}

		String upperBoundOperator = StringPool.LESS_THAN;

		if (_includesUpper) {
			upperBoundOperator = StringPool.LESS_THAN_OR_EQUAL;
		}

		return StringBundler.concat(
			"{(", _lowerBound, lowerBoundOperator, _field, upperBoundOperator,
			_upperBound, ")}");
	}

	private final String _field;
	private final boolean _includesLower;
	private final boolean _includesUpper;
	private final String _lowerBound;
	private final String _upperBound;

}