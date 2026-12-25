/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.admin.web.internal.display;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountEntryOrganizationRel;
import com.liferay.account.service.AccountEntryLocalServiceUtil;
import com.liferay.account.service.AccountEntryOrganizationRelLocalServiceUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.Organization;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.webserver.WebServerServletTokenUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

import jakarta.portlet.PortletRequest;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @author Drew Brokke
 * @author Pei-Jung Lan
 */
public class AccountEntryDisplayFactoryUtil {

	public static AccountEntryDisplay create(
		AccountEntry accountEntry, PortletRequest portletRequest) {

		if (accountEntry == null) {
			accountEntry = AccountEntryLocalServiceUtil.createAccountEntry(0L);

			accountEntry.setRestrictMembership(true);
			accountEntry.setType(AccountConstants.ACCOUNT_ENTRY_TYPE_BUSINESS);
			accountEntry.setStatus(WorkflowConstants.STATUS_APPROVED);
		}

		AccountEntryDisplay accountEntryDisplayAlt = new AccountEntryDisplay(
			accountEntry);

		String defaultLogoURL =
			PortalUtil.getPathContext(portletRequest) +
				"/account_entries_admin/icons/briefcase.svg";

		accountEntryDisplayAlt.setDefaultLogoURL(defaultLogoURL);

		ThemeDisplay themeDisplay = (ThemeDisplay)portletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		accountEntryDisplayAlt.setLogoURL(defaultLogoURL);

		if (accountEntry.getLogoId() > 0) {
			accountEntryDisplayAlt.setLogoURL(
				StringBundler.concat(
					themeDisplay.getPathImage(), "/account_entry_logo?img_id=",
					accountEntry.getLogoId(), "&t=",
					WebServerServletTokenUtil.getToken(
						accountEntry.getLogoId())));
		}

		accountEntryDisplayAlt.setOrganizationNames(
			_getOrganizationNames(accountEntry, themeDisplay.getLocale()));
		accountEntryDisplayAlt.setStatusLabel(
			WorkflowConstants.getStatusLabel(accountEntry.getStatus()));

		if (accountEntry.isApproved()) {
			accountEntryDisplayAlt.setStatusLabel("active");
		}

		accountEntryDisplayAlt.setStatusLabelStyle(
			WorkflowConstants.getStatusStyle(accountEntry.getStatus()));

		return accountEntryDisplayAlt;
	}

	public static AccountEntryDisplay create(
		long accountEntryId, HttpServletRequest httpServletRequest) {

		return create(
			accountEntryId,
			(PortletRequest)httpServletRequest.getAttribute(
				JavaConstants.JAKARTA_PORTLET_REQUEST));
	}

	public static AccountEntryDisplay create(
		long accountEntryId, PortletRequest portletRequest) {

		return create(
			AccountEntryLocalServiceUtil.fetchAccountEntry(accountEntryId),
			portletRequest);
	}

	private static String _getOrganizationNames(
		AccountEntry accountEntry, Locale locale) {

		StringBundler sb = new StringBundler(4);

		List<AccountEntryOrganizationRel> accountEntryOrganizationRels =
			AccountEntryOrganizationRelLocalServiceUtil.
				getAccountEntryOrganizationRels(
					accountEntry.getAccountEntryId());

		List<String> names = new ArrayList<>();

		for (AccountEntryOrganizationRel accountEntryOrganizationRel :
				accountEntryOrganizationRels) {

			if (names.size() == _ORGANIZATION_NAMES_LIMIT) {
				break;
			}

			try {
				Organization organization =
					accountEntryOrganizationRel.getOrganization();

				names.add(organization.getName());
			}
			catch (PortalException portalException) {
				_log.error(portalException);
			}
		}

		sb.append(StringUtil.merge(names, StringPool.COMMA_AND_SPACE));

		if (accountEntryOrganizationRels.size() > _ORGANIZATION_NAMES_LIMIT) {
			sb.append(StringPool.COMMA_AND_SPACE);
			sb.append(
				LanguageUtil.format(
					locale, "and-x-more",
					accountEntryOrganizationRels.size() -
						_ORGANIZATION_NAMES_LIMIT));
			sb.append(StringPool.TRIPLE_PERIOD);
		}

		return sb.toString();
	}

	private static final int _ORGANIZATION_NAMES_LIMIT = 5;

	private static final Log _log = LogFactoryUtil.getLog(
		AccountEntryDisplayFactoryUtil.class);

}