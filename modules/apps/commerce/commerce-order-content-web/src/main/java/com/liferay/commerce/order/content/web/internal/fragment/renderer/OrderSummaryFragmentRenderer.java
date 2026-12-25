/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.content.web.internal.fragment.renderer;

import com.liferay.commerce.currency.util.CommercePriceFormatter;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.pricing.constants.CommercePricingConstants;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.service.CommerceOrderService;
import com.liferay.commerce.util.CommerceOrderInfoItemUtil;
import com.liferay.fragment.model.FragmentEntryLink;
import com.liferay.fragment.renderer.FragmentRenderer;
import com.liferay.fragment.renderer.FragmentRendererContext;
import com.liferay.fragment.util.configuration.FragmentEntryConfigurationParser;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ResourceBundleUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import java.math.BigDecimal;

import java.util.Locale;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Fabio Monaco
 */
@Component(service = FragmentRenderer.class)
public class OrderSummaryFragmentRenderer implements FragmentRenderer {

	@Override
	public String getCollectionKey() {
		return "commerce-order";
	}

	@Override
	public JSONObject getConfigurationJSONObject(
		FragmentRendererContext fragmentRendererContext) {

		try {
			JSONObject jsonObject = _jsonFactory.createJSONObject(
				StringUtil.read(
					getClass(),
					"order_summary/dependencies/configuration.json"));

			return _fragmentEntryConfigurationParser.translateConfiguration(
				jsonObject,
				ResourceBundleUtil.getBundle("content.Language", getClass()));
		}
		catch (JSONException jsonException) {
			if (_log.isDebugEnabled()) {
				_log.debug(jsonException);
			}

			return null;
		}
	}

	@Override
	public String getLabel(Locale locale) {
		return _language.get(locale, "order-summary");
	}

	@Override
	public void render(
			FragmentRendererContext fragmentRendererContext,
			HttpServletRequest httpServletRequest,
			HttpServletResponse httpServletResponse)
		throws IOException {

		try {
			RequestDispatcher requestDispatcher =
				_servletContext.getRequestDispatcher(
					"/fragment/renderer/order_summary/page.jsp");

			ThemeDisplay themeDisplay =
				(ThemeDisplay)httpServletRequest.getAttribute(
					WebKeys.THEME_DISPLAY);

			long commerceOrderId = 0;

			CommerceOrder commerceOrder =
				CommerceOrderInfoItemUtil.getCommerceOrder(
					_commerceOrderService, httpServletRequest);

			if (commerceOrder != null) {
				commerceOrderId = commerceOrder.getCommerceOrderId();
			}

			httpServletRequest.setAttribute(
				"liferay-commerce:order-summary:commerceOrderId",
				commerceOrderId);

			FragmentEntryLink fragmentEntryLink =
				fragmentRendererContext.getFragmentEntryLink();

			String field = _getConfigurationValue(
				fragmentRendererContext, fragmentEntryLink, "field");

			if (commerceOrder != null) {
				CommerceChannel commerceChannel =
					_commerceChannelLocalService.
						getCommerceChannelByOrderGroupId(
							commerceOrder.getGroupId());

				boolean taxIncludedInPrice = Objects.equals(
					commerceChannel.getPriceDisplayType(),
					CommercePricingConstants.TAX_INCLUDED_IN_PRICE);

				if (taxIncludedInPrice &&
					field.equals("shippingValueFormatted")) {

					field = "shippingValueWithTaxAmountFormatted";
				}

				httpServletRequest.setAttribute(
					"liferay-commerce:order-summary:fieldValue",
					_getFieldValue(
						commerceOrder, field, themeDisplay.getLocale(),
						taxIncludedInPrice));
			}

			httpServletRequest.setAttribute(
				"liferay-commerce:order-summary:field", field);

			httpServletRequest.setAttribute(
				"liferay-commerce:order-summary:label",
				_language.get(
					themeDisplay.getLocale(),
					_getConfigurationValue(
						fragmentRendererContext,
						fragmentRendererContext.getFragmentEntryLink(),
						"label")));
			httpServletRequest.setAttribute(
				"liferay-commerce:order-summary:open",
				(commerceOrder != null) ? commerceOrder.isOpen() : false);

			requestDispatcher.include(httpServletRequest, httpServletResponse);
		}
		catch (Exception exception) {
			throw new RuntimeException(exception);
		}
	}

	private BigDecimal _getAmount(
		BigDecimal amount, BigDecimal amountWithTax,
		boolean taxIncludedInPrice) {

		if (taxIncludedInPrice && (amountWithTax != null)) {
			return amountWithTax;
		}

		return amount;
	}

	private String _getConfigurationValue(
		FragmentRendererContext fragmentRendererContext,
		FragmentEntryLink fragmentEntryLink, String name) {

		return GetterUtil.getString(
			_fragmentEntryConfigurationParser.getFieldValue(
				getConfigurationJSONObject(fragmentRendererContext),
				fragmentEntryLink.getEditableValuesJSONObject(),
				fragmentRendererContext.getLocale(), name));
	}

	private String _getFieldValue(
			CommerceOrder commerceOrder, String field, Locale locale,
			boolean taxIncludedInPrice)
		throws PortalException {

		if (field.equals("couponCode")) {
			return commerceOrder.getCouponCode();
		}
		else if (field.equals("shippingDiscountValueFormatted")) {
			return _commercePriceFormatter.format(
				commerceOrder.getCommerceCurrency(), true, locale,
				_getAmount(
					commerceOrder.getShippingDiscountAmount(),
					commerceOrder.getShippingDiscountWithTaxAmount(),
					taxIncludedInPrice));
		}
		else if (field.equals("shippingValueFormatted") ||
				 field.equals("shippingValueWithTaxAmountFormatted")) {

			return _commercePriceFormatter.format(
				commerceOrder.getCommerceCurrency(), true, locale,
				_getAmount(
					commerceOrder.getShippingAmount(),
					commerceOrder.getShippingWithTaxAmount(),
					taxIncludedInPrice));
		}
		else if (field.equals("subtotalDiscountValueFormatted")) {
			return _commercePriceFormatter.format(
				commerceOrder.getCommerceCurrency(), true, locale,
				_getAmount(
					commerceOrder.getSubtotalDiscountAmount(),
					commerceOrder.getSubtotalDiscountWithTaxAmount(),
					taxIncludedInPrice));
		}
		else if (field.equals("subtotalFormatted")) {
			return _commercePriceFormatter.format(
				commerceOrder.getCommerceCurrency(), true, locale,
				_getAmount(
					commerceOrder.getSubtotal(),
					commerceOrder.getSubtotalWithTaxAmount(),
					taxIncludedInPrice));
		}
		else if (field.equals("taxValueFormatted")) {
			return _commercePriceFormatter.format(
				commerceOrder.getCommerceCurrency(), true, locale,
				commerceOrder.getTaxAmount());
		}
		else if (field.equals("totalDiscountValueFormatted")) {
			return _commercePriceFormatter.format(
				commerceOrder.getCommerceCurrency(), true, locale,
				_getAmount(
					commerceOrder.getTotalDiscountAmount(),
					commerceOrder.getTotalDiscountWithTaxAmount(),
					taxIncludedInPrice));
		}
		else if (field.equals("totalFormatted")) {
			return _commercePriceFormatter.format(
				commerceOrder.getCommerceCurrency(), true, locale,
				commerceOrder.getTotal());
		}

		return StringPool.BLANK;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		OrderSummaryFragmentRenderer.class);

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference
	private CommerceOrderService _commerceOrderService;

	@Reference
	private CommercePriceFormatter _commercePriceFormatter;

	@Reference
	private FragmentEntryConfigurationParser _fragmentEntryConfigurationParser;

	@Reference
	private JSONFactory _jsonFactory;

	@Reference
	private Language _language;

	@Reference(
		target = "(osgi.web.symbolicname=com.liferay.commerce.order.content.web)"
	)
	private ServletContext _servletContext;

}