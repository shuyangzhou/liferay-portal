/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.admin.web.internal.portlet.action.util;

import com.liferay.account.constants.AccountTicketConstants;
import com.liferay.portal.kernel.model.Ticket;
import com.liferay.portal.kernel.model.TicketConstants;
import com.liferay.portal.kernel.service.TicketLocalService;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;

import jakarta.portlet.PortletRequest;

/**
 * @author Pei-Jung Lan
 */
public class TicketUtil {

	public static Ticket getTicket(
		PortletRequest portletRequest, TicketLocalService ticketLocalService) {

		String ticketKey = ParamUtil.getString(portletRequest, "ticketKey");

		if (Validator.isNull(ticketKey)) {
			return null;
		}

		Ticket ticket = ticketLocalService.fetchTicket(ticketKey);

		if (ticket == null) {
			return null;
		}

		int ticketType = ticket.getType();

		if ((ticketType != AccountTicketConstants.TYPE_USER_INVITATION) &&
			(ticketType != TicketConstants.TYPE_INVITE_COLLABORATOR)) {

			return null;
		}

		if (!ticket.isExpired()) {
			return ticket;
		}

		ticketLocalService.deleteTicket(ticket);

		return null;
	}

}