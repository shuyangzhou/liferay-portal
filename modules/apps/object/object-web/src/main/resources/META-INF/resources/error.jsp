<%--
/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
--%>

<%@ include file="/init.jsp" %>

<liferay-ui:error-header />

<liferay-ui:error-principal />

<liferay-ui:error exception="<%= NoSuchListTypeDefinitionException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchObjectActionException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchObjectDefinitionException.class %>" message="the-object-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchObjectFieldException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchObjectLayoutException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchObjectRelationshipException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchObjectValidationRuleException.class %>" message="the-entry-could-not-be-found" />
<liferay-ui:error exception="<%= NoSuchObjectViewException.class %>" message="the-entry-could-not-be-found" />