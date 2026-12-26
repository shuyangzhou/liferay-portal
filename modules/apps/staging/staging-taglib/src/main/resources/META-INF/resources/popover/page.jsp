<%--
/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
--%>

<%@ include file="/popover/init.jsp" %>

<c:if test="<%= Validator.isNotNull(text) %>">
	<span aria-label="<%= text %>" class="lfr-portal-tooltip" tabindex="0" title="<%= text %>">
		<clay:icon
			aria-label="<%= text %>"
			symbol="question-circle-full"
		/>
	</span>
</c:if>