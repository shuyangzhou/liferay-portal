/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.content.web.internal.frontend.data.set.provider;

import com.liferay.account.model.AccountEntry;
import com.liferay.commerce.model.CommerceAddress;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.order.content.web.internal.constants.CommerceOrderFDSNames;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.search.Sort;

import java.util.List;

import org.osgi.service.component.annotations.Component;

/**
 * @author Luca Pellizzon
 */
@Component(
	property = "fds.data.provider.key=" + CommerceOrderFDSNames.SHIPPING_ADDRESSES,
	service = FDSDataProvider.class
)
public class CommerceShippingAddressFDSDataProvider
	extends BaseCommerceAddressFDSDataProvider {

	@Override
	protected List<CommerceAddress> getCommerceAddresses(
			CommerceOrder commerceOrder, long commerceChannelId,
			String keywords, int start, int end, Sort sort)
		throws PortalException {

		return commerceAddressLocalService.getShippingCommerceAddresses(
			commerceOrder.getCompanyId(), AccountEntry.class.getName(),
			commerceOrder.getCommerceAccountId(), commerceChannelId, keywords,
			start, end, sort);
	}

	@Override
	protected int getCommerceAddressesCount(
			CommerceOrder commerceOrder, long commerceChannelId,
			String keywords)
		throws PortalException {

		return commerceAddressLocalService.getShippingCommerceAddressesCount(
			commerceOrder.getCompanyId(), AccountEntry.class.getName(),
			commerceOrder.getCommerceAccountId(), commerceChannelId, keywords);
	}

}