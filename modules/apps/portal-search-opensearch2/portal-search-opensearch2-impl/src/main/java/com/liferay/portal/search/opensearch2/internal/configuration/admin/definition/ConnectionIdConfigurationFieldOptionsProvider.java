/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.opensearch2.internal.configuration.admin.definition;

import com.liferay.configuration.admin.definition.ConfigurationFieldOptionsProvider;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.search.opensearch2.internal.connection.OpenSearchConnectionManager;

import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Bryan Engler
 * @author Petteri Karttunen
 */
@Component(
	property = {
		"configuration.field.name=remoteClusterConnectionId",
		"configuration.pid=com.liferay.portal.search.opensearch2.configuration.OpenSearchConfiguration"
	},
	service = ConfigurationFieldOptionsProvider.class
)
public class ConnectionIdConfigurationFieldOptionsProvider
	implements ConfigurationFieldOptionsProvider {

	@Override
	public List<Option> getOptions() {
		return TransformUtil.transform(
			_openSearchConnectionManager.getOpenSearchConnections(),
			openSearchConnection -> {
				if (!openSearchConnection.isActive()) {
					return null;
				}

				String connectionId = openSearchConnection.getConnectionId();

				return new Option() {

					@Override
					public String getLabel(Locale locale) {
						return connectionId;
					}

					@Override
					public String getValue() {
						return connectionId;
					}

				};
			});
	}

	@Reference
	private OpenSearchConnectionManager _openSearchConnectionManager;

}