/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bean.portlet.spring.extension.internal.mvc;

import jakarta.validation.MessageInterpolator;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Neil Griffin
 */
@Configuration
public class BeanValidationProducer {

	@Bean
	@BeanValidationMessageInterpolator
	public MessageInterpolator getMessageInterpolator() {
		return _validatorFactory.getMessageInterpolator();
	}

	@Bean
	@BeanValidationValidator
	public Validator getValidator() {
		return _validatorFactory.getValidator();
	}

	@Autowired
	private ValidatorFactory _validatorFactory;

}