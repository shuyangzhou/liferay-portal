/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.vulcan.internal.jaxrs.context;

import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.ResourceActionLocalService;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.odata.filter.ExpressionConvert;
import com.liferay.portal.odata.filter.FilterParserProvider;
import com.liferay.portal.odata.sort.SortParserProvider;
import com.liferay.portal.vulcan.accept.language.AcceptLanguage;
import com.liferay.portal.vulcan.batch.engine.resource.VulcanBatchEngineExportTaskResource;
import com.liferay.portal.vulcan.batch.engine.resource.VulcanBatchEngineImportTaskResource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.ws.rs.core.UriInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * @author Shuyang Zhou
 */
public class ContextDataInjector {

	public Object getValue(Class<?> fieldClass) {
		if (fieldClass.isAssignableFrom(AcceptLanguage.class)) {
			return _acceptLanguage;
		}
		else if (fieldClass.isAssignableFrom(Company.class)) {
			return _company;
		}
		else if (fieldClass.isAssignableFrom(ExpressionConvert.class)) {
			return _expressionConvert;
		}
		else if (fieldClass.isAssignableFrom(FilterParserProvider.class)) {
			return _filterParserProvider;
		}
		else if (fieldClass.isAssignableFrom(GroupLocalService.class)) {
			return _groupLocalService;
		}
		else if (fieldClass.isAssignableFrom(HttpServletRequest.class)) {
			return _httpServletRequest;
		}
		else if (fieldClass.isAssignableFrom(HttpServletResponse.class)) {
			return _httpServletResponse;
		}
		else if (fieldClass.isAssignableFrom(
					ResourceActionLocalService.class)) {

			return _resourceActionLocalService;
		}
		else if (fieldClass.isAssignableFrom(
					ResourcePermissionLocalService.class)) {

			return _resourcePermissionLocalService;
		}
		else if (fieldClass.isAssignableFrom(RoleLocalService.class)) {
			return _roleLocalService;
		}
		else if (fieldClass.isAssignableFrom(SortParserProvider.class)) {
			return _sortParserProvider;
		}
		else if (fieldClass.isAssignableFrom(UriInfo.class)) {
			return _uriInfo;
		}
		else if (fieldClass.isAssignableFrom(User.class)) {
			return _user;
		}
		else if (fieldClass.isAssignableFrom(
					VulcanBatchEngineExportTaskResource.class)) {

			return _vulcanBatchEngineExportTaskResource;
		}
		else if (fieldClass.isAssignableFrom(
					VulcanBatchEngineImportTaskResource.class)) {

			return _vulcanBatchEngineImportTaskResource;
		}
		else if (_fallbackContextValueFunction != null) {
			return _fallbackContextValueFunction.apply(fieldClass);
		}

		return null;
	}

	public Object inject(Object instance) throws Exception {
		Map<Field, List<Method>> setterMethodsMap =
			_setterMethodsMapClassValue.get(instance.getClass());

		for (Map.Entry<Field, List<Method>> entry :
				setterMethodsMap.entrySet()) {

			Field field = entry.getKey();

			Class<?> fieldClass = field.getType();

			if (fieldClass.equals(Object.class) &&
				Objects.equals(field.getName(), "contextScopeChecker")) {

				_setValue(field, instance, entry.getValue(), _scopeChecker);
			}
			else {
				_setValue(
					field, instance, entry.getValue(), getValue(fieldClass));
			}
		}

		return instance;
	}

	public static class Builder {

		public Builder(
			AcceptLanguage acceptLanguage, Company company, UriInfo uriInfo,
			User user) {

			_acceptLanguage = acceptLanguage;
			_company = company;
			_uriInfo = uriInfo;
			_user = user;
		}

		public ContextDataInjector build() {
			return new ContextDataInjector(this);
		}

		public Builder expressionConvert(
			ExpressionConvert<?> expressionConvert) {

			_expressionConvert = expressionConvert;

			return this;
		}

		public Builder fallbackContextValueFunction(
			Function<Class<?>, Object> fallbackContextValueFunction) {

			_fallbackContextValueFunction = fallbackContextValueFunction;

			return this;
		}

		public Builder filterParserProvider(
			FilterParserProvider filterParserProvider) {

			_filterParserProvider = filterParserProvider;

			return this;
		}

		public Builder groupLocalService(GroupLocalService groupLocalService) {
			_groupLocalService = groupLocalService;

			return this;
		}

		public Builder httpServletRequest(
			HttpServletRequest httpServletRequest) {

			_httpServletRequest = httpServletRequest;

			return this;
		}

		public Builder httpServletResponse(
			HttpServletResponse httpServletResponse) {

			_httpServletResponse = httpServletResponse;

			return this;
		}

		public Builder resourceActionLocalService(
			ResourceActionLocalService resourceActionLocalService) {

			_resourceActionLocalService = resourceActionLocalService;

			return this;
		}

		public Builder resourcePermissionLocalService(
			ResourcePermissionLocalService resourcePermissionLocalService) {

			_resourcePermissionLocalService = resourcePermissionLocalService;

			return this;
		}

		public Builder roleLocalService(RoleLocalService roleLocalService) {
			_roleLocalService = roleLocalService;

			return this;
		}

		public Builder scopeChecker(Object scopeChecker) {
			_scopeChecker = scopeChecker;

			return this;
		}

		public Builder sortParserProvider(
			SortParserProvider sortParserProvider) {

			_sortParserProvider = sortParserProvider;

			return this;
		}

		public Builder vulcanBatchEngineExportTaskResource(
			VulcanBatchEngineExportTaskResource
				vulcanBatchEngineExportTaskResource) {

			_vulcanBatchEngineExportTaskResource =
				vulcanBatchEngineExportTaskResource;

			return this;
		}

		public Builder vulcanBatchEngineImportTaskResource(
			VulcanBatchEngineImportTaskResource
				vulcanBatchEngineImportTaskResource) {

			_vulcanBatchEngineImportTaskResource =
				vulcanBatchEngineImportTaskResource;

			return this;
		}

		private final AcceptLanguage _acceptLanguage;
		private final Company _company;
		private ExpressionConvert<?> _expressionConvert;
		private Function<Class<?>, Object> _fallbackContextValueFunction;
		private FilterParserProvider _filterParserProvider;
		private GroupLocalService _groupLocalService;
		private HttpServletRequest _httpServletRequest;
		private HttpServletResponse _httpServletResponse;
		private ResourceActionLocalService _resourceActionLocalService;
		private ResourcePermissionLocalService _resourcePermissionLocalService;
		private RoleLocalService _roleLocalService;
		private Object _scopeChecker;
		private SortParserProvider _sortParserProvider;
		private final UriInfo _uriInfo;
		private final User _user;
		private VulcanBatchEngineExportTaskResource
			_vulcanBatchEngineExportTaskResource;
		private VulcanBatchEngineImportTaskResource
			_vulcanBatchEngineImportTaskResource;

	}

	private static List<Method> _getSetterMethods(
		Field field, Method[] methods) {

		List<Method> setterMethods = new ArrayList<>();

		String setterMethodName =
			"set" + StringUtil.upperCaseFirstLetter(field.getName());

		for (Method method : methods) {
			if (!StringUtil.equals(method.getName(), setterMethodName) ||
				(method.getParameterCount() != 1) ||
				(method.getReturnType() != void.class)) {

				continue;
			}

			setterMethods.add(method);
		}

		return setterMethods;
	}

	private ContextDataInjector(Builder builder) {
		_acceptLanguage = builder._acceptLanguage;
		_company = builder._company;
		_expressionConvert = builder._expressionConvert;
		_fallbackContextValueFunction = builder._fallbackContextValueFunction;
		_filterParserProvider = builder._filterParserProvider;
		_groupLocalService = builder._groupLocalService;
		_httpServletRequest = builder._httpServletRequest;
		_httpServletResponse = builder._httpServletResponse;
		_resourceActionLocalService = builder._resourceActionLocalService;
		_resourcePermissionLocalService =
			builder._resourcePermissionLocalService;
		_roleLocalService = builder._roleLocalService;
		_scopeChecker = builder._scopeChecker;
		_sortParserProvider = builder._sortParserProvider;
		_uriInfo = builder._uriInfo;
		_user = builder._user;
		_vulcanBatchEngineExportTaskResource =
			builder._vulcanBatchEngineExportTaskResource;
		_vulcanBatchEngineImportTaskResource =
			builder._vulcanBatchEngineImportTaskResource;
	}

	private void _setValue(
			Field field, Object instance, List<Method> setterMethods,
			Object value)
		throws Exception {

		if (value == null) {
			return;
		}

		for (Method setterMethod : setterMethods) {
			Class<?>[] parameterTypes = setterMethod.getParameterTypes();

			if (parameterTypes[0].isInstance(value)) {
				setterMethod.invoke(instance, value);

				return;
			}
		}

		field.setAccessible(true);

		field.set(instance, value);
	}

	private static final ClassValue<Map<Field, List<Method>>>
		_setterMethodsMapClassValue = new ClassValue<>() {

			@Override
			protected Map<Field, List<Method>> computeValue(Class<?> clazz) {
				Map<Field, List<Method>> setterMethodsMap =
					new LinkedHashMap<>();

				while (clazz != Object.class) {
					Method[] methods = clazz.getDeclaredMethods();

					for (Field field : clazz.getDeclaredFields()) {
						if (Modifier.isFinal(field.getModifiers()) ||
							Modifier.isStatic(field.getModifiers())) {

							continue;
						}

						setterMethodsMap.put(
							field, _getSetterMethods(field, methods));
					}

					clazz = clazz.getSuperclass();
				}

				return setterMethodsMap;
			}

		};

	private final AcceptLanguage _acceptLanguage;
	private final Company _company;
	private final ExpressionConvert<?> _expressionConvert;
	private final Function<Class<?>, Object> _fallbackContextValueFunction;
	private final FilterParserProvider _filterParserProvider;
	private final GroupLocalService _groupLocalService;
	private final HttpServletRequest _httpServletRequest;
	private final HttpServletResponse _httpServletResponse;
	private final ResourceActionLocalService _resourceActionLocalService;
	private final ResourcePermissionLocalService
		_resourcePermissionLocalService;
	private final RoleLocalService _roleLocalService;
	private final Object _scopeChecker;
	private final SortParserProvider _sortParserProvider;
	private final UriInfo _uriInfo;
	private final User _user;
	private final VulcanBatchEngineExportTaskResource
		_vulcanBatchEngineExportTaskResource;
	private final VulcanBatchEngineImportTaskResource
		_vulcanBatchEngineImportTaskResource;

}