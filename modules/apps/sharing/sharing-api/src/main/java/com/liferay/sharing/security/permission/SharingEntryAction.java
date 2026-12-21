/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.sharing.security.permission;

import com.liferay.portal.kernel.util.ListUtil;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;

/**
 * Provides the actions that users can perform on resources shared with them.
 * Each sharing entry action is composed of an ID and a bitwise value used to
 * check permissions.
 *
 * @author Sergio González
 */
public enum SharingEntryAction {

	ADD_DISCUSSION("ADD_DISCUSSION", 4), DOWNLOAD("DOWNLOAD", 8),
	UPDATE("UPDATE", 2), VIEW("VIEW", 1);

	/**
	 * Returns the sharing entry actions from the bitwise value.
	 *
	 * @param  bitwiseValue the bitwise value
	 * @return the sharing entry actions
	 */
	public static Collection<SharingEntryAction> getSharingEntryActions(
		long bitwiseValue) {

		return ListUtil.filter(
			Arrays.asList(values()),
			sharingEntryAction ->
				(sharingEntryAction.getBitwiseValue() & bitwiseValue) != 0);
	}

	/**
	 * Returns the sharing entry action parsed from a sharing entry action's ID.
	 *
	 * @param  actionId the sharing entry action's ID
	 * @return the sharing entry action
	 */
	public static SharingEntryAction parseFromActionId(String actionId) {
		for (SharingEntryAction sharingEntryAction : values()) {
			if (Objects.equals(sharingEntryAction.getActionId(), actionId)) {
				return sharingEntryAction;
			}
		}

		throw new IllegalArgumentException("Invalid action ID " + actionId);
	}

	/**
	 * Returns the sharing entry action's ID.
	 *
	 * @return the sharing entry action's ID
	 */
	public String getActionId() {
		return _actionId;
	}

	/**
	 * Returns the sharing entry action's bitwise value.
	 *
	 * @return the bitwise value
	 */
	public long getBitwiseValue() {
		return _bitwiseValue;
	}

	private SharingEntryAction(String actionId, long bitwiseValue) {
		_actionId = actionId;
		_bitwiseValue = bitwiseValue;
	}

	private final String _actionId;
	private final long _bitwiseValue;

}