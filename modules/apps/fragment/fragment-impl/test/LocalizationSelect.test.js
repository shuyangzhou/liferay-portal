/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {fireEvent, render, screen, waitFor} from '@testing-library/react';

import '@testing-library/jest-dom';
import React from 'react';

import {LocalizationSelect} from '../src/main/resources/META-INF/resources/js/api/LocalizationSelect';

const locales = [
	{
		displayName: 'English (United States)',
		id: 'en_US',
		label: 'en-US',
		symbol: 'us-us',
	},
	{
		displayName: 'Español (España)',
		id: 'es_ES',
		label: 'es-ES',
		symbol: 'es-es',
	},
];

describe('LocalizationSelect', () => {
	it('renders with default props', () => {
		render(
			<LocalizationSelect
				defaultLanguageId="en_US"
				editMode={false}
				hideLanguageLabel={false}
				locales={locales}
			/>
		);

		expect(screen.getByText('en-US')).toBeInTheDocument();
	});

	it('renders with current language', () => {
		const themeDisplay = window.Liferay.ThemeDisplay;

		try {
			window.Liferay.ThemeDisplay = {
				...window.Liferay.ThemeDisplay,
				getLanguageId: jest.fn(() => 'es_ES'),
			};

			render(
				<LocalizationSelect
					defaultLanguageId="en_US"
					editMode={false}
					hideLanguageLabel={false}
					locales={locales}
				/>
			);

			expect(screen.getByText('es-ES')).toBeInTheDocument();
		}
		finally {
			window.Liferay.ThemeDisplay = themeDisplay;
		}
	});

	it('falls back to default language when current language is not in locales', () => {
		const themeDisplay = window.Liferay.ThemeDisplay;

		try {
			window.Liferay.ThemeDisplay = {
				...window.Liferay.ThemeDisplay,
				getLanguageId: jest.fn(() => 'fr_FR'),
			};

			render(
				<LocalizationSelect
					defaultLanguageId="en_US"
					editMode={false}
					hideLanguageLabel={false}
					locales={locales}
				/>
			);

			expect(screen.getByText('en-US')).toBeInTheDocument();
		}
		finally {
			window.Liferay.ThemeDisplay = themeDisplay;
		}
	});

	it('keeps the codes of a translated HTML field', async () => {
		const themeDisplay = window.Liferay.ThemeDisplay;

		global.fetch.mockImplementation(() =>
			Promise.resolve({
				json: () =>
					Promise.resolve({
						fields: {
							content: '<p>&lt;b&gt;</p>',
							title: 'preguntas &amp; respuestas',
						},
					}),
			})
		);

		try {
			window.Liferay.ThemeDisplay = {
				...window.Liferay.ThemeDisplay,
				getLanguageId: jest.fn(() => 'es_ES'),
			};

			render(
				<>
					<div data-field-type="html" data-localizable="true">
						<input
							defaultValue="<p>&lt;b&gt;</p>"
							name="content_en_US"
							type="hidden"
						/>
					</div>

					<div data-field-type="text" data-localizable="true">
						<input
							defaultValue="questions & answers"
							name="title_en_US"
							type="hidden"
						/>
					</div>

					<LocalizationSelect
						allowLocalizationManagement
						autoTranslateURL="/translate"
						autoTranslationEnabled
						defaultLanguageId="en_US"
						editMode={false}
						hideLanguageLabel={false}
						locales={locales}
					/>
				</>
			);

			fireEvent.click(
				screen.getByRole('button', {name: 'localization-actions'})
			);
			fireEvent.click(screen.getByText('auto-translate'));

			await waitFor(() =>
				expect(window.Liferay.fire).toHaveBeenCalledWith(
					'localizationSelect:autoTranslate',
					{
						fields: {
							content: '<p>&lt;b&gt;</p>',
							title: 'preguntas & respuestas',
						},
						formId: undefined,
						languageId: 'es_ES',
					}
				)
			);
		}
		finally {
			window.Liferay.ThemeDisplay = themeDisplay;
		}
	});

	it('changes selected locale when clicking an option', () => {
		render(
			<LocalizationSelect
				defaultLanguageId="en_US"
				editMode={false}
				hideLanguageLabel={false}
				locales={locales}
			/>
		);

		fireEvent.click(screen.getByRole('combobox'));
		fireEvent.click(screen.getByText('es-ES'));

		expect(window.Liferay.fire).toHaveBeenCalledWith(
			'localizationSelect:localeChanged',
			{languageId: 'es_ES'}
		);
	});

	it('hides language label when hideLanguageLabel is true', () => {
		render(
			<LocalizationSelect
				defaultLanguageId="en_US"
				editMode={false}
				hideLanguageLabel={true}
				locales={locales}
			/>
		);

		expect(screen.queryByText('en-US')).not.toBeInTheDocument();
	});

	it('disables picker when in edit mode', () => {
		render(
			<LocalizationSelect
				defaultLanguageId="en_US"
				editMode={true}
				hideLanguageLabel={false}
				locales={locales}
			/>
		);

		fireEvent.click(screen.getByRole('combobox'));

		expect(screen.queryByText('Español (España)')).not.toBeInTheDocument();
	});
});
