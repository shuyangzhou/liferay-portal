/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.group.capability;

import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerList;
import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerListFactory;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Portlet;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.util.GroupCapabilityContributor;

import java.util.function.Predicate;

/**
 * @author Alejandro Tardín
 */
public class GroupCapabilityUtil {

	public static boolean isSupportsPages(Group group) {
		return _isSupports(group, GroupCapability::isSupportsPages);
	}

	public static boolean isSupportsPortlet(Group group, Portlet portlet) {
		return _isSupports(
			group,
			groupCapability -> groupCapability.isSupportsPortlet(portlet));
	}

	public static boolean isSupportsScope(Group group) {
		return _isSupports(group, GroupCapability::isSupportsScopes);
	}

	private static boolean _isSupports(
		Group group, Predicate<GroupCapability> predicate) {

		if (group == null) {
			return true;
		}

		for (GroupCapabilityContributor groupCapabilityContributor :
				_groupCapabilityContributors) {

			GroupCapability groupCapability =
				groupCapabilityContributor.getGroupCapability(group);

			if ((groupCapability != null) && !predicate.test(groupCapability)) {
				return false;
			}
		}

		return true;
	}

	private static final ServiceTrackerList<GroupCapabilityContributor>
		_groupCapabilityContributors = ServiceTrackerListFactory.open(
			SystemBundleUtil.getBundleContext(),
			GroupCapabilityContributor.class);

}