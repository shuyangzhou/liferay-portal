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

		List<ArgumentValidator> argumentValidators = null;
		Map.Entry<Integer, GroupScope> groupScopeEntry = null;
		List<Map.Entry<Integer, InGroup>> inGroupEntries = null;
		ModelLookup methodModelLookup = _getMethodModelLookup(method);
		Annotation[][] parameterAnnotations = method.getParameterAnnotations();

		for (int i = 0; i < parameterAnnotations.length; i++) {
			for (Annotation annotation : parameterAnnotations[i]) {
				if (annotation instanceof GroupScope groupScope) {
					groupScopeEntry = Map.entry(i, groupScope);
				}
				else if (annotation instanceof InCompany inCompany) {
					if (argumentValidators == null) {
						argumentValidators = new ArrayList<>();
					}

					argumentValidators.add(
						new InCompanyArgumentValidator(
							i, inCompany.model(), inCompany.omniadmin(),
							_getModelLookup(
								inCompany.lookup(), methodModelLookup)));
				}
				else if (annotation instanceof InGroup inGroup) {
					if (inGroupEntries == null) {
						inGroupEntries = new ArrayList<>();
					}

					inGroupEntries.add(Map.entry(i, inGroup));
				}
			}
		}

		if (inGroupEntries != null) {
			if (groupScopeEntry == null) {
				throw new IllegalStateException(
					StringBundler.concat(
						"No parameter of ", method, " is annotated with ",
						GroupScope.class.getName()));
			}

			if (argumentValidators == null) {
				argumentValidators = new ArrayList<>();
			}

			GroupScope groupScope = groupScopeEntry.getValue();

			for (Map.Entry<Integer, InGroup> inGroupEntry : inGroupEntries) {
				InGroup inGroup = inGroupEntry.getValue();

				argumentValidators.add(
					new InGroupArgumentValidator(
						inGroupEntry.getKey(), inGroup.model(),
						_getModelLookup(inGroup.lookup(), methodModelLookup),
						groupScopeEntry.getKey(), groupScope.model()));
			}
		}

		if (argumentValidators == null) {
			return null;
		}

		return new ArgumentValidationMethodContext(
			argumentValidators.toArray(new ArgumentValidator[0]),
			method.getExceptionTypes());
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

	private ModelLookup _getMethodModelLookup(Method method) {
		String methodName = method.getName();

		if (methodName.startsWith("fetch")) {
			return ModelLookup.FETCH;
		}

		return ModelLookup.GET;
	}

	private ModelLookup _getModelLookup(
		ModelLookup modelLookup, ModelLookup methodModelLookup) {

		if (modelLookup == ModelLookup.METHOD_NAME) {
			return methodModelLookup;
		}

		return modelLookup;
	}

	private static class ArgumentValidationMethodContext {

		public void validate(Object[] arguments) throws PortalException {
			try {
				for (ArgumentValidator argumentValidator :
						_argumentValidators) {

					argumentValidator.validate(arguments);
				}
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
			ArgumentValidator[] argumentValidators, Class<?>[] exceptionTypes) {

			_argumentValidators = argumentValidators;
			_exceptionTypes = exceptionTypes;
		}

		private final ArgumentValidator[] _argumentValidators;
		private final Class<?>[] _exceptionTypes;

	}

}