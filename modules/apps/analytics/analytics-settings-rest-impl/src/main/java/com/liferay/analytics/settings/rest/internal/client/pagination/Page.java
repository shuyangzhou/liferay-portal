/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.analytics.settings.rest.internal.client.pagination;

import java.util.ArrayList;
import java.util.Collection;

/**
 * @author Riccardo Ferrari
 */
public class Page<T> {

	public static <T> Page<T> of(Collection<T> items, long totalCount) {
		return new Page<>(items, totalCount);
	}

	public Collection<T> getItems() {
		return new ArrayList<>(_items);
	}

	public long getTotalCount() {
		return _totalCount;
	}

	private Page(Collection<T> items, long totalCount) {
		_items = items;
		_totalCount = totalCount;
	}

	private final Collection<T> _items;
	private final long _totalCount;

}