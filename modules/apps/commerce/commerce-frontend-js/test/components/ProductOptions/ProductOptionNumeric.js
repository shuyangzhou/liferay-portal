/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import '../../tests_utilities/polyfills';

import {ClayIconSpriteContext} from '@clayui/icon';

import '@testing-library/jest-dom';
import {cleanup, fireEvent, render, screen} from '@testing-library/react';
import React from 'react';

import AddToCartButton from '../../../src/main/resources/META-INF/resources/components/add_to_cart/AddToCartButton';
import ProductOptionNumeric from '../../../src/main/resources/META-INF/resources/components/product_options/ProductOptionNumeric';

const enterValue = (value) => {
	render(
		<ClayIconSpriteContext.Provider value="icons.svg">
			<ProductOptionNumeric
				componentId="floors"
				namespace="product"
				productOption={{
					id: 1,
					key: 'floors',
					name: 'Floors',
					required: true,
				}}
			/>

			<AddToCartButton
				channel={{currencyCode: 'USD', id: 2}}
				cpInstances={[{quantity: 1, skuId: 3}]}
				settings={{namespace: 'product'}}
			/>
		</ClayIconSpriteContext.Provider>
	);

	fireEvent.change(screen.getByLabelText('Floors'), {target: {value}});
};

describe('ProductOptionNumeric', () => {
	afterEach(() => {
		cleanup();
	});

	it.each(['-2', '1.5', '1e3'])('asks for digits instead of %s', (value) => {
		enterValue(value);

		expect(screen.getByRole('button')).toBeDisabled();
		expect(
			screen.getByText('please-enter-only-digits')
		).toBeInTheDocument();
	});

	it('takes digits after a value that is not valid', () => {
		enterValue('-2');

		fireEvent.change(screen.getByLabelText('Floors'), {
			target: {value: '10'},
		});

		expect(screen.getByRole('button')).toBeEnabled();
		expect(
			screen.queryByText('please-enter-only-digits')
		).not.toBeInTheDocument();
	});
});
