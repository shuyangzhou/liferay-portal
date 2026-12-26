/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.constants;

/**
 * @author Igor Beslic
 */
public enum CreateStrategy {

	INSERT("only-add-new-records", false), UPDATE("only-update-records", false),
	UPSERT("add-or-update-records", true);

	public static CreateStrategy getDefaultCreateStrategy() {
		for (CreateStrategy createStrategy : values()) {
			if (createStrategy._defaultStrategy) {
				return createStrategy;
			}
		}

		throw new IllegalStateException();
	}

	public String getDBOperation() {
		return name();
	}

	public String getLabel() {
		return _label;
	}

	public boolean isDefaultStrategy() {
		return _defaultStrategy;
	}

	private CreateStrategy(String label, boolean defaultStrategy) {
		_label = label;
		_defaultStrategy = defaultStrategy;
	}

	private final boolean _defaultStrategy;
	private final String _label;

}