/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import '@testing-library/jest-dom';
import {render, waitFor} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import React from 'react';

import AttachmentBase from '../../js/Attachment/AttachmentBase';

jest.mock('data-engine-js-components-web', () => ({
	...(jest.requireActual('data-engine-js-components-web') as object),
	useConfig: () => ({
		portletNamespace: '_portletNamespace1_',
	}),
}));

const onAttachmentChange = jest.fn();
const setError = jest.fn();

async function uploadToSpace(response: object) {
	(fetch as jest.Mock).mockImplementation((resource) =>
		Promise.resolve({
			json: () =>
				Promise.resolve(
					String(resource).includes('/o/cms/basic-documents/')
						? response
						: {items: []}
				),
		})
	);

	render(
		<AttachmentBase
			acceptedFileExtensions="pdf"
			attachment={null}
			error={{}}
			fileSource="userComputerToCMSBasicDocument"
			handleDelete={() => {}}
			maximumFileSize={100}
			onAttachmentChange={onAttachmentChange}
			overallMaximumUploadRequestSize={100}
			readOnly={false}
			setError={setError}
			storageDLFolderPath="/"
			storageDepotGroup="space"
			tip=""
			url=""
			value=""
		/>
	);

	await userEvent.upload(
		document.querySelector('input[type="file"]') as HTMLInputElement,
		new File(['1'], '1.pdf')
	);
}

describe('AttachmentBase', () => {
	afterEach(() => {
		jest.clearAllMocks();
	});

	it('shows the file that a space has accepted', async () => {
		await uploadToSpace({
			contentURL: '/documents/1.pdf?download=true',
			file: {id: 1, size: '1 B'},
			id: 2,
			title: '1.pdf',
		});

		await waitFor(() =>
			expect(onAttachmentChange).toHaveBeenCalledWith(
				{
					contentURL: 'http://localhost/documents/1.pdf',
					fileEntryId: '2',
					formattedSize: '1 B',
					source: 'cms',
					title: '1.pdf',
				},
				'1'
			)
		);
	});

	it('shows the reason when a space refuses a file', async () => {
		await uploadToSpace({
			status: 'BAD_REQUEST',
			title: 'The file is too large',
		});

		await waitFor(() =>
			expect(setError).toHaveBeenLastCalledWith({
				displayErrors: true,
				errorMessage: 'The file is too large',
				valid: false,
			})
		);

		expect(onAttachmentChange).not.toHaveBeenCalled();
	});
});
