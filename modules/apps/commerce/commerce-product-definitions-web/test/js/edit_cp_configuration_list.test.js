/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import editCPConfigurationList from '../../src/main/resources/META-INF/resources/js/edit_cp_configuration_list';

jest.mock('commerce-frontend-js', () => ({
	fetchParams: {},
}));

describe('edit_cp_configuration_list', () => {
	beforeEach(() => {
		Liferay.Util.fetch = jest.fn().mockResolvedValue({ok: true});

		Liferay.provide = (object, name, method) => {
			object[name] = method;
		};
	});

	it.each([
		['America/Los_Angeles', '2026-03-08 01:30', '2026-03-08T09:30:00Z'],
		['America/Los_Angeles', '2026-03-08 03:30', '2026-03-08T10:30:00Z'],
		['Asia/Kolkata', '2026-01-15 12:00', '2026-01-15T06:30:00Z'],
		['Europe/Berlin', '2026-03-29 01:30', '2026-03-29T00:30:00Z'],
		['Europe/Berlin', '2026-03-29 03:30', '2026-03-29T01:30:00Z'],
		['UTC', '2026-07-01 09:05', '2026-07-01T09:05:00Z'],
	])('saves the %s time %s as %s', (timeZone, dateTime, expectedDate) => {
		Liferay.ThemeDisplay.getTimeZone = () => timeZone;

		const [year, month, day, hour, minute] = dateTime.split(/\D/);

		document.body.innerHTML = `
			<form>
				<input name="nsdisplayDateAmPm" value="${Math.floor(hour / 12)}" />
				<input name="nsdisplayDateDay" value="${day}" />
				<input name="nsdisplayDateHour" value="${hour % 12}" />
				<input name="nsdisplayDateMinute" value="${minute}" />
				<input name="nsdisplayDateMonth" value="${month - 1}" />
				<input name="nsdisplayDateYear" value="${year}" />
			</form>
		`;

		editCPConfigurationList({cpConfigurationListId: 1, namespace: 'ns'});

		window.nssaveCPConfigurationList(
			new Event('submit'),
			document.querySelector('form')
		);

		const {displayDate, expirationDate} = JSON.parse(
			Liferay.Util.fetch.mock.lastCall[1].body
		);

		expect(new Date(displayDate)).toEqual(new Date(expectedDate));
		expect(expirationDate).toBeNull();
	});
});
