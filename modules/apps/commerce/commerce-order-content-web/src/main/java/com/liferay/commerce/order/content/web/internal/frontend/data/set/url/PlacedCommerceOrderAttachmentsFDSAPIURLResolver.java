/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.content.web.internal.frontend.data.set.url;

import com.liferay.frontend.data.set.url.FDSAPIURLResolver;

import org.osgi.service.component.annotations.Component;

/**
 * @author Tancredi Covioli
 */
@Component(
	property = "fds.rest.application.key=/headless-commerce-delivery-order/v1.0/Attachment",
	service = FDSAPIURLResolver.class
)
public class PlacedCommerceOrderAttachmentsFDSAPIURLResolver
	extends BaseCommerceOrderFDSAPIURLResolver {

	@Override
	public String getSchema() {
		return "Attachment";
	}

	@Override
	protected String getCommerceOrderIdToken() {
		return "{placedOrderId}";
	}

}