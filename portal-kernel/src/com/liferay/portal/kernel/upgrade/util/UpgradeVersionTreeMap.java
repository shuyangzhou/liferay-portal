/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.upgrade.util;

import com.liferay.portal.kernel.upgrade.UpgradeProcess;
import com.liferay.portal.kernel.upgrade.UpgradeStep;
import com.liferay.portal.kernel.version.Version;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * @author Luis Ortiz
 */
public class UpgradeVersionTreeMap
	extends TreeMap<Version, List<UpgradeProcess>> {

	@Override
	public List<UpgradeProcess> put(
		Version key, List<UpgradeProcess> upgradeProcesses) {

		super.put(key, new ArrayList<>(upgradeProcesses));

		return upgradeProcesses;
	}

	public void put(Version key, UpgradeProcess... upgradeProcesses) {
		List<UpgradeProcess> upgradeProcessList = new ArrayList<>();

		for (UpgradeProcess upgradeProcess : upgradeProcesses) {
			for (UpgradeStep upgradeStep : upgradeProcess.getUpgradeSteps()) {
				if (!(upgradeStep instanceof UpgradeProcess)) {
					continue;
				}

				upgradeProcessList.add((UpgradeProcess)upgradeStep);
			}
		}

		super.put(key, upgradeProcessList);
	}

}