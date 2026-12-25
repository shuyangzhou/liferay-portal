/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.runtime.internal.notification;

import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.messaging.Message;
import com.liferay.portal.kernel.messaging.MessageBus;
import com.liferay.portal.kernel.model.UserNotificationDeliveryConstants;
import com.liferay.portal.workflow.kaleo.definition.NotificationReceptionType;
import com.liferay.portal.workflow.kaleo.runtime.ExecutionContext;
import com.liferay.portal.workflow.kaleo.runtime.internal.util.NotificationMessageUtil;
import com.liferay.portal.workflow.kaleo.runtime.notification.BaseNotificationSender;
import com.liferay.portal.workflow.kaleo.runtime.notification.NotificationRecipient;
import com.liferay.portal.workflow.kaleo.runtime.notification.NotificationSender;
import com.liferay.push.notifications.constants.PushNotificationsConstants;
import com.liferay.push.notifications.constants.PushNotificationsDestinationNames;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Marcellus Tavares
 */
@Component(
	property = "fromName=Liferay Portal Workflow Notifications",
	service = NotificationSender.class
)
public class PushNotificationMessageSender
	extends BaseNotificationSender implements NotificationSender {

	@Override
	public String getNotificationType() {
		return "push-notification";
	}

	@Activate
	protected void activate(Map<String, Object> properties) {
		_fromName = (String)properties.get("fromName");
	}

	@Override
	protected void doSendNotification(
			Map<NotificationReceptionType, Set<NotificationRecipient>>
				notificationRecipientsMap,
			String defaultSubject, String notificationMessage,
			ExecutionContext executionContext)
		throws Exception {

		Set<NotificationRecipient> deliverableNotificationRecipients =
			new HashSet<>();

		for (Set<NotificationRecipient> notificationRecipients :
				notificationRecipientsMap.values()) {

			deliverableNotificationRecipients.addAll(
				getDeliverableNotificationRecipients(
					notificationRecipients,
					UserNotificationDeliveryConstants.TYPE_PUSH));
		}

		Message message = _createMessage(
			executionContext, notificationMessage,
			deliverableNotificationRecipients);

		messageBus.sendMessage(
			PushNotificationsDestinationNames.PUSH_NOTIFICATION, message);
	}

	@Reference
	protected MessageBus messageBus;

	private Message _createMessage(
			ExecutionContext executionContext, String notificationMessage,
			Set<NotificationRecipient> notificationRecipients)
		throws Exception {

		Message message = new Message();

		JSONObject payloadJSONObject = _createPayloadJSONObject(
			executionContext, notificationMessage, notificationRecipients);

		message.setPayload(payloadJSONObject);

		return message;
	}

	private JSONObject _createPayloadJSONObject(
			ExecutionContext executionContext, String notificationMessage,
			Set<NotificationRecipient> notificationRecipients)
		throws Exception {

		JSONObject jsonObject = NotificationMessageUtil.createMessageJSONObject(
			executionContext, notificationMessage);

		jsonObject.put(
			PushNotificationsConstants.KEY_BODY, notificationMessage
		).put(
			PushNotificationsConstants.KEY_FROM, _fromName
		).put(
			PushNotificationsConstants.KEY_TO_USER_IDS,
			JSONUtil.toJSONArray(
				notificationRecipients, NotificationRecipient::getUserId)
		);

		return jsonObject;
	}

	private String _fromName;

}