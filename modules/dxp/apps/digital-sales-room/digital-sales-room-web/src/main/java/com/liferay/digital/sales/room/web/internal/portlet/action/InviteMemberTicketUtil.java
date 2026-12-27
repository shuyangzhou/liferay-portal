/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.sales.room.web.internal.portlet.action;

import com.liferay.digital.sales.room.constants.DSRTicketConstants;
import com.liferay.portal.kernel.model.Ticket;
import com.liferay.portal.kernel.service.TicketLocalService;
import com.liferay.portal.kernel.util.Validator;

/**
 * @author Shuyang Zhou
 */
public class InviteMemberTicketUtil {

	public static Ticket fetchTicket(
		String ticketKey, TicketLocalService ticketLocalService) {

		if (Validator.isNull(ticketKey)) {
			return null;
		}

		Ticket ticket = ticketLocalService.fetchTicket(ticketKey);

		if ((ticket == null) ||
			(ticket.getType() != DSRTicketConstants.TYPE_INVITE_MEMBER)) {

			return null;
		}

		if (!ticket.isExpired()) {
			return ticket;
		}

		ticketLocalService.deleteTicket(ticket);

		return null;
	}

}