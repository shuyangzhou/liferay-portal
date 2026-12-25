/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {dateUtils} from 'frontend-js-web';

import {RangeSelectors} from '../components/RangeSelectorsDropdown';

export function toUnix(str: string) {
	return new Date(str).getTime();
}

export function formatDate(date: Date, rangeSelector: RangeSelectors) {
	if (rangeSelector === RangeSelectors.Last24Hours) {
		return dateUtils.format(date, 'MMM d, h a');
	}

	return dateUtils.format(date, 'yyyy MMM d');
}

export function getDateRange(rangeSelector: RangeSelectors, date = new Date()) {
	function getDate(value: number) {
		return new Date(new Date(date).setDate(date.getDate() - value));
	}

	const days = Number(rangeSelector);

	const startDate = getDate(Math.max(days, 1));
	const endDate = getDate(Math.min(days, 1));

	return {endDate, startDate};
}
