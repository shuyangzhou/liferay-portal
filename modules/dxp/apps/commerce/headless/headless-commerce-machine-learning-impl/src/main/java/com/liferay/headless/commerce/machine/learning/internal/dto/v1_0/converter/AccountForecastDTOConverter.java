/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.machine.learning.internal.dto.v1_0.converter;

import com.liferay.commerce.machine.learning.forecast.CommerceAccountCommerceMLForecast;
import com.liferay.headless.commerce.machine.learning.dto.v1_0.AccountForecast;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;

import org.osgi.service.component.annotations.Component;

/**
 * @author Riccardo Ferrari
 */
@Component(
	property = "model.class.name=com.liferay.commerce.machine.learning.forecast.model.CommerceAccountCommerceMLForecast",
	service = DTOConverter.class
)
public class AccountForecastDTOConverter
	implements DTOConverter
		<CommerceAccountCommerceMLForecast, AccountForecast> {

	@Override
	public String getContentType() {
		return CommerceAccountCommerceMLForecast.class.getSimpleName();
	}

	@Override
	public AccountForecast toDTO(
			DTOConverterContext dtoConverterContext,
			CommerceAccountCommerceMLForecast commerceAccountCommerceMLForecast)
		throws Exception {

		return new AccountForecast() {
			{
				setAccount(
					commerceAccountCommerceMLForecast::getCommerceAccountId);
				setActual(commerceAccountCommerceMLForecast::getActual);
				setForecast(commerceAccountCommerceMLForecast::getForecast);
				setForecastLowerBound(
					commerceAccountCommerceMLForecast::getForecastLowerBound);
				setForecastUpperBound(
					commerceAccountCommerceMLForecast::getForecastUpperBound);
				setTimestamp(commerceAccountCommerceMLForecast::getTimestamp);
				setUnit(commerceAccountCommerceMLForecast::getTarget);
			}
		};
	}

}