/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.message.boards.web.internal.util;

import com.liferay.message.boards.model.MBCategory;
import com.liferay.message.boards.model.MBThread;
import com.liferay.subscription.model.Subscription;
import com.liferay.subscription.service.SubscriptionLocalServiceUtil;

import java.util.HashSet;
import java.util.Set;

/**
 * @author Adolfo Pérez
 */
public class MBSubscriptionUtil {

	public static Set<Long> getCategorySubscriptionClassPKs(long userId) {
		return _getSubscriptionClassPKs(MBCategory.class.getName(), userId);
	}

	public static Set<Long> getThreadSubscriptionClassPKs(long userId) {
		return _getSubscriptionClassPKs(MBThread.class.getName(), userId);
	}

	private static Set<Long> _getSubscriptionClassPKs(
		String className, long userId) {

		Set<Long> classPKs = new HashSet<>();

		for (Subscription subscription :
				SubscriptionLocalServiceUtil.getUserSubscriptions(
					userId, className)) {

			classPKs.add(subscription.getClassPK());
		}

		return classPKs;
	}

}