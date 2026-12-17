/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.opensearch2.internal.connection;

import com.liferay.osgi.service.tracker.collections.ActivationScope;
import com.liferay.osgi.util.configuration.ConfigurationTrackerMap;
import com.liferay.osgi.util.configuration.ConfigurationTrackerMapFactory;
import com.liferay.petra.concurrent.DCLSingleton;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.configuration.metatype.bnd.util.ConfigurableUtil;
import com.liferay.portal.kernel.cluster.ClusterExecutor;
import com.liferay.portal.kernel.cluster.ClusterNode;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.CompanyConstants;
import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.util.Http;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.search.ccr.CrossClusterReplicationConfigurationHelper;
import com.liferay.portal.search.opensearch2.configuration.OpenSearchConnectionConfiguration;
import com.liferay.portal.search.opensearch2.internal.configuration.OpenSearchConfigurationWrapper;
import com.liferay.portal.security.key.secret.SecretContext;
import com.liferay.portal.security.key.secret.SecretResolver;

import java.net.InetAddress;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Dictionary;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.opensearch.client.json.JsonpMapper;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;

import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Michael C. Han
 * @author Petteri Karttunen
 */
@Component(service = OpenSearchConnectionManager.class)
public class OpenSearchConnectionManagerImpl
	implements OpenSearchConnectionManager {

	@Override
	public void addOpenSearchConnection(
		OpenSearchConnection openSearchConnection) {

		openSearchConnectionsHolder.addOpenSearchConnection(
			openSearchConnection);
	}

	@Override
	public JsonpMapper getJsonpMapper(String connectionId) {
		OpenSearchConnection openSearchConnection;

		if (connectionId == null) {
			openSearchConnection = getOpenSearchConnection();
		}
		else {
			openSearchConnection = getOpenSearchConnection(connectionId);
		}

		if (openSearchConnection != null) {
			return openSearchConnection.getJsonpMapper();
		}

		return new JacksonJsonpMapper();
	}

	@Override
	public String getLocalClusterConnectionId() {
		ClusterNode localClusterNode = _clusterExecutor.getLocalClusterNode();

		CrossClusterReplicationConfigurationHelper
			currentCrossClusterReplicationConfigurationHelper =
				_crossClusterReplicationConfigurationHelperSnapshot.get();

		if (localClusterNode == null) {
			if (currentCrossClusterReplicationConfigurationHelper == null) {
				return null;
			}

			List<String> localClusterConnectionIds =
				currentCrossClusterReplicationConfigurationHelper.
					getLocalClusterConnectionIds();

			if (localClusterConnectionIds.isEmpty()) {
				return null;
			}

			return localClusterConnectionIds.get(0);
		}

		InetAddress portalInetAddress = localClusterNode.getPortalInetAddress();

		if ((portalInetAddress == null) ||
			(currentCrossClusterReplicationConfigurationHelper == null)) {

			return null;
		}

		Map<String, String> localClusterConnectionConfigurations =
			currentCrossClusterReplicationConfigurationHelper.
				getLocalClusterConnectionIdsMap();

		String localClusterNodeHostName =
			portalInetAddress.getHostName() + StringPool.COLON +
				localClusterNode.getPortalPort();

		return localClusterConnectionConfigurations.get(
			localClusterNodeHostName);
	}

	@Override
	public OpenSearchClient getOpenSearchClient() {
		return getOpenSearchClient(null);
	}

	@Override
	public OpenSearchClient getOpenSearchClient(String connectionId) {
		return getOpenSearchClient(connectionId, false);
	}

	@Override
	public OpenSearchClient getOpenSearchClient(
		String connectionId, boolean preferLocalCluster) {

		OpenSearchConnection openSearchConnection = getOpenSearchConnection(
			connectionId, preferLocalCluster);

		if (openSearchConnection == null) {
			throw new OpenSearchConnectionNotInitializedException(
				_getExceptionMessage(
					"OpenSearch connection not found.", connectionId,
					preferLocalCluster));
		}

		OpenSearchClient openSearchClient =
			openSearchConnection.getOpenSearchClient();

		if (openSearchClient == null) {
			throw new OpenSearchConnectionNotInitializedException(
				_getExceptionMessage(
					"OpenSearch client not found.",
					openSearchConnection.getConnectionId(),
					preferLocalCluster));
		}

		return openSearchClient;
	}

	@Override
	public OpenSearchConnection getOpenSearchConnection() {
		return getOpenSearchConnection(null, false);
	}

	@Override
	public OpenSearchConnection getOpenSearchConnection(
		boolean preferLocalCluster) {

		return getOpenSearchConnection(null, preferLocalCluster);
	}

	@Override
	public OpenSearchConnection getOpenSearchConnection(String connectionId) {
		if (Validator.isBlank(connectionId)) {
			throw new RuntimeException("OpenSearch connection not configured");
		}

		OpenSearchConnection openSearchConnection =
			openSearchConnectionsHolder.getOpenSearchConnection(connectionId);

		if (openSearchConnection == null) {
			OpenSearchConnectionHolder openSearchConnectionHolder =
				_configurationTrackerMap.getService(connectionId);

			if (openSearchConnectionHolder != null) {
				openSearchConnection = openSearchConnectionHolder.get();
			}
		}

		if (openSearchConnection != null) {
			if (_log.isDebugEnabled()) {
				_log.debug("Returning connection with ID: " + connectionId);
			}

			return openSearchConnection;
		}

		throw new OpenSearchConnectionNotInitializedException(
			_getExceptionMessage(
				"OpenSearch connection not found.", connectionId, null));
	}

	@Override
	public Collection<OpenSearchConnection> getOpenSearchConnections() {
		List<OpenSearchConnection> openSearchConnections = new ArrayList<>(
			openSearchConnectionsHolder.getOpenSearchConnections());

		_configurationTrackerMap.forEach(
			(connectionId, openSearchConnectionHolder) -> {
				OpenSearchConnection openSearchConnection =
					openSearchConnectionHolder.get();

				if (openSearchConnection != null) {
					openSearchConnections.add(openSearchConnection);
				}
			});

		return openSearchConnections;
	}

	@Override
	public boolean isCrossClusterReplicationEnabled() {
		CrossClusterReplicationConfigurationHelper
			currentCrossClusterReplicationConfigurationHelper =
				_crossClusterReplicationConfigurationHelperSnapshot.get();

		if (currentCrossClusterReplicationConfigurationHelper == null) {
			return false;
		}

		return currentCrossClusterReplicationConfigurationHelper.
			isCrossClusterReplicationEnabled();
	}

	@Override
	public void removeOpenSearchConnection(String connectionId) {
		if (connectionId == null) {
			return;
		}

		OpenSearchConnection openSearchConnection =
			openSearchConnectionsHolder.getOpenSearchConnection(connectionId);

		if (openSearchConnection == null) {
			OpenSearchConnectionHolder openSearchConnectionHolder =
				_configurationTrackerMap.getService(connectionId);

			if (openSearchConnectionHolder != null) {
				openSearchConnectionHolder.close();

				Collection<OpenSearchConnectionHolder>
					openSearchConnectionHolders =
						_openSearchConnectionHolders.values();

				openSearchConnectionHolders.remove(openSearchConnectionHolder);
			}

			return;
		}

		openSearchConnectionsHolder.removeOpenSearchConnection(connectionId);
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_configurationTrackerMap = _activationScope.add(
			ConfigurationTrackerMapFactory.openSingleValueMap(
				bundleContext,
				(dictionary, emitter) -> {
					String connectionId = _getConnectionId(dictionary);

					if (connectionId != null) {
						emitter.emit(connectionId);
					}
				},
				OpenSearchConnectionConfiguration.class.getName(), null,
				this::_createOpenSearchConnectionHolder));
	}

	@Deactivate
	protected void deactivate() {
		for (OpenSearchConnectionHolder openSearchConnectionHolder :
				_openSearchConnectionHolders.values()) {

			openSearchConnectionHolder.close();
		}

		_openSearchConnectionHolders.clear();

		_activationScope.close();
	}

	protected OpenSearchConnection getOpenSearchConnection(
		String connectionId, boolean preferLocalCluster) {

		if (_log.isDebugEnabled()) {
			_log.debug("Connection requested for ID: " + connectionId);
		}

		if (!Validator.isBlank(connectionId)) {
			if (_log.isDebugEnabled()) {
				_log.debug("Getting connection with ID: " + connectionId);
			}

			return getOpenSearchConnection(connectionId);
		}

		if (preferLocalCluster && isCrossClusterReplicationEnabled()) {
			String localClusterConnectionId = getLocalClusterConnectionId();

			if (localClusterConnectionId != null) {
				if (_log.isDebugEnabled()) {
					_log.debug(
						"Getting local cluster connection with ID: " +
							localClusterConnectionId);
				}

				return getOpenSearchConnection(localClusterConnectionId);
			}
		}

		String remoteClusterConnectionId =
			openSearchConfigurationWrapper.remoteClusterConnectionId();

		if (_log.isDebugEnabled()) {
			_log.debug(
				"Getting remote cluster connection with ID: " +
					remoteClusterConnectionId);
		}

		return getOpenSearchConnection(remoteClusterConnectionId);
	}

	@Reference
	protected OpenSearchConfigurationWrapper openSearchConfigurationWrapper;

	@Reference
	protected OpenSearchConnectionsHolder openSearchConnectionsHolder;

	private OpenSearchConnectionHolder _createOpenSearchConnectionHolder(
		Dictionary<String, ?> dictionary) {

		if (_getConnectionId(dictionary) == null) {
			return null;
		}

		OpenSearchConnectionConfiguration openSearchConnectionConfiguration =
			ConfigurableUtil.createConfigurable(
				OpenSearchConnectionConfiguration.class, dictionary);

		OpenSearchConnection.Builder openSearchConnectionBuilder =
			new OpenSearchConnection.Builder();

		openSearchConnectionBuilder.active(
			openSearchConnectionConfiguration.active()
		).authenticationEnabled(
			openSearchConnectionConfiguration.authenticationEnabled()
		).compressionEnabled(
			openSearchConnectionConfiguration.compressionEnabled()
		).connectionId(
			openSearchConnectionConfiguration.connectionId()
		).httpSSLEnabled(
			openSearchConnectionConfiguration.httpSSLEnabled()
		).maxConnections(
			openSearchConnectionConfiguration.maxConnections()
		).maxConnectionsPerRoute(
			openSearchConnectionConfiguration.maxConnectionsPerRoute()
		).networkHostAddresses(
			openSearchConnectionConfiguration.networkHostAddresses()
		).password(
			_secretResolver.resolve(
				CompanyConstants.SYSTEM,
				SecretContext.fromConfiguration("password", dictionary),
				openSearchConnectionConfiguration.password())
		).proxyConfig(
			_createProxyConfig(dictionary, openSearchConnectionConfiguration)
		).truststorePassword(
			_secretResolver.resolve(
				CompanyConstants.SYSTEM,
				SecretContext.fromConfiguration(
					"truststorePassword", dictionary),
				openSearchConnectionConfiguration.truststorePassword())
		).truststorePath(
			openSearchConnectionConfiguration.truststorePath()
		).truststoreType(
			openSearchConnectionConfiguration.truststoreType()
		).userName(
			openSearchConnectionConfiguration.username()
		);

		OpenSearchConnectionHolder openSearchConnectionHolder =
			new OpenSearchConnectionHolder(openSearchConnectionBuilder.build());

		OpenSearchConnectionHolder previousOpenSearchConnectionHolder =
			_openSearchConnectionHolders.put(
				(String)dictionary.get(Constants.SERVICE_PID),
				openSearchConnectionHolder);

		if (previousOpenSearchConnectionHolder != null) {
			previousOpenSearchConnectionHolder.close();
		}

		return openSearchConnectionHolder;
	}

	private ProxyConfig _createProxyConfig(
		Dictionary<String, ?> dictionary,
		OpenSearchConnectionConfiguration openSearchConnectionConfiguration) {

		ProxyConfig.Builder proxyConfigBuilder = ProxyConfig.builder(_http);

		return proxyConfigBuilder.host(
			openSearchConnectionConfiguration.proxyHost()
		).networkAddresses(
			openSearchConnectionConfiguration.networkHostAddresses()
		).password(
			_secretResolver.resolve(
				CompanyConstants.SYSTEM,
				SecretContext.fromConfiguration("proxyPassword", dictionary),
				openSearchConnectionConfiguration.proxyPassword())
		).port(
			openSearchConnectionConfiguration.proxyPort()
		).userName(
			openSearchConnectionConfiguration.proxyUserName()
		).build();
	}

	private String _getConnectionId(Dictionary<String, ?> dictionary) {
		OpenSearchConnectionConfiguration openSearchConnectionConfiguration =
			ConfigurableUtil.createConfigurable(
				OpenSearchConnectionConfiguration.class, dictionary);

		String connectionId = openSearchConnectionConfiguration.connectionId();

		if (Validator.isBlank(connectionId)) {
			return null;
		}

		return connectionId;
	}

	private String _getExceptionMessage(
		String message, String connectionId, Boolean preferLocalCluster) {

		return StringBundler.concat(
			message, " Connection ID: ", connectionId,
			", Prefer Local Cluster: ", preferLocalCluster,
			", Cross-Cluster Replication Enabled: ",
			isCrossClusterReplicationEnabled(), ". Enable INFO logs on ",
			OpenSearchConnectionManager.class, " for more information");
	}

	private static final Log _log = LogFactoryUtil.getLog(
		OpenSearchConnectionManagerImpl.class);

	private static final Snapshot<CrossClusterReplicationConfigurationHelper>
		_crossClusterReplicationConfigurationHelperSnapshot = new Snapshot<>(
			OpenSearchConnectionManagerImpl.class,
			CrossClusterReplicationConfigurationHelper.class, null, true);

	private final ActivationScope _activationScope = new ActivationScope();

	@Reference
	private ClusterExecutor _clusterExecutor;

	private ConfigurationTrackerMap<String, OpenSearchConnectionHolder>
		_configurationTrackerMap;

	@Reference
	private Http _http;

	private final Map<String, OpenSearchConnectionHolder>
		_openSearchConnectionHolders = new ConcurrentHashMap<>();

	@Reference
	private SecretResolver _secretResolver;

	private static class OpenSearchConnectionHolder
		implements Supplier<OpenSearchConnection> {

		public void close() {
			_closed = true;

			_dclSingleton.destroy(OpenSearchConnection::close);
		}

		@Override
		public OpenSearchConnection get() {
			return _dclSingleton.getSingleton(this::_connect);
		}

		private OpenSearchConnectionHolder(
			OpenSearchConnection openSearchConnection) {

			_openSearchConnection = openSearchConnection;
		}

		private OpenSearchConnection _connect() {
			if (_closed) {
				return null;
			}

			if (_openSearchConnection.isActive()) {
				_openSearchConnection.connect();
			}

			return _openSearchConnection;
		}

		private volatile boolean _closed;
		private final DCLSingleton<OpenSearchConnection> _dclSingleton =
			new DCLSingleton<>();
		private final OpenSearchConnection _openSearchConnection;

	}

}