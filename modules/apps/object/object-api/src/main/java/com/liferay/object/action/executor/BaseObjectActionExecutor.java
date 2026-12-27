/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.action.executor;

import com.liferay.object.constants.ObjectActionConstants;
import com.liferay.object.service.ObjectActionLocalServiceUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.transaction.TransactionCallbackUtil;
import com.liferay.portal.kernel.util.UnicodeProperties;

/**
 * @author Guilherme Camacho
 */
public abstract class BaseObjectActionExecutor implements ObjectActionExecutor {

	@Override
	public void execute(
			long companyId, long objectActionId,
			UnicodeProperties parametersUnicodeProperties,
			JSONObject payloadJSONObject, long userId)
		throws Exception {

		TransactionCallbackUtil.registerCommitCallback(
			() -> {
				try {
					doExecute(
						companyId, objectActionId, parametersUnicodeProperties,
						payloadJSONObject, userId);
				}
				catch (Exception exception) {
					_updateStatus(
						objectActionId, ObjectActionConstants.STATUS_FAILED);

					throw exception;
				}

				if (!isAsync()) {
					_updateStatus(
						objectActionId, ObjectActionConstants.STATUS_SUCCESS);
				}

				return null;
			});
	}

	protected abstract void doExecute(
			long companyId, long objectActionId,
			UnicodeProperties parametersUnicodeProperties,
			JSONObject payloadJSONObject, long userId)
		throws Exception;

	protected boolean isAsync() {
		return false;
	}

	private void _updateStatus(long objectActionId, int status) {
		try {
			ObjectActionLocalServiceUtil.updateStatus(objectActionId, status);
		}
		catch (Exception exception) {
			_log.error(
				"Unable to update the status of object action " +
					objectActionId,
				exception);
		}
	}

	private static final Log _log = LogFactoryUtil.getLog(
		BaseObjectActionExecutor.class);

}