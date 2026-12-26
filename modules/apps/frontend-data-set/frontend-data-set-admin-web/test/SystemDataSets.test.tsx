/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {ClayIconSpriteContext} from '@clayui/icon';
import {FrontendDataSet} from '@liferay/frontend-data-set-web';
import {act, render, screen, waitFor} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import {openModal, openToast} from 'frontend-js-components-web';
import fetch from 'jest-fetch-mock';
import React from 'react';

import '@testing-library/jest-dom';

import SystemDataSets from '../src/main/resources/META-INF/resources/js/SystemDataSets';

jest.mock('@liferay/frontend-data-set-web', () => ({
	FrontendDataSet: jest.fn(),
}));

jest.mock('frontend-js-components-web', () => ({
	openModal: jest.fn(),
	openToast: jest.fn(),
}));

const DATA_SET = {
	actions: {
		delete: {href: '/data-sets/1', method: 'DELETE'},
		update: {href: '/data-sets/1', method: 'PATCH'},
	},
	active: true,
	externalReferenceCode: 'test-data-set-erc',
	id: '1',
};

const getLastArgument = (mock: any) => mock.mock.lastCall[0];

const waitForToast = (type: string) =>
	waitFor(() =>
		expect(openToast).toHaveBeenLastCalledWith(
			expect.objectContaining({type})
		)
	);

describe('SystemDataSets', () => {
	const loadData = jest.fn();

	beforeEach(() => {
		jest.clearAllMocks();

		fetch.resetMocks();

		(FrontendDataSet as jest.Mock).mockImplementation(
			({customDataRenderers}) =>
				customDataRenderers?.toggleRenderer({
					itemData: DATA_SET,
					onItemsChange: jest.fn(),
				}) || null
		);

		render(
			<SystemDataSets
				editDataSetURL="http://localhost/edit"
				importSystemDataSetURL="http://localhost/import"
				importedSystemFDSEntriesDataProviderURL="/entries"
				namespace="testNamespace_"
				systemDataSets={[]}
			/>
		);
	});

	it('shows an error when the server refuses to delete a data set', async () => {
		fetch.mockResponse('', {status: 500});

		getLastArgument(FrontendDataSet).itemsActions[1].onClick({
			itemData: DATA_SET,
			loadData,
		});

		getLastArgument(openModal).buttons[1].onClick({
			processClose: jest.fn(),
		});

		await waitForToast('danger');

		expect(loadData).not.toHaveBeenCalled();
	});

	it('creates a customization only once', async () => {
		let refuse: Function = () => {};

		fetch.mockResponse(
			() =>
				new Promise((resolve) => {
					refuse = () => resolve({status: 500});
				})
		);

		getLastArgument(FrontendDataSet).creationMenu.primaryItems[0].onClick({
			loadData,
		});

		render(
			<ClayIconSpriteContext.Provider value="/spritemap.svg">
				{getLastArgument(openModal).contentComponent({})}
			</ClayIconSpriteContext.Provider>
		);

		const createButton = screen.getByRole('button', {name: 'create'});

		expect(createButton).toBeDisabled();

		act(() =>
			getLastArgument(FrontendDataSet).onSelectedItemsChange([
				{name: 'test-data-set'},
			])
		);

		await userEvent.click(createButton);
		await userEvent.click(createButton);

		expect(fetch).toHaveBeenCalledTimes(1);

		refuse();

		await waitForToast('danger');

		await waitFor(() => expect(createButton).toBeEnabled());
	});

	it('unlocks the switches when the server refuses a change', async () => {
		fetch.mockResponse('', {status: 500});

		await userEvent.click(screen.getByRole('switch'));

		await waitForToast('danger');

		expect(screen.getByRole('switch')).toBeEnabled();
	});
});
