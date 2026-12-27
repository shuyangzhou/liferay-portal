/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.avalara.tax.engine.fixed.web.internal.display.context;

import com.liferay.commerce.avalara.tax.engine.fixed.web.internal.display.context.helper.CommerceAvalaraTaxRateRequestHelper;
import com.liferay.commerce.constants.CommerceTaxScreenNavigationConstants;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.tax.model.CommerceTaxMethod;
import com.liferay.commerce.tax.service.CommerceTaxMethodService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.portlet.LiferayPortletResponse;
import com.liferay.portal.kernel.portlet.url.builder.PortletURLBuilder;
import com.liferay.portal.kernel.util.ParamUtil;

import jakarta.portlet.PortletURL;
import jakarta.portlet.RenderRequest;

/**
 * @author Marco Leo
 * @author Alessio Antonio Rendina
 */
public class CommerceAvalaraTaxRateRelsDisplayContext {

	public CommerceAvalaraTaxRateRelsDisplayContext(
		CommerceChannelLocalService commerceChannelLocalService,
		CommerceTaxMethodService commerceTaxMethodService,
		RenderRequest renderRequest) {

		_commerceChannelLocalService = commerceChannelLocalService;
		_commerceTaxMethodService = commerceTaxMethodService;

		_commerceAvalaraTaxRateRequestHelper =
			new CommerceAvalaraTaxRateRequestHelper(renderRequest);
	}

	public long getCommerceChannelId() throws PortalException {
		CommerceTaxMethod commerceTaxMethod = getCommerceTaxMethod();

		if (commerceTaxMethod != null) {
			CommerceChannel commerceChannel =
				_commerceChannelLocalService.getCommerceChannelByGroupId(
					commerceTaxMethod.getGroupId());

			return commerceChannel.getCommerceChannelId();
		}

		return ParamUtil.getLong(
			_commerceAvalaraTaxRateRequestHelper.getRequest(),
			"commerceChannelId");
	}

	public CommerceTaxMethod getCommerceTaxMethod() throws PortalException {
		if (_commerceTaxMethod != null) {
			return _commerceTaxMethod;
		}

		long commerceTaxMethodId = getCommerceTaxMethodId();

		if (commerceTaxMethodId > 0) {
			_commerceTaxMethod = _commerceTaxMethodService.getCommerceTaxMethod(
				commerceTaxMethodId);
		}

		return _commerceTaxMethod;
	}

	public long getCommerceTaxMethodId() throws PortalException {
		return ParamUtil.getLong(
			_commerceAvalaraTaxRateRequestHelper.getRequest(),
			"commerceTaxMethodId");
	}

	public PortletURL getPortletURL() throws PortalException {
		LiferayPortletResponse liferayPortletResponse =
			_commerceAvalaraTaxRateRequestHelper.getLiferayPortletResponse();

		return PortletURLBuilder.create(
			liferayPortletResponse.createRenderURL()
		).setMVCPath(
			"/commerce_tax_methods/edit_commerce_tax_method"
		).setRedirect(
			ParamUtil.getString(
				_commerceAvalaraTaxRateRequestHelper.getRequest(), "redirect")
		).setParameter(
			"commerceTaxMethodId",
			() -> {
				CommerceTaxMethod commerceTaxMethod = getCommerceTaxMethod();

				if (commerceTaxMethod != null) {
					return String.valueOf(
						commerceTaxMethod.getCommerceTaxMethodId());
				}

				return null;
			}
		).setParameter(
			"delta",
			ParamUtil.getString(
				_commerceAvalaraTaxRateRequestHelper.getRequest(), "delta")
		).setParameter(
			"engineKey",
			ParamUtil.getString(
				_commerceAvalaraTaxRateRequestHelper.getRequest(), "engineKey")
		).setParameter(
			"screenNavigationCategoryKey",
			ParamUtil.getString(
				_commerceAvalaraTaxRateRequestHelper.getRequest(),
				"screenNavigationCategoryKey",
				CommerceTaxScreenNavigationConstants.
					SCREEN_NAVIGATION_KEY_COMMERCE_TAX_METHOD)
		).buildPortletURL();
	}

	private final CommerceAvalaraTaxRateRequestHelper
		_commerceAvalaraTaxRateRequestHelper;
	private final CommerceChannelLocalService _commerceChannelLocalService;
	private CommerceTaxMethod _commerceTaxMethod;
	private final CommerceTaxMethodService _commerceTaxMethodService;

}