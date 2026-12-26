/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

const DISCOUNT_LEVEL_PREFIX = 'discountPercentageLevel';

const REGEX_DECIMALS = /[.,\u066b]\p{Nd}*$/u;

const REGEX_NO_NUMBER = /[^\p{Nd}.,\u066b-]/gu;

const REGEX_POSITIVE_NUMBER =
	/^[^-]*(?![0\u0660\u06f0\u0966\u09e6\u1040])\p{Nd}/u;

const REGEX_TRAILING_ZEROS = /[.,\u066b]?[0\u0660\u06f0\u0966\u09e6\u1040]+$/;

function formatPercentage(percentage) {
	return percentage
		.toString()
		.replace(REGEX_NO_NUMBER, '')
		.replace(REGEX_DECIMALS, (decimals) =>
			decimals.replace(REGEX_TRAILING_ZEROS, '')
		);
}

export function adaptLegacyPriceModel(priceModel) {
	if (`${DISCOUNT_LEVEL_PREFIX}1` in priceModel) {
		return priceModel;
	}

	const {
		discountPercentage,
		discountPercentages,
		finalPrice,
		price,
		priceFormatted,
		priceOnApplication,
		pricingQuantityPrice,
		pricingQuantityPriceFormatted,
		promoPrice,
		promoPriceFormatted,
	} = priceModel;

	return {
		discountPercentage: formatPercentage(discountPercentage || 0),
		finalPriceFormatted: finalPrice || priceFormatted || price,
		price,
		priceFormatted: priceFormatted || price,
		priceOnApplication: priceOnApplication || false,
		pricingQuantityPrice,
		pricingQuantityPriceFormatted,
		promoPrice: promoPrice || '0',
		promoPriceFormatted: promoPriceFormatted || promoPrice,
		...(discountPercentages || [0, 0, 0, 0]).reduce(
			(discountLevels, percentage, i) => ({
				...discountLevels,
				[`${DISCOUNT_LEVEL_PREFIX}${i + 1}`]: percentage,
			}),
			{}
		),
	};
}

export function collectDiscountLevels(price) {
	return Object.keys(price).reduce((levels, key) => {
		if (key.startsWith(DISCOUNT_LEVEL_PREFIX)) {
			const level = price[key];

			levels.push(typeof level === 'number' ? level.toFixed(2) : level);
		}

		return levels;
	}, []);
}

export function isNonnull(...values) {
	return values.some((value) => REGEX_POSITIVE_NUMBER.test(value));
}
