/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dispatch.internal.messaging;

import com.liferay.dispatch.constants.DispatchConstants;
import com.liferay.dispatch.executor.DispatchTaskClusterMode;
import com.liferay.dispatch.executor.DispatchTaskExecutor;
import com.liferay.dispatch.executor.DispatchTaskExecutorRegistry;
import com.liferay.dispatch.executor.DispatchTaskStatus;
import com.liferay.dispatch.model.DispatchLog;
import com.liferay.dispatch.model.DispatchTrigger;
import com.liferay.dispatch.service.DispatchLogLocalService;
import com.liferay.dispatch.service.DispatchTriggerLocalService;
import com.liferay.portal.kernel.cluster.ClusterExecutor;
import com.liferay.portal.kernel.cluster.ClusterNodeResponse;
import com.liferay.portal.kernel.cluster.ClusterNodeResponses;
import com.liferay.portal.kernel.cluster.ClusterRequest;
import com.liferay.portal.kernel.cluster.FutureClusterResponses;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.messaging.BaseMessageListener;
import com.liferay.portal.kernel.messaging.Message;
import com.liferay.portal.kernel.messaging.MessageListener;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.MethodHandler;
import com.liferay.portal.kernel.util.MethodKey;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.PropsUtil;

import java.util.Date;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Matija Petanjek
 */
@Component(
	property = "destination.name=" + DispatchConstants.EXECUTOR_DESTINATION_NAME,
	service = MessageListener.class
)
public class DispatchMessageListener extends BaseMessageListener {

	@Override
	public void doReceive(Message message) throws Exception {
		String payload = (String)message.getPayload();

		JSONObject jsonObject = _jsonFactory.createJSONObject(payload);

		long dispatchTriggerId = jsonObject.getLong("dispatchTriggerId");

		DispatchTrigger dispatchTrigger =
			_dispatchTriggerLocalService.fetchDispatchTrigger(
				dispatchTriggerId);

		if (dispatchTrigger == null) {
			return;
		}

		if (!dispatchTrigger.isOverlapAllowed() &&
			_isInProgress(dispatchTrigger)) {

			Date date = new Date();

			_dispatchLogLocalService.addDispatchLog(
				dispatchTrigger.getUserId(),
				dispatchTrigger.getDispatchTriggerId(), date,
				"Only one instance in progress is allowed", null, date,
				DispatchTaskStatus.CANCELED);

			return;
		}

		_execute(dispatchTrigger);
	}

	private static boolean _isRunning(long dispatchTriggerId) {
		return _runningDispatchTriggerIds.contains(dispatchTriggerId);
	}

	private void _execute(DispatchTrigger dispatchTrigger) throws Exception {
		DispatchTaskExecutor dispatchTaskExecutor =
			_dispatchTaskExecutorRegistry.fetchDispatchTaskExecutor(
				dispatchTrigger.getDispatchTaskExecutorType());

		if (dispatchTaskExecutor != null) {
			long dispatchTriggerId = dispatchTrigger.getDispatchTriggerId();

			_runningDispatchTriggerIds.add(dispatchTriggerId);

			try {
				dispatchTaskExecutor.execute(dispatchTriggerId);
			}
			finally {
				_runningDispatchTriggerIds.remove(dispatchTriggerId);
			}

			return;
		}

		String message =
			"Unable to find dispatch task executor of type " +
				dispatchTrigger.getDispatchTaskExecutorType();

		if (_log.isWarnEnabled()) {
			_log.warn(message);
		}

		Date date = new Date();

		_dispatchLogLocalService.addDispatchLog(
			dispatchTrigger.getUserId(), dispatchTrigger.getDispatchTriggerId(),
			date, message, null, date, DispatchTaskStatus.CANCELED);
	}

	private boolean _isInProgress(DispatchTrigger dispatchTrigger)
		throws Exception {

		DispatchTaskClusterMode dispatchTaskClusterMode =
			DispatchTaskClusterMode.valueOf(
				dispatchTrigger.getDispatchTaskClusterMode());

		long dispatchTriggerId = dispatchTrigger.getDispatchTriggerId();

		if (dispatchTaskClusterMode == DispatchTaskClusterMode.ALL_NODES) {
			return _isRunning(dispatchTriggerId);
		}

		DispatchLog dispatchLog =
			_dispatchLogLocalService.fetchLatestDispatchLog(
				dispatchTriggerId, DispatchTaskStatus.IN_PROGRESS);

		if (dispatchLog == null) {
			return false;
		}

		if (_isRunning(dispatchTriggerId) ||
			_isRunningOnOtherNode(dispatchTriggerId)) {

			return true;
		}

		_updateStaleDispatchLog(dispatchLog.getDispatchLogId());

		return false;
	}

	private boolean _isRunningOnOtherNode(long dispatchTriggerId)
		throws Exception {

		if (!_clusterExecutor.isEnabled()) {
			return false;
		}

		FutureClusterResponses futureClusterResponses =
			_clusterExecutor.execute(
				ClusterRequest.createMulticastRequest(
					new MethodHandler(_isRunningMethodKey, dispatchTriggerId),
					true));

		ClusterNodeResponses clusterNodeResponses = futureClusterResponses.get(
			_CALL_MASTER_TIMEOUT, TimeUnit.SECONDS);

		for (ClusterNodeResponse clusterNodeResponse :
				clusterNodeResponses.getClusterResponses()) {

			if (GetterUtil.getBoolean(clusterNodeResponse.getResult())) {
				return true;
			}
		}

		return false;
	}

	private void _updateStaleDispatchLog(long dispatchLogId) throws Exception {
		DispatchLog dispatchLog = _dispatchLogLocalService.getDispatchLog(
			dispatchLogId);

		if (DispatchTaskStatus.valueOf(dispatchLog.getStatus()) !=
				DispatchTaskStatus.IN_PROGRESS) {

			return;
		}

		_dispatchLogLocalService.updateDispatchLog(
			dispatchLogId, new Date(),
			"The task ended without reporting a result",
			dispatchLog.getOutput(), DispatchTaskStatus.FAILED);
	}

	private static final long _CALL_MASTER_TIMEOUT = GetterUtil.getLong(
		PropsUtil.get(PropsKeys.CLUSTERABLE_ADVICE_CALL_MASTER_TIMEOUT));

	private static final Log _log = LogFactoryUtil.getLog(
		DispatchMessageListener.class);

	private static final MethodKey _isRunningMethodKey = new MethodKey(
		DispatchMessageListener.class, "_isRunning", long.class);
	private static final Queue<Long> _runningDispatchTriggerIds =
		new ConcurrentLinkedQueue<>();

	@Reference
	private ClusterExecutor _clusterExecutor;

	@Reference
	private DispatchLogLocalService _dispatchLogLocalService;

	@Reference
	private DispatchTaskExecutorRegistry _dispatchTaskExecutorRegistry;

	@Reference
	private DispatchTriggerLocalService _dispatchTriggerLocalService;

	@Reference
	private JSONFactory _jsonFactory;

}