<%--
/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
--%>

<%@ include file="/init.jsp" %>

<%
DashboardSectionDisplayContext dashboardSectionDisplayContext = (DashboardSectionDisplayContext)request.getAttribute(DashboardSectionDisplayContext.class.getName());
%>

<div class="position-relative">
	<div>
		<react:component
			module="{Breadcrumb} from site-cms-site-initializer"
			props="<%= dashboardSectionDisplayContext.getBreadcrumbProps() %>"
		/>
	</div>

	<c:if test="<%= Objects.equals(dashboardSectionDisplayContext.getFDSName(), CMSSiteInitializerFDSNames.UNLINKED_CONTENT_SECTION) %>">
		<clay:alert
			cssClass="mx-3"
			message="unlinked-content-may-still-be-in-use.-some-uses-are-not-detected,-such-as-default-display-pages,-api-requests-or-external-links.-review-it-before-deleting-it"
		/>
	</c:if>

	<div class="cms-fds-full-bleed cms-section custom-empty-state">
		<frontend-data-set:headless-display
			additionalProps="<%= dashboardSectionDisplayContext.getAdditionalProps() %>"
			apiURL="<%= dashboardSectionDisplayContext.getAPIURL() %>"
			emptyState="<%= dashboardSectionDisplayContext.getEmptyState() %>"
			fdsActionDropdownItems="<%= dashboardSectionDisplayContext.getFDSActionDropdownItems() %>"
			formName="fm"
			id="<%= dashboardSectionDisplayContext.getFDSName() %>"
			itemsPerPage="<%= 20 %>"
			propsTransformer="<%= dashboardSectionDisplayContext.getPropsTransformer() %>"
			uniformActionsDisplay="<%= true %>"
		/>
	</div>
</div>