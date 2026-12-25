/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.vulcan.internal.graphql.validation;

import com.liferay.portal.kernel.util.ObjectValuePair;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.vulcan.graphql.annotation.GraphQLTypeExtension;
import com.liferay.portal.vulcan.graphql.servlet.ServletData;
import com.liferay.portal.vulcan.graphql.validation.GraphQLRequestContext;

import java.lang.reflect.Method;

import java.util.Objects;

/**
 * @author Carlos Correa
 */
public class ServletDataRequestContext implements GraphQLRequestContext {

	public ServletDataRequestContext(
		long companyId, Method method, boolean mutation,
		ServletData servletData) {

		_companyId = companyId;
		_servletData = servletData;

		_namespace = _getNamespace(servletData);

		ObjectValuePair<Class<?>, String> resourceMethodObjectValuePair =
			_getResourceMethodObjectValuePair(method, mutation, servletData);

		if (resourceMethodObjectValuePair == null) {
			_resourceClass = null;
			_resourceMethod = null;
		}
		else {
			_resourceClass = resourceMethodObjectValuePair.getKey();

			_resourceMethod = _getResourceMethod(
				_resourceClass, resourceMethodObjectValuePair.getValue());
		}
	}

	@Override
	public String getApplicationName() {
		return _servletData.getApplicationName();
	}

	@Override
	public long getCompanyId() {
		return _companyId;
	}

	@Override
	public String getNamespace() {
		return _namespace;
	}

	@Override
	public Class<?> getResourceClass() {
		return _resourceClass;
	}

	@Override
	public Method getResourceMethod() {
		return _resourceMethod;
	}

	@Override
	public boolean isJaxRsResourceInvocation() {
		return _servletData.isJaxRsResourceInvocation();
	}

	private String _getMethodName(Method method) {
		Class<?> declaringClass = method.getDeclaringClass();

		GraphQLTypeExtension graphQLTypeExtension =
			declaringClass.getAnnotation(GraphQLTypeExtension.class);

		if (graphQLTypeExtension == null) {
			return method.getName();
		}

		Class<?> value = graphQLTypeExtension.value();

		return value.getSimpleName() + "." + method.getName();
	}

	private String _getNamespace(ServletData servletData) {
		if ((servletData == null) ||
			(servletData.getGraphQLNamespace() == null)) {

			return null;
		}

		return StringUtil.upperCaseFirstLetter(
			servletData.getGraphQLNamespace());
	}

	private Method _getResourceMethod(
		Class<?> resourceClass, String resourceMethodName) {

		for (Method resourceMethod : resourceClass.getMethods()) {
			if (Objects.equals(resourceMethod.getName(), resourceMethodName)) {
				return resourceMethod;
			}
		}

		return null;
	}

	private ObjectValuePair<Class<?>, String> _getResourceMethodObjectValuePair(
		Method method, boolean mutation, ServletData servletData) {

		if (servletData == null) {
			return null;
		}

		return servletData.getResourceMethodObjectValuePair(
			_getMethodName(method), mutation);
	}

	private final long _companyId;
	private final String _namespace;
	private final Class<?> _resourceClass;
	private final Method _resourceMethod;
	private final ServletData _servletData;

}