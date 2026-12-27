/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.search;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Miguel Angelo Caldas Gallindo
 */
public class FieldArray extends Field {

	public FieldArray(String name) {
		super(name);
	}

	@Override
	public void addField(Field field) {
		_fields.add(field);
	}

	@Override
	public List<Field> getFields() {
		return _fields;
	}

	private final List<Field> _fields = new ArrayList<>();

}