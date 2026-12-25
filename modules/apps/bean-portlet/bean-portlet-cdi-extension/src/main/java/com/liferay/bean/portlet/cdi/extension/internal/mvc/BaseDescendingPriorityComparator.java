/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bean.portlet.cdi.extension.internal.mvc;

import jakarta.annotation.Priority;

import java.util.Comparator;

/**
 * @author Neil Griffin
 */
public abstract class BaseDescendingPriorityComparator<T>
	implements Comparator<T> {

	public BaseDescendingPriorityComparator() {
		this(0);
	}

	public BaseDescendingPriorityComparator(int defaultPriority) {
		_defaultPriority = defaultPriority;
	}

	@Override
	public int compare(Object object1, Object object2) {
		Priority priority1 = BeanUtil.getPriority(object1);
		Priority priority2 = BeanUtil.getPriority(object2);

		if ((priority1 == null) && (priority2 == null)) {
			return 0;
		}
		else if (priority1 == null) {
			return Integer.compare(priority2.value(), _defaultPriority);
		}
		else if (priority2 == null) {
			return Integer.compare(_defaultPriority, priority1.value());
		}

		return Integer.compare(priority2.value(), priority1.value());
	}

	private final int _defaultPriority;

}