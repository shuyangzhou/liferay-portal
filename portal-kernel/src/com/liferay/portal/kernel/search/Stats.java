/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.search;

import com.liferay.petra.string.StringBundler;

import java.io.Serializable;

/**
 * @author Michael C. Han
 */
public class Stats implements Serializable {

	public String getField() {
		return _field;
	}

	public boolean isCount() {
		return _count;
	}

	public boolean isMax() {
		return _max;
	}

	public boolean isMean() {
		return _mean;
	}

	public boolean isMin() {
		return _min;
	}

	public boolean isSum() {
		return _sum;
	}

	public boolean isSumOfSquares() {
		return _sumOfSquares;
	}

	public void setCount(boolean count) {
		_count = count;
	}

	public void setField(String field) {
		_field = field;
	}

	public void setMax(boolean max) {
		_max = max;
	}

	public void setMean(boolean mean) {
		_mean = mean;
	}

	public void setMin(boolean min) {
		_min = min;
	}

	public void setSum(boolean sum) {
		_sum = sum;
	}

	public void setSumOfSquares(boolean sumOfSquares) {
		_sumOfSquares = sumOfSquares;
	}

	@Override
	public String toString() {
		return StringBundler.concat(
			"{count=", _count, ", field=", _field, ", max=", _max, ", mean=",
			_mean, ", min=", _min, ", sum=", _sum, ", sumOfSquares=",
			_sumOfSquares, "}");
	}

	private boolean _count;
	private String _field;
	private boolean _max;
	private boolean _mean;
	private boolean _min;
	private boolean _sum;
	private boolean _sumOfSquares;

}