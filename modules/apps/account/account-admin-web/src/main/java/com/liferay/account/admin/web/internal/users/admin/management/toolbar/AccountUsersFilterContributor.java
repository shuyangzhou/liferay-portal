/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.admin.web.internal.users.admin.management.toolbar;

import com.liferay.account.constants.AccountConstants;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.model.OrganizationConstants;
import com.liferay.users.admin.constants.UsersAdminManagementToolbarKeys;
import com.liferay.users.admin.management.toolbar.FilterContributor;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Drew Brokke
 */
@Component(
	property = "filter.contributor.key=" + UsersAdminManagementToolbarKeys.VIEW_FLAT_USERS,
	service = FilterContributor.class
)
public class AccountUsersFilterContributor implements FilterContributor {

	@Override
	public String getCurrentValue(String currentValue) {
		if (Objects.equals(currentValue, "company-users")) {
			return "users-without-an-account";
		}

		return currentValue;
	}

	@Override
	public String getDefaultValue() {
		return "all";
	}

	@Override
	public String getLabel(Locale locale) {
		return _getMessage(locale, "filter-by-domain");
	}

	@Override
	public String getParameter() {
		return "domain";
	}

	@Override
	public Map<String, Object> getSearchParameters(String currentValue) {
		if (Objects.equals(currentValue, "account-users")) {
			return Collections.singletonMap(
				"accountEntryIds",
				new long[] {AccountConstants.ACCOUNT_ENTRY_ID_ANY});
		}
		else if (Objects.equals(currentValue, "users-without-an-account")) {
			return Collections.singletonMap("accountEntryIds", new long[0]);
		}
		else if (Objects.equals(currentValue, "organization-users")) {
			return Collections.singletonMap(
				"usersOrgs",
				new Long[] {OrganizationConstants.ANY_ORGANIZATION_ID});
		}
		else if (Objects.equals(currentValue, "unassociated-users")) {
			return Collections.singletonMap(
				"noAccountEntriesAndNoOrganizations", new long[0]);
		}
		else if (Objects.equals(
					currentValue, "users-without-an-organization")) {

			return Collections.singletonMap("noOrganizations", new long[0]);
		}

		return Collections.emptyMap();
	}

	@Override
	public String getShortLabel(Locale locale) {
		return _getMessage(locale, "domain");
	}

	@Override
	public String getValueLabel(Locale locale, String value) {
		return _getMessage(locale, value);
	}

	@Override
	public String[] getValues() {
		return new String[] {
			"all", "account-users", "organization-users", "unassociated-users",
			"users-without-an-account", "users-without-an-organization"
		};
	}

	private String _getMessage(Locale locale, String key) {
		return _language.get(locale, key);
	}

	@Reference
	private Language _language;

}