/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.portal.kernel.aop.AopMethodInvocation;
import com.liferay.portal.kernel.aop.ChainableMethodAdvice;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.exception.PortalException;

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
		Annotation[][] parameterAnnotations = method.getParameterAnnotations();

		for (int i = 0; i < parameterAnnotations.length; i++) {
			for (Annotation annotation : parameterAnnotations[i]) {
				if (!(annotation instanceof InCompany inCompany)) {
					continue;
				}

				if (argumentValidationEntries == null) {
					argumentValidationEntries = new ArrayList<>();
				}

				argumentValidationEntries.add(
					new ArgumentValidationEntry<>(
						i, inCompany, _inCompanyArgumentValidator));
			}
		}

		if (argumentValidationEntries == null) {
			return null;
		}

		return new ArgumentValidationMethodContext(argumentValidationEntries);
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

	private static class ArgumentValidationContextImpl
		implements ArgumentValidationContext {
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
			ArgumentValidationContext argumentValidationContext =
				new ArgumentValidationContextImpl();

			for (ArgumentValidationEntry<?> argumentValidationEntry :
					_argumentValidationEntries) {

				argumentValidationEntry.validate(
					arguments, argumentValidationContext);
			}
		}

		private ArgumentValidationMethodContext(
			List<ArgumentValidationEntry<?>> argumentValidationEntries) {

			_argumentValidationEntries = argumentValidationEntries;
		}

		private final List<ArgumentValidationEntry<?>>
			_argumentValidationEntries;

	}

}