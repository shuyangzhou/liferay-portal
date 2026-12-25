/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.notifications.web.internal.bulk.selection;

import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.bulk.selection.BaseContainerEntryBulkSelection;
import com.liferay.bulk.selection.BulkSelection;
import com.liferay.bulk.selection.BulkSelectionFactory;
import com.liferay.bulk.selection.EmptyBulkSelection;
import com.liferay.notifications.web.internal.util.comparator.UserNotificationEventUserNotificationEventIdOrderByComparator;
import com.liferay.petra.function.UnsafeConsumer;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.interval.IntervalActionProcessor;
import com.liferay.portal.kernel.model.UserNotificationDeliveryConstants;
import com.liferay.portal.kernel.model.UserNotificationEvent;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.OrderByComparator;

import jakarta.portlet.ActionRequest;

import java.util.List;
import java.util.Map;

/**
 * @author Roberto Díaz
 */
public class UserUserNotificationEventBulkSelection
	extends BaseContainerEntryBulkSelection<UserNotificationEvent> {

	public UserUserNotificationEventBulkSelection(
		long userId, Map<String, String[]> parameterMap,
		UserNotificationEventLocalService userNotificationEventLocalService) {

		super(userId, parameterMap);

		_userId = userId;
		_userNotificationEventLocalService = userNotificationEventLocalService;

		String actionName = MapUtil.getString(
			parameterMap, ActionRequest.ACTION_NAME);

		if (actionName.equals("markAllNotificationsAsRead")) {
			_navigation = "unread";
		}
		else {
			_navigation = MapUtil.getString(parameterMap, "navigation", "all");
		}
	}

	@Override
	public <E extends PortalException> void forEach(
			UnsafeConsumer<UserNotificationEvent, E> unsafeConsumer)
		throws PortalException {

		int end = (int)getSize();

		while (end > 0) {
			int start = Math.max(
				0, end - IntervalActionProcessor.INTERVAL_DEFAULT);

			for (UserNotificationEvent userNotificationEvent :
					_getUserNotificationEvents(start, end)) {

				unsafeConsumer.accept(userNotificationEvent);
			}

			end = start;
		}
	}

	@Override
	public Class<? extends BulkSelectionFactory>
		getBulkSelectionFactoryClass() {

		return UserNotificationEventBulkSelectionFactory.class;
	}

	@Override
	public long getSize() throws PortalException {
		if (_navigation.equals("all")) {
			return _userNotificationEventLocalService.
				getDeliveredUserNotificationEventsCount(
					_userId, UserNotificationDeliveryConstants.TYPE_WEBSITE,
					true, false);
		}

		return _userNotificationEventLocalService.
			getArchivedUserNotificationEventsCount(
				_userId, UserNotificationDeliveryConstants.TYPE_WEBSITE, true,
				false, _navigation.equals("read"));
	}

	@Override
	public BulkSelection<AssetEntry> toAssetEntryBulkSelection() {
		return new EmptyBulkSelection<>();
	}

	private List<UserNotificationEvent> _getUserNotificationEvents(
		int start, int end) {

		OrderByComparator<UserNotificationEvent> orderByComparator =
			UserNotificationEventUserNotificationEventIdOrderByComparator.
				getInstance(true);

		if (_navigation.equals("all")) {
			return _userNotificationEventLocalService.
				getDeliveredUserNotificationEvents(
					_userId, UserNotificationDeliveryConstants.TYPE_WEBSITE,
					true, false, start, end, orderByComparator);
		}

		return _userNotificationEventLocalService.
			getArchivedUserNotificationEvents(
				_userId, UserNotificationDeliveryConstants.TYPE_WEBSITE, true,
				false, _navigation.equals("read"), start, end,
				orderByComparator);
	}

	private final String _navigation;
	private final long _userId;
	private final UserNotificationEventLocalService
		_userNotificationEventLocalService;

}