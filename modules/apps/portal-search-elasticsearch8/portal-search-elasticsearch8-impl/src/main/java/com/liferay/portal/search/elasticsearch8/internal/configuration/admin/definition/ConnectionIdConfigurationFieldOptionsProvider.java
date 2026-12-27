/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.elasticsearch8.internal.configuration.admin.definition;

import com.liferay.configuration.admin.definition.ConfigurationFieldOptionsProvider;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.search.elasticsearch8.internal.connection.ElasticsearchConnectionManager;
import com.liferay.portal.search.elasticsearch8.internal.connection.constants.ConnectionConstants;

import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Bryan Engler
 */
@Component(
	property = {
		"configuration.field.name=remoteClusterConnectionId",
		"configuration.pid=com.liferay.portal.search.elasticsearch8.configuration.ElasticsearchConfiguration"
	},
	service = ConfigurationFieldOptionsProvider.class
)
public class ConnectionIdConfigurationFieldOptionsProvider
	implements ConfigurationFieldOptionsProvider {

	@Override
	public List<Option> getOptions() {
		return TransformUtil.transform(
			elasticsearchConnectionManager.getActiveConnectionIds(),
			connectionId -> {
				if (connectionId.equals(
						ConnectionConstants.REMOTE_CONNECTION_ID) ||
					connectionId.equals(
						ConnectionConstants.SIDECAR_CONNECTION_ID)) {

					return null;
				}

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
	protected ElasticsearchConnectionManager elasticsearchConnectionManager;

}