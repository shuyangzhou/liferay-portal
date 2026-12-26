/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.xml;

import com.liferay.portal.kernel.util.TranslatedList;

import java.util.List;

/**
 * @author Brian Wing Shun Chan
 */
public class NodeList<E, F> extends TranslatedList<E, F> {

	public NodeList(List<E> newList, List<F> oldList) {
		super(newList, oldList);
	}

	@Override
	protected TranslatedList<E, F> newInstance(
		List<E> newList, List<F> oldList) {

		return new NodeList<>(newList, oldList);
	}

	@Override
	protected F toOldObject(E o) {
		if (o instanceof NodeImpl nodeImpl) {
			return (F)nodeImpl.getWrappedNode();
		}

		Class<?> clazz = o.getClass();

		throw new IllegalArgumentException(clazz.getName());
	}

}