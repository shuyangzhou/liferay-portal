/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.calendar.internal.change.tracking.spi.listener;

import com.liferay.calendar.model.CalendarBooking;
import com.liferay.calendar.service.CalendarBookingLocalService;
import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.change.tracking.util.CTPreviewURLUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Portal;

import java.util.Locale;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = CTEventListener.class)
public class CalendarBookingCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) {
		for (CTEntry ctEntry :
				_ctEntryLocalService.getCTEntries(
					ctCollectionId,
					_portal.getClassNameId(CalendarBooking.class.getName()))) {

			CalendarBooking calendarBooking =
				_calendarBookingLocalService.fetchCalendarBooking(
					ctEntry.getModelClassPK());

			if (calendarBooking == null) {
				continue;
			}

			Map<Locale, String> descriptionMap =
				calendarBooking.getDescriptionMap();

			descriptionMap.replaceAll(
				(locale, description) ->
					CTPreviewURLUtil.removePreviewCTCollectionId(
						ctCollectionId, description));

			if (descriptionMap.equals(calendarBooking.getDescriptionMap())) {
				continue;
			}

			calendarBooking.setModifiedDate(calendarBooking.getModifiedDate());
			calendarBooking.setDescriptionMap(
				descriptionMap,
				LocaleUtil.fromLanguageId(
					calendarBooking.getDefaultLanguageId()));

			_calendarBookingLocalService.updateCalendarBooking(calendarBooking);
		}
	}

	@Reference
	private CalendarBookingLocalService _calendarBookingLocalService;

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private Portal _portal;

}