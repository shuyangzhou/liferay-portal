<%--
/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
--%>

<%@ include file="/publications/init.jsp" %>

<clay:navigation-bar
	navigationItems="<%= publicationsDisplayContext.getViewNavigationItems() %>"
/>

<div>
	<react:component
		module="{PublicationsExpiredInfoPanel} from change-tracking-web"
	/>
</div>

<div>
	<frontend-data-set:headless-display
		apiURL="<%= publicationsDisplayContext.getAPIURL() %>"
		creationMenu="<%= publicationsDisplayContext.getCreationMenu() %>"
		fdsActionDropdownItems="<%= publicationsDisplayContext.getFDSActionDropdownItems() %>"
		id="<%= PublicationsFDSNames.PUBLICATIONS_ONGOING %>"
		propsTransformer="{OngoingPublicationsFDSPropsTransformer} from change-tracking-web"
	/>
</div>

<aui:script>
	(function () {
		const sessionKey = 'com.liferay.change.tracking.web.successMessage';

		const successMessage = Liferay.Util.SessionStorage.getItem(
			sessionKey,
			Liferay.Util.SessionStorage.TYPES.NECESSARY
		);

		if (successMessage) {
			Liferay.Util.openToast({
				message: successMessage,
				type: 'success',
			});

			Liferay.Util.SessionStorage.removeItem(sessionKey);
		}
	})();
</aui:script>