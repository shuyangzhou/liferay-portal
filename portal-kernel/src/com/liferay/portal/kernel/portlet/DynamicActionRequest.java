/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.portlet;

import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;

import jakarta.portlet.ActionRequest;
import jakarta.portlet.filter.ActionRequestWrapper;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author Brian Wing Shun Chan
 * @author Eudaldo Alonso
 * @see    DynamicEventRequest
 * @see    DynamicRenderRequest
 * @see    DynamicResourceRequest
 */
public class DynamicActionRequest extends ActionRequestWrapper {

	public DynamicActionRequest(ActionRequest actionRequest) {
		super(actionRequest);

		if (actionRequest instanceof DynamicActionRequest) {
			DynamicActionRequest dynamicActionRequest =
				(DynamicActionRequest)actionRequest;

			setRequest(dynamicActionRequest.getRequest());

			_params.putAll(dynamicActionRequest.getDynamicParameterMap());
		}
	}

	public Map<String, String[]> getDynamicParameterMap() {
		return _params;
	}

	@Override
	public String getParameter(String name) {
		String[] values = _params.get(name);

		if (values == null) {
			return super.getParameter(name);
		}

		if (ArrayUtil.isNotEmpty(values)) {
			return values[0];
		}

		return null;
	}

	@Override
	public Map<String, String[]> getParameterMap() {
		return HashMapBuilder.putAll(
			super.getParameterMap()
		).putAll(
			_params
		).build();
	}

	@Override
	public Enumeration<String> getParameterNames() {
		Set<String> names = new LinkedHashSet<>();
		Enumeration<String> enumeration = super.getParameterNames();

		while (enumeration.hasMoreElements()) {
			names.add(enumeration.nextElement());
		}

		names.addAll(_params.keySet());

		return Collections.enumeration(names);
	}

	@Override
	public String[] getParameterValues(String name) {
		String[] values = _params.get(name);

		if (values == null) {
			return super.getParameterValues(name);
		}

		return values;
	}

	public void setParameter(String name, String value) {
		_params.put(name, new String[] {value});
	}

	private final Map<String, String[]> _params = new HashMap<>();

}