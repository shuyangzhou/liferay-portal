/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.marketplace.app.manager.web.internal.util;

import com.liferay.marketplace.model.Module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import org.osgi.framework.Bundle;

/**
 * @author Ryan Park
 */
public class BundlesMap extends HashMap<String, List<Bundle>> {

	public BundlesMap(int initialCapacity) {
		super(initialCapacity);
	}

	public List<Bundle> getBundles(Module module) {
		return getOrDefault(
			module.getBundleSymbolicName(), Collections.emptyList());
	}

	public void load(List<Bundle> bundles) {
		for (Bundle bundle : bundles) {
			List<Bundle> curBundles = computeIfAbsent(
				bundle.getSymbolicName(), key -> new ArrayList<>());

			curBundles.add(bundle);
		}
	}

	public void removeBundles(Bundle bundle) {
		remove(bundle.getSymbolicName());
	}

}