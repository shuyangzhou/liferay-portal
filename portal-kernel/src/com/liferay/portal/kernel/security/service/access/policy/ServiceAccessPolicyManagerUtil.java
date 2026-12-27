/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.security.service.access.policy;

import com.liferay.portal.kernel.module.service.Snapshot;

/**
 * @author Mika Koivisto
 */
public class ServiceAccessPolicyManagerUtil {

	public static ServiceAccessPolicyManager getServiceAccessPolicyManager() {
		return _serviceAccessPolicyManagerSnapshot.get();
	}

	private ServiceAccessPolicyManagerUtil() {
	}

	private static final Snapshot<ServiceAccessPolicyManager>
		_serviceAccessPolicyManagerSnapshot = new Snapshot<>(
			ServiceAccessPolicyManagerUtil.class,
			ServiceAccessPolicyManager.class);

}