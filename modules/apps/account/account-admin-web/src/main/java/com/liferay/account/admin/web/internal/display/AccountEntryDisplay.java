/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.admin.web.internal.display;

import com.liferay.account.admin.web.internal.util.AccountEntryEmailAddressValidatorFactoryUtil;
import com.liferay.account.constants.AccountConstants;
import com.liferay.account.manager.CurrentAccountEntryManager;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountEntryWrapper;
import com.liferay.account.validator.AccountEntryEmailAddressValidator;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.ListUtil;

import java.util.List;
import java.util.Objects;

/**
 * @author Drew Brokke
 * @author Pei-Jung Lan
 */
public class AccountEntryDisplay extends AccountEntryWrapper {

	public AccountEntryDisplay(AccountEntry accountEntry) {
		super(accountEntry);
	}

	public String getDefaultLogoURL() {
		return _defaultLogoURL;
	}

	public String getLogoURL() {
		return _logoURL;
	}

	public String getOrganizationNames() {
		return _organizationNames;
	}

	public User getPersonAccountEntryUser() {
		if (!Objects.equals(
				AccountConstants.ACCOUNT_ENTRY_TYPE_PERSON, getType())) {

			return null;
		}

		List<User> users = fetchUsers();

		if (ListUtil.isNotEmpty(users)) {
			return users.get(0);
		}

		return null;
	}

	public String getStatusLabel() {
		return _statusLabel;
	}

	public String getStatusLabelStyle() {
		return _statusLabelStyle;
	}

	public boolean isEmailAddressDomainValidationEnabled() {
		if (_emailAddressDomainValidationEnabled == null) {
			AccountEntryEmailAddressValidator
				accountEntryEmailAddressValidator =
					AccountEntryEmailAddressValidatorFactoryUtil.create(
						getCompanyId(), new String[0]);

			_emailAddressDomainValidationEnabled =
				accountEntryEmailAddressValidator.
					isEmailAddressDomainValidationEnabled();
		}

		return _emailAddressDomainValidationEnabled;
	}

	public boolean isSelectedAccountEntry(long groupId, long userId)
		throws PortalException {

		if (isNew()) {
			return false;
		}

		long currentAccountEntryId = 0L;

		CurrentAccountEntryManager currentAccountEntryManager =
			_currentAccountEntryManagerSnapshot.get();

		AccountEntry accountEntry =
			currentAccountEntryManager.getCurrentAccountEntry(groupId, userId);

		if (accountEntry != null) {
			currentAccountEntryId = accountEntry.getAccountEntryId();
		}

		if (currentAccountEntryId == getAccountEntryId()) {
			return true;
		}

		return false;
	}

	public boolean isValidateUserEmailAddress() {
		if (isEmailAddressDomainValidationEnabled() &&
			ArrayUtil.isNotEmpty(getDomainsArray())) {

			return true;
		}

		return false;
	}

	public void setDefaultLogoURL(String defaultLogoURL) {
		_defaultLogoURL = defaultLogoURL;
	}

	public void setLogoURL(String logoURL) {
		_logoURL = logoURL;
	}

	public void setOrganizationNames(String organizationNames) {
		_organizationNames = organizationNames;
	}

	public void setStatusLabel(String statusLabel) {
		_statusLabel = statusLabel;
	}

	public void setStatusLabelStyle(String statusLabelStyle) {
		_statusLabelStyle = statusLabelStyle;
	}

	private static final Snapshot<CurrentAccountEntryManager>
		_currentAccountEntryManagerSnapshot = new Snapshot<>(
			AccountEntryDisplay.class, CurrentAccountEntryManager.class);

	private String _defaultLogoURL;
	private Boolean _emailAddressDomainValidationEnabled;
	private String _logoURL;
	private String _organizationNames;
	private String _statusLabel;
	private String _statusLabelStyle;

}