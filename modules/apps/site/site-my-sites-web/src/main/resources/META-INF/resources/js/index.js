/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

const ACTIONS = {
	joinSite(itemData) {
		this.send(itemData.joinSiteURL);
	},

	leaveSite(itemData) {
		this.send(itemData.leaveSiteURL);
	},

	send(url) {
		submitForm(document.hrefFm, url);
	},
};

export function SiteDropdownDefaultPropsTransformer({
	actions,
	items,
	...props
}) {
	const updateItem = (item) => {
		return {
			...item,
			onClick(event) {
				const action = item.data?.action;

				if (action) {
					event.preventDefault();

					ACTIONS[action](item.data);
				}
			},
		};
	};

	return {
		...props,
		actions: actions?.map(updateItem),
		items: items?.map(updateItem),
	};
}
