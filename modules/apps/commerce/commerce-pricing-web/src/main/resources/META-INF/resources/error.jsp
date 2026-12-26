<%--
/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
--%>

<%@ include file="/init.jsp" %>

<liferay-ui:error-header />

<liferay-ui:error exception="<%= DuplicateCommerceDiscountExternalReferenceCodeException.class %>" message="please-enter-a-unique-external-reference-code" />
<liferay-ui:error exception="<%= DuplicateCommercePriceEntryExternalReferenceCodeException.class %>" message="please-enter-a-unique-external-reference-code" />
<liferay-ui:error exception="<%= DuplicateCommercePriceListExternalReferenceCodeException.class %>" message="please-enter-a-unique-external-reference-code" />
<liferay-ui:error exception="<%= DuplicateCommercePricingClassExternalReferenceCodeException.class %>" message="please-enter-a-unique-external-reference-code" />
<liferay-ui:error exception="<%= DuplicateCommerceTierPriceEntryExternalReferenceCodeException.class %>" message="please-enter-a-unique-external-reference-code" />
<liferay-ui:error exception="<%= NoSuchCPInstanceException.class %>" message="the-sku-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchDiscountException.class %>" message="the-discount-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchDiscountRuleException.class %>" message="the-discount-rule-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchPriceEntryException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchPriceListException.class %>" message="the-price-list-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchPriceModifierException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchPricingClassException.class %>" message="the-product-group-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchTierPriceEntryException.class %>" message="the-tier-price-entry-could-not-be-found" />

<liferay-ui:error-principal />