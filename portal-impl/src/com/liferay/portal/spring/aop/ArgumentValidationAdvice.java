/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.AopMethodInvocation;
import com.liferay.portal.kernel.aop.ChainableMethodAdvice;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Shuyang Zhou
 */
public class ArgumentValidationAdvice extends ChainableMethodAdvice {

	@Override
	public Object createMethodContext(
		Object target, Method method,
		Map<Class<? extends Annotation>, Annotation> annotations) {

		List<ArgumentValidationEntry<?>> argumentValidationEntries = null;
		Map.Entry<Integer, GroupScope> groupScopeEntry = null;
		boolean groupScopeRequired = false;
		Annotation[][] parameterAnnotations = method.getParameterAnnotations();

		for (int i = 0; i < parameterAnnotations.length; i++) {
			for (Annotation annotation : parameterAnnotations[i]) {
				if (annotation instanceof GroupScope groupScope) {
					groupScopeEntry = Map.entry(i, groupScope);

					continue;
				}

				ArgumentValidationEntry<?> argumentValidationEntry = null;

				if (annotation instanceof InCompany inCompany) {
					argumentValidationEntry = new ArgumentValidationEntry<>(
						i, inCompany, _inCompanyArgumentValidator);
				}
				else if (annotation instanceof InGroup inGroup) {
					argumentValidationEntry = new ArgumentValidationEntry<>(
						i, inGroup, _inGroupArgumentValidator);

					groupScopeRequired = true;
				}

				if (argumentValidationEntry == null) {
					continue;
				}

				if (argumentValidationEntries == null) {
					argumentValidationEntries = new ArrayList<>();
				}

				argumentValidationEntries.add(argumentValidationEntry);
			}
		}

		if (argumentValidationEntries == null) {
			return null;
		}

		if (groupScopeRequired && (groupScopeEntry == null)) {
			throw new IllegalStateException(
				StringBundler.concat(
					"No parameter of ", method, " is annotated with ",
					GroupScope.class.getName()));
		}

		ModelLookup modelLookup = ModelLookup.GET;

		String methodName = method.getName();

		if (methodName.startsWith("fetch")) {
			modelLookup = ModelLookup.FETCH;
		}

		return new ArgumentValidationMethodContext(
			argumentValidationEntries, method.getExceptionTypes(),
			groupScopeEntry, modelLookup);
	}

	@Override
	protected Object before(
			AopMethodInvocation aopMethodInvocation, Object[] arguments)
		throws Throwable {

		ArgumentValidationMethodContext argumentValidationMethodContext =
			aopMethodInvocation.getAdviceMethodContext();

		argumentValidationMethodContext.validate(arguments);

		return null;
	}

	private static final InCompanyArgumentValidator
		_inCompanyArgumentValidator = new InCompanyArgumentValidator();
	private static final InGroupArgumentValidator _inGroupArgumentValidator =
		new InGroupArgumentValidator();

	private static class ArgumentValidationContextImpl
		implements ArgumentValidationContext {

		@Override
		public GroupScope getGroupScope() {
			if (_groupScopeEntry == null) {
				return null;
			}

			return _groupScopeEntry.getValue();
		}

		@Override
		public long getGroupScopeArgument() {
			return (Long)_arguments[_groupScopeEntry.getKey()];
		}

		@Override
		public ModelLookup getModelLookup(ModelLookup modelLookup) {
			if (modelLookup == ModelLookup.METHOD_NAME) {
				return _modelLookup;
			}

			return modelLookup;
		}

		private ArgumentValidationContextImpl(
			Object[] arguments, Map.Entry<Integer, GroupScope> groupScopeEntry,
			ModelLookup modelLookup) {

			_arguments = arguments;
			_groupScopeEntry = groupScopeEntry;
			_modelLookup = modelLookup;
		}

		private final Object[] _arguments;
		private final Map.Entry<Integer, GroupScope> _groupScopeEntry;
		private final ModelLookup _modelLookup;

	}

	private static class ArgumentValidationEntry<A extends Annotation> {

		public void validate(
				Object[] arguments,
				ArgumentValidationContext argumentValidationContext)
			throws PortalException {

			_argumentValidator.validate(
				_annotation, arguments[_index], argumentValidationContext);
		}

		private ArgumentValidationEntry(
			int index, A annotation, ArgumentValidator<A> argumentValidator) {

			_index = index;
			_annotation = annotation;
			_argumentValidator = argumentValidator;
		}

		private final A _annotation;
		private final ArgumentValidator<A> _argumentValidator;
		private final int _index;

	}

	private static class ArgumentValidationMethodContext {

		public void validate(Object[] arguments) throws PortalException {
			try {
				_validate(arguments);
			}
			catch (PortalException portalException) {
				for (Class<?> exceptionType : _exceptionTypes) {
					if (exceptionType.isInstance(portalException)) {
						throw portalException;
					}
				}

				throw new SystemException(portalException);
			}
		}

		private ArgumentValidationMethodContext(
			List<ArgumentValidationEntry<?>> argumentValidationEntries,
			Class<?>[] exceptionTypes,
			Map.Entry<Integer, GroupScope> groupScopeEntry,
			ModelLookup modelLookup) {

			_argumentValidationEntries = argumentValidationEntries;
			_exceptionTypes = exceptionTypes;
			_groupScopeEntry = groupScopeEntry;
			_modelLookup = modelLookup;
		}

		private void _validate(Object[] arguments) throws PortalException {
			ArgumentValidationContext argumentValidationContext =
				new ArgumentValidationContextImpl(
					arguments, _groupScopeEntry, _modelLookup);

			for (ArgumentValidationEntry<?> argumentValidationEntry :
					_argumentValidationEntries) {

				argumentValidationEntry.validate(
					arguments, argumentValidationContext);
			}
		}

		private final List<ArgumentValidationEntry<?>>
			_argumentValidationEntries;
		private final Class<?>[] _exceptionTypes;
		private final Map.Entry<Integer, GroupScope> _groupScopeEntry;
		private final ModelLookup _modelLookup;

	}

}