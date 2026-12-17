/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.password.policies.admin.web.internal.search;

import com.liferay.portal.kernel.dao.search.EmptyOnClickRowChecker;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.security.fips.util.FIPSUtil;

import jakarta.portlet.RenderResponse;

/**
 * @author Scott Lee
 */
public class DeleteUserPasswordPolicyChecker extends EmptyOnClickRowChecker {

	public DeleteUserPasswordPolicyChecker(RenderResponse renderResponse) {
		super(renderResponse);
	}

	@Override
	public boolean isDisabled(Object object) {
		return FIPSUtil.hasCryptoOfficerRole((User)object);
	}

}