/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.marketplace.app.manager.web.internal.util;

import com.liferay.marketplace.model.Module;

import java.util.HashMap;
import java.util.List;

import org.osgi.framework.Bundle;

/**
 * @author Ryan Park
 */
public class BundlesMap extends HashMap<String, Bundle> {

	public BundlesMap(int initialCapacity) {
		super(initialCapacity);
	}

	public Bundle getBundle(Module module) {
		return get(module.getBundleSymbolicName());
	}

	public void load(List<Bundle> bundles) {
		for (Bundle bundle : bundles) {
			put(bundle.getSymbolicName(), bundle);
		}
	}

	public Bundle removeBundle(Bundle bundle) {
		return remove(bundle.getSymbolicName());
	}

}