/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.locked.layouts.web.internal.display.context;

/**
 * @author Lourdes Fernández Besada
 */
public class LockedLayoutsConfigurationDisplayContext {

	public LockedLayoutsConfigurationDisplayContext(
		boolean allowAutomaticUnlockingProcess, int autosaveMinutes,
		boolean hasConfiguration) {

		_allowAutomaticUnlockingProcess = allowAutomaticUnlockingProcess;
		_autosaveMinutes = autosaveMinutes;
		_hasConfiguration = hasConfiguration;
	}

	public int getAutosaveMinutes() {
		return _autosaveMinutes;
	}

	public boolean hasConfiguration() {
		return _hasConfiguration;
	}

	public boolean isAllowAutomaticUnlockingProcess() {
		return _allowAutomaticUnlockingProcess;
	}

	private final boolean _allowAutomaticUnlockingProcess;
	private final int _autosaveMinutes;
	private final boolean _hasConfiguration;

}