/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {fireEvent, render, screen} from '@testing-library/react';
import {fetch} from 'frontend-js-web';
import React from 'react';

import ListTypeDefinitionsAutocomplete from '../../src/main/resources/META-INF/resources/js/ListTypeDefinitionsAutocomplete';

jest.mock('frontend-js-web', () => ({
	fetch: jest.fn(),
}));

const LIST_TYPE_DEFINITIONS = Array.from({length: 21}, (_, index) => ({
	externalReferenceCode: `ERC${index}`,
	id: index,
	name: `Name${index}`,
	name_i18n: {'en-US': `Name${index}`},
}));

describe('ListTypeDefinitionsAutocomplete', () => {
	afterAll(() => {
		delete window.ResizeObserver;
	});

	beforeAll(() => {
		window.ResizeObserver = jest.fn().mockImplementation(() => ({
			disconnect: jest.fn(),
			observe: jest.fn(),
			unobserve: jest.fn(),
		}));
	});

	const renderComponent = async (listTypeDefinitions) => {
		fetch.mockImplementation((url) => {
			const {searchParams} = new URL(url, 'http://localhost');

			return Promise.resolve({
				json: () =>
					Promise.resolve({
						items:
							searchParams.get('pageSize') === '-1'
								? listTypeDefinitions
								: listTypeDefinitions.slice(0, 20),
					}),
			});
		});

		render(<ListTypeDefinitionsAutocomplete namespace="namespace" />);

		const input = screen.getByRole('combobox');

		fireEvent.focus(input);

		await screen.findAllByRole('option');

		return input;
	};

	it('offers more picklists than the default page of the API', async () => {
		const input = await renderComponent(LIST_TYPE_DEFINITIONS);

		fireEvent.change(input, {target: {value: 'Name20'}});

		expect(
			screen.getByRole('option', {name: 'Name20 - ERC20'})
		).toBeInTheDocument();
	});

	it('offers a picklist without a name in the language of the page', async () => {
		const input = await renderComponent([
			{
				externalReferenceCode: 'ERC',
				id: 1,
				name: 'Farben',
				name_i18n: {'de-DE': 'Farben'},
			},
			LIST_TYPE_DEFINITIONS[0],
		]);

		expect(
			screen.getByRole('option', {name: 'Farben - ERC'})
		).toBeInTheDocument();

		fireEvent.change(input, {target: {value: 'Name0'}});

		expect(
			screen.getByRole('option', {name: 'Name0 - ERC0'})
		).toBeInTheDocument();
		expect(
			screen.queryByRole('option', {name: 'Farben - ERC'})
		).not.toBeInTheDocument();
	});
});
