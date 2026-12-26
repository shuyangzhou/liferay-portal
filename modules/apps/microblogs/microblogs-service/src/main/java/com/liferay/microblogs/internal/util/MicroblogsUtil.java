/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.microblogs.internal.util;

import com.liferay.microblogs.constants.MicroblogsEntryConstants;
import com.liferay.microblogs.constants.MicroblogsPortletKeys;
import com.liferay.microblogs.model.MicroblogsEntry;
import com.liferay.microblogs.service.MicroblogsEntryLocalServiceUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.notifications.UserNotificationManagerUtil;
import com.liferay.portal.kernel.service.UserLocalServiceUtil;
import com.liferay.portal.kernel.util.HtmlUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.subscription.service.SubscriptionLocalServiceUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Jonathan Lee
 */
public class MicroblogsUtil {

	public static int getNotificationType(
			MicroblogsEntry microblogsEntry,
			List<MicroblogsEntry> threadMicroblogsEntries, long userId,
			int deliveryType)
		throws PortalException {

		if (_isTaggedUser(Collections.singletonList(microblogsEntry), userId) &&
			UserNotificationManagerUtil.isDeliver(
				userId, MicroblogsPortletKeys.MICROBLOGS, 0,
				MicroblogsEntryConstants.NOTIFICATION_TYPE_TAG, deliveryType)) {

			return MicroblogsEntryConstants.NOTIFICATION_TYPE_TAG;
		}
		else if (microblogsEntry.getType() ==
					MicroblogsEntryConstants.TYPE_REPLY) {

			MicroblogsEntry rootMicroblogsEntry = threadMicroblogsEntries.get(
				0);

			if ((rootMicroblogsEntry.getUserId() == userId) &&
				UserNotificationManagerUtil.isDeliver(
					userId, MicroblogsPortletKeys.MICROBLOGS, 0,
					MicroblogsEntryConstants.NOTIFICATION_TYPE_REPLY,
					deliveryType)) {

				return MicroblogsEntryConstants.NOTIFICATION_TYPE_REPLY;
			}
			else if ((rootMicroblogsEntry.getUserId() != userId) &&
					 _hasReplied(threadMicroblogsEntries, userId) &&
					 UserNotificationManagerUtil.isDeliver(
						 userId, MicroblogsPortletKeys.MICROBLOGS, 0,
						 MicroblogsEntryConstants.
							 NOTIFICATION_TYPE_REPLY_TO_REPLIED,
						 deliveryType)) {

				return MicroblogsEntryConstants.
					NOTIFICATION_TYPE_REPLY_TO_REPLIED;
			}
			else if (_isTaggedUser(threadMicroblogsEntries, userId) &&
					 UserNotificationManagerUtil.isDeliver(
						 userId, MicroblogsPortletKeys.MICROBLOGS, 0,
						 MicroblogsEntryConstants.
							 NOTIFICATION_TYPE_REPLY_TO_TAGGED,
						 deliveryType)) {

				return MicroblogsEntryConstants.
					NOTIFICATION_TYPE_REPLY_TO_TAGGED;
			}
		}

		return MicroblogsEntryConstants.NOTIFICATION_TYPE_UNKNOWN;
	}

	public static String getProcessedContent(long companyId, String content) {
		content = HtmlUtil.escape(content);

		for (String screenName : getScreenNames(content)) {
			User user = UserLocalServiceUtil.fetchUserByScreenName(
				companyId, screenName);

			if (user == null) {
				continue;
			}

			content = StringUtil.replace(
				content, "[@" + screenName + "]",
				HtmlUtil.escape(user.getFullName()));
		}

		return content;
	}

	public static long getRootMicroblogsEntryId(
		MicroblogsEntry microblogsEntry) {

		if (microblogsEntry.getType() == MicroblogsEntryConstants.TYPE_REPOST) {
			return microblogsEntry.getMicroblogsEntryId();
		}

		return microblogsEntry.getParentMicroblogsEntryId();
	}

	public static List<String> getScreenNames(String content) {
		List<String> screenNames = new ArrayList<>();

		Matcher matcher = _userTagPattern.matcher(content);

		while (matcher.find()) {
			screenNames.add(matcher.group(1));
		}

		return screenNames;
	}

	public static List<Long> getSubscriberUserIds(
		MicroblogsEntry microblogsEntry) {

		return TransformUtil.transform(
			SubscriptionLocalServiceUtil.getSubscriptions(
				microblogsEntry.getCompanyId(), MicroblogsEntry.class.getName(),
				getRootMicroblogsEntryId(microblogsEntry)),
			subscription -> {
				long userId = subscription.getUserId();

				if (microblogsEntry.getUserId() == userId) {
					return null;
				}

				return userId;
			});
	}

	public static List<MicroblogsEntry> getThreadMicroblogsEntries(
			MicroblogsEntry microblogsEntry)
		throws PortalException {

		if (microblogsEntry.getType() != MicroblogsEntryConstants.TYPE_REPLY) {
			return Collections.singletonList(microblogsEntry);
		}

		List<MicroblogsEntry> microblogsEntries = new ArrayList<>();

		long rootMicroblogsEntryId = getRootMicroblogsEntryId(microblogsEntry);

		microblogsEntries.add(
			MicroblogsEntryLocalServiceUtil.getMicroblogsEntry(
				rootMicroblogsEntryId));
		microblogsEntries.addAll(
			MicroblogsEntryLocalServiceUtil.
				getParentMicroblogsEntryMicroblogsEntries(
					MicroblogsEntryConstants.TYPE_REPLY, rootMicroblogsEntryId,
					QueryUtil.ALL_POS, QueryUtil.ALL_POS));

		return microblogsEntries;
	}

	private static boolean _hasReplied(
		List<MicroblogsEntry> microblogsEntries, long userId) {

		for (MicroblogsEntry microblogsEntry : microblogsEntries) {
			if (microblogsEntry.getUserId() == userId) {
				return true;
			}
		}

		return false;
	}

	private static boolean _isTaggedUser(
		List<MicroblogsEntry> microblogsEntries, long userId) {

		User user = UserLocalServiceUtil.fetchUser(userId);

		if (user == null) {
			return false;
		}

		for (MicroblogsEntry microblogsEntry : microblogsEntries) {
			for (String screenName :
					getScreenNames(microblogsEntry.getContent())) {

				if (StringUtil.equalsIgnoreCase(
						screenName, user.getScreenName())) {

					return true;
				}
			}
		}

		return false;
	}

	private static final Pattern _userTagPattern = Pattern.compile(
		"\\[@([^\\]\\s]+)\\]");

}