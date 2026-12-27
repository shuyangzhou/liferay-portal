/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.info.internal.item.provider;

import com.liferay.info.collection.provider.CollectionQuery;
import com.liferay.info.collection.provider.RepeatableFieldInfoItemCollectionProvider;
import com.liferay.info.exception.NoSuchInfoItemException;
import com.liferay.info.field.RepeatableInfoFieldValue;
import com.liferay.info.item.InfoItemIdentifier;
import com.liferay.info.item.InfoItemReference;
import com.liferay.info.item.InfoItemServiceRegistry;
import com.liferay.info.item.RepeatableInfoFieldValueInfoItemIdentifier;
import com.liferay.info.item.provider.InfoItemObjectProvider;
import com.liferay.info.pagination.InfoPage;
import com.liferay.info.pagination.Pagination;

import java.util.Collections;
import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Víctor Galán
 */
@Component(
	property = {
		"info.item.identifier=com.liferay.info.item.RepeatableInfoFieldValueInfoItemIdentifier",
		"service.ranking:Integer=100"
	},
	service = InfoItemObjectProvider.class
)
public class RepeatableInfoFieldValueInfoItemObjectProvider
	implements InfoItemObjectProvider<RepeatableInfoFieldValue> {

	@Override
	public RepeatableInfoFieldValue getInfoItem(
			InfoItemIdentifier infoItemIdentifier)
		throws NoSuchInfoItemException {

		if (!(infoItemIdentifier instanceof
				RepeatableInfoFieldValueInfoItemIdentifier)) {

			throw new NoSuchInfoItemException(
				"Unsupported info item identifier " + infoItemIdentifier);
		}

		RepeatableInfoFieldValueInfoItemIdentifier
			repeatableInfoFieldValueInfoItemIdentifier =
				(RepeatableInfoFieldValueInfoItemIdentifier)infoItemIdentifier;

		InfoItemReference objectInfoItemReference =
			repeatableInfoFieldValueInfoItemIdentifier.
				getObjectInfoItemReference();

		InfoItemIdentifier objectInfoItemIdentifier =
			objectInfoItemReference.getInfoItemIdentifier();

		InfoItemObjectProvider<?> infoItemObjectProvider =
			_infoItemServiceRegistry.getFirstInfoItemService(
				InfoItemObjectProvider.class,
				objectInfoItemReference.getClassName(),
				objectInfoItemIdentifier.getInfoItemServiceFilter());

		Object infoItem = infoItemObjectProvider.getInfoItem(
			objectInfoItemIdentifier);

		if (infoItem == null) {
			throw new NoSuchInfoItemException(
				"Unable to get info item with info item identifier " +
					infoItemIdentifier);
		}

		CollectionQuery collectionQuery = new CollectionQuery();

		List<String> fieldNames =
			repeatableInfoFieldValueInfoItemIdentifier.getFieldNames();

		collectionQuery.setConfiguration(
			Collections.singletonMap(
				"fieldNames", fieldNames.toArray(new String[0])));

		int iterationNumber =
			repeatableInfoFieldValueInfoItemIdentifier.getIterationNumber();

		collectionQuery.setPagination(
			Pagination.of(iterationNumber + 1, iterationNumber));

		collectionQuery.setRelatedItemObject(infoItem);

		RepeatableFieldInfoItemCollectionProvider
			repeatableFieldInfoItemCollectionProvider =
				_infoItemServiceRegistry.getFirstInfoItemService(
					RepeatableFieldInfoItemCollectionProvider.class,
					objectInfoItemReference.getClassName());

		InfoPage<RepeatableInfoFieldValue> infoPage =
			repeatableFieldInfoItemCollectionProvider.getCollectionInfoPage(
				collectionQuery);

		List<? extends RepeatableInfoFieldValue> repeatableInfoFieldValues =
			infoPage.getPageItems();

		if (repeatableInfoFieldValues.isEmpty()) {
			throw new NoSuchInfoItemException(
				"Unable to get info item with info item identifier " +
					infoItemIdentifier);
		}

		return repeatableInfoFieldValues.get(0);
	}

	@Reference
	private InfoItemServiceRegistry _infoItemServiceRegistry;

}