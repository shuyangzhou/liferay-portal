/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.elasticsearch8.internal.sidecar;

import com.liferay.petra.process.ProcessExecutor;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.PropsValues;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.search.elasticsearch8.internal.configuration.ElasticsearchConfigurationWrapper;
import com.liferay.portal.search.elasticsearch8.internal.connection.ElasticsearchConnection;
import com.liferay.portal.search.elasticsearch8.internal.connection.ElasticsearchConnectionManager;
import com.liferay.portal.search.elasticsearch8.internal.connection.constants.ConnectionConstants;
import com.liferay.portal.search.elasticsearch8.internal.sidecar.constants.SidecarConstants;

import java.io.File;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author Tina Tian
 */
public class SidecarManager {

	public SidecarManager(
		ElasticsearchConfigurationWrapper elasticsearchConfigurationWrapper,
		ElasticsearchConnectionManager elasticsearchConnectionManager,
		ProcessExecutor processExecutor, File processFile) {

		_elasticsearchConfigurationWrapper = elasticsearchConfigurationWrapper;
		_elasticsearchConnectionManager = elasticsearchConnectionManager;
		_processExecutor = processExecutor;
		_processFile = processFile;
	}

	public void applyConfigurations() {
		if (_elasticsearchConfigurationWrapper.productionModeEnabled()) {
			_elasticsearchConnectionManager.removeElasticsearchConnection(
				ConnectionConstants.SIDECAR_CONNECTION_ID);

			_processFile.delete();
		}
		else {
			_startupSuccessful = false;

			if (_log.isWarnEnabled()) {
				_log.warn(
					StringBundler.concat(
						"Liferay automatically starts a child process of ",
						"Elasticsearch named sidecar for convenient ",
						"development and demonstration purposes. Do NOT use ",
						"sidecar in production. Refer to the documentation ",
						"for details on the limitations of sidecar and ",
						"instructions on configuring a remote Elasticsearch ",
						"connection in the Control Panel."));
			}

			Path workPath = Paths.get(PropsValues.LIFERAY_HOME);

			Sidecar sidecar = new Sidecar(
				_elasticsearchConfigurationWrapper, _processExecutor,
				_resolveHomePath(workPath), this, _processFile, workPath);

			ElasticsearchConnection.Builder builder =
				new ElasticsearchConnection.Builder(
					() -> new String[] {sidecar.getNetworkHostAddress()});

			Sidecar previousSidecar = _sidecar;

			builder.active(
				true
			).compressionEnabled(
				_elasticsearchConfigurationWrapper.compressionEnabled()
			).connectionId(
				ConnectionConstants.SIDECAR_CONNECTION_ID
			).maxConnections(
				_elasticsearchConfigurationWrapper.maxConnections()
			).maxConnectionsPerRoute(
				_elasticsearchConfigurationWrapper.maxConnectionsPerRoute()
			).postCloseRunnable(
				sidecar::stop
			).preConnectRunnable(
				() -> {
					if (previousSidecar != null) {
						previousSidecar.stop();
					}

					sidecar.start();
				}
			);

			_sidecar = sidecar;

			_elasticsearchConnectionManager.addElasticsearchConnection(
				builder.build());

			_startupSuccessful = true;
		}
	}

	protected boolean isStartupSuccessful() {
		return _startupSuccessful;
	}

	private Path _resolveHomePath(Path path) {
		String sidecarHome = _elasticsearchConfigurationWrapper.sidecarHome();

		if (sidecarHome.equals("elasticsearch-sidecar")) {
			String versionNumber = StringUtil.read(
				getClass(), SidecarConstants.SIDECAR_VERSION_FILE_NAME);

			sidecarHome = sidecarHome + "/" + versionNumber;
		}

		Path relativeSidecarHomePath = path.resolve(sidecarHome);

		if (!Files.isDirectory(relativeSidecarHomePath)) {
			Path absoluteSidecarHomePath = Paths.get(sidecarHome);

			if (Files.isDirectory(absoluteSidecarHomePath)) {
				return absoluteSidecarHomePath;
			}
		}

		return relativeSidecarHomePath;
	}

	private static final Log _log = LogFactoryUtil.getLog(SidecarManager.class);

	private final ElasticsearchConfigurationWrapper
		_elasticsearchConfigurationWrapper;
	private final ElasticsearchConnectionManager
		_elasticsearchConnectionManager;
	private final ProcessExecutor _processExecutor;
	private final File _processFile;
	private Sidecar _sidecar;
	private boolean _startupSuccessful;

}