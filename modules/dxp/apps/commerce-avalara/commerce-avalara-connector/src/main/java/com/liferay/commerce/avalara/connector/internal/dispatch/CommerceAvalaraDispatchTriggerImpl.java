/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.avalara.connector.internal.dispatch;

import com.liferay.commerce.avalara.connector.dispatch.CommerceAvalaraDispatchTrigger;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.tax.model.CommerceTaxMethod;
import com.liferay.dispatch.constants.DispatchConstants;
import com.liferay.dispatch.executor.DispatchTaskClusterMode;
import com.liferay.dispatch.model.DispatchLog;
import com.liferay.dispatch.model.DispatchTrigger;
import com.liferay.dispatch.service.DispatchLogLocalService;
import com.liferay.dispatch.service.DispatchTriggerLocalService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.messaging.Message;
import com.liferay.portal.kernel.messaging.MessageBus;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Katie Nesterovich
 */
@Component(service = CommerceAvalaraDispatchTrigger.class)
public class CommerceAvalaraDispatchTriggerImpl
	implements CommerceAvalaraDispatchTrigger {

	@Override
	public DispatchTrigger addDispatchTrigger(
		CommerceTaxMethod commerceTaxMethod) {

		DispatchTrigger dispatchTrigger = null;

		try {
			dispatchTrigger = _dispatchTriggerLocalService.addDispatchTrigger(
				null, commerceTaxMethod.getUserId(),
				commerceTaxMethod.getEngineKey(),
				UnicodePropertiesBuilder.create(
					true
				).setProperty(
					"groupId", String.valueOf(commerceTaxMethod.getGroupId())
				).build(),
				_getTriggerName(commerceTaxMethod), Boolean.FALSE);

			dispatchTrigger = _updateDispatchTrigger(
				commerceTaxMethod.isActive(), "0 0 0 1 * ?", dispatchTrigger);
		}
		catch (PortalException portalException) {
			_log.error(
				"Unable to add dispatch trigger for " + commerceTaxMethod,
				portalException);
		}

		return dispatchTrigger;
	}

	@Override
	public void deleteDispatchTrigger(CommerceTaxMethod commerceTaxMethod) {
		try {
			DispatchTrigger dispatchTrigger = _getDispatchTrigger(
				commerceTaxMethod);

			if (dispatchTrigger != null) {
				_dispatchTriggerLocalService.deleteDispatchTrigger(
					dispatchTrigger.getDispatchTriggerId());
			}
		}
		catch (PortalException portalException) {
			_log.error(
				"Unable not delete dispatch trigger for " + commerceTaxMethod,
				portalException);
		}
	}

	@Override
	public DispatchLog getLatestDispatchLog(
		CommerceTaxMethod commerceTaxMethod) {

		DispatchTrigger dispatchTrigger = _getDispatchTrigger(
			commerceTaxMethod);

		if (dispatchTrigger == null) {
			return null;
		}

		return _dispatchLogLocalService.fetchLatestDispatchLog(
			dispatchTrigger.getDispatchTriggerId());
	}

	@Override
	public boolean isJobPreviouslyRun(CommerceTaxMethod commerceTaxMethod) {
		DispatchTrigger dispatchTrigger = _getDispatchTrigger(
			commerceTaxMethod);

		if (dispatchTrigger == null) {
			return false;
		}

		int dispatchLogsCount = _dispatchLogLocalService.getDispatchLogsCount(
			dispatchTrigger.getDispatchTriggerId());

		if (dispatchLogsCount > 0) {
			return true;
		}

		return false;
	}

	@Override
	public void runJob(CommerceTaxMethod commerceTaxMethod) {
		DispatchTrigger dispatchTrigger = _getDispatchTrigger(
			commerceTaxMethod);

		if (dispatchTrigger == null) {
			dispatchTrigger = addDispatchTrigger(commerceTaxMethod);
		}

		_sendMessage(dispatchTrigger.getDispatchTriggerId());
	}

	@Override
	public DispatchTrigger updateDispatchTrigger(
		CommerceTaxMethod commerceTaxMethod) {

		DispatchTrigger dispatchTrigger = _getDispatchTrigger(
			commerceTaxMethod);

		if ((dispatchTrigger == null) ||
			((dispatchTrigger.getStartDate() != null) &&
			 (dispatchTrigger.isActive() == commerceTaxMethod.isActive()))) {

			return dispatchTrigger;
		}

		try {
			return _updateDispatchTrigger(
				commerceTaxMethod.isActive(),
				dispatchTrigger.getCronExpression(), dispatchTrigger);
		}
		catch (PortalException portalException) {
			_log.error(
				"Unable to update dispatch trigger for " + commerceTaxMethod,
				portalException);
		}

		return dispatchTrigger;
	}

	private CommerceChannel _getAssociatedCommerceChannel(
		CommerceTaxMethod commerceTaxMethod) {

		CommerceChannel commerceChannel = null;

		try {
			commerceChannel =
				_commerceChannelLocalService.getCommerceChannelByGroupId(
					commerceTaxMethod.getGroupId());
		}
		catch (PortalException portalException) {
			_log.error("Could not get commerce channel", portalException);
		}

		return commerceChannel;
	}

	private DispatchTrigger _getDispatchTrigger(
		CommerceTaxMethod commerceTaxMethod) {

		return _dispatchTriggerLocalService.fetchDispatchTrigger(
			commerceTaxMethod.getCompanyId(),
			_getTriggerName(commerceTaxMethod));
	}

	private String _getTriggerName(CommerceTaxMethod commerceTaxMethod) {
		CommerceChannel commerceChannel = _getAssociatedCommerceChannel(
			commerceTaxMethod);

		return "avalara-" + commerceChannel.getCommerceChannelId();
	}

	private void _sendMessage(long dispatchTriggerId) {
		Message message = new Message();

		message.setPayload(
			JSONUtil.put(
				"dispatchTriggerId", dispatchTriggerId
			).toString());

		_messageBus.sendMessage(
			DispatchConstants.EXECUTOR_DESTINATION_NAME, message);
	}

	private DispatchTrigger _updateDispatchTrigger(
			boolean active, String cronExpression,
			DispatchTrigger dispatchTrigger)
		throws PortalException {

		LocalDateTime localDateTime = LocalDateTime.now(ZoneOffset.UTC);

		return _dispatchTriggerLocalService.updateDispatchTrigger(
			dispatchTrigger.getDispatchTriggerId(), active, cronExpression,
			DispatchTaskClusterMode.SINGLE_NODE_PERSISTED, 0, 0, 0, 0, 0, true,
			false, localDateTime.getMonthValue() - 1,
			localDateTime.getDayOfMonth(), localDateTime.getYear(),
			localDateTime.getHour(), localDateTime.getMinute(), "UTC");
	}

	private static final Log _log = LogFactoryUtil.getLog(
		CommerceAvalaraDispatchTriggerImpl.class);

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference
	private DispatchLogLocalService _dispatchLogLocalService;

	@Reference
	private DispatchTriggerLocalService _dispatchTriggerLocalService;

	@Reference
	private MessageBus _messageBus;

}