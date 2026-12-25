/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {render, screen} from '@testing-library/react';
import React from 'react';

import '@testing-library/jest-dom';

import EmailsList from '../../../src/main/resources/META-INF/resources/views/emails_list/EmailsList';

describe('EmailsList', () => {
	it('shows the avatar of the author', () => {
		render(
			<EmailsList
				dataLoading={false}
				items={[
					{
						author: {
							avatarUrl: '/image/user_portrait',
							email: 'test@liferay.com',
							name: 'Test Test',
						},
						subject: 'Subject',
					},
				]}
			/>
		);

		expect(screen.getByRole('img')).toHaveAttribute(
			'src',
			'/image/user_portrait'
		);
	});
});
